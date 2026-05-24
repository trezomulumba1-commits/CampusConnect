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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.campus.connect.models.Profile
import com.campus.connect.ui.theme.*
import com.campus.connect.utils.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVerificationScreen(isDark: Boolean, onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Market, 1: Users
    val scope = rememberCoroutineScope()
    
    val pendingItems = remember { mutableStateListOf<MarketItem>() }
    val pendingUsers = remember { mutableStateListOf<Profile>() }
    var isLoading by remember { mutableStateOf(false) }

    fun fetchData() {
        isLoading = true
        scope.launch {
            try {
                if (selectedTab == 0) {
                    val items = SupabaseClient.client.postgrest["campustrade_items"]
                        .select { filter { eq("is_approved", false) } }
                        .decodeList<MarketItem>()
                    pendingItems.clear()
                    pendingItems.addAll(items)
                } else {
                    val users = SupabaseClient.client.postgrest["profiles"]
                        .select { filter { eq("verification_status", "pending") } }
                        .decodeList<Profile>()
                    pendingUsers.clear()
                    pendingUsers.addAll(users)
                }
            } catch (e: Exception) {
                android.util.Log.e("ADMIN_FETCH", "Error: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(selectedTab) {
        fetchData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("VERIFICATION CENTER", fontWeight = FontWeight.Black, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isDark) PureBlack else Color.White,
                    titleContentColor = if (isDark) Color.White else PureBlack
                )
            )
        },
        containerColor = if (isDark) PureBlack else Color.White
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7),
                contentColor = SageGreen
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("CAMPUSTRADE", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Text("USER IDENTITY", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SageGreen)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (selectedTab == 0) {
                        items(pendingItems) { item ->
                            VerificationItemCard(item, isDark) { approved ->
                                scope.launch {
                                    SupabaseClient.client.postgrest["campustrade_items"]
                                        .update({ set("is_approved", approved) }) { filter { eq("id", item.id!!) } }
                                    fetchData()
                                }
                            }
                        }
                    } else {
                        items(pendingUsers) { user ->
                            VerificationUserCard(user, isDark) { approved ->
                                scope.launch {
                                    SupabaseClient.client.postgrest["profiles"]
                                        .update({ 
                                            set("verification_status", if (approved) "approved" else "rejected")
                                            set("is_verified_seller", approved)
                                        }) { filter { eq("id", user.id) } }
                                    fetchData()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VerificationItemCard(item: MarketItem, isDark: Boolean, onAction: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = item.image_url,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(item.title, fontWeight = FontWeight.Black, fontSize = 16.sp, color = if (isDark) Color.White else PureBlack)
                    if (!item.brand.isNullOrEmpty() || !item.model.isNullOrEmpty()) {
                        Text("${item.brand ?: ""} ${item.model ?: ""}".trim(), fontSize = 11.sp, color = SageGreen, fontWeight = FontWeight.Bold)
                    }
                    Text("K${item.price.toInt()}", color = SageGreen, fontWeight = FontWeight.Bold)
                    Text(item.description ?: "No description", fontSize = 12.sp, color = Color.Gray, maxLines = 2)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onAction(false) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f), contentColor = Color.Red),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("REJECT", fontWeight = FontWeight.Bold) }
                
                Button(
                    onClick = { onAction(true) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("APPROVE", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun VerificationUserCard(user: Profile, isDark: Boolean, onAction: (Boolean) -> Unit) {
    var showDocs by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(SageGreen.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                    Text(user.initials, color = SageGreen, fontWeight = FontWeight.Black)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(user.full_name, fontWeight = FontWeight.Black, fontSize = 16.sp, color = if (isDark) Color.White else PureBlack)
                    Text(user.student_number, fontSize = 12.sp, color = Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (showDocs) {
                Row(modifier = Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsyncImage(model = user.id_card_url, contentDescription = "ID Card", modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                    AsyncImage(model = user.nrc_url, contentDescription = "NRC", modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                }
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                TextButton(onClick = { showDocs = true }) {
                    Text("VIEW DOCUMENTS", color = SageGreen, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onAction(false) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f), contentColor = Color.Red),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("REJECT", fontWeight = FontWeight.Bold) }
                
                Button(
                    onClick = { onAction(true) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("VERIFY USER", fontWeight = FontWeight.Bold) }
            }
        }
    }
}
