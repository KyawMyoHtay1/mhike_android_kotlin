package uk.ac.greenwich.kyawmyohtay.hike_app

data class Observation(
    val id: Int = 0,
    val hikeId: Int,
    val observation: String,
    val time: String,
    val comments: String?,
    val category: String?
)
