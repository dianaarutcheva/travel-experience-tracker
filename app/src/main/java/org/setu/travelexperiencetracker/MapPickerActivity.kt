package org.setu.travelexperiencetracker

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker


// Lets the user pick a location and sends its coordinates back to the form
class MapPickerActivity : AppCompatActivity() {
    private lateinit var map: MapView
    private var selectedPoint: GeoPoint? = null
    private var marker: Marker? = null


    // Sets up the map, the starting pin and the confirm button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_picker)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        // Use the coordinates sent by the form, or use the default starting location
        val lat = intent.getDoubleExtra("latitude", 52.245954)
        val lon = intent.getDoubleExtra("longitude", -7.139539)
        val start = GeoPoint(lat, lon)

        map.controller.setZoom(18.0)
        map.controller.setCenter(start)
        setSelectedPoint(start)
        showExistingMarkers()

        val receiver = object : MapEventsReceiver {
            // Move the pin to where the user tapped
            override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                setSelectedPoint(point)
                return true
            }


            // Moves the pin to where the user pressed and held
            override fun longPressHelper(point: GeoPoint): Boolean {
                setSelectedPoint(point)
                return true
            }
        }
        map.overlays.add(MapEventsOverlay(receiver))

        findViewById<Button>(R.id.confirmLocationButton).setOnClickListener {
            val point = selectedPoint ?: return@setOnClickListener
            val result = intent
                .putExtra("latitude", point.latitude)
                .putExtra("longitude", point.longitude)

            setResult(RESULT_OK, result)  // Send the chosen location back to the form
            finish()
        }
    }


    // Saves the selected point and moves the pin to it
    private fun setSelectedPoint(point: GeoPoint) {
        selectedPoint = point

        if (marker == null) {
            marker = Marker(map).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            map.overlays.add(marker)
        }

        marker?.position = point
        marker?.title = "Selected location"
        map.invalidate()
    }


    // Resumes the map when the screen becomes active
    override fun onResume() {
        super.onResume()
        map.onResume()
    }


    // Pauses the map when the screen loses focus
    override fun onPause() {
        map.onPause()
        super.onPause()
    }


    // Adds pins for experiences that are already saved
    private fun showExistingMarkers() {
        val experiences = AppData.experiences.findAll()

        experiences.forEach { experience ->
            val point = GeoPoint(experience.latitude, experience.longitude)

            val marker = Marker(map).apply {
                position = point
                title = experience.title
                snippet = experience.description
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }

            map.overlays.add(marker)
        }

        map.invalidate()
    }
}