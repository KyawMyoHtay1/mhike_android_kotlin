# Database Package

This package contains all database-related functionality for the Hike App. The database structure is organized using a clean architecture pattern with separate layers for data access and business logic.

## Files Overview

### Core Database Files

1. **DatabaseHelper.kt** - Main SQLite database helper class

   - Handles database creation, upgrades, and basic CRUD operations
   - Manages table schemas and migrations
   - Provides direct database access methods

2. **DatabaseContract.kt** - Database schema constants
   - Contains all table and column definitions
   - Centralized location for SQL queries and table creation statements
   - Makes schema changes easier to manage

### Repository Layer

3. **HikeRepository.kt** - Hike-specific database operations

   - Provides clean interface for hike CRUD operations
   - Includes search and filtering functionality
   - Handles error logging and data validation

4. **ObservationRepository.kt** - Observation-specific database operations
   - Manages observation CRUD operations
   - Provides search and categorization features
   - Handles time-based queries and filtering

### Facade Layer

5. **DatabaseManager.kt** - Central database manager
   - Acts as a facade for all database operations
   - Provides unified interface for activities
   - Includes database statistics and utility methods

## Database Schema

### Hikes Table

- `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
- `name` (TEXT NOT NULL)
- `location` (TEXT NOT NULL)
- `date` (TEXT NOT NULL)
- `parking` (TEXT)
- `length` (REAL)
- `difficulty` (TEXT)
- `description` (TEXT)
- `trailType` (TEXT)
- `duration` (REAL)
- `elevation` (REAL)
- `weather` (TEXT)
- `accessibility` (TEXT)
- `tags` (TEXT)

### Observations Table

- `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
- `hike_id` (INTEGER NOT NULL, FOREIGN KEY)
- `observation` (TEXT NOT NULL)
- `time` (TEXT NOT NULL)
- `comment` (TEXT)
- `category` (TEXT)

## Usage Examples

### Basic Usage

```kotlin
val dbManager = DatabaseManager(context)

// Add a new hike
val hike = Hike(name = "Mountain Trail", location = "National Park", ...)
val hikeId = dbManager.insertHike(hike)

// Add an observation
dbManager.addObservation(hikeId, "Saw a deer", "2024-01-15 10:30", "Beautiful morning", "Animal")

// Search hikes
val results = dbManager.searchHikesByName("Mountain")
```

### Advanced Search

```kotlin
val results = dbManager.searchHikesAdvanced(
    name = "Trail",
    location = "Park",
    minLength = 5.0,
    maxLength = 15.0,
    date = "2024-01-15"
)
```

### Database Statistics

```kotlin
val stats = dbManager.getDatabaseStats()
println("Total hikes: ${stats.totalHikes}")
println("Total observations: ${stats.totalObservations}")
```

## Key Features

- **Foreign Key Constraints**: Observations are automatically deleted when their parent hike is deleted
- **Error Handling**: All database operations include proper error handling and logging
- **Search Functionality**: Multiple search methods for different use cases
- **Data Validation**: Input validation and sanitization
- **Performance**: Optimized queries and proper database connection management

## Migration Support

The database includes version management for schema updates:

- Version 1: Initial hikes table
- Version 2: Added observations table
- Version 3: Added tags column to hikes and category column to observations

Future schema changes should increment the version number and add appropriate migration logic in the `onUpgrade` method.
