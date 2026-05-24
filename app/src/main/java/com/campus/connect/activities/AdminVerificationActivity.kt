package com.campus.connect.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.campus.connect.ui.screens.AdminVerificationScreen

class AdminVerificationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        
        val isDark = true // Admin dashboard is typically dark mode for premium feel
        
        setContent {
            AdminVerificationScreen(
                isDark = isDark,
                onBack = { finish() }
            )
        }
    }
}
