package com.example.helpontheroad

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class MapActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        Configuration.getInstance().load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))
        setContentView(R.layout.activity_map)


        val map = findViewById<MapView>(R.id.map)
        map.setMultiTouchControls(true)


        val lat = intent.getDoubleExtra("lat", 44.7866) // Beograd default
        val lon = intent.getDoubleExtra("lon", 20.4489)

        val startPoint = GeoPoint(lat, lon)
        map.controller.setZoom(15.0)
        map.controller.setCenter(startPoint)

        val marker = Marker(map)
        marker.position = startPoint
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        marker.title = "Your location"
        map.overlays.add(marker)
    }
}
