package uk.ac.greenwich.kyawmyohtay.hike_app

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*
import uk.ac.greenwich.kyawmyohtay.hike_app.database.DatabaseManager

class ActivityObservations : AppCompatActivity() {

    private lateinit var dbManager: DatabaseManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ObservationAdapter
    private lateinit var edtObservation: EditText
    private lateinit var edtComment: EditText
    private lateinit var btnAddObservation: Button
    private lateinit var tvEmpty: TextView
    private lateinit var spCategory: Spinner

    private var hikeId: Int = -1
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_observations)

        dbManager = DatabaseManager(this)

        // Get hike ID from intent
        hikeId = intent.getIntExtra("hikeId", -1)
        if (hikeId == -1) {
            Toast.makeText(this, "Invalid hike ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        recyclerView = findViewById(R.id.recyclerViewObservations)
        tvEmpty = findViewById(R.id.tvEmptyObservations)
        edtObservation = findViewById(R.id.edtObservation)
        edtComment = findViewById(R.id.edtComment)
        btnAddObservation = findViewById(R.id.btnAddObservation)
        spCategory = findViewById(R.id.spCategory)
        // Setup categories
        val categories = arrayOf("Select category", "Animal", "Plant", "Weather", "Trail", "Hazard")
        val catAdapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, categories) {
            override fun isEnabled(position: Int) = position != 0
        }
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spCategory.adapter = catAdapter
        spCategory.setSelection(0)

        recyclerView.layoutManager = LinearLayoutManager(this)
        loadObservations()

        btnAddObservation.setOnClickListener {
            val obsText = edtObservation.text.toString().trim()
            val commentText = edtComment.text.toString().trim()

            if (obsText.isEmpty()) {
                edtObservation.error = "Please enter observation"
                return@setOnClickListener
            }

            val currentTime = dateFormat.format(Date())
            val category = spCategory.selectedItem?.toString()?.takeIf { it != "Select category" }
            dbManager.addObservation(hikeId, obsText, currentTime, commentText, category)
            edtObservation.text.clear()
            edtComment.text.clear()
            spCategory.setSelection(0)
            loadObservations()
            Toast.makeText(this, "Observation added", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadObservations() {
        val list = dbManager.getObservationsByHikeId(hikeId).toMutableList()
        adapter = ObservationAdapter(list, object : ObservationAdapter.OnItemClickListener {
            override fun onDelete(observation: Observation, position: Int) {
                AlertDialog.Builder(this@ActivityObservations)
                    .setTitle("Delete Observation")
                    .setMessage("Are you sure you want to delete this observation?")
                    .setPositiveButton("Delete") { _, _ ->
                        dbManager.deleteObservation(observation.id)
                        list.removeAt(position)
                        adapter.notifyItemRemoved(position)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
            override fun onEdit(observation: Observation, position: Int) {
                // Show a dialog to edit observation
                val editView = layoutInflater.inflate(R.layout.dialog_edit_observation, null)
                val edtObs = editView.findViewById<EditText>(R.id.edtEditObservation)
                val edtComment = editView.findViewById<EditText>(R.id.edtEditComment)
                val spEditCategory = editView.findViewById<Spinner>(R.id.spEditCategory)
                edtObs.setText(observation.observation)
                edtComment.setText(observation.comments)

                // Setup category spinner
                val categories = arrayOf("Select category", "Animal", "Plant", "Weather", "Trail", "Hazard")
                val catAdapter = object : ArrayAdapter<String>(this@ActivityObservations, android.R.layout.simple_spinner_item, categories) {
                    override fun isEnabled(position: Int) = position != 0
                }
                catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spEditCategory.adapter = catAdapter
                val preselect = observation.category ?: "Select category"
                val idx = categories.indexOf(preselect).takeIf { it >= 0 } ?: 0
                spEditCategory.setSelection(idx)

                AlertDialog.Builder(this@ActivityObservations)
                    .setTitle("Edit Observation")
                    .setView(editView)
                    .setPositiveButton("Save") { _, _ ->
                        val newObs = edtObs.text.toString().trim()
                        val newComment = edtComment.text.toString().trim()
                        val newCategory = spEditCategory.selectedItem?.toString()?.takeIf { it != "Select category" }
                        if (newObs.isNotEmpty()) {
                            dbManager.updateObservation(observation.id, newObs, newComment, newCategory)
                            loadObservations()
                            Toast.makeText(this@ActivityObservations, "Observation updated", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@ActivityObservations, "Observation cannot be empty", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        })
        recyclerView.adapter = adapter
        // Toggle empty state
        tvEmpty.visibility = if (list.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        recyclerView.visibility = if (list.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
    }
}
