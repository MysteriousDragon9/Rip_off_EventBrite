package com.example.venueview.data.remote
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteDateTimeField(
    val timezone: String? = null,
    val local: String? = null,
    val utc: String? = null
)