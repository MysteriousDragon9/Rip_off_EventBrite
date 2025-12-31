package com.example.venueview.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteVenue(
    val id: String,
    val name: String? = null,
    val address: RemoteVenueAddress? = null,
    val latitude: String? = null,
    val longitude: String? = null,
    val capacity: Int? = null,
    val status: String? = null
)


