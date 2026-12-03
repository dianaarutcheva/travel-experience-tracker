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

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        val settings = getSharedPreferences("app_settings", MODE_PRIVATE)
        val isDarkMode = settings.getBoolean("dark_mode", false)

        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        AppData.initialize(this)
        if (Timber.forest().isEmpty()) {
            Timber.plant(Timber.DebugTree())
        }
        Timber.d("Main menu opened")
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val darkModeSwitch = findViewById<SwitchCompat>(R.id.darkModeSwitch)
        darkModeSwitch.isChecked = isDarkMode

        darkModeSwitch.setOnCheckedChangeListener { _, checked ->
            settings.edit().putBoolean("dark_mode", checked).apply()

            AppCompatDelegate.setDefaultNightMode(
                if (checked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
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

        findViewById<Button>(R.id.viewMapButton).setOnClickListener {
            startActivity(Intent(this, MapListActivity::class.java))
        }

    }
}