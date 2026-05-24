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
import androidx.compose.ui.graphics.vector.ImageVector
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

@Composable
fun SpacesScreen(isDark: Boolean = false) {
    var searchQuery by remember { mutableStateOf("") }
    val context = androidx.compose.ui.platform.LocalContext.current
    val groups = remember { mutableStateListOf<SpaceItem>() }
    val joinedSpaces = remember { mutableStateListOf<String>() }
    var isLoading by remember { mutableStateOf(false) }

    // Fetch Spaces from Supabase
    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val fetchedGroups = com.campus.connect.utils.SupabaseClient.client
                .postgrest["groups"]
                .select()
                .decodeList<SupabaseGroup>()
            
            groups.clear()
            groups.addAll(fetchedGroups.map { g ->
                SpaceItem(
                    name = g.name,
                    stats = g.member_count ?: "0 Members",
                    icon = when(g.category) {
                        "Academic" -> Icons.Default.School
                        "Arts" -> Icons.Default.Face
                        "Gaming" -> Icons.Default.SportsEsports
                        "Recreation" -> Icons.Default.SportsBasketball
                        else -> Icons.Default.Groups
                    },
                    color = Color(android.graphics.Color.parseColor(g.theme_color ?: "#000000"))
                )
            })
        } catch (e: Exception) {
            android.util.Log.e("SPACES_DATA", "Failed to fetch groups: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    val filteredSpaces = groups.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF000000) else Color.White)
            .statusBarsPadding()
    ) {
        // Header
        Column(modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp)) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Black, fontFamily = FontFamily.Default, color = if (isDark) Color.White else PureBlack)) {
                        append("campus")
                    }
                    withStyle(SpanStyle(fontWeight = FontWeight.Thin, fontFamily = FontFamily.SansSerif, fontStyle = FontStyle.Normal, color = if (isDark) Color.White else PureBlack)) {
                        append("spaces")
                    }
                },
                fontSize = 32.sp,
                letterSpacing = (-1.8).sp
            )
            Text("Join the network hubs.", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Search in Spaces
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
                        if (searchQuery.isEmpty()) Text("Search campus hubs...", color = Color.Gray, fontSize = 14.sp)
                        innerTextField()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SageGreen)
            }
        } else if (filteredSpaces.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (searchQuery.isEmpty()) "No hubs available." else "No hubs found for '$searchQuery'", color = Color.Gray, fontWeight = FontWeight.Bold)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredSpaces) { space ->
                    SpaceCard(
                        space = space,
                        isDark = isDark,
                        isJoined = joinedSpaces.contains(space.name),
                        onJoin = {
                            if (joinedSpaces.contains(space.name)) {
                                joinedSpaces.remove(space.name)
                            } else {
                                joinedSpaces.add(space.name)
                                android.widget.Toast.makeText(context, "Joined ${space.name}", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

@kotlinx.serialization.Serializable
data class SupabaseGroup(
    val id: String? = null,
    val name: String,
    val description: String? = null,
    val member_count: String? = null,
    val category: String? = null,
    val theme_color: String? = null
)

data class SpaceItem(val name: String, val stats: String, val icon: ImageVector, val color: Color)

@Composable
fun SpaceCard(space: SpaceItem, isDark: Boolean, isJoined: Boolean, onJoin: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(space.color),
                contentAlignment = Alignment.Center
            ) {
                Icon(space.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(space.name, fontSize = 18.sp, fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack)
                Text(space.stats, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            }

            Button(
                onClick = onJoin,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isJoined) SageGreen else PureBlack
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
            ) {
                Text(if (isJoined) "JOINED" else "JOIN", fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}
