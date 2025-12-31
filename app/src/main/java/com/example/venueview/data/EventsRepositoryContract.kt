package com.example.venueview.data

import com.example.venueview.data.model.Category
import com.example.venueview.data.model.Event
import com.example.venueview.data.model.Pagination
import com.example.venueview.data.model.Venue

interface EventsRepositoryContract {
    suspend fun searchWinnipegEvents(page: Int = 1): SearchResult
    suspend fun searchByAddress(address: String, page: Int = 1): SearchResult
    suspend fun searchByQuery(q: String, page: Int = 1): SearchResult
    suspend fun searchByLatLng(
        latitude: Double,
        longitude: Double,
        within: String = "25km",
        page: Int = 1
    ): SearchResult
    suspend fun fetchEventsForOrganizer(organizerId: String, page: Int = 1): SearchResult
    suspend fun fetchEventById(eventId: String): Event?
    suspend fun fetchVenue(id: String): Venue?
    suspend fun fetchCategories(): List<Category>
}
