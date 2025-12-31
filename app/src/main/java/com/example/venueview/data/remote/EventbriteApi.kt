package com.example.venueview.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


@Serializable
data class EventsResponse(
    val events: List<RemoteEvent> = emptyList(),
    val pagination: RemotePagination? = null
)


interface EventbriteApi {

    @GET("events/search")
    suspend fun searchEvents(
        @Query("q") q: String? = null,
        @Query("location.address") locationAddress: String? = null,
        @Query("location.latitude") latitude: Double? = null,
        @Query("location.longitude") longitude: Double? = null,
        @Query("location.within") within: String? = null,
        @Query("expand") expand: String? = "venue",
        @Query("sort_by") sortBy: String? = "date",
        @Query("page") page: Int = 1
    ): Response<EventsResponse>

    @GET("organizers/{organizer_id}/events")
    suspend fun getOrganizerEvents(
        @Path("organizer_id") organizerId: String,
        @Query("page") page: Int = 1,
        @Query("expand") expand: String? = "venue"
    ): Response<EventsResponse>

    @GET("events/{event_id}")
    suspend fun getEventById(
        @Path("event_id") eventId: String,
        @Query("expand") expand: String? = "venue"
    ): Response<RemoteEvent>

    @GET("venues/{id}")
    suspend fun getVenue(@Path("id") id: String): Response<RemoteVenue>

    @GET("categories")
    suspend fun getCategories(): Response<CategoriesResponse>
}
