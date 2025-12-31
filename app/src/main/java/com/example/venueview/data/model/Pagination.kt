package com.example.venueview.data.model

data class Pagination(
    val pageNumber: Int? = null,
    val pageSize: Int? = null,
    val hasMoreItems: Boolean? = null,
    val objectCount: Int? = null,
    val pageCount: Int? = null
)
