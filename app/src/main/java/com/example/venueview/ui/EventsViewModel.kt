package com.example.venueview.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.venueview.data.EventsRepositoryContract
import com.example.venueview.data.SearchResult
import com.example.venueview.data.model.Category
import com.example.venueview.data.model.Event
import com.example.venueview.data.model.Venue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class EventsViewModel(private val repo: EventsRepositoryContract) : ViewModel() {

    private val _state = MutableStateFlow(EventsUiState(isLoading = true))
    val state: StateFlow<EventsUiState> = _state

    init {
        load()
    }

    /**
     * Load the first page (or specified page) and replace current data.
     */
    fun load(address: String = "Winnipeg", page: Int = 1) = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null) }

        try {
            val result: SearchResult = repo.searchByAddress(address, page)
            val events = result.events

            if (events.isEmpty()) {
                _state.update { it.copy(isLoading = false, error = UiError.Empty) }
                return@launch
            }

            val venuesMap = events.mapNotNull { it.venue }.associateBy { it.id }
            val categoriesMap = repo.fetchCategories().associateBy { it.id }

            _state.update {
                it.copy(
                    events = events,
                    venues = venuesMap,
                    categories = categoriesMap,
                    pagination = result.pagination,
                    isLoading = false,
                    error = null
                )
            }
        } catch (e: IOException) {
            _state.update { it.copy(isLoading = false, error = UiError.Network) }
        } catch (e: Exception) {
            _state.update { it.copy(isLoading = false, error = UiError.Custom(e.message ?: "Unknown error")) }
        }
    }


    /**
     * Load next page and append events when pagination indicates more pages.
     */
    fun loadNextPage(address: String = "Winnipeg") = viewModelScope.launch {
        val currentPagination = _state.value.pagination ?: return@launch
        if (currentPagination.hasMoreItems == false) return@launch

        val nextPage = (currentPagination.pageNumber ?: 1) + 1
        _state.update { it.copy(isLoading = true, error = null) }

        try {
            val result = repo.searchByAddress(address, nextPage)
            val newEvents = result.events

            if (newEvents.isNotEmpty()) {
                val combined = _state.value.events + newEvents
                val updatedVenues = combined.mapNotNull { it.venue }.associateBy { it.id }
                _state.update {
                    it.copy(
                        events = combined,
                        venues = updatedVenues,
                        pagination = result.pagination,
                        isLoading = false,
                        error = null
                    )
                }
            } else {
                _state.update { it.copy(isLoading = false) }
            }
        } catch (e: IOException) {
            _state.update { it.copy(isLoading = false, error = UiError.Network) }
        } catch (e: Exception) {
            _state.update { it.copy(isLoading = false, error = UiError.Custom(e.message ?: "Unknown error")) }
        }
    }

    /**
     * Refresh current data (reload page 1).
     */
    fun refresh(address: String = "Winnipeg") {
        load(address, 1)
    }
}
