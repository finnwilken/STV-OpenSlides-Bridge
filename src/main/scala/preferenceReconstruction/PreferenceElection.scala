package de.finn_wilken.voteexporter
package preferenceReconstruction

import openslides.User

case class PreferenceElection(
    preferenceBallots: List[PreferenceBallot],
    options: Map[Int, User])
