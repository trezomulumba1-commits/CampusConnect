package com.campus.connect.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.connect.data.AuthRepository
import com.campus.connect.ui.components.FloatingLogoNav
import com.campus.connect.ui.theme.*
import com.campus.connect.models.Profile
import com.campus.connect.models.Event
import com.campus.connect.utils.IdentityUtils
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import io.github.jan.supabase.postgrest.postgrest


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: Profile?,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    navMode: String = "Logo",
    themeMode: String = "System",
    onUpdateDesign: (String, String) -> Unit = { _, _ -> },
    onComplete: (Profile?) -> Unit,
    savedEvents: Map<String, Event> = emptyMap()
) {
    val authRepository = remember { AuthRepository() }
    val scope = rememberCoroutineScope()
    val isDark = forceDarkMode(themeMode)

    if (profile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = SageGreen)
        }
    } else {
        var isSettingsOpen by remember { mutableStateOf(false) }
        var isVerificationOpen by remember { mutableStateOf(false) }
        var selectedTab by remember { mutableIntStateOf(0) } // 0: Saved, 1: Posts (Swapped as per Spec)
        var showSOSDialog by remember { mutableStateOf(false) }
        var isSendingAlert by remember { mutableStateOf(false) }
        
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current
        val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

        suspend fun sendEmergencyAlert() {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            isSendingAlert = true
            try {
                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    fusedLocationClient.lastLocation.addOnSuccessListener { location: android.location.Location? ->
                        scope.launch {
                            com.campus.connect.utils.SupabaseClient.client.postgrest["security_alerts"]
                                .insert(mapOf(
                                    "user_id" to profile.id,
                                    "latitude" to (location?.latitude ?: 0.0),
                                    "longitude" to (location?.longitude ?: 0.0),
                                    "status" to "Active"
                                ))
                            android.widget.Toast.makeText(context, "RED ALERT SENT TO SECURITY", android.widget.Toast.LENGTH_LONG).show()
                            showSOSDialog = false
                            isSendingAlert = false
                        }
                    }
                } else {
                    android.widget.Toast.makeText(context, "Location permission required for SOS", android.widget.Toast.LENGTH_LONG).show()
                    isSendingAlert = false
                }
            } catch (e: Exception) {
                isSendingAlert = false
            }
        }


        if (!isSettingsOpen) {
            Column(
                modifier = Modifier.fillMaxSize()
                    .background(if (forceDarkMode(themeMode)) Color(0xFF000000) else Color.White)
                    .statusBarsPadding()
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Black, fontFamily = FontFamily.Default, color = if (forceDarkMode(themeMode)) Color.White else PureBlack)) {
                                append("campus")
                            }
                            withStyle(SpanStyle(fontWeight = FontWeight.Normal, fontFamily = FontFamily.Cursive, fontStyle = FontStyle.Normal, color = if (forceDarkMode(themeMode)) Color.White else PureBlack)) {
                                append("identity")
                            }
                        },
                        fontSize = 32.sp,
                        letterSpacing = (-1.5).sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showSOSDialog = true }) {
                            Icon(Icons.Default.GppMaybe, contentDescription = "SOS", tint = Color.Red)
                        }
                        IconButton(onClick = { isSettingsOpen = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = if (forceDarkMode(themeMode)) Color.White else PureBlack)
                        }
                    }

                }

                var showRenameDialog by remember { mutableStateOf(false) }
                var useAlias by remember { mutableStateOf(false) }
                var alias by remember { mutableStateOf(profile.full_name?.split(" ")?.first()?.lowercase() ?: "campus_user") }
                var currentName by remember { mutableStateOf(profile.full_name ?: "Unknown Identity") }

                // --- COMPACT PREMIUM IDENTITY HEADER ---
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Shrunken Avatar
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(if (forceDarkMode(themeMode)) Color(0xFF0A0A0A) else Color(0xFFF2F2F7))
                                .border(2.dp, SageGreen.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profile.avatar_url != null) {
                                AsyncImage(
                                    model = profile.avatar_url,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else {
                                Text(
                                    if (useAlias) alias.take(1).uppercase() else profile.initials ?: "U",
                                    fontSize = 24.sp, 
                                    fontWeight = FontWeight.Black, 
                                    color = if (forceDarkMode(themeMode)) SageGreen else PureBlack
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (useAlias) "@$alias" else currentName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = if (forceDarkMode(themeMode)) Color.White else PureBlack,
                            letterSpacing = (-0.8).sp,
                            modifier = Modifier.clickable { showRenameDialog = true }
                        )
                        Text(
                            if (useAlias) "Alias Active" else "${profile.faculty} • ${profile.student_number}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (useAlias) SageGreen else Color.Gray
                        )
                    }

                    // Compact Interactive Switcher
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(32.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (forceDarkMode(themeMode)) Color(0xFF0A0A0A) else Color(0xFFF2F2F7))
                            .clickable { useAlias = !useAlias },
                        contentAlignment = if (useAlias) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(2.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (forceDarkMode(themeMode)) Color.White else PureBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (useAlias) Icons.Default.AlternateEmail else Icons.Default.Badge,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = if (forceDarkMode(themeMode)) PureBlack else Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- TAB SWITCHER ---
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    ProfileTabItem("SAVED", selectedTab == 0, if (forceDarkMode(themeMode)) Color.White else PureBlack) { selectedTab = 0 }
                    ProfileTabItem("POSTS", selectedTab == 1, if (forceDarkMode(themeMode)) Color.White else PureBlack) { selectedTab = 1 }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- CONTENT AREA ---
                Box(modifier = Modifier.fillMaxSize()) {
                    if (selectedTab == 0) {
                        // Saved View
                        if (savedEvents.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.BookmarkBorder, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray.copy(alpha = 0.3f))
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("Identity Hub Empty", fontWeight = FontWeight.Black, color = Color.Gray)
                                    Text("Events you save will appear here", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.5f))
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 100.dp)
                            ) {
                                items(savedEvents.values.toList()) { event: Event ->
                                    var isExpanded by remember { mutableStateOf(false) }
                                    
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { isExpanded = !isExpanded },
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (forceDarkMode(themeMode)) Color(0xFF0A0A0A) else Color(0xFFF2F2F7)
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            // Header row
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier.size(40.dp).clip(CircleShape).background(SageGreen.copy(alpha = 0.1f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(20.dp), tint = SageGreen)
                                                }
                                                Spacer(modifier = Modifier.width(16.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(event.title, fontSize = 15.sp, fontWeight = FontWeight.Black, color = if (forceDarkMode(themeMode)) Color.White else PureBlack)
                                                    Text(event.location, fontSize = 12.sp, color = Color.Gray)
                                                }
                                                Icon(
                                                    if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp),
                                                    tint = Color.Gray
                                                )
                                            }
                                            
                                            // Expandable detail
                                            androidx.compose.animation.AnimatedVisibility(visible = isExpanded) {
                                                Column(modifier = Modifier.padding(top = 16.dp)) {
                                                    if (event.description.isNotBlank()) {
                                                        Text(event.description, fontSize = 14.sp, color = if (forceDarkMode(themeMode)) Color.Gray else Color.DarkGray, lineHeight = 20.sp)
                                                        Spacer(modifier = Modifier.height(12.dp))
                                                    }
                                                    
                                                    // Details
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = SageGreen)
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(event.location, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SageGreen)
                                                    }
                                                    if (event.date != null || event.time != null) {
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text("${event.date ?: ""} ${if (event.time != null) "@ ${event.time}" else ""}", fontSize = 12.sp, color = Color.Gray)
                                                        }
                                                    }
                                                    
                                                    Spacer(modifier = Modifier.height(16.dp))
                                                    
                                                    // Action row
                                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                val intent = android.content.Intent(android.content.Intent.ACTION_INSERT)
                                                                    .setData(android.provider.CalendarContract.Events.CONTENT_URI)
                                                                    .putExtra(android.provider.CalendarContract.Events.TITLE, event.title)
                                                                    .putExtra(android.provider.CalendarContract.Events.DESCRIPTION, event.description)
                                                                    .putExtra(android.provider.CalendarContract.Events.EVENT_LOCATION, event.location)
                                                                // context.startActivity(intent)
                                                            },
                                                            modifier = Modifier.weight(1f).height(38.dp),
                                                            shape = RoundedCornerShape(10.dp),
                                                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f))
                                                        ) {
                                                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text("Add to Calendar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (forceDarkMode(themeMode)) Color.White else PureBlack)
                                                        }
                                                        OutlinedButton(
                                                            onClick = { /* unsave will be handled by parent */ },
                                                            modifier = Modifier.weight(1f).height(38.dp),
                                                            shape = RoundedCornerShape(10.dp),
                                                            border = androidx.compose.foundation.BorderStroke(1.dp, SageGreen.copy(alpha = 0.3f)),
                                                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SageGreen.copy(alpha = 0.05f))
                                                        ) {
                                                            Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp), tint = SageGreen)
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text("Saved", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SageGreen)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // User Posts Grid
                        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3),
                            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(9) { index ->
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (forceDarkMode(themeMode)) Color(0xFF0A0A0A) else Color(0xFFF2F2F7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = Color.Gray.copy(alpha = 0.3f))
                                }
                            }
                        }
                    }
                }

                if (showRenameDialog) {
                    var tempName by remember { mutableStateOf(if (useAlias) alias else currentName) }
                    AlertDialog(
                        onDismissRequest = { showRenameDialog = false },
                        containerColor = if (forceDarkMode(themeMode)) Color(0xFF0A0A0A) else Color.White,
                        title = { Text(if (useAlias) "Update Alias" else "Update Display Name", fontWeight = FontWeight.Black, color = if (forceDarkMode(themeMode)) Color.White else PureBlack) },
                        text = {
                            OutlinedTextField(
                                value = tempName,
                                onValueChange = { tempName = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                label = { Text(if (useAlias) "Alias" else "Full Name") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SageGreen,
                                    unfocusedBorderColor = Color.Gray,
                                    focusedTextColor = if (forceDarkMode(themeMode)) Color.White else PureBlack,
                                    unfocusedTextColor = if (forceDarkMode(themeMode)) Color.White else PureBlack
                                )
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                if (useAlias) alias = tempName else currentName = tempName
                                showRenameDialog = false
                            }) {
                                Text("SAVE", fontWeight = FontWeight.Black, color = SageGreen)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showRenameDialog = false }) {
                                Text("CANCEL", color = Color.Gray)
                            }
                        }
                    )
                }
            }

            if (showSOSDialog) {
                AlertDialog(
                    onDismissRequest = { if (!isSendingAlert) showSOSDialog = false },
                    containerColor = if (isDark) Color(0xFF0A0A0A) else Color.White,
                    title = { 
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("RED ALERT", fontWeight = FontWeight.Black, color = Color.Red)
                        }
                    },
                    text = { Text("Are you in immediate danger? This will send your current GPS location to campus security.", color = if (isDark) Color.White else PureBlack) },
                    confirmButton = {
                        Button(
                            onClick = { scope.launch { sendEmergencyAlert() } },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            enabled = !isSendingAlert
                        ) {
                            if (isSendingAlert) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            else Text("CONFIRM ALERT", fontWeight = FontWeight.Black)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showSOSDialog = false }, enabled = !isSendingAlert) {
                            Text("CANCEL", color = Color.Gray)
                        }
                    }
                )
            }
        } else {

            // Settings / System View
            if (isVerificationOpen) {
                IdentityVerificationScreen(
                    profile = profile,
                    isDark = forceDarkMode(themeMode),
                    onBack = { isVerificationOpen = false },
                    onVerificationSubmitted = {
                        isVerificationOpen = false
                        android.widget.Toast.makeText(context, "Verification Submitted", android.widget.Toast.LENGTH_SHORT).show()
                        onComplete(profile) // Refresh profile
                    }
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize()
                        .background(if (forceDarkMode(themeMode)) Color(0xFF000000) else Color.White)
                        .statusBarsPadding()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { isSettingsOpen = false }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = if (forceDarkMode(themeMode)) Color.White else PureBlack)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SYSTEM SETTINGS", fontSize = 18.sp, fontWeight = FontWeight.Black, color = if (forceDarkMode(themeMode)) Color.White else PureBlack)
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // --- DESIGN OPTIONS ---
                    Text("INTERFACE COMMAND", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.Gray, letterSpacing = 2.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    DesignRow(
                        icon = Icons.Outlined.Layers,
                        label = "Navigator Mode",
                        current = navMode,
                        options = listOf("Logo", "Direct"),
                        onChanged = { onUpdateDesign(it, themeMode) },
                        isDark = forceDarkMode(themeMode)
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))

                    Text("LIVE PREVIEW", fontSize = 10.sp, fontWeight = FontWeight.Black, color = SageGreen, letterSpacing = 2.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (forceDarkMode(themeMode)) Color.Black else Color(0xFFF2F2F7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.wrapContentSize()) {
                            FloatingLogoNav(
                                currentSelection = 4,
                                isDirectMode = navMode == "Direct",
                                isDark = forceDarkMode(themeMode),
                                onNavigate = {}
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    
                    DesignRow(
                        icon = Icons.Outlined.SettingsBrightness,
                        label = "Appearance",
                        current = themeMode,
                        options = listOf("System", "Light", "Dark"),
                        onChanged = { onUpdateDesign(navMode, it) },
                        isDark = forceDarkMode(themeMode)
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    // --- SECURITY & ACCOUNT ---
                    Text("SECURITY CORRIDOR", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.Gray, letterSpacing = 2.sp)
                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { isVerificationOpen = true },
                        colors = ButtonDefaults.buttonColors(containerColor = if (profile.verification_status == "verified") SageGreen else Color.DarkGray),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Icon(
                            if (profile.verification_status == "verified") Icons.Default.VerifiedUser else Icons.Default.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            when (profile.verification_status) {
                                "verified" -> "IDENTITY VERIFIED"
                                "pending" -> "VERIFICATION PENDING"
                                else -> "SUBMIT IDENTITY VERIFICATION"
                            },
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { /* SOS Logic */ },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Icon(Icons.Default.PriorityHigh, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("TRIGGER SOS ALERT", fontWeight = FontWeight.Black, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = if (forceDarkMode(themeMode)) Color(0xFF0A0A0A) else Color(0xFFF2F2F7)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text("Deauthorize Session", fontWeight = FontWeight.Bold, color = if (forceDarkMode(themeMode)) Color.White else Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileTabItem(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    Column(modifier = Modifier.clickable { onClick() }, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
            color = if (selected) color else Color.Gray,
            letterSpacing = 1.sp
        )
        if (selected) {
            Box(modifier = Modifier.padding(top = 4.dp).size(4.dp).background(SageGreen, CircleShape))
        }
    }
}

@Composable
fun forceDarkMode(mode: String): Boolean {
    return when(mode) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemInDarkTheme()
    }
}

@Composable
fun DesignRow(
    icon: ImageVector,
    label: String,
    current: String,
    options: List<String>,
    onChanged: (String) -> Unit,
    isDark: Boolean
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (isDark) SageGreen else Color.Gray)
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else PureBlack)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { opt ->
                val active = current == opt
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(
                            if (active) (if (isDark) SageGreen else PureBlack) else (if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7)),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onChanged(opt) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(opt, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else Color.Gray)
                }
            }
        }
    }
}

@Composable
fun IdentitySetupUI(
    profile: Profile,
    onComplete: (Profile?) -> Unit,
    isDark: Boolean
) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())) {
        Text("Setup Persona", fontSize = 32.sp, fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack)
        Spacer(modifier = Modifier.height(32.dp))
        Text("ID Verification: ${profile.student_number}", fontWeight = FontWeight.Bold, color = SageGreen)
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = { onComplete(profile) },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
        ) {
            Text("Save Identification", fontWeight = FontWeight.Black, color = Color.White)
        }
    }
}
