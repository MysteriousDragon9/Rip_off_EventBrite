package com.example.venueview.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.venueview.data.EventsRepositoryContract
import com.example.venueview.data.SearchResult
import com.example.venueview.data.model.Event
import com.example.venueview.data.model.Pagination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EventsViewModel(private val repo: EventsRepositoryContract) : ViewModel() {

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events

    private val _pagination = MutableStateFlow<Pagination?>(null)
    val pagination: StateFlow<Pagination?> = _pagination

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    /**
     * Load first page (or specified page). Unwraps SearchResult returned by the repository.
     */
    fun load(address: String = "Winnipeg", page: Int = 1) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result: SearchResult = repo.searchByAddress(address, page)
                _events.value = result.events
                _pagination.value = result.pagination
            } catch (t: Throwable) {
                _error.value = t.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Load next page if pagination indicates more pages.
     */
    fun loadNextPage(address: String = "Winnipeg") {
        val nextPage = (_pagination.value?.pageNumber ?: 1) + 1
        // If hasMoreItems is false, bail out
        if (_pagination.value?.hasMoreItems == false) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repo.searchByAddress(address, nextPage)
                // append new events to existing list
                _events.value = _events.value + result.events
                _pagination.value = result.pagination
            } catch (t: Throwable) {
                _error.value = t.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Convenience wrapper if you need the raw SearchResult from repo.
     */
    suspend fun loadRaw(address: String = "Winnipeg", page: Int = 1): SearchResult =
        repo.searchByAddress(address, page)
}
