package de.finn_wilken.voteexporter
package openslides

/** Case class describing one Poll. In our case this would be one election
  * @param id
  *   the id of the poll
  * @param title
  *   the title of the poll
  */
case class Poll(id: Int, pollType: String, state: String, title: String)
