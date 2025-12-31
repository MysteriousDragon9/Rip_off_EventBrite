package com.example.venueview.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteCategory(
    val id: String,
    val name: String,
    @SerialName("short_name") val shortName: String? = null
)

@Serializable
data class CategoriesResponse(val categories: List<RemoteCategory> = emptyList())