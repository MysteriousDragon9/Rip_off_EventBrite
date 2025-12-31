package com.example.venueview

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.venueview.data.SearchResult
import com.example.venueview.data.fake.FakeEventsRepository
import com.example.venueview.databinding.ActivityMapsBinding
import com.example.venueview.data.model.Event
import com.example.venueview.data.model.Venue
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.launch

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapsBinding
    private var mMap: GoogleMap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        // Optional map UI tweaks
        mMap?.uiSettings?.isZoomControlsEnabled = true

        lifecycleScope.launch {
            // Replace with injected repository in production
            val repo = FakeEventsRepository()

            val result: SearchResult? = try {
                repo.searchWinnipegEvents()
            } catch (t: Throwable) {
                t.printStackTrace()
                null
            }

            result?.let { searchResult ->
                // Extract events list explicitly so the compiler knows the types
                val eventsList: List<Event> = searchResult.events

                // Map events to venues and add markers safely
                val venues: List<Venue> = eventsList.mapNotNull { it.venue }

                venues.forEach { venue ->
                    // Parse latitude/longitude safely (venues in your fake repo use strings)
                    val lat: Double = venue.latitude?.toDoubleOrNull() ?: return@forEach
                    val lng: Double = venue.longitude?.toDoubleOrNull() ?: return@forEach

                    val position = LatLng(lat, lng)
                    mMap?.addMarker(
                        MarkerOptions()
                            .position(position)
                            .title(venue.name ?: "Venue")
                    )
                }

                // Move camera once after adding markers
                val winnipeg = LatLng(49.8951, -97.1384)
                mMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(winnipeg, 12f))
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mMap = null
    }
}
