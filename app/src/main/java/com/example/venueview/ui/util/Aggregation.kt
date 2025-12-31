package com.example.venueview.ui.util

import com.example.venueview.data.model.Category
import com.example.venueview.data.model.Event

fun groupEventsByCategoryName(events: List<Event>, categories: Map<String, Category>): Map<String, Int> {
    return events.mapNotNull { event ->
        categories[event.categoryId]?.shortName ?: categories[event.categoryId]?.name
    }.groupingBy { it }.eachCount()
}
