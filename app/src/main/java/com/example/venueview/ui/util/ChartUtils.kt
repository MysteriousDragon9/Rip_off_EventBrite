package com.example.venueview.ui.util

import com.example.venueview.data.model.Event

fun groupEventsByCategory(events: List<Event>): Map<String, Int> {
    return events
        .filter { it.categoryId != null }
        .groupingBy { it.categoryId!! }
        .eachCount()
}