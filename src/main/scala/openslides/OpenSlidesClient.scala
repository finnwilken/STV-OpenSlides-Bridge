package de.finn_wilken.voteexporter
package openslides

import openslides.{Meeting, Poll, Vote}

import io.circe.parser.decode
import io.circe.{Decoder, Json, parser}
import sttp.client4.{
  DefaultSyncBackend,
  UriContext,
  asStringAlways,
  basicRequest
}

import scala.util.matching.Regex

/** Client for OpenSlides
  * @param baseUrl
  *   the base url of the OpenSlides instance
  * @param token
  *   token used for authentication
  * @param cookie
  *   cookie used for authentication
  */
class OpenSlidesClient(baseUrl: String, token: String, cookie: String) {
  private val backend = DefaultSyncBackend()

  private def fetch(collection: String, ids: List[Int], fieldsJson: String)
      : Map[String, Json] = {
    val fields: Json = parser
      .parse(fieldsJson)
      .fold(
        err =>
          throw new IllegalArgumentException(
            s"Invalid fields JSON: ${err.message}"
          ),
        identity
      )

    val body = Json.arr(
      Json.obj(
        "collection" -> Json.fromString(collection),
        "ids" -> Json.arr(ids.map(Json.fromInt)*),
        "fields" -> fields
      )
    )

    val response = basicRequest
      .post(uri"$baseUrl/system/autoupdate?single=1")
      .header("authentication", token)
      .header("cookie", cookie)
      .contentType("application/json")
      .body(body.noSpaces)
      .response(asStringAlways)
      .send(backend)
    if !response.code.isSuccess then
      sys.error(s"HTTP ${response.code}: ${response.body}")

    decode[Map[String, Json]](response.body) match {
      case Left(e)     => sys.error(s"Got unparsable json ${response.body}")
      case Right(json) => json
    }

  }

  /** Groups a flat OpenSlides autoupdate response by entity ID.
    *
    * Keys matching `"<collection>/<id>/<field>"` are transformed into a nested
    * map of `id -> (field -> json)`.
    *
    * @param collection
    *   the name of the collection to extract (e.g. `"meeting"` or `"poll"`)
    * @param res
    *   the flat autoupdate response map (`"<collection>/<id>/<field>" -> Json`)
    * @return
    *   a map from entity ID to a map of its field names and JSON values
    */
  private def mergeFetchResult(collection: String, res: Map[String, Json])
      : Map[Int, Map[String, Json]] = {
    val pattern = s"^${Regex.quote(collection)}/(\\d+)/(.+)$$".r
    res
      .collect { case (pattern(idStr, field), json) =>
        (idStr.toInt, field, json)
      }
      .groupBy(_._1)
      .map { (id, tuples) =>
        (id, tuples.map((_, s, j) => s -> j).toMap)
      }
  }

  /** Tries to get a value of the [[fields]] map and converts it into [[A]]. It
    * throws a [[scala.RuntimeException]] if it does not succeed.
    * @param name
    *   the key of the item to get
    * @param fields
    *   the map
    * @tparam A
    *   the type which is expected
    * @return
    *   the converted value
    */
  private def getField[A: Decoder](name: String, fields: Map[String, Json])
      : A = {
    fields
      .getOrElse(name, sys.error(s"No field $name exists"))
      .as[A]
      .getOrElse(sys.error(s"Field $name is not parsable"))
  }

  /** Get a list of all [[Meeting]]s
    *
    * @param orgId
    *   the id of the organization
    * @return
    */
  def getMeetings(orgId: Int = 1): List[Meeting] = {
    val fields =
      """{
        |  "active_meeting_ids": {
        |    "type": "relation-list",
        |    "collection": "meeting",
        |    "fields": {
        |      "id": null,
        |      "name": null
        |    }
        |  }
        |}""".stripMargin
    val resp = fetch("organization", List(orgId), fields)

    mergeFetchResult("meeting", resp).map { (id, fields) =>
      Meeting(id, getField[String]("name", fields))
    }.toList
  }

  /** Get a list of all Polls of a Meeting
    * @param meetingId
    *   the id of the Meeting
    * @return
    *   a [[List]] of [[Poll]]s
    */
  def getPolls(meetingId: Int): List[Poll] = {
    val fields =
      """{
        |  "poll_ids": {
        |    "type": "relation-list",
        |    "collection": "poll",
        |    "fields": {
        |      "id": null,
        |      "title": null,
        |      "state": null,
        |      "type": null
        |    }
        |  }
        |}""".stripMargin

    val resp = fetch("meeting", List(meetingId), fields)

    mergeFetchResult("poll", resp).map { (id, fields) =>
      Poll(
        pollType = getField[String]("type", fields),
        state = getField[String]("state", fields),
        id = id,
        title = getField[String]("title", fields)
      )

    }.toList
  }

  /** Get all votes of a [[Poll]]
    * @param pollId
    *   the id which was given to this poll by OpenSlides
    * @return
    *   a list of all [[Vote]]s
    */
  def getVotes(pollId: Int): List[Vote] = {
    val fields =
      """{
        |  "option_ids": {
        |    "type": "relation-list",
        |    "collection": "option",
        |    "fields": {
        |      "text": null,
        |      "content_object_id": {
        |        "type": "generic-relation",
        |        "fields": {
        |          "first_name": null,
        |          "last_name": null
        |        }
        |      },
        |      "vote_ids": {
        |        "type": "relation-list",
        |        "collection": "vote",
        |        "fields": {
        |          "option_id": null,
        |          "user_token": null,
        |          "value": null,
        |          "weight": null
        |        }
        |      }
        |    }
        |  },
        |  "global_option_id": {
        |    "type": "relation",
        |    "collection": "option",
        |    "fields": {
        |      "vote_ids": {
        |        "type": "relation-list",
        |        "collection": "vote",
        |        "fields": {
        |          "option_id": null,
        |          "user_token": null,
        |          "value": null,
        |          "weight": null
        |        }
        |      }
        |    }
        |  }
        |}
        |""".stripMargin

    val resp = fetch("poll", List(pollId), fields)

    mergeFetchResult("vote", resp).map { (id, fields) =>
      Vote(
        optionId = getField[Int]("option_id", fields),
        value = getField[String]("value", fields),
        weight = getField[Int]("weight", fields),
        userToken = getField[String]("user_token", fields)
      )
    }.toList
  }

  /** Gets the candidates for a poll. Generates a map from optionId to the
    * corresponding [[User]]
    * @param pollId
    *   the id which was given to this poll by OpenSlides
    * @return
    *   map from optionId to the candidate user information
    */
  def getOptions(pollId: Int): Map[Int, User] = {
    val fields =
      """{
        |  "option_ids": {
        |    "type": "relation-list",
        |    "collection": "option",
        |    "fields": {
        |      "text": null,
        |      "content_object_id": {
        |        "type": "generic-relation",
        |        "fields": {
        |          "first_name": null,
        |          "last_name": null,
        |          "username": null,
        |          "id": null
        |        }
        |      }
        |    }
        |  }
        |}
        |""".stripMargin

    val resp = fetch("poll", List(pollId), fields)
    mergeFetchResult("option", resp.filter(_._1.startsWith("option/")))
      .map { (id, fields) =>
        (id, getField[String]("content_object_id", fields))
      }
      .map { (optionId, userId) =>
        optionId -> User(
          firstName = getField(s"$userId/first_name", resp),
          lastName = getField(s"$userId/last_name", resp),
          userId = getField(s"$userId/id", resp)
        )
      }
  }
}
