package uk.ac.greenwich.kyawmyohtay.hike_app.database

import android.content.Context
import android.util.Log
import uk.ac.greenwich.kyawmyohtay.hike_app.Observation

/**
 * Repository class for Observation database operations
 * Provides a clean interface for observation-related database operations
 */
class ObservationRepository(private val context: Context) {
    
    private val databaseHelper = DatabaseHelper(context)
    
    /**
     * Add a new observation to the database
     * @param hikeId The ID of the hike this observation belongs to
     * @param observation The observation text
     * @param time The time of the observation
     * @param comment Optional comment
     * @param category Optional category
     * @return The ID of the inserted observation, or -1 if failed
     */
    fun addObservation(
        hikeId: Int, 
        observation: String, 
        time: String, 
        comment: String? = null, 
        category: String? = null
    ): Long {
        return try {
            databaseHelper.addObservation(hikeId, observation, time, comment, category)
        } catch (e: Exception) {
            Log.e("ObservationRepository", "Error adding observation: ${e.message}")
            -1L
        }
    }
    
    /**
     * Get all observations for a specific hike
     * @param hikeId The ID of the hike
     * @return List of observations for the hike, ordered by time (newest first)
     */
    fun getObservationsByHikeId(hikeId: Int): List<Observation> {
        return try {
            databaseHelper.getObservationsByHikeId(hikeId)
        } catch (e: Exception) {
            Log.e("ObservationRepository", "Error getting observations by hike ID: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Update an existing observation
     * @param id The ID of the observation to update
     * @param newObservation The new observation text
     * @param newComment The new comment (can be null)
     * @param newCategory The new category (can be null)
     * @return true if successful, false otherwise
     */
    fun updateObservation(
        id: Int, 
        newObservation: String, 
        newComment: String? = null, 
        newCategory: String? = null
    ): Boolean {
        return try {
            databaseHelper.updateObservation(id, newObservation, newComment, newCategory)
            true
        } catch (e: Exception) {
            Log.e("ObservationRepository", "Error updating observation: ${e.message}")
            false
        }
    }
    
    /**
     * Delete an observation
     * @param id The ID of the observation to delete
     * @return Number of rows affected
     */
    fun deleteObservation(id: Int): Int {
        return try {
            databaseHelper.deleteObservation(id)
        } catch (e: Exception) {
            Log.e("ObservationRepository", "Error deleting observation: ${e.message}")
            0
        }
    }
    
    /**
     * Get observations by category
     * @param category The category to filter by
     * @return List of observations in the specified category
     */
    fun getObservationsByCategory(category: String): List<Observation> {
        return try {
            val allObservations = getAllObservations()
            allObservations.filter { it.category?.equals(category, ignoreCase = true) == true }
        } catch (e: Exception) {
            Log.e("ObservationRepository", "Error getting observations by category: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Get all observations across all hikes
     * @return List of all observations
     */
    fun getAllObservations(): List<Observation> {
        return try {
            val allHikes = databaseHelper.getAllHikes()
            val allObservations = mutableListOf<Observation>()
            
            for (hike in allHikes) {
                allObservations.addAll(getObservationsByHikeId(hike.id))
            }
            
            allObservations.sortedByDescending { it.time }
        } catch (e: Exception) {
            Log.e("ObservationRepository", "Error getting all observations: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Get observations by time range
     * @param startTime Start time (inclusive)
     * @param endTime End time (inclusive)
     * @return List of observations within the time range
     */
    fun getObservationsByTimeRange(startTime: String, endTime: String): List<Observation> {
        return try {
            val allObservations = getAllObservations()
            allObservations.filter { observation ->
                observation.time >= startTime && observation.time <= endTime
            }
        } catch (e: Exception) {
            Log.e("ObservationRepository", "Error getting observations by time range: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Search observations by text content
     * @param searchText The text to search for
     * @return List of observations containing the search text
     */
    fun searchObservations(searchText: String): List<Observation> {
        return try {
            val allObservations = getAllObservations()
            allObservations.filter { observation ->
                observation.observation.contains(searchText, ignoreCase = true) ||
                observation.comments?.contains(searchText, ignoreCase = true) == true
            }
        } catch (e: Exception) {
            Log.e("ObservationRepository", "Error searching observations: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * Get the total count of observations
     * @return Number of observations in the database
     */
    fun getObservationCount(): Int {
        return try {
            getAllObservations().size
        } catch (e: Exception) {
            Log.e("ObservationRepository", "Error getting observation count: ${e.message}")
            0
        }
    }
    
    /**
     * Get the count of observations for a specific hike
     * @param hikeId The ID of the hike
     * @return Number of observations for the hike
     */
    fun getObservationCountForHike(hikeId: Int): Int {
        return try {
            getObservationsByHikeId(hikeId).size
        } catch (e: Exception) {
            Log.e("ObservationRepository", "Error getting observation count for hike: ${e.message}")
            0
        }
    }
}
