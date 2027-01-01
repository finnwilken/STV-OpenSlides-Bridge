package de.finn_wilken.voteexporter

import openslides.{User, Vote}
import preferenceReconstruction.BallotState.{INVALID, NO, NOT_VOTED, PREFERENCE}
import preferenceReconstruction.PreferenceBallotAssembler.{
  addZeroPreferences,
  isBallotValid,
  reconstructBallots
}
import preferenceReconstruction.{PreferenceBallot, PreferenceVote}

import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.wordspec.AnyWordSpec

class PreferenceBallotAssemblerTest extends AnyWordSpec {
  "isBallotValid" should {
    "true for 1 2 3 4 5 6" in {
      isBallotValid(List(1, 2, 3, 4, 5, 6)) mustBe true
    }
    "true for 0 0 1 0 2" in {
      isBallotValid(List(0, 0, 1, 0, 2)) mustBe true
    }
    "true for 4 2 3 0 1" in {
      isBallotValid(List(4, 2, 3, 0, 1)) mustBe true
    }
    "false for 1 0 1" in {
      isBallotValid(List(1, 0, 1)) mustBe false
    }
    "false for 2 0 1" in {
      isBallotValid(List(1, 0, 1)) mustBe false
    }
  }

  "addZeroPreferences" should {
    val optionsTemplate =
      Map(1 -> User(100, "A", "B"), 3 -> User(101, "C", "D"))
    val preferenceBallotTemplate = PreferenceBallot(
      user_token = "Token",
      ballotNumber = 1,
      votes = List(
        PreferenceVote(1, 5),
        PreferenceVote(3, 3)
      ),
      state = PREFERENCE
    )

    "do nothing all votes are set" in {
      addZeroPreferences(
        optionsTemplate,
        preferenceBallotTemplate
      ) mustBe preferenceBallotTemplate
    }

    "add 0 vote for non set vote" in {
      val options = optionsTemplate + (2 -> User(102, "E", "F"))
      val x = addZeroPreferences(options, preferenceBallotTemplate).votes
      x.length mustBe 3
      val added = x.find(vote => vote.optionId == 2)
      added mustBe Some(PreferenceVote(2, 0))
    }
  }

  "reconstructBallots" should {
    "detect NO" in {
      val votes = List(Vote(2, "N", 3, "U1"))
      reconstructBallots(votes) mustBe List(
        PreferenceBallot("U1", 0, List(), NO)
      )
    }
    "detect NOT_VOTED" in {
      val votes = List(Vote(2, "A", 3, "U1"))
      reconstructBallots(votes) mustBe List(
        PreferenceBallot("U1", 0, List(), NOT_VOTED)
      )
    }
    "detect INVALID" in {
      val votes = List(Vote(2, "Y", 3, "U1"))
      reconstructBallots(votes) mustBe List(
        PreferenceBallot("U1", 0, List(PreferenceVote(2, 3)), INVALID)
      )
    }
    "correctly construct ballots" in {
      val votes = List(
        // Valid full order
        Vote(2, "Y", 1, "U1"),
        Vote(3, "Y", 2, "U1"),
        Vote(4, "Y", 3, "U1"),
        // Valid with only one vote, one 0 and one without
        Vote(4, "Y", 1, "U2"),
        Vote(3, "Y", 0, "U2"),
        // Invalid
        Vote(2, "Y", 3, "U3"),
        Vote(4, "Y", 0, "U3"),
        // NO
        Vote(2, "N", 1, "U4")
      )
      reconstructBallots(votes) mustBe List(
        PreferenceBallot(
          "U1",
          0,
          List(
            PreferenceVote(2, 1),
            PreferenceVote(3, 2),
            PreferenceVote(4, 3)
          ),
          PREFERENCE
        ),
        PreferenceBallot(
          "U2",
          1,
          List(
            PreferenceVote(3, 0),
            PreferenceVote(4, 1)
          ),
          PREFERENCE
        ),
        PreferenceBallot(
          "U3",
          2,
          List(PreferenceVote(2, 3), PreferenceVote(4, 0)),
          INVALID
        ),
        PreferenceBallot("U4", 3, List(), NO)
      )
    }
  }
}
