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
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.connect.ui.theme.*
import kotlinx.serialization.Serializable
import io.github.jan.supabase.postgrest.postgrest
import com.campus.connect.utils.SupabaseClient
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    currentUserId: String,
    isDark: Boolean = false,
    onNavigateToDetails: (String, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val context = androidx.compose.ui.platform.LocalContext.current
    val conversations = remember { mutableStateListOf<ChatPreview>() }
    var isLoading by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    var showNewChatDialog by remember { mutableStateOf(false) }
    val allProfiles = remember { mutableStateListOf<SupabaseProfile>() }
    var isFetchingProfiles by remember { mutableStateOf(false) }

    // Fetch Conversations from Supabase
    LaunchedEffect(currentUserId) {
        isLoading = true
        try {
            // 1. Fetch conversations participant1_id == currentUserId OR participant2_id == currentUserId
            val fetched = SupabaseClient.client
                .postgrest["conversations"]
                .select {
                    filter {
                        or {
                            eq("participant1_id", currentUserId)
                            eq("participant2_id", currentUserId)
                        }
                    }
                }
                .decodeList<SupabaseConversation>()
            
            // 2. Fetch all profiles to resolve participant names
            val profiles = SupabaseClient.client
                .postgrest["profiles"]
                .select()
                .decodeList<SupabaseProfile>()
                .associateBy { it.id }

            conversations.clear()
            conversations.addAll(fetched.map { c ->
                val otherParticipantId = if (c.participant1_id == currentUserId) c.participant2_id else c.participant1_id
                val otherProfile = profiles[otherParticipantId]
                ChatPreview(
                    id = c.id ?: "",
                    name = otherProfile?.full_name ?: "Anonymous Student",
                    lastMsg = c.last_message ?: "No messages yet.",
                    time = "Active",
                    unread = false
                )
            })
        } catch (e: Exception) {
            android.util.Log.e("CHAT_DATA", "Failed to fetch chats: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    val filteredChats = conversations.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isDark) Color(0xFF000000) else Color.White)
                .statusBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp)) {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Black, fontFamily = FontFamily.Default, color = if (isDark) Color.White else PureBlack)) {
                            append("campus")
                        }
                        withStyle(SpanStyle(fontWeight = FontWeight.Light, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, color = if (isDark) Color.White else PureBlack)) {
                            append("talk")
                        }
                    },
                    fontSize = 32.sp,
                    letterSpacing = (-1.8).sp
                )
                Text("Identity to identity.", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Search in Chats
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(if (isDark) Color(0xFF0A0A0A) else SurfaceLight, RoundedCornerShape(26.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    androidx.compose.foundation.text.BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(color = if (isDark) Color.White else PureBlack, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) Text("Search transmissions...", color = Color.Gray, fontSize = 14.sp)
                            innerTextField()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SageGreen)
                }
            } else if (filteredChats.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (searchQuery.isEmpty()) "No active transmissions." else "No conversations found.", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    items(filteredChats) { chat ->
                        ChatItem(chat, isDark) {
                            onNavigateToDetails(chat.id, chat.name)
                        }
                    }
                }
            }
        }

        // Floating Action Button to start a new chat
        FloatingActionButton(
            onClick = {
                showNewChatDialog = true
                scope.launch {
                    isFetchingProfiles = true
                    try {
                        val fetched = SupabaseClient.client
                            .postgrest["profiles"]
                            .select()
                            .decodeList<SupabaseProfile>()
                            .filter { it.id != currentUserId }
                        allProfiles.clear()
                        allProfiles.addAll(fetched)
                    } catch (e: Exception) {
                        android.util.Log.e("NEW_CHAT", "Failed to fetch users: ${e.message}")
                    } finally {
                        isFetchingProfiles = false
                    }
                }
            },
            containerColor = SageGreen,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 100.dp)
                .size(56.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Transmission", modifier = Modifier.size(24.dp))
        }

        // High-Fidelity Vantablack New Chat Dialog
        if (showNewChatDialog) {
            AlertDialog(
                onDismissRequest = { showNewChatDialog = false },
                title = { Text("New Transmission", fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack) },
                text = {
                    Box(modifier = Modifier.height(300.dp).fillMaxWidth()) {
                        if (isFetchingProfiles) {
                            CircularProgressIndicator(color = SageGreen, modifier = Modifier.align(Alignment.Center))
                        } else if (allProfiles.isEmpty()) {
                            Text("No other registered students.", color = Color.Gray, modifier = Modifier.align(Alignment.Center))
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(allProfiles) { profile ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                showNewChatDialog = false
                                                val existing = conversations.find { it.name == (profile.full_name ?: "") }
                                                if (existing != null) {
                                                    android.widget.Toast.makeText(context, "Opening secure thread...", android.widget.Toast.LENGTH_SHORT).show()
                                                    onNavigateToDetails(existing.id, existing.name)
                                                } else {
                                                    android.widget.Toast.makeText(context, "Establishing secure channel...", android.widget.Toast.LENGTH_SHORT).show()
                                                    scope.launch {
                                                        try {
                                                            // 1. Double check if conversation already exists in database
                                                            val check = SupabaseClient.client
                                                                .postgrest["conversations"]
                                                                .select {
                                                                    filter {
                                                                        or {
                                                                            and {
                                                                                eq("participant1_id", currentUserId)
                                                                                eq("participant2_id", profile.id)
                                                                            }
                                                                            and {
                                                                                eq("participant1_id", profile.id)
                                                                                eq("participant2_id", currentUserId)
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                                .decodeList<SupabaseConversation>()
                                                            
                                                            val conv = if (check.isNotEmpty()) {
                                                                check.first()
                                                            } else {
                                                                // 2. If not, insert it
                                                                SupabaseClient.client
                                                                    .postgrest["conversations"]
                                                                    .insert(
                                                                        SupabaseConversation(
                                                                            participant1_id = currentUserId,
                                                                            participant2_id = profile.id,
                                                                            last_message = "Transmission opened."
                                                                        )
                                                                    )
                                                                
                                                                // 3. Fetch the newly created record to get the UUID safely
                                                                val secondCheck = SupabaseClient.client
                                                                    .postgrest["conversations"]
                                                                    .select {
                                                                        filter {
                                                                            and {
                                                                                eq("participant1_id", currentUserId)
                                                                                eq("participant2_id", profile.id)
                                                                            }
                                                                        }
                                                                    }
                                                                    .decodeList<SupabaseConversation>()
                                                                secondCheck.firstOrNull()
                                                            }
                                                            
                                                            if (conv != null) {
                                                                android.widget.Toast.makeText(context, "Secure link online!", android.widget.Toast.LENGTH_SHORT).show()
                                                                onNavigateToDetails(conv.id ?: "", profile.full_name ?: "Anonymous Student")
                                                            } else {
                                                                android.widget.Toast.makeText(context, "Error: Secure key could not be synchronized.", android.widget.Toast.LENGTH_LONG).show()
                                                            }
                                                        } catch (e: Exception) {
                                                            android.util.Log.e("NEW_CHAT", "Failed to start: ${e.message}")
                                                            android.widget.Toast.makeText(context, "Link failed: ${e.localizedMessage ?: e.message}", android.widget.Toast.LENGTH_LONG).show()
                                                        }
                                                    }
                                                }
                                            }
                                            .padding(vertical = 12.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(SageGreen, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text((profile.full_name ?: "S").take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(profile.full_name ?: "Anonymous Student", color = if (isDark) Color.White else PureBlack, fontWeight = FontWeight.Bold)
                                    }
                                    HorizontalDivider(color = if (isDark) Color(0xFF161616) else Color.LightGray.copy(alpha = 0.3f))
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showNewChatDialog = false }) {
                        Text("CANCEL", color = SageGreen, fontWeight = FontWeight.Black)
                    }
                },
                containerColor = if (isDark) Color(0xFF0A0A0A) else Color.White,
                shape = RoundedCornerShape(24.dp)
            )
        }
    }
}

@Serializable
data class SupabaseConversation(
    val id: String? = null,
    val participant1_id: String? = null,
    val participant2_id: String? = null,
    val last_message: String? = null,
    val last_message_at: String? = null
)

@Serializable
data class SupabaseProfile(
    val id: String,
    val full_name: String? = null
)

data class ChatPreview(val id: String, val name: String, val lastMsg: String, val time: String, val unread: Boolean)

@Composable
fun ChatItem(chat: ChatPreview, isDark: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .background(if (chat.unread) SageGreen else (if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(chat.name.take(1).uppercase(), fontWeight = FontWeight.Black, fontSize = 20.sp, color = if (chat.unread) Color.White else (if (isDark) Color.White else PureBlack))
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(chat.name, fontSize = 16.sp, fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack)
                Spacer(modifier = Modifier.weight(1f))
                Text(chat.time, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            }
            Text(
                chat.lastMsg, 
                fontSize = 13.sp, 
                fontWeight = if (chat.unread) FontWeight.Bold else FontWeight.Medium, 
                color = if (chat.unread) (if (isDark) Color.White else PureBlack) else Color.Gray,
                maxLines = 1
            )
        }
        
        if (chat.unread) {
            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(8.dp)
                    .background(SageGreen, CircleShape)
            )
        }
    }
}
