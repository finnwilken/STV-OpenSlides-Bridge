package de.finn_wilken.voteexporter

import openslides.OpenSlidesClient
import prefenceTool.PreferenceToolClient
import preferenceReconstruction.PreferenceBallotAssembler

import scala.io.StdIn

object Clitool {
  def main(args: Array[String]): Unit = {
    val cookie =
      "refreshId=bearer"
    val auth =
      "bearer ey"
    val openSlidesClient =
      new OpenSlidesClient("https://demo.openslides.org", auth, cookie)

    println("Please choose the Meeting")
    openSlidesClient.getMeetings().sortBy(_.name).foreach { m =>
      println(s"${m.id}: ${m.name}")
    }
    val meetingId = StdIn.readInt()

    println("Please choose the Poll")
    openSlidesClient.getPolls(meetingId).sortBy(_.id).foreach { poll =>
      println(s"${poll.id}: ${poll.title}")
    }
    val pollId = StdIn.readInt()

    val options = openSlidesClient.getOptions(pollId)
    println("Candidates:")
    options.foreach((_, u) => println(s"${u.firstName} ${u.lastName}"))

    val votes = openSlidesClient.getVotes(pollId)
    var ballots = PreferenceBallotAssembler.reconstructBallots(votes)
    ballots = ballots.map(PreferenceBallotAssembler.addZeroPreferences(options, _))

    ballots.foreach { ballot =>
      println("---------")
      println(s"${ballot.user_token}, ${ballot.state}, ${ballot.ballotNumber}")
      ballot.votes.sortBy(_.optionId).foreach { vote =>
        println(s"${options.get(vote.optionId)}: ${vote.preference}")
      }
    }

    val preferenceToolClient = new PreferenceToolClient()
    preferenceToolClient.createElectionSheet(options)

    ballots.foreach(preferenceToolClient.castBallot)
    println("Done")

  }

}
