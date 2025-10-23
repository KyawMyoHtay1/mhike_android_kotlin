package uk.ac.greenwich.kyawmyohtay.hike_app

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import java.text.SimpleDateFormat
import java.util.*
import uk.ac.greenwich.kyawmyohtay.hike_app.database.DatabaseManager

class ActivityAddHike : AppCompatActivity() {

    private lateinit var etHikeName: EditText
    private lateinit var etLocation: EditText
    private lateinit var etDate: EditText
    private lateinit var rgParking: RadioGroup
    private lateinit var etLength: EditText
    private lateinit var spDifficulty: Spinner
    private lateinit var etDescription: EditText
    private lateinit var etTrailType: EditText
    private lateinit var etDuration: EditText
    private lateinit var etElevation: EditText
    private lateinit var spWeather: Spinner
    private lateinit var switchAccessibility: SwitchCompat
    private lateinit var etTags: EditText
    private lateinit var btnSubmit: Button

    private lateinit var dbManager: DatabaseManager
    private var hikeId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_hike)

        dbManager = DatabaseManager(this)
        bindViews()
        setupSpinners()
        setupDatePicker()

        hikeId = intent.getIntExtra("hikeId", -1)
        if (hikeId != -1) loadHikeForEditing(hikeId)

        btnSubmit.setOnClickListener { submitHike() }
    }

    private fun bindViews() {
        etHikeName = findViewById(R.id.etHikeName)
        etLocation = findViewById(R.id.etLocation)
        etDate = findViewById(R.id.etDate)
        rgParking = findViewById(R.id.rgParking)
        etLength = findViewById(R.id.etLength)
        spDifficulty = findViewById(R.id.spDifficulty)
        etDescription = findViewById(R.id.etDescription)
        etTrailType = findViewById(R.id.etTrailType)
        etDuration = findViewById(R.id.etDuration)
        etElevation = findViewById(R.id.etElevation)
        spWeather = findViewById(R.id.spWeather)
        switchAccessibility = findViewById(R.id.switchAccessibility)
        etTags = findViewById(R.id.etTags)
        btnSubmit = findViewById(R.id.btnSubmit)
    }

    private fun setupSpinners() {
        val difficultyAdapter = object : ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_item,
            resources.getStringArray(R.array.difficulty_levels)
        ) {
            override fun isEnabled(position: Int) = position != 0
        }
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spDifficulty.adapter = difficultyAdapter
        spDifficulty.setSelection(0)

        val weatherAdapter = object : ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_item,
            resources.getStringArray(R.array.weather_seasons)
        ) {
            override fun isEnabled(position: Int) = position != 0
        }
        weatherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spWeather.adapter = weatherAdapter
        spWeather.setSelection(0)
    }

    private fun setupDatePicker() {
        etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val selected = Calendar.getInstance()
                    selected.set(year, month, dayOfMonth)
                    etDate.setText(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(selected.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun submitHike() {
        val hikeName = etHikeName.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val dateStr = etDate.text.toString().trim()
        val parkingId = rgParking.checkedRadioButtonId
        val length = etLength.text.toString().toDoubleOrNull()
        val difficulty = spDifficulty.selectedItem?.toString() ?: ""
        val description = etDescription.text.toString().trim()
        val trailType = etTrailType.text.toString().trim()
        val duration = etDuration.text.toString().toDoubleOrNull()
        val elevation = etElevation.text.toString().toDoubleOrNull()
        val weather = spWeather.selectedItem?.toString() ?: ""
        val accessibility = if (switchAccessibility.isChecked) "Yes" else "No"
        val tags = etTags.text.toString().trim()

        if (hikeName.isEmpty()) { showError(etHikeName, getString(R.string.error_hike_name)); return }
        if (location.isEmpty()) { showError(etLocation, getString(R.string.error_location)); return }
        if (dateStr.isEmpty()) { showError(etDate, getString(R.string.error_date)); return }
        if (parkingId == -1) { Toast.makeText(this, getString(R.string.error_parking), Toast.LENGTH_SHORT).show(); return }
        if (length == null || length <= 0) { showError(etLength, getString(R.string.error_length)); return }
        if (difficulty == "Select") { Toast.makeText(this, getString(R.string.error_difficulty), Toast.LENGTH_SHORT).show(); return }
        // Optional fields: duration, elevation, weather

        val parking = findViewById<RadioButton>(parkingId).text.toString()

        val hike = Hike(
            id = if (hikeId == -1) 0 else hikeId,
            name = hikeName,
            location = location,
            date = dateStr,
            parking = parking,
            length = length,
            difficulty = difficulty,
            description = description,
            trailType = trailType,
            duration = duration,
            elevation = elevation,
            weather = weather,
            accessibility = accessibility
            , tags = tags
        )

        AlertDialog.Builder(this)
            .setTitle(if (hikeId == -1) getString(R.string.confirm_new_hike) else getString(R.string.update_hike))
            .setMessage(hikeDetailsMessage(hike))
            .setPositiveButton("Confirm") { _, _ ->
                if (hikeId == -1) {
                    dbManager.insertHike(hike)
                    Toast.makeText(this, getString(R.string.hike_saved), Toast.LENGTH_SHORT).show()
                } else {
                    dbManager.updateHike(hike)
                    Toast.makeText(this, getString(R.string.hike_updated), Toast.LENGTH_SHORT).show()
                }
                finish()
            }
            .setNegativeButton("Edit", null)
            .show()
    }

    private fun hikeDetailsMessage(hike: Hike): String {
        return """
            Name: ${hike.name}
            Location: ${hike.location}
            Date: ${hike.date}
            Parking: ${hike.parking}
            Length: ${hike.length} km
            Difficulty: ${hike.difficulty}
            Description: ${hike.description}
            Trail Type: ${hike.trailType}
            Duration: ${hike.duration} hrs
            Elevation Gain: ${hike.elevation} m
            Weather/Season: ${hike.weather}
            Accessibility: ${hike.accessibility}
        """.trimIndent()
    }

    private fun showError(editText: EditText, message: String) {
        editText.error = message
        editText.requestFocus()
        editText.post {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.showSoftInput(editText, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun loadHikeForEditing(hikeId: Int) {
        val hike = dbManager.getHikeById(hikeId)
        hike?.let {
            etHikeName.setText(it.name)
            etLocation.setText(it.location)
            etDate.setText(it.date)

            // Parking
            when (it.parking) {
                "Yes" -> rgParking.check(R.id.rbYes)
                "No" -> rgParking.check(R.id.rbNo)
            }

            // Length
            etLength.setText(it.length?.toString() ?: "")

            // Difficulty
            val difficultyArray = resources.getStringArray(R.array.difficulty_levels)
            val diffIndex = difficultyArray.indexOf(it.difficulty)
            if (diffIndex >= 0) spDifficulty.setSelection(diffIndex)

            // Description
            etDescription.setText(it.description ?: "")

            // Trail Type
            etTrailType.setText(it.trailType ?: "")

            // Duration
            etDuration.setText(it.duration?.toString() ?: "")

            // Elevation
            etElevation.setText(it.elevation?.toString() ?: "")

            // Weather
            val weatherArray = resources.getStringArray(R.array.weather_seasons)
            val weatherIndex = weatherArray.indexOf(it.weather)
            if (weatherIndex >= 0) spWeather.setSelection(weatherIndex)

            // Accessibility
            switchAccessibility.isChecked = it.accessibility == "Yes"

            btnSubmit.text = getString(R.string.update_hike)
        }
    }

}
