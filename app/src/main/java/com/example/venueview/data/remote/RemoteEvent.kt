// app/src/main/java/com/example/venueview/data/remote/RemoteEvent.kt
package com.example.venueview.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteEvent(
    val id: String,
    val name: RemoteTextField,
    val description: RemoteTextField? = null,
    val url: String? = null,
    val start: RemoteDateTimeField,
    val end: RemoteDateTimeField? = null,
    @SerialName("venue_id") val venueId: String? = null,
    @SerialName("category_id") val categoryId: String? = null,
    val status: String? = null,
    val capacity: Int? = null,
    val venue: RemoteVenue? = null
)
@Serializable
data class RemoteTextField(val text: String? = null, val html: String? = null)
