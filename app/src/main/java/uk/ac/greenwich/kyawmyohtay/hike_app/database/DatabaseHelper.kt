package uk.ac.greenwich.kyawmyohtay.hike_app.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import uk.ac.greenwich.kyawmyohtay.hike_app.Hike
import uk.ac.greenwich.kyawmyohtay.hike_app.Observation

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "m_hike.db"
        private const val DATABASE_VERSION = 3 // increment version for new optional fields

        // Hike table
        const val TABLE_HIKES = "hikes"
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

        // Observation table
        const val TABLE_OBSERVATIONS = "observations"
        const val COLUMN_OBSERVATION_ID = "id"
        const val COLUMN_OBSERVATION_HIKE_ID = "hike_id"
        const val COLUMN_OBSERVATION_TEXT = "observation"
        const val COLUMN_OBSERVATION_TIME = "time"
        const val COLUMN_OBSERVATION_COMMENT = "comment"
        const val COLUMN_OBSERVATION_CATEGORY = "category"
    }

    override fun onConfigure(db: SQLiteDatabase?) {
        super.onConfigure(db)
        // Ensure foreign key constraints are enforced (required for ON DELETE CASCADE)
        db?.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Create hikes table
        val createHikesTable = """
            CREATE TABLE $TABLE_HIKES (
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
        db?.execSQL(createHikesTable)

        // Create observations table
        val createObservationsTable = """
            CREATE TABLE $TABLE_OBSERVATIONS (
                $COLUMN_OBSERVATION_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_OBSERVATION_HIKE_ID INTEGER NOT NULL,
                $COLUMN_OBSERVATION_TEXT TEXT NOT NULL,
                $COLUMN_OBSERVATION_TIME TEXT NOT NULL,
                $COLUMN_OBSERVATION_COMMENT TEXT,
                $COLUMN_OBSERVATION_CATEGORY TEXT,
                FOREIGN KEY($COLUMN_OBSERVATION_HIKE_ID) REFERENCES $TABLE_HIKES($COLUMN_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db?.execSQL(createObservationsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Add observations table if upgrading from v1
            val createObservationsTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_OBSERVATIONS (
                    $COLUMN_OBSERVATION_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_OBSERVATION_HIKE_ID INTEGER NOT NULL,
                    $COLUMN_OBSERVATION_TEXT TEXT NOT NULL,
                    $COLUMN_OBSERVATION_TIME TEXT NOT NULL,
                    $COLUMN_OBSERVATION_COMMENT TEXT,
                    FOREIGN KEY($COLUMN_OBSERVATION_HIKE_ID) REFERENCES $TABLE_HIKES($COLUMN_ID) ON DELETE CASCADE
                )
            """.trimIndent()
            db?.execSQL(createObservationsTable)
        }
        if (oldVersion < 3) {
            // Add tags column to hikes
            db?.execSQL("ALTER TABLE $TABLE_HIKES ADD COLUMN $COLUMN_TAGS TEXT")
            // Add category column to observations
            db?.execSQL("ALTER TABLE $TABLE_OBSERVATIONS ADD COLUMN $COLUMN_OBSERVATION_CATEGORY TEXT")
        }
    }

    // --- Insert a new hike ---
    fun insertHike(hike: Hike): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, hike.name)
            put(COLUMN_LOCATION, hike.location)
            put(COLUMN_DATE, hike.date)
            put(COLUMN_PARKING, hike.parking)
            put(COLUMN_LENGTH, hike.length)
            put(COLUMN_DIFFICULTY, hike.difficulty)
            put(COLUMN_DESCRIPTION, hike.description)
            put(COLUMN_TRAIL_TYPE, hike.trailType)
            put(COLUMN_DURATION, hike.duration)
            put(COLUMN_ELEVATION, hike.elevation)
            put(COLUMN_WEATHER, hike.weather)
            put(COLUMN_ACCESSIBILITY, hike.accessibility)
            put(COLUMN_TAGS, hike.tags)
        }
        val id = db.insert(TABLE_HIKES, null, values)
        if (id == -1L) Log.e("DatabaseHelper", "Failed to insert hike: $hike")
        db.close()
        return id
    }

    // --- Update a hike ---
    fun updateHike(hike: Hike): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, hike.name)
            put(COLUMN_LOCATION, hike.location)
            put(COLUMN_DATE, hike.date)
            put(COLUMN_PARKING, hike.parking)
            put(COLUMN_LENGTH, hike.length)
            put(COLUMN_DIFFICULTY, hike.difficulty)
            put(COLUMN_DESCRIPTION, hike.description)
            put(COLUMN_TRAIL_TYPE, hike.trailType)
            put(COLUMN_DURATION, hike.duration)
            put(COLUMN_ELEVATION, hike.elevation)
            put(COLUMN_WEATHER, hike.weather)
            put(COLUMN_ACCESSIBILITY, hike.accessibility)
            put(COLUMN_TAGS, hike.tags)
        }
        val rows = db.update(TABLE_HIKES, values, "$COLUMN_ID=?", arrayOf(hike.id.toString()))
        if (rows == 0) Log.e("DatabaseHelper", "Failed to update hike: $hike")
        db.close()
        return rows
    }

    // --- Delete a hike ---
    fun deleteHike(id: Int): Int {
        val db = writableDatabase
        val rows = db.delete(TABLE_HIKES, "$COLUMN_ID=?", arrayOf(id.toString()))
        db.close()
        return rows
    }

    // --- Delete all hikes ---
    fun deleteAllHikes(): Int {
        val db = writableDatabase
        val rows = db.delete(TABLE_HIKES, null, null)
        db.close()
        return rows
    }

    // --- Get all hikes ---
    fun getAllHikes(): MutableList<Hike> {
        val hikes = mutableListOf<Hike>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_HIKES", null)
        if (cursor.moveToFirst()) {
            do {
                val hike = Hike(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                    parking = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PARKING)),
                    length = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_LENGTH)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    trailType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRAIL_TYPE)),
                    duration = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_DURATION)),
                    elevation = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_ELEVATION)),
                    weather = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEATHER)),
                    accessibility = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ACCESSIBILITY)),
                    tags = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TAGS))
                )
                hikes.add(hike)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return hikes
    }

    // --- Get single hike by ID ---
    fun getHike(id: Int): Hike? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_HIKES, null, "$COLUMN_ID=?", arrayOf(id.toString()),
            null, null, null
        )
        var hike: Hike? = null
        if (cursor.moveToFirst()) {
            hike = Hike(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                parking = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PARKING)),
                length = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_LENGTH)),
                difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                trailType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRAIL_TYPE)),
                duration = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_DURATION)),
                elevation = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_ELEVATION)),
                weather = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEATHER)),
                accessibility = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ACCESSIBILITY)),
                tags = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TAGS))
            )
        }
        cursor.close()
        db.close()
        return hike
    }

    // --- Observation CRUD operations ---

    fun addObservation(hikeId: Int, observation: String, time: String, comment: String?, category: String?): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_OBSERVATION_HIKE_ID, hikeId)
            put(COLUMN_OBSERVATION_TEXT, observation)
            put(COLUMN_OBSERVATION_TIME, time)
            put(COLUMN_OBSERVATION_COMMENT, comment)
            put(COLUMN_OBSERVATION_CATEGORY, category)
        }
        val id = db.insert(TABLE_OBSERVATIONS, null, values)
        db.close()
        return id
    }

    fun getObservationsByHikeId(hikeId: Int): List<Observation> {
        val observations = mutableListOf<Observation>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_OBSERVATIONS,
            null,
            "$COLUMN_OBSERVATION_HIKE_ID=?",
            arrayOf(hikeId.toString()),
            null,
            null,
            "$COLUMN_OBSERVATION_TIME DESC"
        )
        if (cursor.moveToFirst()) {
            do {
                observations.add(
                    Observation(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_OBSERVATION_ID)),
                        hikeId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_OBSERVATION_HIKE_ID)),
                        observation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBSERVATION_TEXT)),
                        time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBSERVATION_TIME)),
                        comments = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBSERVATION_COMMENT)),
                        category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBSERVATION_CATEGORY))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return observations
    }

    fun deleteObservation(id: Int): Int {
        val db = writableDatabase
        val rows = db.delete(TABLE_OBSERVATIONS, "$COLUMN_OBSERVATION_ID=?", arrayOf(id.toString()))
        db.close()
        return rows
    }

    fun updateObservation(id: Int, newObservation: String, newComment: String?, newCategory: String?) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_OBSERVATION_TEXT, newObservation)
            put(COLUMN_OBSERVATION_COMMENT, newComment)
            put(COLUMN_OBSERVATION_CATEGORY, newCategory)
        }
        db.update(TABLE_OBSERVATIONS, values, "$COLUMN_OBSERVATION_ID=?", arrayOf(id.toString()))
        db.close()
    }


    private fun android.database.Cursor.getDoubleOrNull(columnIndex: Int): Double? {
        return if (isNull(columnIndex)) null else getDouble(columnIndex)
    }

    // --- Search helpers ---

    fun searchHikesByNamePrefix(prefix: String): List<Hike> {
        val list = mutableListOf<Hike>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_HIKES,
            null,
            "$COLUMN_NAME LIKE ?",
            arrayOf("$prefix%"),
            null,
            null,
            "$COLUMN_NAME COLLATE NOCASE ASC"
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Hike(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                        location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                        parking = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PARKING)),
                        length = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_LENGTH)),
                        difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                        description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        trailType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRAIL_TYPE)),
                        duration = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_DURATION)),
                        elevation = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_ELEVATION)),
                        weather = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEATHER)),
                        accessibility = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ACCESSIBILITY)),
                        tags = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TAGS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun searchHikesAdvanced(
        name: String?,
        location: String?,
        minLength: Double?,
        maxLength: Double?,
        date: String?
    ): List<Hike> {
        val selectionParts = mutableListOf<String>()
        val args = mutableListOf<String>()
        if (!name.isNullOrBlank()) { selectionParts.add("$COLUMN_NAME LIKE ? COLLATE NOCASE"); args.add("%$name%") }
        if (!location.isNullOrBlank()) { selectionParts.add("$COLUMN_LOCATION LIKE ? COLLATE NOCASE"); args.add("%$location%") }
        if (minLength != null) { selectionParts.add("$COLUMN_LENGTH >= ?"); args.add(minLength.toString()) }
        if (maxLength != null) { selectionParts.add("$COLUMN_LENGTH <= ?"); args.add(maxLength.toString()) }
        if (!date.isNullOrBlank()) { selectionParts.add("$COLUMN_DATE = ?"); args.add(date) }

        val selection = if (selectionParts.isEmpty()) null else selectionParts.joinToString(" AND ")

        val list = mutableListOf<Hike>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_HIKES,
            null,
            selection,
            if (args.isEmpty()) null else args.toTypedArray(),
            null,
            null,
            "$COLUMN_NAME COLLATE NOCASE ASC"
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Hike(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                        location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                        parking = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PARKING)),
                        length = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_LENGTH)),
                        difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                        description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        trailType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRAIL_TYPE)),
                        duration = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_DURATION)),
                        elevation = cursor.getDoubleOrNull(cursor.getColumnIndexOrThrow(COLUMN_ELEVATION)),
                        weather = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEATHER)),
                        accessibility = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ACCESSIBILITY)),
                        tags = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TAGS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }
}
