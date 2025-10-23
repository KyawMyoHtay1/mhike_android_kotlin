package uk.ac.greenwich.kyawmyohtay.hike_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import uk.ac.greenwich.kyawmyohtay.hike_app.database.DatabaseManager

class ActivityViewHikes : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var dbManager: DatabaseManager
    private lateinit var adapter: HikeAdapter
    private lateinit var btnResetDB: Button
    private lateinit var btnAddHike: Button
    private lateinit var btnSearch: Button
    private lateinit var tvEmpty: android.widget.TextView

    // Activity result launcher to refresh list after adding/editing
    private val addEditLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // Reload hikes after returning from Add/Edit
        loadHikes()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_hikes)

        recyclerView = findViewById(R.id.recyclerViewHikes)
        recyclerView.layoutManager = LinearLayoutManager(this)
        tvEmpty = findViewById(R.id.tvEmptyHikes)

        btnAddHike = findViewById(R.id.btnAddHike)
        btnSearch = findViewById(R.id.btnSearch)
        btnResetDB = findViewById(R.id.btnResetDB)

        dbManager = DatabaseManager(this)

        loadHikes()

        // Add Hike button click
        btnAddHike.setOnClickListener {
            val intent = Intent(this@ActivityViewHikes, ActivityAddHike::class.java)
            addEditLauncher.launch(intent)
        }

        // Search button click
        btnSearch.setOnClickListener {
            startActivity(Intent(this@ActivityViewHikes, ActivitySearch::class.java))
        }

        // Reset Database button click
        btnResetDB.setOnClickListener {
            confirmResetDatabase()
        }
    }

    private fun loadHikes() {
        val hikeList = dbManager.getAllHikes().toMutableList()
        adapter = HikeAdapter(hikeList, object : HikeAdapter.OnItemClickListener {
            override fun onEdit(hike: Hike) {
                val intent = Intent(this@ActivityViewHikes, ActivityAddHike::class.java)
                intent.putExtra("hikeId", hike.id)
                addEditLauncher.launch(intent)
            }

            override fun onDelete(hike: Hike, position: Int) {
                // Show confirmation dialog before deleting
                AlertDialog.Builder(this@ActivityViewHikes)
                    .setTitle(getString(R.string.confirm_delete))
                    .setMessage(getString(R.string.delete_hike_message, hike.name))
                    .setPositiveButton(getString(R.string.delete)) { _, _ ->
                        dbManager.deleteHike(hike.id)
                        hikeList.removeAt(position)
                        adapter.notifyItemRemoved(position)
                        Toast.makeText(
                            this@ActivityViewHikes,
                            getString(R.string.hike_deleted),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .setNegativeButton(getString(R.string.cancel), null)
                    .show()
            }

            override fun onViewObservations(hike: Hike) {
                val intent = Intent(this@ActivityViewHikes, ActivityObservations::class.java)
                intent.putExtra("hikeId", hike.id)
                startActivity(intent)
            }
        })
        recyclerView.adapter = adapter

        // Toggle empty state
        tvEmpty.visibility = if (hikeList.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        recyclerView.visibility = if (hikeList.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
    }

    private fun confirmResetDatabase() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.reset_database))
            .setMessage("Are you sure you want to delete all hikes? This cannot be undone.")
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                dbManager.clearAllData()
                loadHikes()
                Toast.makeText(this, "All hikes deleted!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }
}
