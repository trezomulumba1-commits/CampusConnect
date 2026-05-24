package com.campus.connect.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.connect.ui.theme.*

/**
 * Modern High-Contrast Search Pill (Top-Right)
 */
@Composable
fun TopSearchPill() {
    var searchText by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFFF5F5F5), // Premium light gray background
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "Search",
                tint = Color.Gray,
                modifier = Modifier.padding(start = 16.dp).size(20.dp)
            )
            TextField(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = { Text("Search network...", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Gray) },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )
            if (searchText.isNotEmpty()) {
                IconButton(onClick = { searchText = "" }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

/**
 * Industrial Category Filter System (Minimalist)
 */
@Composable
fun CategoryFilterSystem(
    categories: List<String> = listOf("All", "Announcements", "Events", "Spaces"),
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        items(categories) { category ->
            Column(
                modifier = Modifier.clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) { onCategorySelected(category) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = category,
                    fontSize = 13.sp,
                    fontWeight = if (selectedCategory == category) FontWeight.Black else FontWeight.Bold,
                    color = if (selectedCategory == category) PureBlack else Color.Gray.copy(alpha = 0.6f),
                    letterSpacing = (-0.5).sp
                )
                if (selectedCategory == category) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(size = 4.dp)
                            .background(SageGreen, CircleShape)
                    )
                }
            }
        }
    }
}

/**
 * THE CAMPUS CORE: V21 "Glass Navigator"
 * Glassmorphic nav with right-chevron toggle and modern icons.
 */
@Composable
fun FloatingLogoNav(
    currentSelection: Int,
    isDirectMode: Boolean = false,
    isDark: Boolean = false,
    modifier: Modifier = Modifier,
    onNavigate: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(isDirectMode) }
    
    LaunchedEffect(isDirectMode) {
        if (isDirectMode) expanded = true
    }

    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val screenWidth = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp

    val toggleRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "rotation"
    )

    // Glass colors
    val glassBg = if (isDark) Color(0xFF1C1C1E).copy(alpha = 0.88f) else Color(0xFFF9F9FB).copy(alpha = 0.95f)
    val glassBorder = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.12f)
    val iconTintInactive = if (isDark) Color.White.copy(alpha = 0.50f) else Color.Black.copy(alpha = 0.60f)
    val iconTintActive = if (isDark) SageGreen else Color.Black

    // Modern icon pairs: (label, outlined, filled)
    val navItems = listOf(
        Triple("Home", Icons.Outlined.Cottage, Icons.Filled.Cottage),
        Triple("Spaces", Icons.Outlined.Workspaces, Icons.Filled.Workspaces),
        Triple("Trade", Icons.Outlined.Storefront, Icons.Filled.Storefront),
        Triple("Talk", Icons.Outlined.ChatBubbleOutline, Icons.Filled.ChatBubble),
        Triple("Identity", Icons.Outlined.Fingerprint, Icons.Filled.Fingerprint)
    )

    Box(
        modifier = modifier
            .then(if (isDirectMode) Modifier.fillMaxWidth() else Modifier.wrapContentSize())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp), 
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .height(66.dp)
                .width(if (expanded || isDirectMode) screenWidth - 40.dp else 60.dp),
            shape = RoundedCornerShape(33.dp),
            color = glassBg,
            shadowElevation = if (expanded || isDirectMode) 20.dp else 6.dp,
            border = BorderStroke(0.5.dp, glassBorder)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize().padding(horizontal = if (expanded || isDirectMode) 8.dp else 0.dp)
            ) {
                // Nav items
                AnimatedVisibility(
                    visible = expanded || isDirectMode,
                    enter = fadeIn() + expandHorizontally(expandFrom = Alignment.Start),
                    exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.Start),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        navItems.forEachIndexed { index, (label, outlinedIcon, filledIcon) ->
                            val isSelected = currentSelection == index
                            
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(
                                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                        onNavigate(label)
                                    }
                                    .padding(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isSelected) filledIcon else outlinedIcon,
                                        contentDescription = label,
                                        tint = if (isSelected) iconTintActive else iconTintInactive,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    // Easter egg for the Talk (Message) icon
                                    if (label == "Talk") {
                                        Text(
                                            text = if (isSelected) "hi" else "bye",
                                            fontSize = if (isSelected) 6.sp else 4.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) (if (isDark) Color(0xFF141416) else Color.White) else iconTintInactive.copy(alpha = 0.5f),
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    fontSize = 9.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) iconTintActive else iconTintInactive,
                                    letterSpacing = (-0.2).sp
                                )
                            }
                        }
                    }
                }

                // Toggle (Logo mode only)
                if (!isDirectMode) {
                    // Compact toggle — same vertical space as nav items
                    Box(
                        modifier = Modifier
                            .size(if (expanded) 44.dp else 60.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null
                            ) {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                expanded = !expanded
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!expanded) {
                            // Collapsed: show logo
                            val logoRes = if (isDark) {
                                com.campus.connect.R.drawable.logo_white
                            } else {
                                com.campus.connect.R.drawable.logo_olive
                            }
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = logoRes),
                                contentDescription = "Open Navigation",
                                modifier = Modifier
                                    .size(44.dp)
                                    .graphicsLayer(rotationZ = toggleRotation)
                            )
                        } else {
                            // Expanded: right-facing chevron (rotates 180 to face left when closing)
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = "Hide Navigation",
                                tint = iconTintInactive,
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer(rotationY = toggleRotation)
                            )
                        }
                    }
                }
            }
        }
    }
}
