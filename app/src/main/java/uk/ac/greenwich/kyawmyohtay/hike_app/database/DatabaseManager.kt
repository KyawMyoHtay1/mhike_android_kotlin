package uk.ac.greenwich.kyawmyohtay.hike_app.database

import android.content.Context
import android.util.Log

/**
 * Central database manager that provides access to all database operations
 * This class acts as a facade for all database-related functionality
 */
class DatabaseManager(private val context: Context) {
    
    private val hikeRepository = HikeRepository(context)
    private val observationRepository = ObservationRepository(context)
    private val databaseHelper = DatabaseHelper(context)
    
    // Hike operations
    fun insertHike(hike: uk.ac.greenwich.kyawmyohtay.hike_app.Hike): Long = hikeRepository.insertHike(hike)
    fun updateHike(hike: uk.ac.greenwich.kyawmyohtay.hike_app.Hike): Int = hikeRepository.updateHike(hike)
    fun deleteHike(id: Int): Int = hikeRepository.deleteHike(id)
    fun getAllHikes(): List<uk.ac.greenwich.kyawmyohtay.hike_app.Hike> = hikeRepository.getAllHikes()
    fun getHikeById(id: Int): uk.ac.greenwich.kyawmyohtay.hike_app.Hike? = hikeRepository.getHikeById(id)
    fun searchHikesByName(prefix: String): List<uk.ac.greenwich.kyawmyohtay.hike_app.Hike> = hikeRepository.searchHikesByName(prefix)
    fun searchHikesAdvanced(
        name: String? = null,
        location: String? = null,
        minLength: Double? = null,
        maxLength: Double? = null,
        date: String? = null
    ): List<uk.ac.greenwich.kyawmyohtay.hike_app.Hike> = hikeRepository.searchHikesAdvanced(name, location, minLength, maxLength, date)
    fun getHikesByDifficulty(difficulty: String): List<uk.ac.greenwich.kyawmyohtay.hike_app.Hike> = hikeRepository.getHikesByDifficulty(difficulty)
    fun getHikesByLocation(location: String): List<uk.ac.greenwich.kyawmyohtay.hike_app.Hike> = hikeRepository.getHikesByLocation(location)
    fun getHikesByDateRange(startDate: String, endDate: String): List<uk.ac.greenwich.kyawmyohtay.hike_app.Hike> = hikeRepository.getHikesByDateRange(startDate, endDate)
    fun getHikeCount(): Int = hikeRepository.getHikeCount()
    
    // Observation operations
    fun addObservation(
        hikeId: Int,
        observation: String,
        time: String,
        comment: String? = null,
        category: String? = null
    ): Long = observationRepository.addObservation(hikeId, observation, time, comment, category)
    fun getObservationsByHikeId(hikeId: Int): List<uk.ac.greenwich.kyawmyohtay.hike_app.Observation> = observationRepository.getObservationsByHikeId(hikeId)
    fun updateObservation(
        id: Int,
        newObservation: String,
        newComment: String? = null,
        newCategory: String? = null
    ): Boolean = observationRepository.updateObservation(id, newObservation, newComment, newCategory)
    fun deleteObservation(id: Int): Int = observationRepository.deleteObservation(id)
    fun getObservationsByCategory(category: String): List<uk.ac.greenwich.kyawmyohtay.hike_app.Observation> = observationRepository.getObservationsByCategory(category)
    fun getAllObservations(): List<uk.ac.greenwich.kyawmyohtay.hike_app.Observation> = observationRepository.getAllObservations()
    fun getObservationsByTimeRange(startTime: String, endTime: String): List<uk.ac.greenwich.kyawmyohtay.hike_app.Observation> = observationRepository.getObservationsByTimeRange(startTime, endTime)
    fun searchObservations(searchText: String): List<uk.ac.greenwich.kyawmyohtay.hike_app.Observation> = observationRepository.searchObservations(searchText)
    fun getObservationCount(): Int = observationRepository.getObservationCount()
    fun getObservationCountForHike(hikeId: Int): Int = observationRepository.getObservationCountForHike(hikeId)
    
    /**
     * Get database statistics
     * @return DatabaseStats object containing various statistics
     */
    fun getDatabaseStats(): DatabaseStats {
        return try {
            DatabaseStats(
                totalHikes = getHikeCount(),
                totalObservations = getObservationCount(),
                averageObservationsPerHike = if (getHikeCount() > 0) getObservationCount().toDouble() / getHikeCount() else 0.0
            )
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Error getting database stats: ${e.message}")
            DatabaseStats(0, 0, 0.0)
        }
    }
    
    /**
     * Clear all data from the database
     * WARNING: This will delete all hikes and observations
     */
    fun clearAllData() {
        try {
            databaseHelper.deleteAllHikes() // This will also delete all observations due to CASCADE
            Log.i("DatabaseManager", "All data cleared from database")
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Error clearing database: ${e.message}")
        }
    }
    
    /**
     * Check if the database is accessible and working
     * @return true if database is accessible, false otherwise
     */
    fun isDatabaseAccessible(): Boolean {
        return try {
            databaseHelper.readableDatabase
            true
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Database not accessible: ${e.message}")
            false
        }
    }
}

/**
 * Data class for database statistics
 */
data class DatabaseStats(
    val totalHikes: Int,
    val totalObservations: Int,
    val averageObservationsPerHike: Double
)
