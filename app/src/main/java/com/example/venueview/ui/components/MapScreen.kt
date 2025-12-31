package com.example.venueview.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.example.venueview.data.model.Event
import com.example.venueview.data.model.Venue

@Composable
fun MapScreen(
    events: List<Event>,
    venues: Map<String, Venue>,
    modifier: Modifier = Modifier
) {
    val cameraPositionState = rememberCameraPositionState()
    var selectedEvent by remember { mutableStateOf<Event?>(null) }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState
    ) {
        val boundsBuilder = LatLngBounds.builder()
        var hasMarkers = false

        events.forEach { event ->
            val venue = event.venue ?: venues[event.venueId]
            val lat = venue?.latitude?.toDoubleOrNull()
            val lon = venue?.longitude?.toDoubleOrNull()

            if (lat != null && lon != null) {
                val position = LatLng(lat, lon)
                boundsBuilder.include(position)
                hasMarkers = true

                Marker(
                    state = MarkerState(position = position),
                    title = event.name?.text ?: "Event",
                    snippet = venue.name ?: "Unknown Venue",
                    onClick = {
                        selectedEvent = event
                        false // return false to still show default info window
                    }
                )
            }
        }

        // Adjust camera to fit all markers if any exist
        if (hasMarkers) {
            val bounds = boundsBuilder.build()
            cameraPositionState.position =
                com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(bounds.center, 12f)
        } else {
            // Default to Winnipeg if no markers
            cameraPositionState.position =
                com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(
                    LatLng(49.8951, -97.1384), 12f
                )
        }
    }

    // Custom popup overlay when a marker is tapped
    selectedEvent?.let { event ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = event.name?.text ?: "Untitled",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = event.venue?.name ?: "Unknown Venue",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
