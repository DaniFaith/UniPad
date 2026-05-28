package com.unipad.app.activities

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.unipad.app.R
import com.unipad.app.databinding.ActivityLandlordDashboardBinding
import com.unipad.app.fragments.LandlordListingsFragment
import com.unipad.app.fragments.LandlordProfileFragment
import com.unipad.app.fragments.LandlordReservationsFragment

class LandlordDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLandlordDashboardBinding
    private lateinit var sharedPreferences: SharedPreferences
    private var landlordId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLandlordDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        landlordId = sharedPreferences.getInt("userId", 0)

        setupBottomNavigation()

        // In LandlordDashboardActivity.kt, add this to onCreate
        if (intent.getStringExtra("navigate_to") == "reservations") {
            loadFragment(LandlordReservationsFragment())
            binding.bottomNavigation.selectedItemId = R.id.navigation_reservations
        }

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(LandlordListingsFragment())
            binding.bottomNavigation.selectedItemId = R.id.navigation_listings
        }

        // Update toolbar title
        supportActionBar?.title = "Landlord Dashboard"
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_listings -> {
                    loadFragment(LandlordListingsFragment())
                    supportActionBar?.title = "My Listings"
                    true
                }
                R.id.navigation_chat -> {
                    // Open ChatActivity instead of fragment
                    startActivity(Intent(this, ChatActivity::class.java))
                    true
                }
                R.id.navigation_reservations -> {
                    loadFragment(LandlordReservationsFragment())
                    supportActionBar?.title = "Reservations"
                    true
                }
                R.id.navigation_profile -> {
                    loadFragment(LandlordProfileFragment())
                    supportActionBar?.title = "Profile"
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.landlord_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                sharedPreferences.edit().clear().apply()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}