package com.example.venueview.ui


import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.venueview.data.model.Event
import com.example.venueview.ui.EventsViewModel
import com.example.venueview.ui.components.EventsList

import com.example.venueview.ui.components.GenreBarChart
import com.example.venueview.ui.components.MapScreen

@Composable
fun VenueViewApp(viewModel: EventsViewModel) {
    val state by viewModel.state.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Events") },
                    icon = { Icon(Icons.Filled.List, contentDescription = "Events") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Map") },
                    icon = { Icon(Icons.Filled.Map, contentDescription = "Map") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text("Analytics") },
                    icon = { Icon(Icons.Filled.BarChart, contentDescription = "Analytics") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> CircularProgressIndicator()

                state.error != null -> when (val error = state.error) {
                    UiError.Network -> Text("Network error, please try again.")
                    UiError.Empty -> Text("No events found.")
                    is UiError.Custom -> Text("Error: ${error.message}")
                    null -> TODO()
                }

                else -> when (selectedTab) {
                    0 -> EventsList(events = state.events, venues = state.venues)
                    1 -> MapScreen(events = state.events, venues = state.venues)
                    2 -> GenreBarChart(events = state.events, categories = state.categories)
                }
            }
        }
    }
}
