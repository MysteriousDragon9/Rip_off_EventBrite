package com.example.venueview.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.venueview.data.EventsRepository
import com.example.venueview.data.EventsRepositoryContract

class EventsViewModelFactory(
    private val repo: EventsRepositoryContract
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return EventsViewModel(repo) as T
    }
}