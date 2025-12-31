package com.example.venueview.data.model

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

data class Event(
    val id: String,
    val name: TextField,
    val description: TextField? = null,
    val url: String? = null,
    val start: DateTimeField,
    val end: DateTimeField? = null,
    val venueId: String? = null,
    val categoryId: String? = null,
    val status: String? = null,
    val capacity: Int? = null,
    val venue: Venue? = null
)

data class TextField(
    val text: String? = null,
    val html: String? = null
) {
    fun displayText(): String = text ?: html ?: ""
}

data class DateTimeField(
    val timezone: String? = null,
    val local: String? = null,
    val utc: String? = null
) {
    fun toLocalDateTime(): LocalDateTime? {
        val value = local ?: return null
        return try {
            LocalDateTime.parse(value, DateTimeFormatter.ISO_DATE_TIME)
        } catch (e: DateTimeParseException) {
            null
        }
    }
}
/* Convenience extension helpers for Event */

fun Event.displayTitle(): String = name.displayText().ifEmpty { "Untitled event" }

fun Event.startAsLocalDateTime(): LocalDateTime? = start.toLocalDateTime()
