package uk.ac.greenwich.kyawmyohtay.hike_app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNavigationView = findViewById(R.id.bottom_navigation)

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
    }
}
