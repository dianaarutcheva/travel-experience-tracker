package org.setu.travelexperiencetracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import timber.log.Timber
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat

// Controls the main menu screen
class MainActivity : AppCompatActivity() {


    // SPLASH SCREEN
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()  // Set up the splash screen before the main menu loads

        val settings = getSharedPreferences("app_settings", MODE_PRIVATE) // Open the app's settings
        // Use the saved theme when the app opens
        val isDarkMode = settings.getBoolean("dark_mode", false) // Read the saved choice. Default to light mode.

        AppCompatDelegate.setDefaultNightMode(  // Apply the saved theme before loading the layout
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES  // Use dark mode if it was saved as on
            else AppCompatDelegate.MODE_NIGHT_NO  // Otherwise, use light mode
        )

        super.onCreate(savedInstanceState)
        AppData.initialize(this)  // Load saved experiences from JSON.
        if (Timber.forest().isEmpty()) {
            Timber.plant(Timber.DebugTree())
        }
        Timber.d("Main menu opened") // Enable Timber logging
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)



        // DARK MODE
        // Find the switch in the layout
        val darkModeSwitch = findViewById<SwitchCompat>(R.id.darkModeSwitch)
        darkModeSwitch.isChecked = isDarkMode  // Set the switch to the saved choice

        darkModeSwitch.setOnCheckedChangeListener { _, checked -> // Run when the switch changes
            // Save the switch setting for next time
            settings.edit().putBoolean("dark_mode", checked).apply()

            AppCompatDelegate.setDefaultNightMode(  // Apply the new theme
                if (checked) AppCompatDelegate.MODE_NIGHT_YES  // Switch on means dark mode
                else AppCompatDelegate.MODE_NIGHT_NO  // Switch off means light mode
            )
        }



        // Run this when Android reports how much space to leave around the menu
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // Get the spacing for each edge
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // Apply the spacing to the menu
            insets
        }

        val viewExperiencesButton =  // Find the View Experiences button
            findViewById<Button>(R.id.viewExperiencesButton)

        val addExperienceButton =  // Find the Add Experience button
            findViewById<Button>(R.id.addExperienceButton)

        viewExperiencesButton.setOnClickListener {
            startActivity(
                Intent(this, ExperienceListActivity::class.java)
            )
        }

        // Open an empty form when Add Experience is clicked
        addExperienceButton.setOnClickListener {
            startActivity(
                Intent(this, AddEditActivity::class.java)
            )
        }


        // Open the map of saved experiences when the user taps View Map
        findViewById<Button>(R.id.viewMapButton).setOnClickListener {
            startActivity(Intent(this, MapListActivity::class.java))
        }

    }
}