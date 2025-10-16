package uk.ac.greenwich.kyawmyohtay.hike_app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import android.widget.ImageView
import com.bumptech.glide.Glide

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNavigationView = findViewById(R.id.bottom_navigation)
        val btnQuickAdd = findViewById<MaterialButton>(R.id.btnQuickAdd)
        val btnQuickView = findViewById<MaterialButton>(R.id.btnQuickView)
        val btnQuickSearch = findViewById<MaterialButton>(R.id.btnQuickSearch)
        val imgBanner = findViewById<ImageView>(R.id.imgBanner)

        // Set the "Home" item as selected
        bottomNavigationView.selectedItemId = R.id.navigation_home

        bottomNavigationView.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.navigation_home -> {
                    // You are already in MainActivity, so do nothing or refresh
                    true
                }
                R.id.navigation_add_hike -> {
                    startActivity(Intent(this, ActivityAddHike::class.java))
                    true
                }
                R.id.navigation_view_hikes -> {
                    startActivity(Intent(this, ActivityViewHikes::class.java))
                    true
                }
                else -> false
            }
        }

        // Load a remote hiking banner image
        Glide.with(this)
            .load("https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?q=80&w=1600&auto=format&fit=crop")
            .centerCrop()
            .into(imgBanner)

        btnQuickAdd.setOnClickListener {
            startActivity(Intent(this, ActivityAddHike::class.java))
        }
        btnQuickView.setOnClickListener {
            startActivity(Intent(this, ActivityViewHikes::class.java))
        }
        btnQuickSearch.setOnClickListener {
            startActivity(Intent(this, ActivitySearch::class.java))
        }
    }
}
