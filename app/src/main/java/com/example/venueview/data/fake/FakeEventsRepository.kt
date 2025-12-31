package com.example.venueview.data.fake

import com.example.venueview.data.EventsRepositoryContract
import com.example.venueview.data.SearchResult
import com.example.venueview.data.model.*
import kotlinx.coroutines.delay

class FakeEventsRepository : EventsRepositoryContract {

    private val categories = listOf(
        Category(id = "101", name = "Music"),
        Category(id = "102", name = "Business"),
        Category(id = "103", name = "Food & Drink"),
        Category(id = "104", name = "Sports"),
        Category(id = "105", name = "Arts")
    )

    private val venues = listOf(
        Venue(id = "v1", name = "Downtown Hall", address = VenueAddress("123 Main St", "Winnipeg", "MB", "R3C 1A3", "CA"), latitude = "49.8951", longitude = "-97.1384", capacity = 400, status = "live"),
        Venue(id = "v2", name = "Forks Market", address = VenueAddress("1 Forks Market Rd", "Winnipeg", "MB", "R3C 4L9", "CA"), latitude = "49.8870", longitude = "-97.1312", capacity = 800, status = "live"),
        Venue(id = "v3", name = "Assiniboine Park Pavilion", address = VenueAddress("55 Pavilion Crescent", "Winnipeg", "MB", "R3P 2N6", "CA"), latitude = "49.8685", longitude = "-97.2390", capacity = 600, status = "live"),
        Venue(id = "v4", name = "Polo Park Arena", address = VenueAddress("1485 Portage Ave", "Winnipeg", "MB", "R3G 0W4", "CA"), latitude = "49.8844", longitude = "-97.2010", capacity = 1200, status = "live"),
        Venue(id = "v5", name = "University of Manitoba Centre", address = VenueAddress("66 Chancellors Cir", "Winnipeg", "MB", "R3T 2N2", "CA"), latitude = "49.8070", longitude = "-97.1500", capacity = 1000, status = "live")
    )

    private val events = listOf(
        Event(id = "e1", name = TextField("Winter Festival"), description = TextField("Community winter festival with music and food."), url = "https://example.com/winter-festival", start = DateTimeField("CST", "2025-12-15T18:00:00", "2025-12-16T00:00:00Z"), end = DateTimeField("CST", "2025-12-15T22:00:00", "2025-12-16T04:00:00Z"), venueId = "v1", categoryId = "101", status = "live", capacity = 300, venue = venues.first { it.id == "v1" }),
        Event(id = "e2", name = TextField("Tech Meetup"), description = TextField("Networking and lightning talks for local developers."), url = "https://example.com/tech-meetup", start = DateTimeField("CST", "2025-12-18T19:00:00", "2025-12-19T01:00:00Z"), end = DateTimeField("CST", "2025-12-18T21:00:00", "2025-12-19T03:00:00Z"), venueId = "v2", categoryId = "102", status = "live", capacity = 150, venue = venues.first { it.id == "v2" }),
        Event(id = "e3", name = TextField("Holiday Tasting"), description = TextField("Local food and drink tasting event."), url = "https://example.com/holiday-tasting", start = DateTimeField("CST", "2025-12-20T16:00:00", "2025-12-20T22:00:00Z"), end = DateTimeField("CST", "2025-12-20T19:00:00", "2025-12-21T01:00:00Z"), venueId = "v3", categoryId = "103", status = "live", capacity = 200, venue = venues.first { it.id == "v3" }),
        Event(id = "e4", name = TextField("Winter Hockey Classic"), description = TextField("Outdoor hockey game at Polo Park Arena."), url = "https://example.com/hockey-classic", start = DateTimeField("CST", "2025-12-22T14:00:00", "2025-12-22T20:00:00Z"), end = DateTimeField("CST", "2025-12-22T17:00:00", "2025-12-22T23:00:00Z"), venueId = "v4", categoryId = "104", status = "live", capacity = 500, venue = venues.first { it.id == "v4" }),
        Event(id = "e5", name = TextField("Student Art Showcase"), description = TextField("University students present their art projects."), url = "https://example.com/art-showcase", start = DateTimeField("CST", "2025-12-28T12:00:00", "2025-12-28T18:00:00Z"), end = DateTimeField("CST", "2025-12-28T15:00:00", "2025-12-28T21:00:00Z"), venueId = "v5", categoryId = "105", status = "live", capacity = 350, venue = venues.first { it.id == "v5" })
    )

    private suspend fun simulatedDelay() {
        delay(50)
    }

    private fun buildPagination(totalObjects: Int, page: Int, pageSize: Int): com.example.venueview.data.model.Pagination {
        val pageCount = if (totalObjects == 0) 0 else (totalObjects + pageSize - 1) / pageSize
        val hasMore = (page * pageSize) < totalObjects
        return com.example.venueview.data.model.Pagination(
            pageNumber = page,
            pageSize = pageSize,
            hasMoreItems = hasMore,
            objectCount = totalObjects,
            pageCount = pageCount
        )
    }

    override suspend fun searchWinnipegEvents(page: Int): SearchResult {
        simulatedDelay()
        val pageSize = 5
        val total = events.size
        val pageEvents = events.drop((page - 1) * pageSize).take(pageSize)
        val pagination = buildPagination(total, page, pageSize)
        return SearchResult(events = pageEvents, pagination = pagination)
    }

    override suspend fun searchByAddress(address: String, page: Int): SearchResult {
        simulatedDelay()
        val filtered = if (address.equals("Winnipeg", ignoreCase = true)) events else emptyList()
        val pageSize = 5
        val total = filtered.size
        val pageEvents = filtered.drop((page - 1) * pageSize).take(pageSize)
        val pagination = buildPagination(total, page, pageSize)
        return SearchResult(events = pageEvents, pagination = pagination)
    }

    override suspend fun searchByQuery(q: String, page: Int): SearchResult {
        simulatedDelay()
        val filtered = events.filter {
            (it.name.text ?: "").contains(q, ignoreCase = true) ||
                    (it.description?.text ?: "").contains(q, ignoreCase = true)
        }
        val pageSize = 5
        val total = filtered.size
        val pageEvents = filtered.drop((page - 1) * pageSize).take(pageSize)
        val pagination = buildPagination(total, page, pageSize)
        return SearchResult(events = pageEvents, pagination = pagination)
    }

    override suspend fun searchByLatLng(
        latitude: Double,
        longitude: Double,
        within: String,
        page: Int
    ): SearchResult {
        simulatedDelay()
        val pageSize = 5
        val total = events.size
        val pageEvents = events.drop((page - 1) * pageSize).take(pageSize)
        val pagination = buildPagination(total, page, pageSize)
        return SearchResult(events = pageEvents, pagination = pagination)
    }

    override suspend fun fetchEventsForOrganizer(organizerId: String, page: Int): SearchResult {
        simulatedDelay()
        val pagination = buildPagination(0, page, 0)
        return SearchResult(events = emptyList(), pagination = pagination)
    }

    override suspend fun fetchEventById(eventId: String): Event? {
        simulatedDelay()
        return events.find { it.id == eventId }
    }

    override suspend fun fetchVenue(id: String): Venue? {
        simulatedDelay()
        return venues.find { it.id == id }
    }

    override suspend fun fetchCategories(): List<Category> {
        simulatedDelay()
        return categories
    }
}
