package com.campus.connect.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.connect.ui.theme.*

@Composable
fun WelcomeSplash(
    onNavigateToProfile: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "You've made it\nthis far.",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = PureBlack,
                lineHeight = 40.sp,
                letterSpacing = (-1.5).sp,
                textAlign = TextAlign.Center
            )
            
            Text(
                "Finish up so you can find yourself\nin the right places.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(64.dp))
            
            // Solid Persona Initiation (V17.0 - 1:1 Port)
            Surface(
                modifier = Modifier
                    .size(80.dp)
                    .clickable { onNavigateToProfile() },
                shape = CircleShape,
                color = PureBlack,
                shadowElevation = 0.dp // Flat Mockup Standard
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Begin",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}
