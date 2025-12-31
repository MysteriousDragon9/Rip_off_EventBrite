package com.example.venueview.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteVenueAddress(
    @SerialName("address_1") val address1: String? = null,
    val city: String? = null,
    val region: String? = null,
    @SerialName("postal_code") val postalCode: String? = null,
    val country: String? = null
)