package com.example.venueview.data

import com.example.venueview.data.model.Event
import com.example.venueview.data.model.Pagination

data class SearchResult(
    val events: List<Event> = emptyList(),
    val pagination: Pagination? = null
)
