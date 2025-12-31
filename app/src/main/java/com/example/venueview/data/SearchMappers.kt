package com.example.venueview.data

import com.example.venueview.data.model.Venue
import com.example.venueview.data.model.VenueAddress
import com.example.venueview.data.remote.RemoteVenue

fun mapRemoteVenue(rv: RemoteVenue?): Venue? = rv?.let {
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
        latitude = it.latitude ?: "",
        longitude = it.longitude ?: "",
        capacity = it.capacity,
        status = it.status
    )
}
