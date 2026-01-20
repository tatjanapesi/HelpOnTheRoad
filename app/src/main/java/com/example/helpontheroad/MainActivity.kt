package com.example.helpontheroad

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.views.MapView
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker



class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationTextView: TextView
    private lateinit var sendButton: Button
    private var latitude: Double? = null
    private var longitude: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))
        setContentView(R.layout.activity_main)

        val openMapButton = findViewById<Button>(R.id.openMapButton)
        openMapButton.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            intent.putExtra("lat", latitude ?: 44.7866)
            intent.putExtra("lon", longitude ?: 20.4489)
            startActivity(intent)

        }


//        val map = findViewById<MapView>(R.id.map)
//        map.setMultiTouchControls(true)
//
//        val startPoint = GeoPoint(44.7866, 20.4489)
//        map.controller.setZoom(15.0)
//        map.controller.setCenter(startPoint)
//
//        val marker = Marker(map)
//        marker.position = startPoint
//        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
//        marker.title = "You are here"
//        map.overlays.add(marker)

        //setContentView(R.layout.activity_main)

        locationTextView = findViewById(R.id.locationTextView)
        sendButton = findViewById(R.id.sendButton)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        requestPermissions()

        sendButton.setOnClickListener {
            if (latitude != null && longitude != null) {
                sendSms()
            } else {
                Toast.makeText(this, "Location not available yet. Try again.", Toast.LENGTH_SHORT).show()
            }

        }
    }

    private fun requestPermissions() {
        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            val smsGranted = permissions[Manifest.permission.SEND_SMS] ?: false

            if (locationGranted && smsGranted) {
                fetchLocation()
            } else {
                Toast.makeText(this, "Permissions denied. App cannot function.", Toast.LENGTH_SHORT).show()
            }
        }

        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this, Manifest.permission.SEND_SMS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fetchLocation()
        } else {
            requestPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.SEND_SMS)
            )
        }
    }

    private fun fetchLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, "Location permission not granted.", Toast.LENGTH_SHORT).show()
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                latitude = location.latitude
                longitude = location.longitude
                locationTextView.text = "Latitude: $latitude\nLongitude: $longitude"
            } else {
                Toast.makeText(this, "Unable to fetch location. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to retrieve location. Ensure GPS is enabled.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendSms() {
        val emergencyContact = "1234567890" // Replace with the actual contact number
        val message = "I need help! My location is: Latitude: $latitude, Longitude: $longitude"
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$emergencyContact")
            putExtra("sms_body", message)
        }

        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "No SMS app available to send the message.", Toast.LENGTH_SHORT).show()
        }
    }
}
