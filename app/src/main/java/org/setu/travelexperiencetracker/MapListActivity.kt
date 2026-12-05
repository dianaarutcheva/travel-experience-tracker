package org.setu.travelexperiencetracker

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.net.Uri
import android.widget.ImageView
import android.widget.TextView
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.setu.travelexperiencetracker.models.TravelExperienceModel
import org.osmdroid.config.Configuration
import android.widget.Button



// Shows saved experiences on a map and displays the selected pin's details
class MapListActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

    private lateinit var txtTitle: TextView

    private lateinit var txtDescription: TextView

    private lateinit var imgPlace: ImageView


    // Sets up the map, the details panel and the Back to Menu button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        mapView = findViewById(R.id.mapList)
        txtTitle = findViewById(R.id.mapTitleText)
        txtDescription = findViewById(R.id.mapDescText)
        imgPlace = findViewById(R.id.mapImageView)

        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.overlays.add(CopyrightOverlay(this))

        findViewById<Button>(R.id.backToMenuButton).setOnClickListener {
            finish()
        }
        loadMarkers()
    }


    // Places pins using saved coordinates and centres the map on the first pin
    private fun loadMarkers() {
        var firstPosition: GeoPoint? = null

        // Add a map pin for each saved experience
        AppData.experiences.findAll().forEach { experience ->
            val latitude = experience.latitude ?: return@forEach
            val longitude = experience.longitude ?: return@forEach
            val position = GeoPoint(latitude, longitude)

            val marker = Marker(mapView)
            marker.position = position
            marker.title = experience.title
            marker.snippet = experience.description
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

            marker.setOnMarkerClickListener { _, _ ->
                displayExperience(experience) // Show the details for the pin the user tapped
                true
            }

            mapView.overlays.add(marker)

            if (firstPosition == null) {
                firstPosition = position
            }
        }

        firstPosition?.let { position ->
            mapView.controller.setZoom(12.0)
            mapView.controller.setCenter(position)
        }

        mapView.invalidate()
    }


    // Shows the selected experience's title, description and photo
    private fun displayExperience(experience: TravelExperienceModel) {
        txtTitle.text = experience.title
        txtDescription.text = experience.description

        val imageUri = experience.imageUri
        if (imageUri.isNullOrBlank()) {
            imgPlace.setImageDrawable(null)  // Clear the previous photo if this experience has none
        } else {
            imgPlace.setImageURI(Uri.parse(imageUri))
        }
    }


    // Resumes the map when the screen becomes active
    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    // Pauses the map when the screen goes into the background
    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }


    // Releases the map's resources when the screen closes
    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }


    // Clears cached map tiles when Android reports low memory
    override fun onLowMemory() {
        super.onLowMemory()
        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }
}