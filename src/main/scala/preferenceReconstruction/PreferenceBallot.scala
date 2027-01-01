package de.finn_wilken.voteexporter
package preferenceReconstruction

case class PreferenceBallot(
    user_token: String,
    ballotNumber: Int,
    votes: List[PreferenceVote],
    state: BallotState)

/** Enum which represent which type is the Ballot
  *   - [[INVALID]]: if the order is not valid
  *   - [[NOT_VOTED]] if no preference was inserted (is still valid)
  *   - [[PREFERENCE]] if it is valid and has preferences
  *   - [[NO]] if explicitly no
  */
enum BallotState:
  case INVALID, NOT_VOTED, PREFERENCE, NO
