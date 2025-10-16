package uk.ac.greenwich.kyawmyohtay.hike_app

data class Hike(
    val id: Int = 0,
    val name: String,
    val location: String,
    val date: String,
    val parking: String? = null,
    val length: Double? = null,
    val difficulty: String? = null,
    val description: String? = null,
    val trailType: String? = null,
    val duration: Double? = null,
    val elevation: Double? = null,
    val weather: String? = null,
    val accessibility: String? = null,
    val tags: String? = null
)
