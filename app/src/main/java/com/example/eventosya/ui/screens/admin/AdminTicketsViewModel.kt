package com.example.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class TicketsUiState {
    object Loading : TicketsUiState()
    data class Content(val tickets: List<String>) : TicketsUiState() // Simplificado para la guía
    object Empty : TicketsUiState()
    data class Error(val message: String) : TicketsUiState()
}

class AdminTicketsViewModel : ViewModel() {
    var uiState: TicketsUiState by mutableStateOf(TicketsUiState.Loading)
        private set

    init {
        loadTickets()
    }

    fun loadTickets() {
        viewModelScope.launch {
            uiState = TicketsUiState.Loading
            try {
                // Aquí se consultaría la colección "orders" o "tickets"
                val snapshot = FirebaseFirestore.getInstance().collection("tickets").get().await()
                uiState = if (snapshot.isEmpty) TicketsUiState.Empty else TicketsUiState.Content(listOf())
            } catch (e: Exception) {
                uiState = TicketsUiState.Error(e.localizedMessage ?: "Error al cargar tickets")
            }
        }
    }
}
