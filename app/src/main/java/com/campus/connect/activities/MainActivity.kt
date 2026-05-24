package com.campus.connect.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import com.campus.connect.data.AuthRepository
import com.campus.connect.ui.screens.*
import com.campus.connect.ui.components.FloatingLogoNav
import kotlinx.coroutines.launch
import com.campus.connect.ui.theme.*
import androidx.compose.animation.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.decodeRecord
import com.campus.connect.models.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (authRepository.getCurrentUser() == null) {
            val intent = Intent(this, AuthActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        // --- SECURITY HANDSHAKE ---
        com.campus.connect.utils.RuntimeMetrics.initialize()

        setContent {
            var navMode by remember { mutableStateOf("Logo") }
            var themeMode by remember { mutableStateOf("System") }

            val isSystemDark = isSystemInDarkTheme()
            val forceDark = when(themeMode) {
                "Dark" -> true
                "Light" -> false
                else -> isSystemDark
            }

            CampusConnectTheme(darkTheme = forceDark) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    var profile by remember { mutableStateOf<com.campus.connect.models.Profile?>(null) }
                    var selectedItem by remember { mutableIntStateOf(0) }
                    val scope = rememberCoroutineScope()
                    var hasError by remember { mutableStateOf(false) }
                    var savedEvents by remember { mutableStateOf(mapOf<String, com.campus.connect.models.Event>()) }

                    LaunchedEffect(Unit) {
                        try {
                            val currentProfile = authRepository.getProfile()
                            if (currentProfile == null) {
                                authRepository.logout()
                                startActivity(Intent(this@MainActivity, AuthActivity::class.java))
                                finish()
                            } else {
                                profile = currentProfile
                            }
                        } catch (e: Exception) {
                            hasError = true
                        }
                    }

                    if (hasError) {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Sync Failed", fontWeight = FontWeight.Black, color = if (forceDark) Color.White else PureBlack)
                                Button(onClick = { hasError = false; scope.launch { profile = authRepository.getProfile() } }) {
                                    Text("Re-synchronize")
                                }
                            }
                        }
                    } else if (profile == null) {
                        Box(modifier = Modifier.fillMaxSize().background(if (forceDark) Color(0xFF000000) else Color.White), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(id = if (forceDark) com.campus.connect.R.drawable.logo_olive else com.campus.connect.R.drawable.logo_black),
                                    contentDescription = null,
                                    modifier = Modifier.size(100.dp)
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(fontWeight = FontWeight.Black, color = if (forceDark) Color.White else PureBlack)) {
                                            append("campus")
                                        }
                                        withStyle(SpanStyle(fontWeight = FontWeight.Light, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, color = if (forceDark) Color.White else PureBlack)) {
                                            append("connect")
                                        }
                                    },
                                    fontSize = 42.sp,
                                    letterSpacing = (-2).sp
                                )
                                Spacer(modifier = Modifier.height(32.dp))
                                CircularProgressIndicator(color = SageGreen, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                            }
                        }
                    } else {
                        MainContent(
                            profile = profile,
                            selectedItem = selectedItem,
                            isDirectNav = navMode == "Direct",
                            navMode = navMode,
                            themeMode = themeMode,
                            forceDark = forceDark,
                            onUpdateDesign = { n, t -> navMode = n; themeMode = t },
                            onNavigate = { selectedItem = it },
                            onLogout = {
                                authRepository.logout()
                                startActivity(Intent(this@MainActivity, AuthActivity::class.java))
                                finish()
                            },
                            onProfileUpdated = { scope.launch { profile = authRepository.getProfile() } },
                            savedEvents = savedEvents,
                            onToggleSave = { event -> 
                                val id = event.id ?: return@MainContent
                                savedEvents = if (savedEvents.containsKey(id)) savedEvents - id else savedEvents + (id to event)
                            }
                        )
                    }
                }
            }
        }
    }
}

sealed class Screen(val index: Int, val label: String) {
    object Home : Screen(0, "Home")
    object Spaces : Screen(1, "Spaces")
    object Trade : Screen(2, "Trade")
    object Talk : Screen(3, "Talk")
    data class ConversationDetails(val conversationId: String, val otherParticipantName: String) : Screen(3, "Talk")
    object Identity : Screen(4, "Identity")
    object Notifications : Screen(5, "Notifications")
    object ElectionHub : Screen(6, "ElectionHub")

    companion object {
        fun fromIndex(index: Int): Screen = when(index) {
            1 -> Spaces
            2 -> Trade
            3 -> Talk
            4 -> Identity
            5 -> Notifications
            6 -> ElectionHub
            else -> Home
        }

        fun fromLabel(label: String): Screen = when(label) {
            "Spaces" -> Spaces
            "Trade" -> Trade
            "Talk" -> Talk
            "Identity" -> Identity
            "ElectionHub" -> ElectionHub
            else -> Home
        }
    }
}

@Composable
fun MainContent(
    profile: com.campus.connect.models.Profile?, 
    selectedItem: Int,
    isDirectNav: Boolean,
    navMode: String,
    themeMode: String,
    forceDark: Boolean,
    onUpdateDesign: (String, String) -> Unit,
    onNavigate: (Int) -> Unit,
    onLogout: () -> Unit,
    onProfileUpdated: () -> Unit,
    savedEvents: Map<String, com.campus.connect.models.Event>,
    onToggleSave: (com.campus.connect.models.Event) -> Unit
) {
    var navigationHistory by remember { mutableStateOf<List<Screen>>(listOf(Screen.Home)) }
    var currentScreen by remember { mutableStateOf(Screen.fromIndex(selectedItem)) }
    var isOverlayActive by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        if (!locationGranted) {
            android.widget.Toast.makeText(context, "Location required for SOS and Events", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    fun showInAppNotification(title: String, message: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("default", "Notifications", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }
        val builder = NotificationCompat.Builder(context, "default")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        manager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    LaunchedEffect(profile?.id) {
        val uid = profile?.id ?: return@LaunchedEffect
        
        try {
            // Listen for Realtime Notifications
            val channel = com.campus.connect.utils.SupabaseClient.client.realtime.channel("public:updates")
            
            val notifFlow = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
                table = "notifications"
            }
            val announceFlow = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
                table = "announcements"
            }
            val eventFlow = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
                table = "events"
            }
            
            scope.launch {
                notifFlow.collect { action ->
                    try {
                        val notif = action.decodeRecord<Notification>()
                        if (notif.user_id == uid) {
                            showInAppNotification(notif.title, notif.content)
                        }
                    } catch (_: Exception) {}
                }
            }

            scope.launch {
                announceFlow.collect { action ->
                    try {
                        val data = action.decodeRecord<com.campus.connect.models.Announcement>()
                        showInAppNotification("New Announcement", data.title)
                    } catch (_: Exception) {}
                }
            }

            scope.launch {
                eventFlow.collect { action ->
                    try {
                        val data = action.decodeRecord<com.campus.connect.models.Event>()
                        showInAppNotification("New Event", data.title)
                    } catch (_: Exception) {}
                }
            }

            channel.subscribe()
        } catch (e: Exception) {
            android.util.Log.e("MAIN_RT", "Realtime engine error: ${e.message}")
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) 
                Manifest.permission.READ_MEDIA_IMAGES 
            else 
                Manifest.permission.READ_EXTERNAL_STORAGE
        ))
    }


    // Handle Back Press for Tab Navigation
    BackHandler(enabled = currentScreen != Screen.Home || navigationHistory.size > 1) {
        if (navigationHistory.size > 1) {
            val previous = navigationHistory[navigationHistory.size - 2]
            navigationHistory = navigationHistory.dropLast(1)
            currentScreen = previous
            onNavigate(previous.index)
        } else {
            currentScreen = Screen.Home
            onNavigate(Screen.Home.index)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            val contentModifier = if (navMode == "Direct") Modifier.padding(bottom = 64.dp) else Modifier
            
            Box(modifier = contentModifier.fillMaxSize()) {
                androidx.compose.animation.AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        if (targetState.index > initialState.index) {
                            androidx.compose.animation.slideInHorizontally { it } + androidx.compose.animation.fadeIn() togetherWith
                            androidx.compose.animation.slideOutHorizontally { -it } + androidx.compose.animation.fadeOut()
                        } else {
                            androidx.compose.animation.slideInHorizontally { -it } + androidx.compose.animation.fadeIn() togetherWith
                            androidx.compose.animation.slideOutHorizontally { it } + androidx.compose.animation.fadeOut()
                        }.using(
                            androidx.compose.animation.SizeTransform(clip = false)
                        )
                    },
                    label = "screenTransition"
                ) { screen ->
                    when (screen) {
                        is Screen.Home -> HomeScreen(
                            profile = profile ?: com.campus.connect.models.Profile("", "Guest"),
                            onNavigateToProfile = { 
                                currentScreen = Screen.Identity
                                navigationHistory = (navigationHistory + Screen.Identity).takeLast(10)
                                onNavigate(4) 
                            },
                            savedEvents = savedEvents.keys,
                            onToggleSave = onToggleSave,
                            isDark = forceDark,
                            onOverlayActive = { isOverlayActive = it },
                            onNavigateToNotifications = {
                                currentScreen = Screen.Notifications
                                navigationHistory = (navigationHistory + Screen.Notifications).takeLast(10)
                            },
                            onNavigateToElectionHub = {
                                currentScreen = Screen.ElectionHub
                                navigationHistory = (navigationHistory + Screen.ElectionHub).takeLast(10)
                            }
                        )
                        is Screen.ElectionHub -> ElectionHubScreen(
                            isDark = forceDark,
                            profileId = profile?.id ?: "",
                            onBack = {
                                if (navigationHistory.size > 1) {
                                    val prev = navigationHistory[navigationHistory.size - 2]
                                    navigationHistory = navigationHistory.dropLast(1)
                                    currentScreen = prev
                                    onNavigate(prev.index)
                                } else {
                                    currentScreen = Screen.Home
                                    onNavigate(0)
                                }
                            }
                        )
                        is Screen.Spaces -> SpacesScreen(isDark = forceDark)
                        is Screen.Trade -> CampusTradeScreen(profile = profile, isDark = forceDark)
                        is Screen.Talk -> ChatScreen(
                            currentUserId = profile?.id ?: "",
                            isDark = forceDark,
                            onNavigateToDetails = { conversationId, otherName ->
                                currentScreen = Screen.ConversationDetails(conversationId, otherName)
                                navigationHistory = (navigationHistory + Screen.ConversationDetails(conversationId, otherName)).takeLast(10)
                            }
                        )
                        is Screen.ConversationDetails -> ConversationDetailsScreen(
                            conversationId = (currentScreen as Screen.ConversationDetails).conversationId,
                            otherParticipantName = (currentScreen as Screen.ConversationDetails).otherParticipantName,
                            currentUserId = profile?.id ?: "",
                            isDark = forceDark,
                            onBack = {
                                if (navigationHistory.size > 1) {
                                    val prev = navigationHistory[navigationHistory.size - 2]
                                    navigationHistory = navigationHistory.dropLast(1)
                                    currentScreen = prev
                                } else {
                                    currentScreen = Screen.Talk
                                }
                            }
                        )
                        is Screen.Notifications -> NotificationScreen(
                            profileId = profile?.id ?: "",
                            isDark = forceDark,
                            onBack = {
                                if (navigationHistory.size > 1) {
                                    val prev = navigationHistory[navigationHistory.size - 2]
                                    navigationHistory = navigationHistory.dropLast(1)
                                    currentScreen = prev
                                } else {
                                    currentScreen = Screen.Home
                                }
                            }
                        )

                        is Screen.Identity -> ProfileScreen(
                            profile = profile,
                            onLogout = onLogout,
                            onBack = { 
                                if (navigationHistory.size > 1) {
                                    val prev = navigationHistory[navigationHistory.size - 2]
                                    navigationHistory = navigationHistory.dropLast(1)
                                    currentScreen = prev
                                    onNavigate(prev.index)
                                } else {
                                    currentScreen = Screen.Home
                                    onNavigate(0)
                                }
                            },
                            navMode = navMode,
                            themeMode = themeMode,
                            onUpdateDesign = onUpdateDesign,
                            onComplete = { _ -> onProfileUpdated() },
                            savedEvents = savedEvents
                        )
                    }
                }
            }
            
            if (!isOverlayActive) {
                FloatingLogoNav(
                    currentSelection = currentScreen.index,
                    isDirectMode = isDirectNav,
                    isDark = forceDarkMode(themeMode),
                    modifier = Modifier
                        .align(if (isDirectNav) Alignment.BottomCenter else Alignment.BottomEnd)
                        .navigationBarsPadding() // This is critical for phones with bottom bars
                        .padding(bottom = if (isDirectNav) 16.dp else 24.dp), // Adjust internal spacing
                    onNavigate = { label ->
                        val nextScreen = Screen.fromLabel(label)
                        if (nextScreen != currentScreen) {
                            navigationHistory = (navigationHistory + nextScreen).takeLast(10)
                            currentScreen = nextScreen
                            onNavigate(nextScreen.index)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun forceDarkMode(themeMode: String): Boolean {
    val isSystemDark = isSystemInDarkTheme()
    return when(themeMode) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemDark
    }
}
