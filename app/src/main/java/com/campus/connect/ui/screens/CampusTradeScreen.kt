package com.campus.connect.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape



import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.foundation.lazy.items

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.connect.ui.theme.*
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import coil.compose.AsyncImage
import androidx.compose.ui.draw.alpha
import io.github.jan.supabase.auth.auth



@Composable
fun CampusTradeScreen(profile: com.campus.connect.models.Profile? = null, isDark: Boolean = false) {
    var searchQuery by remember { mutableStateOf("") }
    val context = androidx.compose.ui.platform.LocalContext.current
    val items = remember { mutableStateListOf<MarketItem>() }
    var isLoading by remember { mutableStateOf(false) }
    var showPostSheet by remember { mutableStateOf(false) }
    var selectedItemForDetail by remember { mutableStateOf<MarketItem?>(null) }
    var itemImages by remember { mutableStateOf<List<String>>(emptyList()) }
    val scope = rememberCoroutineScope()


    // Fetch CampusTrade Items from Supabase
    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val fetchedItems = com.campus.connect.utils.SupabaseClient.client
                .postgrest["campustrade_items"]
                .select {
                    filter {
                        eq("is_approved", true)
                    }
                }
                .decodeList<MarketItem>()
            
            items.clear()
            items.addAll(fetchedItems)
        } catch (e: Exception) {
            android.util.Log.e("MARKET_DATA", "Failed to fetch items: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    val filteredItems = items.filter { it.title.contains(searchQuery, ignoreCase = true) }

    var showVerificationSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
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
                    withStyle(SpanStyle(fontWeight = FontWeight.Normal, fontFamily = FontFamily.Cursive, fontStyle = FontStyle.Normal, color = if (isDark) Color.White else PureBlack)) {
                        append("trade")
                    }
                },
                fontSize = 32.sp,
                letterSpacing = (-1.8).sp
            )
            Text("Verified student market.", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Search Bar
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
                        if (searchQuery.isEmpty()) Text("Search CampusTrade...", color = Color.Gray, fontSize = 14.sp)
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
        } else if (filteredItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (searchQuery.isEmpty()) "Market is empty." else "No items found for '$searchQuery'", color = Color.Gray, fontWeight = FontWeight.Bold)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                gridItems(filteredItems) { item ->


                    MarketCard(item, isDark) {
                        scope.launch {
                            selectedItemForDetail = item
                            try {
                                val imgs = com.campus.connect.utils.SupabaseClient.client
                                    .postgrest["campustrade_images"]
                                    .select {
                                        filter { eq("item_id", item.id ?: "") }
                                    }
                                    .decodeList<MarketImage>()
                                    .map { it.image_url }
                                itemImages = imgs
                            } catch (e: Exception) {
                                itemImages = emptyList()
                            }
                        }
                    }
                }
            }
        }
    }

        // Post Ad FAB - Check Verification Status
        if (profile?.role == "admin" || profile?.is_verified_seller == true) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 120.dp, end = 24.dp)
            ) {
                FloatingActionButton(
                    onClick = { showPostSheet = true },
                    containerColor = SageGreen,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Post Item")
                }
            }
        } else if (profile?.verification_status == "none" || profile?.verification_status == "rejected") {
            // Show "Apply for Trade Account" button for unverified users
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 120.dp, end = 24.dp)
            ) {
                ExtendedFloatingActionButton(
                    onClick = { showVerificationSheet = true },
                    containerColor = Color.White,
                    contentColor = PureBlack,
                    shape = RoundedCornerShape(16.dp),
                    icon = { Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SageGreen) },
                    text = { Text("VERIFY TO TRADE", fontWeight = FontWeight.Black, fontSize = 12.sp) }
                )
            }
        } else if (profile?.verification_status == "pending") {
            // Show "Verification Pending" indicator
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 120.dp, end = 24.dp)
            ) {
                Surface(
                    color = Color.DarkGray,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(56.dp).padding(horizontal = 16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = SageGreen, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("VERIFICATION PENDING", fontWeight = FontWeight.Black, fontSize = 10.sp, color = Color.White)
                    }
                }
            }
        }

        if (showPostSheet) {
            AddMarketItemSheet(
                isDark = isDark,
                profile = profile,
                onDismiss = { showPostSheet = false },

                onPost = { newItem ->
                    scope.launch {
                        try {
                            com.campus.connect.utils.SupabaseClient.client
                                .postgrest["campustrade_items"]
                                .insert(newItem)
                            showPostSheet = false
                            val message = if (newItem.is_approved) "Item posted successfully!" else "Post submitted for moderation."
                            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            android.widget.Toast.makeText(context, "Failed to post: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                }
            )
        }

        if (showVerificationSheet) {
            TraderVerificationSheet(
                isDark = isDark,
                onDismiss = { showVerificationSheet = false },
                onSubmitted = {
                    showVerificationSheet = false
                    android.widget.Toast.makeText(context, "Documents submitted for verification.", android.widget.Toast.LENGTH_LONG).show()
                }
            )
        }

        if (selectedItemForDetail != null) {
            CampusTradeDetailScreen(
                item = selectedItemForDetail!!,
                images = itemImages,
                isDark = isDark,
                onBack = { selectedItemForDetail = null }
            )
        }
    }
}

@kotlinx.serialization.Serializable
data class MarketItem(
    val id: String? = null,
    val title: String,
    val price: Double,
    val category: String,
    val condition: String,
    val image_url: String? = null,
    val description: String? = null,
    val is_approved: Boolean = false,
    val user_id: String? = null,
    val brand: String? = null,
    val model: String? = null,
    val faults_description: String? = null,
    val contact_phone: String? = null,
    val contact_whatsapp: String? = null,
    val location: String? = null
)

@kotlinx.serialization.Serializable
data class MarketImage(
    val id: String? = null,
    val item_id: String,
    val image_url: String,
    val display_order: Int = 0
)

@Composable
fun MarketCard(item: MarketItem, isDark: Boolean, onClick: () -> Unit) {
    Column(modifier = Modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (item.image_url != null) {
                AsyncImage(
                    model = item.image_url,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Icon(Icons.Outlined.ShoppingCart, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(item.title, fontWeight = FontWeight.Black, fontSize = 15.sp, color = if (isDark) Color.White else PureBlack)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("K${item.price.toInt()}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SageGreen)
            Spacer(modifier = Modifier.weight(1f))
            Text(item.condition, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMarketItemSheet(isDark: Boolean, profile: com.campus.connect.models.Profile?, onDismiss: () -> Unit, onPost: (MarketItem) -> Unit) {

    var title by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var faults by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Electronics") }
    var condition by remember { mutableStateOf("Like New") }
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isPosting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val haptic = LocalHapticFeedback.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        selectedImageUris = (selectedImageUris + uris).take(5)
    }

    suspend fun uploadImage(uri: Uri): String? {
        return try {
            val fileName = "${System.currentTimeMillis()}_${java.util.UUID.randomUUID()}.jpg"
            val bucket = com.campus.connect.utils.SupabaseClient.client.storage["campustrade"]
            
            // Image Compression Logic
            val inputStream = context.contentResolver.openInputStream(uri)
            val originalBitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
            
            // Resize to max 1200px
            val ratio = originalBitmap.width.toFloat() / originalBitmap.height.toFloat()
            val targetWidth = if (originalBitmap.width > 1200) 1200 else originalBitmap.width
            val targetHeight = (targetWidth / ratio).toInt()
            
            val scaledBitmap = android.graphics.Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)
            val outputStream = java.io.ByteArrayOutputStream()
            scaledBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, outputStream)
            val bytes = outputStream.toByteArray()
            
            bucket.upload(fileName, bytes)
            bucket.publicUrl(fileName)
        } catch (e: Exception) {
            null
        }
    }

    val categories = listOf("Electronics", "Books", "Clothing", "Furniture", "Other")
    val conditions = listOf("New", "Like New", "Gently Used", "Fair")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) Color(0xFF0A0A0A) else Color.White,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Post Item", fontSize = 24.sp, fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack)
            Text("List an item on CampusTrade.", fontSize = 14.sp, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(32.dp))

            // Multi-Image Preview
            Text("Product Photos (Max 5)", fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack, modifier = Modifier.alpha(0.5f))
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                selectedImageUris.forEach { uri ->
                    Box(modifier = Modifier.size(100.dp).clip(RoundedCornerShape(12.dp))) {
                        AsyncImage(model = uri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        IconButton(
                            onClick = { selectedImageUris = selectedImageUris - uri },
                            modifier = Modifier.align(Alignment.TopEnd).size(24.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                if (selectedImageUris.size < 5) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7), RoundedCornerShape(12.dp))
                            .clickable { galleryLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.Gray)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Item Title (e.g. iPhone 13 Pro)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Model") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price (K)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text("Category", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else PureBlack)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp).horizontalScroll(rememberScrollState())) {
                categories.forEach { cat ->
                    val selected = category == cat
                    Surface(
                        modifier = Modifier.clickable { category = cat },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) SageGreen else (if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)),
                        border = if (selected) null else BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f))
                    ) {
                        Text(cat, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 12.sp, color = if (selected) Color.White else Color.Gray)
                    }
                }
            }


            Spacer(modifier = Modifier.height(16.dp))
            Text("Condition", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else PureBlack)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp).horizontalScroll(rememberScrollState())) {
                val conditions = listOf("New", "Like New", "Gently Used", "Faulty")
                conditions.forEach { cond ->
                    val selected = condition == cond
                    Surface(
                        modifier = Modifier.clickable { condition = cond },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) SageGreen else (if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)),
                        border = if (selected) null else BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f))
                    ) {
                        Text(cond, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 12.sp, color = if (selected) Color.White else Color.Gray)
                    }
                }
            }

            if (condition == "Faulty") {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = faults,
                    onValueChange = { faults = it },
                    label = { Text("Describe the Faults") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Red,
                        focusedLabelColor = Color.Red,
                        unfocusedLabelColor = Color.Red
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Contact Details", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else PureBlack)
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it },
                label = { Text("WhatsApp Number (Include Country Code)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("General Description") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (title.isNotEmpty() && price.isNotEmpty()) {
                        isPosting = true
                        scope.launch {
                            try {
                                val uploadedUrls = selectedImageUris.mapNotNull { uploadImage(it) }
                                val mainImage = uploadedUrls.firstOrNull()
                                
                                val item = MarketItem(
                                    title = title,
                                    price = price.toDoubleOrNull() ?: 0.0,
                                    category = category,
                                    condition = condition,
                                    description = description,
                                    image_url = mainImage,
                                    is_approved = profile?.role == "admin",
                                    user_id = profile?.id,
                                    brand = brand,
                                    model = model,
                                    faults_description = faults,
                                    contact_phone = phone,
                                    contact_whatsapp = whatsapp
                                )
                                
                                // 1. Insert Item
                                val insertedItem = com.campus.connect.utils.SupabaseClient.client
                                    .postgrest["campustrade_items"]
                                    .insert(item) {
                                        select()
                                    }
                                    .decodeSingle<MarketItem>()
                                
                                // 2. Insert Images
                                if (insertedItem.id != null && uploadedUrls.isNotEmpty()) {
                                    val imgObjects = uploadedUrls.mapIndexed { index, url ->
                                        MarketImage(
                                            item_id = insertedItem.id,
                                            image_url = url,
                                            display_order = index
                                        )
                                    }
                                    com.campus.connect.utils.SupabaseClient.client
                                        .postgrest["campustrade_images"]
                                        .insert(imgObjects)
                                }
                                
                                onPost(item)
                            } catch (e: Exception) {
                                isPosting = false
                                android.widget.Toast.makeText(context, "Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
                enabled = !isPosting
            ) {
                if (isPosting) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("POST ITEM", fontWeight = FontWeight.Black)
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TraderVerificationSheet(isDark: Boolean, onDismiss: () -> Unit, onSubmitted: () -> Unit) {
    var idUri by remember { mutableStateOf<Uri?>(null) }
    var nrcUri by remember { mutableStateOf<Uri?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val haptic = LocalHapticFeedback.current

    val idLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { idUri = it }
    val nrcLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { nrcUri = it }

    suspend fun uploadDoc(uri: Uri, folder: String): String? {
        return try {
            val userId = com.campus.connect.utils.SupabaseClient.client.auth.currentUserOrNull()?.id ?: return null
            val fileName = "$userId/${folder}_${System.currentTimeMillis()}.jpg"
            val bucket = com.campus.connect.utils.SupabaseClient.client.storage["verifications"]
            val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: return null
            bucket.upload(fileName, bytes)
            bucket.publicUrl(fileName)
        } catch (e: Exception) {
            null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) Color(0xFF0A0A0A) else Color.White,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Identity Verification", fontSize = 24.sp, fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack)
            Text("To trade on CampusConnect, you must verify your student identity.", fontSize = 14.sp, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(32.dp))

            Text("Student ID Scan", fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack, modifier = Modifier.alpha(0.5f))
            Spacer(modifier = Modifier.height(8.dp))
            
            Surface(
                modifier = Modifier.fillMaxWidth().height(120.dp).clickable { idLauncher.launch("image/*") },
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7),
                border = BorderStroke(1.dp, if (idUri != null) SageGreen else Color.Gray.copy(alpha = 0.2f))
            ) {
                if (idUri != null) {
                    AsyncImage(model = idUri, contentDescription = null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.Gray)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("SELECT STUDENT ID SCAN", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("NRC / National ID Scan", fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (isDark) Color.White else PureBlack, modifier = Modifier.alpha(0.5f))
            Spacer(modifier = Modifier.height(8.dp))
            
            Surface(
                modifier = Modifier.fillMaxWidth().height(120.dp).clickable { nrcLauncher.launch("image/*") },
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7),
                border = BorderStroke(1.dp, if (nrcUri != null) SageGreen else Color.Gray.copy(alpha = 0.2f))
            ) {
                if (nrcUri != null) {
                    AsyncImage(model = nrcUri, contentDescription = null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.Gray)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("SELECT NRC SCAN", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (idUri != null && nrcUri != null) {
                        isSubmitting = true
                        scope.launch {
                            try {
                                val idUrl = uploadDoc(idUri!!, "id")
                                val nrcUrl = uploadDoc(nrcUri!!, "nrc")
                                
                                com.campus.connect.utils.SupabaseClient.client.postgrest["profiles"]
                                    .update({
                                        set("id_card_url", idUrl)
                                        set("nrc_url", nrcUrl)
                                        set("verification_status", "pending")
                                    }) {
                                        filter {
                                            eq("id", com.campus.connect.utils.SupabaseClient.client.auth.currentUserOrNull()?.id ?: "")
                                        }
                                    }
                                onSubmitted()
                            } catch (e: Exception) {
                                isSubmitting = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
                enabled = !isSubmitting
            ) {
                if (isSubmitting) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("SUBMIT DOCUMENTS", fontWeight = FontWeight.Black)
            }
            
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}
