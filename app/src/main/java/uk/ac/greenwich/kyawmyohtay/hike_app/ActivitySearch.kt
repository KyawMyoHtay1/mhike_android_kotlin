package uk.ac.greenwich.kyawmyohtay.hike_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ActivitySearch : AppCompatActivity() {

	private lateinit var etNamePrefix: EditText
	private lateinit var etLocation: EditText
	private lateinit var etMinLength: EditText
	private lateinit var etMaxLength: EditText
	private lateinit var etDate: EditText
	private lateinit var btnSearch: Button
	private lateinit var recyclerView: RecyclerView
	private lateinit var tvNoResults: TextView
	private lateinit var dbHelper: DatabaseHelper
	private lateinit var adapter: HikeAdapter

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContentView(R.layout.activity_search)

		etNamePrefix = findViewById(R.id.etNamePrefix)
		etLocation = findViewById(R.id.etLocation)
		etMinLength = findViewById(R.id.etMinLength)
		etMaxLength = findViewById(R.id.etMaxLength)
		etDate = findViewById(R.id.etDate)
		btnSearch = findViewById(R.id.btnSearch)
		recyclerView = findViewById(R.id.recyclerViewResults)
		recyclerView.layoutManager = LinearLayoutManager(this)
		tvNoResults = findViewById(R.id.tvNoResults)

		dbHelper = DatabaseHelper(this)

		btnSearch.setOnClickListener { runSearch() }
	}

	private fun runSearch() {
		val namePref = etNamePrefix.text.toString().trim()
		val location = etLocation.text.toString().trim().ifEmpty { null }
		val minLen = etMinLength.text.toString().toDoubleOrNull()
		val maxLen = etMaxLength.text.toString().toDoubleOrNull()
		val date = etDate.text.toString().trim().ifEmpty { null }

		val results = if (location == null && minLen == null && maxLen == null && date == null && namePref.isNotEmpty()) {
			dbHelper.searchHikesByNamePrefix(namePref)
		} else {
			dbHelper.searchHikesAdvanced(
				name = namePref.ifEmpty { null },
				location = location,
				minLength = minLen,
				maxLength = maxLen,
				date = date
			)
		}

		adapter = HikeAdapter(results.toMutableList(), object : HikeAdapter.OnItemClickListener {
			override fun onEdit(hike: Hike) {
				val intent = Intent(this@ActivitySearch, ActivityAddHike::class.java)
				intent.putExtra("hikeId", hike.id)
				startActivity(intent)
			}

			override fun onDelete(hike: Hike, position: Int) {
				// no-op here; editing/deleting in search results could be added if required
			}

			override fun onViewObservations(hike: Hike) {
				val intent = Intent(this@ActivitySearch, ActivityObservations::class.java)
				intent.putExtra("hikeId", hike.id)
				startActivity(intent)
			}
		})
		recyclerView.adapter = adapter
		tvNoResults.visibility = if (results.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
		recyclerView.visibility = if (results.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
	}
}
