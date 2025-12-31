package com.example.venueview.ui

import com.example.venueview.data.model.Event
import com.example.venueview.data.model.Venue
import com.example.venueview.data.model.Category
import com.example.venueview.data.model.Pagination

data class EventsUiState(
    val isLoading: Boolean = false,
    val error: UiError? = null,
    val events: List<Event> = emptyList(),
    val venues: Map<String, Venue> = emptyMap(), // keyed consistently by venue.id
    val categories: Map<String, Category> = emptyMap(), // keyed by category.id
    val pagination: Pagination? = null // optional, for paging support
)


sealed class UiError {
    object Network : UiError()
    object Empty : UiError()
    data class Custom(val message: String, val cause: Throwable? = null) : UiError()

}