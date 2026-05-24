package com.campus.connect.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.connect.ui.theme.*
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.realtime
import com.campus.connect.utils.SupabaseClient
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
data class ChatMessage(
    val id: String? = null,
    val conversation_id: String,
    val sender_id: String,
    val content: String,
    val created_at: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationDetailsScreen(
    conversationId: String,
    otherParticipantName: String,
    currentUserId: String,
    isDark: Boolean = true,
    onBack: () -> Unit
) {
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // 1. Initial Fetch
    LaunchedEffect(conversationId) {
        isLoading = true
        try {
            val fetchedMessages = SupabaseClient.client
                .postgrest["messages"]
                .select {
                    filter {
                        eq("conversation_id", conversationId)
                    }
                }
                .decodeList<ChatMessage>()
                .sortedBy { it.created_at }
            
            messages.clear()
            messages.addAll(fetchedMessages)
            
            if (messages.isNotEmpty()) {
                listState.scrollToItem(messages.size - 1)
            }
        } catch (e: Exception) {
            android.util.Log.e("CHAT_DETAILS", "Failed to fetch messages: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    // 2. Real-time Subscription
    LaunchedEffect(conversationId) {
        try {
            val channel = SupabaseClient.client.realtime.channel("public:messages:$conversationId")
            val flow = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
                table = "messages"
            }
            
            scope.launch {
                flow.collect { action ->
                    try {
                        val newMsg = action.decodeRecord<ChatMessage>()
                        if (newMsg.conversation_id == conversationId && newMsg.sender_id != currentUserId) {
                            messages.add(newMsg)
                            scope.launch { listState.animateScrollToItem(messages.size - 1) }
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("CHAT_RT", "Error parsing real-time message: ${e.message}")
                    }
                }
            }
            channel.subscribe()
        } catch (e: Exception) {
            android.util.Log.e("CHAT_RT", "Realtime engine error: ${e.message}")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF000000) else Color.White)
            .statusBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7),
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = if (isDark) Color.White else PureBlack)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(SageGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(otherParticipantName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(otherParticipantName, fontWeight = FontWeight.Black, fontSize = 18.sp, color = if (isDark) Color.White else PureBlack)
                Text("Secure Link Established", fontSize = 11.sp, color = SageGreen, fontWeight = FontWeight.Bold)
            }
        }

        Divider(color = if (isDark) Color(0xFF161616) else Color.LightGray.copy(alpha = 0.5f))

        // Message List
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (isLoading) {
                CircularProgressIndicator(color = SageGreen, modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { msg ->
                        val isMe = msg.sender_id == currentUserId
                        ChatBubble(message = msg, isMe = isMe, isDark = isDark)
                    }
                }
            }
        }

        // Input Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Encrypted message...", fontSize = 14.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = if (isDark) Color(0xFF161616) else Color(0xFFF2F2F7),
                    unfocusedContainerColor = if (isDark) Color(0xFF161616) else Color(0xFFF2F2F7),
                    focusedTextColor = if (isDark) Color.White else PureBlack,
                    unfocusedTextColor = if (isDark) Color.White else PureBlack
                ),
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        val txt = inputText
                        inputText = ""
                        val msg = ChatMessage(conversation_id = conversationId, sender_id = currentUserId, content = txt, created_at = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date()))
                        messages.add(msg)
                        scope.launch { listState.animateScrollToItem(messages.size - 1) }

                        // Transmit to Supabase
                        scope.launch {
                            try {
                                SupabaseClient.client.postgrest["messages"].insert(
                                    ChatMessage(conversation_id = conversationId, sender_id = currentUserId, content = txt)
                                )
                                SupabaseClient.client.postgrest["conversations"].update({
                                    set("last_message", txt)
                                    set("last_message_at", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date()))
                                }) {
                                    filter { eq("id", conversationId) }
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("CHAT_SEND", "Failed to send: ${e.message}")
                            }
                        }
                    }
                },
                modifier = Modifier
                    .size(50.dp)
                    .background(SageGreen, CircleShape),
                enabled = inputText.isNotBlank()
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp).padding(start = 4.dp))
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, isMe: Boolean, isDark: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(
                    color = if (isMe) SageGreen else (if (isDark) Color(0xFF161616) else Color(0xFFF2F2F7)),
                    shape = RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isMe) 20.dp else 4.dp,
                        bottomEnd = if (isMe) 4.dp else 20.dp
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                message.content,
                fontSize = 15.sp,
                color = if (isMe) Color.White else (if (isDark) Color.White else PureBlack),
                fontWeight = FontWeight.Medium
            )
        }
    }
}
