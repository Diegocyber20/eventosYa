package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.Event
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AdminHomeUiState {
    object Loading : AdminHomeUiState()
    data class Content(val events: List<Event>, val selectedEvent: Event? = null) : AdminHomeUiState()
    object Empty : AdminHomeUiState()
    data class Error(val message: String) : AdminHomeUiState()
}

class AdminHomeViewModel : ViewModel() {
    var uiState: AdminHomeUiState by mutableStateOf(AdminHomeUiState.Loading)
        private set

    init {
        loadEvents()
    }

    fun loadEvents() {
        viewModelScope.launch {
            uiState = AdminHomeUiState.Loading
            try {
                val snapshot = FirebaseFirestore.getInstance()
                    .collection("events")
                    .get()
                    .await()
                
                val events = snapshot.toObjects(Event::class.java)
                
                uiState = if (events.isEmpty()) {
                    AdminHomeUiState.Empty
                } else {
                    AdminHomeUiState.Content(events)
                }
            } catch (e: Exception) {
                uiState = AdminHomeUiState.Error(e.localizedMessage ?: "Error al cargar eventos")
            }
        }
    }

    fun selectEvent(event: Event) {
        val currentState = uiState
        if (currentState is AdminHomeUiState.Content) {
            uiState = currentState.copy(selectedEvent = event)
        }
    }
}
