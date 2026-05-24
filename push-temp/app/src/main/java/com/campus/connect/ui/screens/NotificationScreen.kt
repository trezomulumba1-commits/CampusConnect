package com.campus.connect.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.connect.models.Notification
import com.campus.connect.ui.theme.*
import com.campus.connect.utils.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    profileId: String,
    isDark: Boolean,
    onBack: () -> Unit
) {
    var notifications = remember { mutableStateListOf<Notification>() }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val fetched = SupabaseClient.client.postgrest["notifications"]
                .select {
                    filter {
                        eq("user_id", profileId)
                    }
                    order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                }
                .decodeList<Notification>()
            notifications.addAll(fetched)
        } catch (e: Exception) {
            android.util.Log.e("NOTIF_FETCH", "Error: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF000000) else Color.White)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = if (isDark) Color.White else PureBlack)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack)) {
                            append("campus")
                        }
                        withStyle(SpanStyle(fontWeight = FontWeight.Light, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, color = if (isDark) Color.White else PureBlack)) {
                            append("alerts")
                        }
                    },
                    fontSize = 32.sp,
                    letterSpacing = (-1.5).sp
                )
            }
            
            if (notifications.any { !it.is_read }) {
                TextButton(onClick = { /* Mark all as read logic */ }) {
                    Text("Clear All", color = SageGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Divider(color = Color.Gray.copy(alpha = 0.1f))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SageGreen)
            }
        } else if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.NotificationsNone, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("System is quiet", fontWeight = FontWeight.Black, color = Color.Gray)
                    Text("Your notifications will appear here", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.5f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notifications) { notif ->
                    NotificationCard(notif, isDark)
                }
            }
        }
    }
}

@Composable
fun NotificationCard(notif: Notification, isDark: Boolean) {
    val bgColor = if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7)
    val textColor = if (isDark) Color.White else PureBlack
    val icon = when(notif.type) {
        "security" -> Icons.Default.GppMaybe
        "campustrade" -> Icons.Default.Storefront
        "alert" -> Icons.Default.Warning
        else -> Icons.Default.Info
    }
    val iconColor = when(notif.type) {
        "security" -> Color.Red
        "alert" -> Color(0xFFFFA500) // Orange
        else -> SageGreen
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        color = if (notif.is_read) bgColor.copy(alpha = 0.5f) else bgColor,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = iconColor)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(notif.title, fontSize = 15.sp, fontWeight = FontWeight.Black, color = textColor)
                Spacer(modifier = Modifier.height(2.dp))
                Text(notif.content, fontSize = 13.sp, color = Color.Gray, lineHeight = 18.sp)
            }
            
            if (!notif.is_read) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SageGreen))
            }
        }
    }
}
