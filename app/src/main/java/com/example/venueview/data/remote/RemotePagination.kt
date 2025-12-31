package com.example.venueview.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemotePagination(
    @SerialName("object_count") val objectCount: Int? = null,
    @SerialName("page_number") val pageNumber: Int? = null,
    @SerialName("page_size") val pageSize: Int? = null,
    @SerialName("page_count") val pageCount: Int? = null,
    @SerialName("has_more_items") val hasMoreItems: Boolean? = null
)
