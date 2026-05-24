package com.campus.connect.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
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
import com.campus.connect.ui.theme.*
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CampusTradeDetailScreen(
    item: MarketItem, 
    images: List<String> = emptyList(),
    isDark: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { if (images.isEmpty()) 1 else images.size })
    val allImages = if (images.isEmpty()) listOfNotNull(item.image_url) else images

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = if (isDark) Color(0xFF000000) else Color.White,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Product Details", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = if (isDark) Color.White else PureBlack,
                    navigationIconContentColor = if (isDark) Color.White else PureBlack
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Image Gallery
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .background(if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7))
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    AsyncImage(
                        model = allImages.getOrNull(page),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // Indicators
                if (allImages.size > 1) {
                    Row(
                        Modifier
                            .height(50.dp)
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(allImages.size) { iteration ->
                            val color = if (pagerState.currentPage == iteration) SageGreen else Color.Gray.copy(alpha = 0.5f)
                            Box(
                                modifier = Modifier
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .size(8.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(24.dp)) {
                // Title & Price
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            item.title,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDark) Color.White else PureBlack
                        )
                        Surface(
                            color = SageGreen.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text(
                                item.condition.uppercase(),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = SageGreen
                            )
                        }
                    }
                    Text(
                        "K${item.price.toInt()}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = SageGreen
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Description
                Text(
                    "Description",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White.copy(alpha = 0.5f) else Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    item.description ?: "No description provided.",
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = if (isDark) Color.White else PureBlack
                )

                // Attributes / Specs
                if (!item.category.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "Specifications",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White.copy(alpha = 0.5f) else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    SpecRow("Category", item.category, isDark)
                    item.brand?.let { SpecRow("Brand", it, isDark) }
                    item.model?.let { SpecRow("Model", it, isDark) }
                    // Future: Add more from JSON attributes
                }

                // Faults Section (if any)
                if (item.condition.equals("Faulty", ignoreCase = true)) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Surface(
                        color = Color.Red.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("FAULTY PRODUCT DETAILS", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color.Red)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                item.faults_description ?: "This item is listed as faulty. Please contact the seller for details.",
                                fontSize = 13.sp,
                                color = if (isDark) Color.White else PureBlack
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Contact Section
                Text(
                    "Contact Seller",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White.copy(alpha = 0.5f) else Color.Gray
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            val phoneNum = item.contact_phone ?: "0970000000"
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:$phoneNum")
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("CALL", fontWeight = FontWeight.Black)
                    }

                    Button(
                        onClick = {
                            val waNum = item.contact_whatsapp ?: item.contact_phone ?: "260970000000"
                            val cleanNum = waNum.replace("+", "").replace(" ", "")
                            val url = "https://api.whatsapp.com/send?phone=$cleanNum"
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse(url)
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                    ) {
                        Icon(Icons.Default.Message, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WHATSAPP", fontWeight = FontWeight.Black)
                    }
                }

                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun SpecRow(label: String, value: String, isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, color = Color.Gray)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else PureBlack)
    }
    HorizontalDivider(color = Color.Gray.copy(alpha = 0.1f))
}
