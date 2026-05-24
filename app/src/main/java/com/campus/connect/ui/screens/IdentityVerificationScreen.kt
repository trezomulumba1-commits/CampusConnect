package com.campus.connect.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.campus.connect.data.VerificationRepository
import com.campus.connect.models.Profile
import com.campus.connect.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdentityVerificationScreen(
    profile: Profile,
    isDark: Boolean,
    onBack: () -> Unit,
    onVerificationSubmitted: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { VerificationRepository() }

    var idCardUri by remember { mutableStateOf<Uri?>(null) }
    var nrcUri by remember { mutableStateOf<Uri?>(null) }
    var realName by remember { mutableStateOf(profile.real_name ?: profile.full_name ?: "") }
    
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val idPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> idCardUri = uri }

    val nrcPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> nrcUri = uri }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OFFICIAL VERIFICATION", fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isDark) PureBlack else Color.White,
                    titleContentColor = if (isDark) Color.White else PureBlack,
                    navigationIconContentColor = if (isDark) Color.White else PureBlack
                )
            )
        },
        containerColor = if (isDark) PureBlack else Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.VerifiedUser,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = SageGreen
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Secure Identity Verification",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = if (isDark) Color.White else PureBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "To maintain a safe campus environment, please provide your official student identification. This data is securely stored and only accessible by administrators.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Real Name Input
            OutlinedTextField(
                value = realName,
                onValueChange = { realName = it },
                label = { Text("Legal Full Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SageGreen,
                    unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                    focusedTextColor = if (isDark) Color.White else PureBlack,
                    unfocusedTextColor = if (isDark) Color.White else PureBlack
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // ID Card Upload
            UploadBox(
                label = "Upload Student ID (Required)",
                uri = idCardUri,
                onClick = { idPickerLauncher.launch("image/*") },
                isDark = isDark
            )

            Spacer(modifier = Modifier.height(16.dp))

            // NRC Upload
            UploadBox(
                label = "Upload NRC / National ID (Optional)",
                uri = nrcUri,
                onClick = { nrcPickerLauncher.launch("image/*") },
                isDark = isDark
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(errorMessage!!, color = Color.Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (realName.isBlank()) {
                        errorMessage = "Legal name is required."
                        return@Button
                    }
                    if (idCardUri == null) {
                        errorMessage = "Student ID is required."
                        return@Button
                    }

                    isSubmitting = true
                    errorMessage = null

                    scope.launch {
                        try {
                            val uploadedIdUrl = repository.uploadIdentityDocument(idCardUri!!, context, "id_card")
                            if (uploadedIdUrl == null) {
                                errorMessage = "Failed to upload Student ID."
                                isSubmitting = false
                                return@launch
                            }

                            var uploadedNrcUrl: String? = null
                            if (nrcUri != null) {
                                uploadedNrcUrl = repository.uploadIdentityDocument(nrcUri!!, context, "nrc")
                            }

                            val success = repository.submitVerificationRequest(
                                idCardUrl = uploadedIdUrl,
                                nrcUrl = uploadedNrcUrl,
                                realName = realName
                            )

                            if (success) {
                                onVerificationSubmitted()
                            } else {
                                errorMessage = "Failed to submit verification request."
                            }
                        } catch (e: Exception) {
                            errorMessage = "An error occurred: ${e.message}"
                        } finally {
                            isSubmitting = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
                shape = RoundedCornerShape(16.dp),
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("SUBMIT FOR REVIEW", fontWeight = FontWeight.Black, color = Color.White, letterSpacing = 1.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun UploadBox(label: String, uri: Uri?, onClick: () -> Unit, isDark: Boolean) {
    Column {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else PureBlack)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isDark) Color(0xFF0A0A0A) else Color(0xFFF2F2F7))
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            if (uri != null) {
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Overlay to indicate it's clickable to change
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Edit, contentDescription = "Change Image", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = SageGreen, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Tap to select image", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }
    }
}
