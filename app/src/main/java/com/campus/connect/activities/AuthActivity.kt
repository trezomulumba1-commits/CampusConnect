package com.campus.connect.activities

import com.campus.connect.data.AuthRepository
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.campus.connect.ui.screens.AuthScreen
import io.github.jan.supabase.auth.auth

class AuthActivity : ComponentActivity() {

    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        
        // --- 1. SESSION CHECK ---
        // If user is already logged in, navigate straight to MainActivity
        if (authRepository.getCurrentUser() != null) {
            navigateToMain()
            return
        }

        // --- 2. AUTH UI ---
        setContent {
            var isRecovering by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            
            androidx.compose.runtime.LaunchedEffect(Unit) {
                com.campus.connect.utils.SupabaseClient.client.auth.sessionStatus.collect { status ->
                    if (status is io.github.jan.supabase.auth.status.SessionStatus.Authenticated) {
                        // Check if it's a recovery session
                        // Note: Depending on Supabase version, you might check session.type or metadata
                        // For now, we'll assume normal navigation if authenticated, 
                        // but we can add a specific 'Update Password' screen if needed.
                        navigateToMain()
                    }
                }
            }

            AuthScreen(
                onLoginSuccess = { navigateToMain() },
                onRegisterSuccess = { navigateToMain() }
            )
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish() // Close AuthActivity so user can't "Go Back" to login
    }
}
