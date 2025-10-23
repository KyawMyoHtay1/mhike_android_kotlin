package uk.ac.greenwich.kyawmyohtay.hike_app.database

import android.content.Context
import android.util.Log
import uk.ac.greenwich.kyawmyohtay.hike_app.Hike

/**
 * Repository class for Hike database operations
 * Provides a clean interface for hike-related database operations
 */
class HikeRepository(private val context: Context) {
    
    private val databaseHelper = DatabaseHelper(context)
    
    /**
     * Insert a new hike into the database
     * @param hike The hike object to insert
     * @return The ID of the inserted hike, or -1 if failed
     */
    fun insertHike(hike: Hike): Long {
        return try {
            databaseHelper.insertHike(hike)
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error inserting hike: ${e.message}")
            -1L
        }
    }
    
    /**
     * Update an existing hike in the database
     * @param hike The hike object with updated information
     * @return Number of rows affected
     */
    fun updateHike(hike: Hike): Int {
        return try {
            databaseHelper.updateHike(hike)
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error updating hike: ${e.message}")
            0
        }
    }
    
    /**
     * Delete a hike from the database
     * @param id The ID of the hike to delete
     * @return Number of rows affected
     */
    fun deleteHike(id: Int): Int {
        return try {
            databaseHelper.deleteHike(id)
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error deleting hike: ${e.message}")
            0
        }
    }
    
    /**
     * Get all hikes from the database
     * @return List of all hikes
     */
    fun getAllHikes(): List<Hike> {
        return try {
            databaseHelper.getAllHikes()
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error getting all hikes: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Get a specific hike by ID
     * @param id The ID of the hike to retrieve
     * @return The hike object, or null if not found
     */
    fun getHikeById(id: Int): Hike? {
        return try {
            databaseHelper.getHike(id)
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error getting hike by ID: ${e.message}")
            null
        }
    }
    
    /**
     * Search hikes by name prefix
     * @param prefix The name prefix to search for
     * @return List of hikes matching the prefix
     */
    fun searchHikesByName(prefix: String): List<Hike> {
        return try {
            databaseHelper.searchHikesByNamePrefix(prefix)
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error searching hikes by name: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Advanced search for hikes with multiple criteria
     * @param name Optional name filter
     * @param location Optional location filter
     * @param minLength Optional minimum length filter
     * @param maxLength Optional maximum length filter
     * @param date Optional date filter
     * @return List of hikes matching the criteria
     */
    fun searchHikesAdvanced(
        name: String? = null,
        location: String? = null,
        minLength: Double? = null,
        maxLength: Double? = null,
        date: String? = null
    ): List<Hike> {
        return try {
            databaseHelper.searchHikesAdvanced(name, location, minLength, maxLength, date)
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error in advanced search: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Get hikes by difficulty level
     * @param difficulty The difficulty level to filter by
     * @return List of hikes with the specified difficulty
     */
    fun getHikesByDifficulty(difficulty: String): List<Hike> {
        return try {
            val allHikes = databaseHelper.getAllHikes()
            allHikes.filter { it.difficulty?.equals(difficulty, ignoreCase = true) == true }
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error getting hikes by difficulty: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Get hikes by location
     * @param location The location to filter by
     * @return List of hikes in the specified location
     */
    fun getHikesByLocation(location: String): List<Hike> {
        return try {
            val allHikes = databaseHelper.getAllHikes()
            allHikes.filter { it.location.contains(location, ignoreCase = true) }
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error getting hikes by location: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Get hikes by date range
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return List of hikes within the date range
     */
    fun getHikesByDateRange(startDate: String, endDate: String): List<Hike> {
        return try {
            val allHikes = databaseHelper.getAllHikes()
            allHikes.filter { hike ->
                hike.date >= startDate && hike.date <= endDate
            }
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error getting hikes by date range: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Get the total count of hikes
     * @return Number of hikes in the database
     */
    fun getHikeCount(): Int {
        return try {
            databaseHelper.getAllHikes().size
        } catch (e: Exception) {
            Log.e("HikeRepository", "Error getting hike count: ${e.message}")
            0
        }
    }
}
