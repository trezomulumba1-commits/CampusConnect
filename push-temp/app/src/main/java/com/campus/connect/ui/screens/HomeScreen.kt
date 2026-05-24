package com.campus.connect.ui.screens

import androidx.compose.ui.graphics.toArgb
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.campus.connect.R
import io.github.jan.supabase.postgrest.postgrest
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import kotlinx.coroutines.launch

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.animation.core.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import com.campus.connect.models.Announcement
import com.campus.connect.models.Event
import com.campus.connect.models.Profile
import com.campus.connect.ui.components.*
import com.campus.connect.ui.theme.*
import android.location.Location
import com.google.android.gms.location.LocationServices
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    profile: Profile,
    onNavigateToProfile: () -> Unit,
    savedEvents: Set<String> = emptySet(),
    onToggleSave: (com.campus.connect.models.Event) -> Unit = {},
    isDark: Boolean = false,
    onOverlayActive: (Boolean) -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToElectionHub: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var isLoading by remember { mutableStateOf(false) }
    
    val announcements = remember { mutableStateListOf<Announcement>() }
    val events = remember { mutableStateListOf<Event>() }
    val activePolls = remember { mutableStateListOf<com.campus.connect.ui.screens.Poll>() }
    
    var previewItem by remember { mutableStateOf<Pair<Any, String>?>(null) }
    var fullImageItem by remember { mutableStateOf<String?>(null) }
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val postRepository = remember { com.campus.connect.data.PostRepository() }


    LaunchedEffect(previewItem) {
        onOverlayActive(previewItem != null)
    }

    // Fetch Data from Repository
    fun refreshData() {
        scope.launch {
            isLoading = true
            try {
                val feed = postRepository.getHybridFeed(profile)
                announcements.clear()
                events.clear()
                
                feed.forEach { item ->
                    when(item) {
                        is Announcement -> announcements.add(item)
                        is Event -> events.add(item)
                    }
                }

                // Polls fetch (Separate as it's not in PostRepository yet)
                val fetchedPolls = com.campus.connect.utils.SupabaseClient.client
                    .postgrest["polls"]
                    .select {
                        filter { eq("is_active", true) }
                    }
                    .decodeList<com.campus.connect.ui.screens.Poll>()
                activePolls.clear()
                activePolls.addAll(fetchedPolls)

            } catch (e: Exception) {
                android.util.Log.e("HOME_DATA", "Failed to fetch: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshData()
    }


    var showSOSDialog by remember { mutableStateOf(false) }
    var isSendingAlert by remember { mutableStateOf(false) }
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

    val headerHeight = 220.dp
    val headerHeightPx = with(LocalDensity.current) { headerHeight.toPx() }
    var headerOffsetHeightPx by remember { mutableStateOf(0f) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                val newOffset = headerOffsetHeightPx + delta
                headerOffsetHeightPx = newOffset.coerceIn(-headerHeightPx, 0f)
                return Offset.Zero
            }
        }
    }

    val filteredItems = remember(selectedCategory, announcements.size, events.size, activePolls.size) {
        val combined = announcements.map { it to "Announcement" } + 
                       events.map { it to "Event" } + 
                       activePolls.map { it to "Election" }
        if (selectedCategory == "All") combined else combined.filter { it.second == selectedCategory }
    }

    val lazyListState = androidx.compose.foundation.lazy.rememberLazyListState()

    Box(modifier = Modifier.fillMaxSize().nestedScroll(nestedScrollConnection).background(MaterialTheme.colorScheme.background)) {
        // Main Feed
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = headerHeight + 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SageGreen)
                    }
                }
            } else if (filteredItems.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 100.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("All quiet on the network.", fontWeight = FontWeight.Bold, color = Color.Gray)
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { refreshData() },
                                colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
                            ) {
                                Text("Retry Synchronize", fontWeight = FontWeight.Black)
                            }
                        }
                    }

                }
            } else {
                items(filteredItems) { item ->
                    SystemFeedCard(
                        item = item,
                        isDark = isDark,
                        isSaved = if (item.first is Event) savedEvents.contains((item.first as Event).id) else false,
                        onLongPress = { 
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            previewItem = item 
                        },
                        onImageLongPress = { url ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            fullImageItem = url
                        },
                        onToggleSave = { 
                            if (item.first is Event) onToggleSave(item.first as Event)
                        },
                        onAddToCalendar = { event ->
                            val intent = Intent(Intent.ACTION_INSERT)
                                .setData(CalendarContract.Events.CONTENT_URI)
                                .putExtra(CalendarContract.Events.TITLE, event.title)
                                .putExtra(CalendarContract.Events.DESCRIPTION, event.description)
                                .putExtra(CalendarContract.Events.EVENT_LOCATION, event.location)
                                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, System.currentTimeMillis())
                                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, System.currentTimeMillis() + 3600000)
                            context.startActivity(intent)
                        },
                        onNavigateToElectionHub = onNavigateToElectionHub
                    )
                }
            }
        }

        // Floating Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(x = 0, y = headerOffsetHeightPx.toInt()) }
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight)
                    .graphicsLayer { alpha = 1f + (headerOffsetHeightPx / headerHeightPx) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.Black, fontFamily = FontFamily.Default, color = if (isDark) Color.White else PureBlack)) {
                                    append("campus")
                                }
                                withStyle(SpanStyle(fontWeight = FontWeight.Light, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, color = if (isDark) Color.White else PureBlack)) {
                                    append("connect")
                                }
                            },
                            fontSize = 32.sp,
                            letterSpacing = (-1.5).sp
                        )

                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onNavigateToNotifications,
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(if (isDark) Color(0xFF0A0A0A) else SurfaceLight)
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = if (isDark) Color.White else PureBlack, modifier = Modifier.size(20.dp))
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))

                        IconButton(
                            onClick = onNavigateToProfile,
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(if (isDark) Color(0xFF0A0A0A) else SurfaceLight)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = if (isDark) Color.White else PureBlack, modifier = Modifier.size(20.dp))
                        }
                    }

                }

                // Stories/Hubs
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { StoryCircle("Your Campus", Icons.Default.Add, true, isDark) }
                    items(listOf("TechSoc", "Drama", "Rugby", "ArtHub", "Chess")) { hub ->
                        StoryCircle(hub, isDark = isDark)
                    }
                }

                // Category Tabs
                CategoryFilterSystem(
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    isDark = isDark
                )
                Divider(color = Color.Gray.copy(alpha = 0.1f))
            }
        }

        // Overlays (Preview/Full Image)
        if (previewItem != null) {
            GhostPreviewOverlay(previewItem!!, isDark) { previewItem = null }
        }
        
        if (fullImageItem != null) {
            FullImageOverlay(fullImageItem!!, isDark) { fullImageItem = null }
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
    }
}

@Composable
fun StoryCircle(label: String, icon: ImageVector? = null, isMyStory: Boolean = false, isDark: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF0A0A0A) else SurfaceLight)
                .border(2.dp, if (isMyStory) SageGreen else Color.Gray.copy(alpha = 0.3f), CircleShape)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = if (isMyStory) SageGreen else Color.Gray)
            } else {
                Text(label.take(1).uppercase(), fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else PureBlack)
    }
}

@Composable
fun CategoryFilterSystem(selectedCategory: String, onCategorySelected: (String) -> Unit, isDark: Boolean) {
    val categories = listOf("All", "Announcement", "Event", "Election")
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(categories) { category ->
            val selected = selectedCategory == category
            Column(
                modifier = Modifier.clickable { onCategorySelected(category) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    category,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                    color = if (selected) (if (isDark) Color.White else PureBlack) else Color.Gray
                )
                if (selected) {
                    Box(modifier = Modifier.padding(top = 4.dp).size(4.dp).background(SageGreen, CircleShape))
                }
            }
        }
    }
}

@Composable
fun SystemFeedCard(
    item: Pair<Any, String>,
    isDark: Boolean,
    isSaved: Boolean,
    onLongPress: () -> Unit,
    onImageLongPress: (String) -> Unit,
    onToggleSave: () -> Unit,
    onAddToCalendar: (Event) -> Unit,
    onNavigateToElectionHub: () -> Unit
) {
    val context = LocalContext.current
    val (data, itemType) = item

    
    val haptic = LocalHapticFeedback.current
    val bgColor = if (isDark) Color(0xFF0A0A0A) else Color.White
    val borderColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = { onLongPress() })
            },
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isDark) 0.dp else 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // --- HEADER (Matching Branch Style) ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Avatar with Cavendish Gradient
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(CavendishBlue, CavendishBlueDark))),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = when(data) {
                        is Announcement -> data.source?.take(1)?.uppercase() ?: "A"
                        is Event -> data.organizer?.take(1)?.uppercase() ?: "E"
                        else -> "C"
                    }

                    Text(initials, color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    val author = when(data) {
                        is Announcement -> data.source ?: "Campus Announcement"
                        is Event -> data.organizer ?: "Campus Event"
                        else -> "Campus User"
                    }
                    Text(
                        author, 
                        fontSize = 14.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = if (isDark) Color.White else PureBlack
                    )
                    Text(
                        "Just now • Main Campus", 
                        fontSize = 11.sp, 
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Type Badge (Matching Branch/Premium Aesthetic)
                val badgeColor = when(data) {
                    is Announcement -> CavendishBlue
                    is Event -> SageGreen
                    else -> if (isDark) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.2f)
                }
                
                Box(
                    modifier = Modifier
                        .background(badgeColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        itemType.uppercase(), 
                        fontSize = 9.sp, 
                        fontWeight = FontWeight.Black, 
                        color = badgeColor,
                        letterSpacing = 0.5.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            
            // --- CONTENT ---
            val title = when(data) {
                is Announcement -> data.title
                is Event -> data.title
                is com.campus.connect.ui.screens.Poll -> data.title
                else -> "Unknown"
            }
            val desc = when(data) {
                is Announcement -> data.message
                is Event -> data.description
                is com.campus.connect.ui.screens.Poll -> data.description ?: "Active Ballot"
                else -> ""
            }
            
            Text(
                title, 
                fontSize = 20.sp, 
                fontWeight = FontWeight.ExtraBold, 
                color = if (isDark) Color.White else PureBlack, 
                lineHeight = 24.sp
            )
            
            if (desc.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    desc, 
                    fontSize = 14.sp, 
                    color = if (isDark) Color.White.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.7f), 
                    lineHeight = 20.sp,
                    maxLines = 3,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            
            // Media
            val imageUrl = when(data) {
                is Announcement -> data.image_url
                is Event -> data.image_url
                else -> null
            }
            
            if (imageUrl != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(onLongPress = { onImageLongPress(imageUrl) })
                        },
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else if (data !is com.campus.connect.ui.screens.Poll) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.AddPhotoAlternate, 
                        contentDescription = "Photo Space", 
                        modifier = Modifier.size(32.dp), 
                        tint = Color.Gray.copy(alpha = 0.5f)
                    )
                }
            }

            // Event Metadata
            if (data is Event) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = CavendishBlue)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(data.location, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CavendishBlue)
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${data.date} • ${data.time}", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = borderColor)
            Spacer(modifier = Modifier.height(12.dp))

            // --- ACTIONS (Save, Calendar, Location, Share) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val isEvent = data is Event
                
                // Save Button
                ActionButton(
                    icon = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    label = if (isSaved) "Saved" else "Save",
                    isActive = isSaved,
                    activeColor = SageGreen,
                    isDark = isDark,
                    onClick = onToggleSave,
                    modifier = Modifier.weight(1f)
                )

                if (isEvent) {
                    // Calendar Button
                    ActionButton(
                        icon = Icons.Outlined.CalendarToday,
                        label = "Cal",
                        isActive = false,
                        isDark = isDark,
                        onClick = { onAddToCalendar(data as Event) },
                        modifier = Modifier.weight(0.8f)
                    )
                    
                    // Location Button (Map)
                    ActionButton(
                        icon = Icons.Outlined.Map,
                        label = "Map",
                        isActive = false,
                        isDark = isDark,
                        onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("geo:0,0?q=${android.net.Uri.encode((data as Event).location)}"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(0.8f)
                    )
                }
                
                // Share Button
                ActionButton(
                    icon = Icons.Outlined.Share,
                    label = "Share",
                    isActive = false,
                    isDark = isDark,
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            this.type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Check out this $itemType on CampusConnect: $title\n\n$desc")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Post"))
                    },
                    modifier = Modifier.weight(0.8f)
                )
            }
            
            if (data is com.campus.connect.ui.screens.Poll) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onNavigateToElectionHub,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CavendishBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("VOTE NOW", fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color = CavendishBlue,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) activeColor.copy(alpha = 0.1f) else Color.Transparent,
        border = if (!isActive) BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f)) else null
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(16.dp),
                tint = if (isActive) activeColor else (if (isDark) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.6f))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = if (isActive) activeColor else (if (isDark) Color.White.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.7f)),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}


@Composable
fun GhostPreviewOverlay(item: Pair<Any, String>, isDark: Boolean, onClose: () -> Unit) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onClose,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val (data, type) = item
        // Invert background based on dark mode: White in dark mode, PureBlack in light mode
        val bgColor = if (isDark) Color.White else PureBlack
        val textColor = if (isDark) PureBlack else Color.White

        val dialogWindow = (androidx.compose.ui.platform.LocalView.current.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
        androidx.compose.runtime.SideEffect {
            dialogWindow?.let { win ->
                win.setFlags(android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
                win.statusBarColor = android.graphics.Color.TRANSPARENT
                win.navigationBarColor = android.graphics.Color.TRANSPARENT
            }
        }
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .clickable { onClose() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 48.dp) // Fill the notch but keep inner padding
                    .verticalScroll(rememberScrollState())
            ) {
            // Close bar
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(type.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Black, color = SageGreen, letterSpacing = 2.sp)
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(24.dp), tint = SageGreen)
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Title
            val title = when(data) {
                is Announcement -> data.title
                is Event -> data.title
                is com.campus.connect.ui.screens.Poll -> data.title
                else -> "Unknown"
            }
            Text(title, fontSize = 38.sp, fontWeight = FontWeight.Black, color = textColor, lineHeight = 42.sp, letterSpacing = (-1.5).sp)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Description
            val desc = when(data) {
                is Announcement -> data.message
                is Event -> data.description
                is com.campus.connect.ui.screens.Poll -> data.description ?: "Ballot is live."
                else -> ""
            }
            Text(desc, fontSize = 16.sp, color = textColor.copy(alpha = 0.7f), lineHeight = 24.sp)
            
            // Event-specific details
            if (data is Event) {
                Spacer(modifier = Modifier.height(32.dp))
                HorizontalDivider(color = textColor.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = SageGreen)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(data.location, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccessTime, contentDescription = null, tint = textColor.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("${data.date} at ${data.time}", fontSize = 16.sp, color = textColor.copy(alpha = 0.8f))
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Poll-specific details
            if (data is com.campus.connect.ui.screens.Poll) {
                Spacer(modifier = Modifier.height(32.dp))
                HorizontalDivider(color = textColor.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.HowToVote, contentDescription = null, tint = SageGreen)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Ends: ${data.ends_at}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                }
            }
            }
        }
    }
}

@Composable
fun FullImageOverlay(url: String, isDark: Boolean, onClose: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black).clickable { onClose() }.zIndex(1001f), contentAlignment = Alignment.Center) {
        Text("IMAGE PREVIEW", color = Color.White)
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd).padding(24.dp).statusBarsPadding()) {
            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(28.dp), tint = Color.White)
        }
    }
}

