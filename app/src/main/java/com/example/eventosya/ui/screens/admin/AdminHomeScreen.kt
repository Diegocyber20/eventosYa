package com.example.eventosya.ui.screens.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eventosya.data.model.Event

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(viewModel: AdminHomeViewModel) {
    val state = viewModel.uiState

    Scaffold(
        topBar = { TopAppBar(title = { Text("Gestión de Eventos") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO: Crear evento */ }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Evento")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            AnimatedContent(targetState = state, label = "AdminHomeState") { targetState ->
                when (targetState) {
                    is AdminHomeUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is AdminHomeUiState.Empty -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No hay eventos registrados")
                        }
                    }
                    is AdminHomeUiState.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Error: ${targetState.message}", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is AdminHomeUiState.Content -> {
                        BoxWithConstraints {
                            val isExpanded = maxWidth >= 840.dp
                            if (isExpanded) {
                                Row(Modifier.fillMaxSize()) {
                                    EventList(
                                        events = targetState.events,
                                        modifier = Modifier.weight(1f),
                                        onEventClick = { viewModel.selectEvent(it) }
                                    )
                                    VerticalDivider()
                                    Box(Modifier.weight(1.5f)) {
                                        targetState.selectedEvent?.let {
                                            EventDetailPane(it)
                                        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text("Selecciona un evento para ver detalles")
                                        }
                                    }
                                }
                            } else {
                                EventList(
                                    events = targetState.events,
                                    modifier = Modifier.fillMaxSize(),
                                    onEventClick = { /* Navegar a detalle móvil */ }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventList(events: List<Event>, modifier: Modifier = Modifier, onEventClick: (Event) -> Unit) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(events) { event ->
            ListItem(
                headlineContent = { Text(event.title) },
                supportingContent = { Text(event.location) },
                leadingContent = { Icon(Icons.Default.EventAvailable, null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.clickable { onEventClick(event) }
            )
            HorizontalDivider()
        }
    }
}

@Composable
fun EventDetailPane(event: Event) {
    Column(modifier = Modifier.padding(24.dp).fillMaxSize()) {
        Text(event.title, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = MaterialTheme.shapes.small
        ) {
            Text(
                event.status.uppercase(),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(event.description, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(24.dp))
        Text("Ubicación: ${event.location}", style = MaterialTheme.typography.bodyMedium)
    }
}
