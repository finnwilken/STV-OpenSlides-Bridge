package de.finn_wilken.voteexporter
package prefenceTool

import openslides.User
import preferenceReconstruction.BallotState.INVALID
import preferenceReconstruction.PreferenceBallot

import sttp.client4.{DefaultSyncBackend, UriContext, basicRequest}

/** Client for the electronic vote system:
  * https://github.com/BGehrels/singleTransferableVoteElections-web
  * @param baseUrl
  *   the URL to the vote system
  */
class PreferenceToolClient(baseUrl: String = "http://localhost:8080") {
  private val backend = DefaultSyncBackend()

  /** Casts a ballot into the vote system
    * @param ballot
    *   the [[PreferenceBallot]] which should be inserted
    */
  def castBallot(ballot: PreferenceBallot): Unit = {
    castBallot(ballot, "FIRST")
    castBallot(ballot, "SECOND")
  }

  private def castBallot(ballot: PreferenceBallot, firstOrSecondTry: String)
      : Unit =
    println(s"Inserting ${ballot.ballotNumber} $firstOrSecondTry")
    val params = Seq(
      "firstOrSecondTry" -> firstOrSecondTry,
      "ballotId" -> ballot.ballotNumber.toString,
      "votesByElectionId[0].type" -> ballot.state.toString
    ) ++ ballot.votes
      .sortBy(_.optionId)
      .zipWithIndex
      .map { (vote, idx) =>
        s"votesByElectionId[0].preferencesByCandidateIdx[$idx].value" -> (
          if ballot.state == INVALID || vote.preference == 0 then ""
          else vote.preference.toString
        )
      }

    val response = basicRequest
      .post(uri"$baseUrl/castVote")
      .body(params*)
      .followRedirects(true)
      .redirectToGet(true)
      .send(backend)

    if !response.code.isSuccess then
      sys.error(s"HTTP ${response.code}: ${response.body}")

  def createElectionSheet(options: Map[Int, User]): Unit = {
    val params = Seq(
      "elections[0].officeName" -> "Amtname",
      "elections[0].numberOfFemaleExclusivePositions" -> "0",
      "elections[0].numberOfNotFemaleExclusivePositions" -> "0"
    ) ++ options.toList
      .sortBy(_._1)
      .map(_._2)
      .zipWithIndex
      .map { (user, idx) =>
        s"elections[0].candidates[$idx].name" -> s"${user.firstName} ${user.lastName}"
      }

    val response = basicRequest
      .post(uri"$baseUrl/createBallotLayout")
      .body(params*)
      .send(backend)
  }

}
