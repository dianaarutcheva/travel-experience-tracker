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


class MapListActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

    private lateinit var txtTitle: TextView

    private lateinit var txtDescription: TextView

    private lateinit var imgPlace: ImageView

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

    private fun loadMarkers() {
        var firstPosition: GeoPoint? = null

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
                displayExperience(experience)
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

    private fun displayExperience(experience: TravelExperienceModel) {
        txtTitle.text = experience.title
        txtDescription.text = experience.description

        val imageUri = experience.imageUri
        if (imageUri.isNullOrBlank()) {
            imgPlace.setImageDrawable(null)
        } else {
            imgPlace.setImageURI(Uri.parse(imageUri))
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }
}