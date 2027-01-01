package de.finn_wilken.voteexporter

import openslides.User
import preferenceReconstruction.BallotState.{INVALID, PREFERENCE}
import preferenceReconstruction.CandidateRemoval.removeCandidate
import preferenceReconstruction.{
  PreferenceBallot,
  PreferenceElection,
  PreferenceVote
}

import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.wordspec.AnyWordSpec

import scala.language.postfixOps

class CandidateRemovalTest extends AnyWordSpec {
  "removeCandidate" should {
    val optionsTemplate = Map(
      1 -> User(100, "A", "B"),
      2 -> User(101, "C", "D"),
      3 -> User(102, "E", "F"),
      4 -> User(103, "G", "H")
    )

    "remove candidates all ballots for PREFERENCE" in {
      val b1 =
        PreferenceBallot(
          "U1",
          1,
          List(
            PreferenceVote(1, 1),
            PreferenceVote(2, 2),
            PreferenceVote(3, 3),
            PreferenceVote(4, 0)
          ),
          PREFERENCE
        )

      val res = removeCandidate(
        PreferenceElection(List(b1), optionsTemplate),
        2
      )
      res.options.contains(2) mustBe false
      res.preferenceBallots.head.votes mustBe List(
        PreferenceVote(1, 1),
        PreferenceVote(3, 2),
        PreferenceVote(4, 0)
      )
    }
    "remove candidate for INVALID " in {
      val b1 =
        PreferenceBallot(
          "U1",
          1,
          List(
            PreferenceVote(1, 1),
            PreferenceVote(3, 3),
            PreferenceVote(4, 0)
          ),
          INVALID
        )

      val res = removeCandidate(
        PreferenceElection(List(b1), optionsTemplate),
        3
      )
      res.options.contains(3) mustBe false
      res.preferenceBallots.head.votes mustBe List(
        PreferenceVote(1, 1),
        PreferenceVote(4, 0),
        PreferenceVote(2, 0)
      )
    }
  }
}
