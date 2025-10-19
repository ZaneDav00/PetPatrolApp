// app/src/main/java/com/example/petpatrol/ui/item/MapActivity.kt
package com.example.petpatrol.ui.item

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.petpatrol.R
import com.example.petpatrol.databinding.ActivityMapBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapBinding
    private lateinit var map: GoogleMap

    private val lat by lazy { intent.getDoubleExtra("lat", 0.0) }
    private val lon by lazy { intent.getDoubleExtra("lon", 0.0) }
    private val title by lazy { intent.getStringExtra("title") ?: "Pet" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hook toolbar as ActionBar and enable Up (back) arrow
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.map_title, title)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map.uiSettings.isZoomControlsEnabled = true

        val loc = LatLng(lat, lon)
        map.addMarker(MarkerOptions().position(loc).title(title))
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(loc, 15f))

        // Tap anywhere on the map to close
        map.setOnMapClickListener { finish() }
        // Optional: tap marker to close
        map.setOnMarkerClickListener { finish(); true }
    }

    // Toolbar back arrow
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    // Hardware back button
    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}
