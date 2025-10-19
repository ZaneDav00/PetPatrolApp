package com.example.petpatrol


import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.google.android.material.appbar.MaterialToolbar


/**
 * PetPatrol — MainActivity
 * Purpose: Hosts the app's single-activity, multi-fragment navigation using the
 * Navigation Component. Sets up the top app bar and handles Up navigation.
 */
class MainActivity : AppCompatActivity() {


    // Tracks which destinations are considered top-level (no Up button shown there)
    private lateinit var appBarConfig: AppBarConfiguration


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


// Connect Material toolbar as the ActionBar (title + menu handling)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)


// Resolve the NavController from the NavHostFragment placed in activity_main.xml
        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController


// PetListFragment is the root destination (top level) per spec
        appBarConfig = AppBarConfiguration(setOf(R.id.petListFragment))


// Wire the ActionBar to the NavController for title + Up state
        setupActionBarWithNavController(navController, appBarConfig)
    }


    // Delegate the Up button to NavigationUI so it respects the back stack
    override fun onSupportNavigateUp(): Boolean {
        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController
        return navController.navigateUp(appBarConfig) || super.onSupportNavigateUp()
    }
}

