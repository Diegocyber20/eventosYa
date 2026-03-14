package com.example.eventosya.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eventosya.data.preferences.ThemePreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProfileScreen(prefs: ThemePreferences, onLogout: () -> Unit) {
    val scope = rememberCoroutineScope()
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    
    var role by remember { mutableStateOf("Cargando...") }
    
    val dynamicColorEnabled by prefs.dynamicColorEnabled.collectAsState(initial = false)
    val highContrastEnabled by prefs.highContrastEnabled.collectAsState(initial = false)
    val darkModeEnabled by prefs.darkModeEnabled.collectAsState(initial = null)

    LaunchedEffect(user?.uid) {
        user?.uid?.let { uid ->
            FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    role = doc.getString("role") ?: "Usuario"
                }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi Perfil") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = user?.email ?: "Sin correo", style = MaterialTheme.typography.titleLarge)
                    Text(text = "Rol: $role", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Ajustes de Apariencia",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth()
            )

            ListItem(
                headlineContent = { Text("Modo Oscuro") },
                supportingContent = { Text(if (darkModeEnabled == null) "Sigue al sistema" else if (darkModeEnabled == true) "Activado" else "Desactivado") },
                leadingContent = { Icon(Icons.Default.Brightness4, null) },
                trailingContent = {
                    Switch(
                        checked = darkModeEnabled ?: false,
                        onCheckedChange = { scope.launch { prefs.setDarkModeEnabled(it) } }
                    )
                }
            )

            ListItem(
                headlineContent = { Text("Color Dinámico") },
                supportingContent = { Text("Android 12+") },
                leadingContent = { Icon(Icons.Default.Palette, null) },
                trailingContent = {
                    Switch(
                        checked = dynamicColorEnabled,
                        onCheckedChange = { scope.launch { prefs.setDynamicColorEnabled(it) } }
                    )
                }
            )

            ListItem(
                headlineContent = { Text("Alto Contraste") },
                leadingContent = { Icon(Icons.Default.Contrast, null) },
                trailingContent = {
                    Switch(
                        checked = highContrastEnabled,
                        onCheckedChange = { scope.launch { prefs.setHighContrastEnabled(it) } }
                    )
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    auth.signOut()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Logout, null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar Sesión")
            }
        }
    }
}
