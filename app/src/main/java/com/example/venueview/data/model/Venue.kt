package com.example.venueview.data.model

data class Venue(
    val id: String,
    val name: String,
    val resourceUri: String? = null,
    val url: String? = null,
    val address: VenueAddress? = null,
    val latitude: String,
    val longitude: String,
    val capacity: Int? = null,
    val status: String? = null
) {
    fun latitudeDouble(): Double? = latitude.toDoubleOrNull()
    fun longitudeDouble(): Double? = longitude.toDoubleOrNull()
    fun displayAddress(): String =
        address?.localizedAddressDisplay
            ?: listOfNotNull(
                address?.address1,
                address?.city,
                address?.region,
                address?.postalCode,
                address?.country
            ).joinToString(", ")
}

data class VenueAddress(
    val address1: String? = null,
    val address2: String? = null,
    val city: String? = null,
    val region: String? = null,
    val postalCode: String? = null,
    val country: String? = null,
    val localizedAddressDisplay: String? = null
)
