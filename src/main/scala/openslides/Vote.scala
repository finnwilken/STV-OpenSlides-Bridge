package de.finn_wilken.voteexporter
package openslides

/** Case class describing one vote. This is essentially one line (or one
  * candidate) in a ballot.
  * @param userToken
  *   a pseudonym for the user
  * @param optionId
  *   the option (or in this case the candidate) of the Vote
  * @param weight
  *   the number which was inserted of the candidate
  */
case class Vote(optionId: Int, value: String, weight: Int, userToken: String)
