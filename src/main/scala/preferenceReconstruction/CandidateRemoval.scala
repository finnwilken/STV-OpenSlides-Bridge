package de.finn_wilken.voteexporter
package preferenceReconstruction

import preferenceReconstruction.BallotState.PREFERENCE
import preferenceReconstruction.PreferenceBallotAssembler.addZeroPreferences

object CandidateRemoval {

  /** Remove a candidate from a [[PreferenceElection]]. The candidates with a
    * lower priory advance by one step if the [[PreferenceBallot]] is valid.
    * Otherwise, only specific [[PreferenceVote]] is removed.
    *
    * @param election
    *   the election from which the candidate should be removed
    * @param optionId
    *   the optionId of the candidate
    * @return
    *   the modified [[PreferenceBallot]]
    */
  def removeCandidate(election: PreferenceElection, optionId: Int)
      : PreferenceElection = {
    val reducedOptions = election.options.removed(optionId)

    val reducedBallots = election.preferenceBallots
      .map(
        removeCandidateFromBallot(_, optionId)
      )
      .map(addZeroPreferences(reducedOptions, _))

    election.copy(preferenceBallots = reducedBallots, options = reducedOptions)

  }

  /** Remove a candidate from a [[PreferenceBallot]]. The candidates with a
    * lower priory advance by one step if the [[PreferenceBallot]] is valid.
    * Otherwise, only specific [[PreferenceVote]] is removed.
    * @param ballot
    *   the ballot from which the candidate should be removed
    * @param optionId
    *   the optionId of the candidate
    * @return
    *   the modified [[PreferenceBallot]]
    */
  private def removeCandidateFromBallot(ballot: PreferenceBallot, optionId: Int)
      : PreferenceBallot = {
    if (ballot.state != PREFERENCE) {
      return ballot.copy(votes = ballot.votes.filterNot(_.optionId == optionId))
    }

    val reducedVotes =
      ballot.votes
        .filterNot(_.optionId == optionId)
        .filterNot(
          _.preference == 0
        ) // Remove 0 as they would otherwise would get changed to voted
        .sortBy(_.preference)
        .zipWithIndex
        .map { (old, index) => old.copy(preference = index + 1) }
        .sortBy(_.optionId)

    ballot.copy(votes = reducedVotes)
  }

}
