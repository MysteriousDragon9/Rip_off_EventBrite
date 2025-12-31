package com.example.venueview.data

import android.util.Log
import com.example.venueview.data.model.Category
import com.example.venueview.data.model.Event
import com.example.venueview.data.model.Pagination
import com.example.venueview.data.model.Venue
import com.example.venueview.data.model.TextField
import com.example.venueview.data.model.DateTimeField
import com.example.venueview.data.model.VenueAddress
import com.example.venueview.data.remote.EventbriteApi
import com.example.venueview.data.remote.EventsResponse
import com.example.venueview.data.remote.RemoteEvent
import com.example.venueview.data.remote.RemoteVenue
import com.example.venueview.data.remote.RemotePagination
import retrofit2.HttpException
import java.io.IOException

private const val TAG = "EventsRepository"

class EventsRepository(private val api: EventbriteApi) : EventsRepositoryContract {

    override suspend fun searchWinnipegEvents(page: Int): SearchResult =
        searchByAddress("Winnipeg", page)

    override suspend fun searchByAddress(address: String, page: Int): SearchResult =
        safeCall("searchByAddress") {
            val resp = api.searchEvents(locationAddress = address, expand = "venue", page = page).body()
            mapRemoteToSearchResult(resp)
        } ?: SearchResult()

    override suspend fun searchByQuery(q: String, page: Int): SearchResult =
        safeCall("searchByQuery") {
            val resp = api.searchEvents(q = q, page = page, expand = "venue").body()
            mapRemoteToSearchResult(resp)
        } ?: SearchResult()

    override suspend fun searchByLatLng(
        latitude: Double,
        longitude: Double,
        within: String,
        page: Int
    ): SearchResult =
        safeCall("searchByLatLng") {
            val resp = api.searchEvents(
                latitude = latitude,
                longitude = longitude,
                within = within,
                page = page,
                expand = "venue"
            ).body()
            mapRemoteToSearchResult(resp)
        } ?: SearchResult()

    override suspend fun fetchEventsForOrganizer(organizerId: String, page: Int): SearchResult =
        safeCall("fetchEventsForOrganizer") {
            val resp = api.getOrganizerEvents(organizerId = organizerId, page = page, expand = "venue").body()
            mapRemoteToSearchResult(resp)
        } ?: SearchResult()

    override suspend fun fetchEventById(eventId: String): Event? =
        safeCall("fetchEventById") {
            api.getEventById(eventId, expand = "venue").body()?.let { re: RemoteEvent ->
                mapRemoteEvent(re)
            }
        }

    override suspend fun fetchVenue(id: String): Venue? =
        safeCall("fetchVenue") {
            api.getVenue(id).body()?.let { rv: RemoteVenue ->
                mapRemoteVenue(rv)
            }
        }

    override suspend fun fetchCategories(): List<Category> =
        safeCall("fetchCategories") {
            api.getCategories().body()?.categories?.map { rc ->
                Category(
                    id = rc.id,
                    name = rc.name,
                    shortName = rc.shortName
                )
            } ?: emptyList()
        } ?: emptyList()
    // --- Helpers ---

    private fun mapRemoteToSearchResult(remote: EventsResponse?): SearchResult {
        if (remote == null) return SearchResult()

        val events: List<Event> = remote.events.map(::mapRemoteEvent)

        val pagination: Pagination? = remote.pagination?.let { rp: RemotePagination ->
            Pagination(
                pageNumber = rp.pageNumber,
                pageSize = rp.pageSize,
                hasMoreItems = rp.hasMoreItems,
                objectCount = rp.objectCount,
                pageCount = rp.pageCount
            )
        }

        return SearchResult(events = events, pagination = pagination)
    }

    private fun mapRemoteEvent(re: RemoteEvent): Event =
        Event(
            id = re.id,
            name = TextField(text = re.name.text, html = re.name.html),
            description = re.description?.let { TextField(it.text, it.html) },
            url = re.url,
            start = DateTimeField(re.start.timezone, re.start.local, re.start.utc),
            end = re.end?.let { DateTimeField(it.timezone, it.local, it.utc) },
            venueId = re.venueId,
            categoryId = re.categoryId,
            status = re.status,
            capacity = re.capacity,
            venue = mapRemoteVenue(re.venue)
        )
    fun mapRemotePagination(rp: RemotePagination?): Pagination? =
        rp?.let {
            Pagination(
                pageNumber = it.pageNumber,
                pageSize = it.pageSize,
                hasMoreItems = it.hasMoreItems,
                objectCount = it.objectCount,
                pageCount = it.pageCount
            )
        }
    private fun mapRemoteVenue(rv: RemoteVenue?): Venue? =
        rv?.let {
            Venue(
                id = it.id,
                name = it.name ?: "Unknown venue",
                address = it.address?.let { a ->
                    VenueAddress(
                        address1 = a.address1,
                        city = a.city,
                        region = a.region,
                        postalCode = a.postalCode,
                        country = a.country
                    )
                },
                latitude = it.latitude.toString(),
                longitude = it.longitude.toString(),
                capacity = it.capacity,
                status = it.status
            )
        }

    private suspend fun <T> safeCall(method: String, block: suspend () -> T): T? {
        return try {
            block()
        } catch (e: IOException) {
            Log.e(TAG, "$method failed: network error", e)
            null
        } catch (e: HttpException) {
            Log.e(TAG, "$method failed: HTTP ${e.code()}", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "$method failed: unexpected error", e)
            null
        }
    }
}
