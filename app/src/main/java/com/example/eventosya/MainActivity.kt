package com.example.eventosya

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventosya.data.preferences.ThemePreferences
import com.example.eventosya.ui.screens.admin.AdminNavigation
import com.example.eventosya.ui.screens.login.LoginScreen
import com.example.eventosya.ui.screens.login.LoginViewModel
import com.example.eventosya.ui.theme.AppTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs = remember { ThemePreferences(applicationContext) }
            
            val dynamicColorEnabled by prefs.dynamicColorEnabled.collectAsState(initial = false)
            val highContrastEnabled by prefs.highContrastEnabled.collectAsState(initial = false)
            val darkModeEnabled by prefs.darkModeEnabled.collectAsState(initial = null)
            
            val isDarkTheme = darkModeEnabled ?: isSystemInDarkTheme()

            var isLoggedIn by remember { 
                mutableStateOf(FirebaseAuth.getInstance().currentUser != null) 
            }

            AppTheme(
                darkTheme = isDarkTheme,
                dynamicColor = dynamicColorEnabled,
                highContrast = highContrastEnabled
            ) {
                if (!isLoggedIn) {
                    val loginViewModel: LoginViewModel = viewModel()
                    LoginScreen(
                        viewModel = loginViewModel,
                        onLoginSuccess = { isLoggedIn = true },
                        onNavigateToRegister = {
                            // Cambiamos "Registro próximamente" por la acción de registrar
                            loginViewModel.registerWithEmail()
                        }
                    )
                } else {
                    AdminNavigation(onLogout = { isLoggedIn = false })
                }
            }
        }
    }
}
