package com.example.eventosya.ui.screens.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTicketsScreen(viewModel: AdminTicketsViewModel) {
    val state = viewModel.uiState

    Scaffold(
        topBar = { TopAppBar(title = { Text("Control de Tickets") }) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            AnimatedContent(targetState = state, label = "TicketsState") { targetState ->
                when (targetState) {
                    is TicketsUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is TicketsUiState.Empty -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.ConfirmationNumber, 
                                contentDescription = null, 
                                modifier = Modifier.size(64.dp).alpha(0.3f)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text("No hay tickets emitidos", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    is TicketsUiState.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Error: ${targetState.message}", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is TicketsUiState.Content -> {
                        Text("Lista de tickets lista para implementar")
                    }
                }
            }
        }
    }
}
