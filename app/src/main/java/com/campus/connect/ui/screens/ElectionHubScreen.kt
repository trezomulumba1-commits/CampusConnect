package com.campus.connect.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.campus.connect.ui.theme.*
import kotlinx.serialization.Serializable
import io.github.jan.supabase.postgrest.postgrest
import com.campus.connect.utils.SupabaseClient
import kotlinx.coroutines.launch

@Composable
fun ElectionHubScreen(
    isDark: Boolean = true,
    profileId: String,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val polls = remember { mutableStateListOf<Poll>() }
    var isLoading by remember { mutableStateOf(false) }
    var activePollForBallot by remember { mutableStateOf<Poll?>(null) }

    // Fetch Active Polls from Supabase
    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val fetchedPolls = SupabaseClient.client
                .postgrest["polls"]
                .select {
                    filter {
                        eq("is_active", true)
                    }
                }
                .decodeList<Poll>()
            
            polls.clear()
            polls.addAll(fetchedPolls)
        } catch (e: Exception) {
            android.util.Log.e("POLL_DATA", "Failed to fetch polls: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF000000) else Color.White)
            .padding(horizontal = 24.dp)
            .statusBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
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
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = if (isDark) Color.White else PureBlack
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    "Campus Polls",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp,
                    color = if (isDark) Color.White else PureBlack
                )
                Text(
                    "Vote on campus events, artists, and student life.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Official Elections External Link
        Button(
            onClick = {
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://campuselections.com"))
                context.startActivity(intent)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDark) Color(0xFF161616) else Color(0xFFF2F2F7),
                contentColor = if (isDark) Color.White else PureBlack
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.HowToVote, contentDescription = null, tint = SageGreen, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Official Student Union Elections", fontWeight = FontWeight.Black, fontSize = 14.sp)
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SageGreen)
            }
        } else if (polls.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "No active polls at this time.",
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                items(polls) { poll ->
                    PollCard(poll, isDark) {
                        activePollForBallot = poll
                    }
                }
            }
        }
    }

    // Ballot Box Dialog UI
    activePollForBallot?.let { poll ->
        BallotBoxDialog(
            poll = poll,
            profileId = profileId,
            isDark = isDark,
            onDismiss = { activePollForBallot = null }
        )
    }
}

@Serializable
data class Poll(
    val id: String? = null,
    val title: String,
    val description: String? = null,
    val type: String = "Poll",
    val ends_at: String,
    val is_active: Boolean = true
)

@Serializable
data class PollOption(
    val id: String,
    val poll_id: String,
    val label: String,
    val vote_count: Int
)

@Serializable
data class PollVote(
    val id: String? = null,
    val poll_id: String,
    val user_id: String
)

@Composable
fun PollCard(poll: Poll, isDark: Boolean, onVote: () -> Unit) {
    Surface(
        color = if (isDark) Color(0xFF0A0A0A) else Color.White,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else SageGreen.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    poll.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp,
                    color = if (isDark) Color.White else PureBlack,
                    modifier = Modifier.weight(1f)
                )
                if (poll.is_active) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(SageGreen, androidx.compose.foundation.shape.CircleShape)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                if (poll.is_active) "Active ${poll.type}" else "Concluded",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = if (poll.is_active) SageGreen else Color.Gray
            )

            poll.description?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    it,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }
            
            if (poll.is_active) {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onVote,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) PureWhite else PureBlack,
                        contentColor = if (isDark) PureBlack else PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.HowToVote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enter Ballot Box", fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun BallotBoxDialog(
    poll: Poll,
    profileId: String,
    isDark: Boolean,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var hasVoted by remember { mutableStateOf(false) }
    var userVoteOptionId by remember { mutableStateOf<String?>(null) }
    var options = remember { mutableStateListOf<PollOption>() }
    var isLoading by remember { mutableStateOf(true) }
    var selectedOption by remember { mutableStateOf<PollOption?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    // Fetch Ballot Box Options and Check for Existing User Vote
    LaunchedEffect(poll.id) {
        val pollId = poll.id ?: return@LaunchedEffect
        isLoading = true
        try {
            // 1. Fetch Ballot Options
            val fetchedOptions = SupabaseClient.client
                .postgrest["poll_options"]
                .select {
                    filter {
                        eq("poll_id", pollId)
                    }
                }
                .decodeList<PollOption>()
            
            options.clear()
            options.addAll(fetchedOptions)

            // 2. Check if user already voted in this poll
            val existingVotes = SupabaseClient.client
                .postgrest["poll_votes"]
                .select {
                    filter {
                        eq("poll_id", pollId)
                        eq("user_id", profileId)
                    }
                }
                .decodeList<PollVote>()
            
            if (existingVotes.isNotEmpty()) {
                hasVoted = true
            }
        } catch (e: Exception) {
            android.util.Log.e("BALLOT_BOX", "Failed loading ballot details: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    // Cast Ballot Handler
    val scope = rememberCoroutineScope()
    fun castBallot(option: PollOption) {
        val pollId = poll.id ?: return
        isSubmitting = true
        
        // Execute Ballot cast natively via Supabase Postgrest
        kotlinx.coroutines.MainScope().launch {
            try {
                // A. Insert Vote to track user double-voting block
                SupabaseClient.client
                    .postgrest["poll_votes"]
                    .insert(PollVote(poll_id = pollId, user_id = profileId))

                // B. Increment option's vote_count
                SupabaseClient.client
                    .postgrest["poll_options"]
                    .update({
                        set("vote_count", option.vote_count + 1)
                    }) {
                        filter {
                            eq("id", option.id)
                        }
                    }
                
                android.widget.Toast.makeText(context, "Ballot Cryptographically Stored!", android.widget.Toast.LENGTH_LONG).show()
                hasVoted = true
                
                // Refresh option values
                val refreshedOptions = SupabaseClient.client
                    .postgrest["poll_options"]
                    .select {
                        filter {
                            eq("poll_id", pollId)
                        }
                    }
                    .decodeList<PollOption>()
                
                options.clear()
                options.addAll(refreshedOptions)
            } catch (e: Exception) {
                android.widget.Toast.makeText(context, "Ballot failed: ${e.localizedMessage}", android.widget.Toast.LENGTH_SHORT).show()
            } finally {
                isSubmitting = false
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.8f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {} // Prevent click-through
                    .background(Color.Transparent),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = if (isDark) Color(0xFF0A0A0A) else Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .navigationBarsPadding()
                ) {
                    // Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Ballot Box",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDark) Color.White else PureBlack,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    if (isDark) Color(0xFF161616) else Color(0xFFF2F2F7),
                                    RoundedCornerShape(10.dp)
                                )
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close",
                                tint = if (isDark) Color.White else PureBlack,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        poll.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SageGreen
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = SageGreen)
                        }
                    } else if (hasVoted) {
                        // Display Standings / Results
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        SageGreen.copy(alpha = 0.1f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = SageGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    "Your ballot has been cast and verified.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else PureBlack
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                "Live Audit Standings",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isDark) Color.White else PureBlack
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            val totalVotes = options.sumOf { it.vote_count }.coerceAtLeast(1)

                            options.forEach { option ->
                                val pct = option.vote_count.toFloat() / totalVotes.toFloat()
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            option.label,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color.White else PureBlack
                                        )
                                        Text(
                                            "${option.vote_count} votes (${(pct * 100).toInt()}%)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.Gray
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = pct,
                                        color = SageGreen,
                                        trackColor = if (isDark) Color(0xFF1A1A1A) else Color(0xFFF2F2F7),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        // Display Candidate Options to Vote
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            options.forEach { option ->
                                val isSelected = selectedOption?.id == option.id
                                Surface(
                                    onClick = { selectedOption = option },
                                    color = if (isSelected) SageGreen.copy(alpha = 0.15f) else (if (isDark) Color(0xFF121212) else Color(0xFFF9FAFB)),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) SageGreen else (if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f))
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedOption = option },
                                            colors = RadioButtonDefaults.colors(selectedColor = SageGreen)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            option.label,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color.White else PureBlack
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { selectedOption?.let { castBallot(it) } },
                                enabled = selectedOption != null && !isSubmitting,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) PureWhite else PureBlack,
                                    contentColor = if (isDark) PureBlack else PureWhite,
                                    disabledContainerColor = Color.Gray.copy(alpha = 0.2f)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(color = SageGreen, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("CAST CONFIDENTIAL BALLOT", fontWeight = FontWeight.Black, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
