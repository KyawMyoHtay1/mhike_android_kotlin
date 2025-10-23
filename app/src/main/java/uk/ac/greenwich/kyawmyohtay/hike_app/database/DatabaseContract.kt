package uk.ac.greenwich.kyawmyohtay.hike_app.database

/**
 * Database contract class containing table and column definitions
 * This provides a centralized location for all database schema constants
 */
object DatabaseContract {
    
    // Database information
    const val DATABASE_NAME = "m_hike.db"
    const val DATABASE_VERSION = 3
    
    // Hike table definition
    object HikeTable {
        const val TABLE_NAME = "hikes"
        
        const val COLUMN_ID = "id"
        const val COLUMN_NAME = "name"
        const val COLUMN_LOCATION = "location"
        const val COLUMN_DATE = "date"
        const val COLUMN_PARKING = "parking"
        const val COLUMN_LENGTH = "length"
        const val COLUMN_DIFFICULTY = "difficulty"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_TRAIL_TYPE = "trailType"
        const val COLUMN_DURATION = "duration"
        const val COLUMN_ELEVATION = "elevation"
        const val COLUMN_WEATHER = "weather"
        const val COLUMN_ACCESSIBILITY = "accessibility"
        const val COLUMN_TAGS = "tags"
        
        // SQL for creating the table
        val SQL_CREATE_TABLE = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_LOCATION TEXT NOT NULL,
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_PARKING TEXT,
                $COLUMN_LENGTH REAL,
                $COLUMN_DIFFICULTY TEXT,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_TRAIL_TYPE TEXT,
                $COLUMN_DURATION REAL,
                $COLUMN_ELEVATION REAL,
                $COLUMN_WEATHER TEXT,
                $COLUMN_ACCESSIBILITY TEXT,
                $COLUMN_TAGS TEXT
            )
        """.trimIndent()
    }
    
    // Observation table definition
    object ObservationTable {
        const val TABLE_NAME = "observations"
        
        const val COLUMN_ID = "id"
        const val COLUMN_HIKE_ID = "hike_id"
        const val COLUMN_OBSERVATION = "observation"
        const val COLUMN_TIME = "time"
        const val COLUMN_COMMENT = "comment"
        const val COLUMN_CATEGORY = "category"
        
        // SQL for creating the table
        val SQL_CREATE_TABLE = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_HIKE_ID INTEGER NOT NULL,
                $COLUMN_OBSERVATION TEXT NOT NULL,
                $COLUMN_TIME TEXT NOT NULL,
                $COLUMN_COMMENT TEXT,
                $COLUMN_CATEGORY TEXT,
                FOREIGN KEY($COLUMN_HIKE_ID) REFERENCES ${HikeTable.TABLE_NAME}(${HikeTable.COLUMN_ID}) ON DELETE CASCADE
            )
        """.trimIndent()
    }
    
    // Common query patterns
    object Queries {
        val SELECT_ALL_HIKES = "SELECT * FROM ${HikeTable.TABLE_NAME}"
        val SELECT_HIKE_BY_ID = "SELECT * FROM ${HikeTable.TABLE_NAME} WHERE ${HikeTable.COLUMN_ID} = ?"
        val SELECT_OBSERVATIONS_BY_HIKE_ID = "SELECT * FROM ${ObservationTable.TABLE_NAME} WHERE ${ObservationTable.COLUMN_HIKE_ID} = ? ORDER BY ${ObservationTable.COLUMN_TIME} DESC"
        val SEARCH_HIKES_BY_NAME = "SELECT * FROM ${HikeTable.TABLE_NAME} WHERE ${HikeTable.COLUMN_NAME} LIKE ? COLLATE NOCASE ORDER BY ${HikeTable.COLUMN_NAME} ASC"
    }
}
