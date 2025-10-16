# Hike App

This Android application allows users to manage and track their hikes and related observations.

## Features

### Part A: Hike Management

- **Add New Hikes**: Users can add new hikes with the following details:
  - Name of the hike (Required)
  - Location (Required)
  - Date of the hike (Required)
  - Parking availability (Yes/No) (Required)
  - Length of the hike (Required)
  - Level of difficulty (Required)
  - Description (Optional)
  - Trail Type
  - Hike Duration
  - Elevation Gain
  - Recommended Weather/Season
  - Accessibility/Family-Friendly

- **Input Validation**: The app ensures that all required fields are filled before saving a hike.

- **Confirmation Screen**: After entering the details, users are shown a confirmation screen to review the information before saving. They have the option to go back and edit any of the details.

### Part B: Store, View, and Delete Hikes

- **SQLite Database**: All hike details are stored in a local SQLite database on the device.
- **View All Hikes**: Users can view a list of all the hikes they have entered.
- **Edit and Delete**: Each hike in the list can be edited or deleted individually.
- **Reset Database**: There is an option to delete all hikes from the database.

### Part C: Hike Observations

- **Add Observations**: For each hike, users can add multiple observations with the following details:
  - Observation (Required)
  - Time of the observation (defaults to the current date and time)
  - Additional comments (Optional)
- **View, Edit, and Delete Observations**: Users can view all observations for a specific hike, and edit or delete each observation individually.

## Project Structure

- `app/src/main/java/uk/ac/greenwich/kyawmyohtay/hike_app/`: This package contains all the Kotlin source code for the application.
  - `ActivityAddHike.kt`: This activity handles the creation and editing of hikes.
  - `ActivityObservations.kt`: This activity manages the observations for a specific hike.
  - `ActivityViewHikes.kt`: This activity displays a list of all saved hikes.
  - `DatabaseHelper.kt`: This class manages all interactions with the SQLite database, including creating tables and performing CRUD (Create, Read, Update, Delete) operations for hikes and observations.
  - `Hike.kt`: This data class represents a single hike.
  - `Observation.kt`: This data class represents a single observation.
  - `ObservationAdapter.kt`: This adapter is used to display the list of observations in a `RecyclerView`.

- `app/src/main/res/layout/`: This directory contains all the XML layout files for the application's user interface.
  - `activity_add_hike.xml`: Layout for the "Add/Edit Hike" screen.
  - `activity_observations.xml`: Layout for the "Hike Observations" screen.
  - `activity_main.xml`: The main layout of the application.
  - `activity_view_hikes.xml`: Layout for displaying the list of all hikes.

- `app/src/main/res/values/`: This directory contains XML files for storing resources such as strings and colors.
  - `strings.xml`: Contains all the string resources used in the application.
  - `colors.xml`: Defines the color palette for the app.
  - `themes.xml`: Defines the visual style and themes of the app.
