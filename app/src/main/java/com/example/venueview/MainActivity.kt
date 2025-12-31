package com.example.venueview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.venueview.data.EventsRepositoryContract
import com.example.venueview.data.fake.FakeEventsRepository
import com.example.venueview.ui.EventsViewModel
import com.example.venueview.ui.EventsViewModelFactory
import com.example.venueview.ui.VenueViewApp
import com.example.venueview.ui.theme.VenueViewTheme
import retrofit2.create

class MainActivity : ComponentActivity() {

    // Use the repository contract type so the rest of the app depends on the interface
    private val repo: EventsRepositoryContract by lazy {
        FakeEventsRepository()
    }

    private val viewModel: EventsViewModel by viewModels {
        EventsViewModelFactory(repo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VenueViewTheme {
                VenueViewApp(viewModel)
            }
        }
    }
}
