package com.example.sleeptrackermealplan

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment_activity_main) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.setupWithNavController(navController)

        // 👇 This logic is now updated to include the sign-up flow
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                // List all screens that should HIDE the bottom nav
                R.id.welcomeFragment,
                R.id.loginFragment,
                R.id.checkInFragment,
                R.id.signUpContainerFragment -> bottomNav.isVisible = false
                // Show it for all other screens
                else -> bottomNav.isVisible = true
            }
        }
    }
}

