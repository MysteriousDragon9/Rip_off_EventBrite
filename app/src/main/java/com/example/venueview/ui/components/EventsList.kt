package com.example.venueview.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.venueview.data.model.Event
import com.example.venueview.data.model.Venue
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun EventsList(
    events: List<Event>,
    venues: Map<String, Venue>,
    modifier: Modifier = Modifier,
    onEventClick: (Event) -> Unit = {}
) {
    // Pass the incoming modifier through so callers can control sizing/placement
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Use a stable key to help LazyColumn preserve item state
        items(items = events, key = { it.id }) { event ->
            val venue = event.venueId?.let { venues[it] }
            // Safely access nullable nested fields
            val title = event.name?.text ?: "Untitled"
            val rawDate = event.start?.local

            // Format date if available
            val date = rawDate?.let {
                try {
                    LocalDateTime.parse(it).format(
                        DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a")
                    )
                } catch (e: Exception) {
                    it // fallback to raw string
                }
            } ?: "Unknown"

            EventCard(
                title = title,
                date = date,
                venue = venue?.name ?: "Unknown Venue",
                onClick = { onEventClick(event) }
            )
        }
    }
}

@Composable
fun EventCard(
    title: String,
    date: String,
    venue: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = MaterialTheme.shapes.medium,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = date, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = venue, style = MaterialTheme.typography.bodySmall)
        }
    }
}