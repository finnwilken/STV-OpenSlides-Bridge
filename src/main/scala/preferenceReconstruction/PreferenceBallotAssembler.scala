package de.finn_wilken.voteexporter
package preferenceReconstruction

import preferenceReconstruction.BallotState.{NO, INVALID, NOT_VOTED, PREFERENCE}
import openslides.{User, Vote}

import scala.language.postfixOps

object PreferenceBallotAssembler {

  /** Reconstructs a [[List]] of [[Vote]]s into the [[PreferenceBallot]] and
    * checks if the vote is valid
    *
    * @param votes
    *   the votes by the users of one election
    */
  def reconstructBallots(votes: List[Vote]): List[PreferenceBallot] = {
    var ballotNumber = 0
    votes
      .groupBy(_.userToken)
      .toList
      .sortBy(_._1)
      .zipWithIndex
      .map { case ((userToken, votes), ballotNumber) =>

        val ballotState =
          if votes.map(_.value).contains("N") then NO
          else if votes.map(_.value).contains("A") then NOT_VOTED
          else if !PreferenceBallotAssembler.isBallotValid(votes.map(_.weight))
          then INVALID
          else PREFERENCE

        PreferenceBallot(
          userToken,
          ballotNumber,
          votes
            .filter(v => v.value == "Y")
            .map(v => PreferenceVote(v.optionId, v.weight))
            .sortBy(_.optionId),
          ballotState
        )
      }
  }

  /** Manually adds the presence 0 for the options where no preference was given
    */
  def addZeroPreferences(
      options: Map[Int, User],
      preferenceBallot: PreferenceBallot
    ): PreferenceBallot = {
    val noPreference =
      options.keys.toSet.--(preferenceBallot.votes.map(_.optionId))

    preferenceBallot.copy(votes =
      preferenceBallot.votes.appendedAll(
        noPreference.map(optionId => PreferenceVote(optionId, 0))
      )
    )
  }

  /** Checks if a ballot is valid
    *
    * It must contain no negative preferences and be a gapless strict sequence
    * starting at 1
    *
    * @return
    */
  def isBallotValid(preferenceBallot: PreferenceBallot): Boolean = {
    val preferences = preferenceBallot.votes.map(_.preference)
    isBallotValid(preferences)
  }

  /** Checks if a ballot is valid
    *
    * It must contain no negative preferences and be a gapless strict sequence
    * starting at 1
    */
  def isBallotValid(preferences: List[Int]): Boolean = {
    // No negative preference
    if (preferences.exists(_ < 0)) return false

    // Gapless and strictly monotonous
    val withOutZero = preferences.filter(_ > 0).sorted
    withOutZero == (1 to withOutZero.size)
  }

}
