package com.campus.connect.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.connect.R
import com.campus.connect.ui.theme.*
import com.campus.connect.data.AuthRepository
import io.github.jan.supabase.compose.auth.composeAuth
import io.github.jan.supabase.compose.auth.composable.NativeSignInResult
import io.github.jan.supabase.compose.auth.composable.rememberSignInWithGoogle
import com.campus.connect.utils.SupabaseClient

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit = {},
    onRegisterSuccess: () -> Unit = {}
) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val density = LocalDensity.current
    val screenHeightPx = with(density) { screenHeight.toPx() }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val authRepository = remember<AuthRepository> { AuthRepository() }

    // Thresholds
    val minThreshold = 0.12f
    val maxThreshold = 0.88f
    val halfSplit = 0.5f

    // Use rememberSaveable to survive Activity recreation during Google Auth flow
    var splitTarget by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(halfSplit) }
    
    // --- REGISTER State (Dark panel) ---
    var registerEmail by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var registerPassword by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var registerName by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var registerRealName by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var registerLoading by remember { mutableStateOf(false) }

    // --- LOGIN State (White panel) ---
    var loginEmail by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var loginPassword by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var rememberMe by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }
    var loginLoading by remember { mutableStateOf(false) }
    var isResettingPassword by remember { mutableStateOf(false) }
    
    // Focus Requesters for keyboard navigation
    val focusRequester1 = remember { androidx.compose.ui.focus.FocusRequester() }
    val focusRequester2 = remember { androidx.compose.ui.focus.FocusRequester() }
    val focusRequester3 = remember { androidx.compose.ui.focus.FocusRequester() }
    val focusRequester4 = remember { androidx.compose.ui.focus.FocusRequester() }


    // Combined loading flag - disables swipe while either request is in flight
    val isLoading = registerLoading || loginLoading

    // Google Sign-In Flow
    val googleSignInState = SupabaseClient.client.composeAuth.rememberSignInWithGoogle(
        onResult = { result ->
            when (result) {
                is NativeSignInResult.Success -> {
                    // Small delay to ensure session persistence before MainActivity checks it
                    onLoginSuccess()
                }
                is NativeSignInResult.Error -> {
                    Toast.makeText(context, "Google Sign-In Error: ${result.message}", Toast.LENGTH_LONG).show()
                }
                is NativeSignInResult.ClosedByUser -> {
                    // User closed the dialog
                }
                is NativeSignInResult.NetworkError -> {
                    Toast.makeText(context, "Network Error during Google Sign-In", Toast.LENGTH_LONG).show()
                }
            }
        }
    )

    // Bouncy Physics
    val animatedSplit by animateFloatAsState(
        targetValue = splitTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splitAnimation"
    )

    var currentDragY by remember { mutableStateOf(0f) }
    var explicitDrag by remember { mutableStateOf(false) }

    // Background color interpolation for immersive effect
    val backgroundColor = lerp(
        PureWhite,
        PureBlack,
        ((animatedSplit - minThreshold) / (maxThreshold - minThreshold)).coerceIn(0f, 1f)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .pointerInput(isLoading) {
                // The physical drag UI logic
                if (isLoading) return@pointerInput
                detectVerticalDragGestures(
                    onDragStart = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        explicitDrag = true
                        currentDragY = 0f
                    },
                    onVerticalDrag = { change, dragAmount ->
                        currentDragY += dragAmount
                        change.consume()
                    },
                    onDragEnd = {
                        val delta = currentDragY / screenHeightPx
                        val prevTarget = splitTarget
                        if (delta > 0.08f) splitTarget = maxThreshold
                        else if (delta < -0.08f) splitTarget = minThreshold
                        else if (splitTarget != halfSplit) {
                            // Stay
                        } else {
                            splitTarget = halfSplit
                        }
                        // Snap haptic when panel commits
                        if (splitTarget != prevTarget) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        explicitDrag = false
                    }
                )
            }
    ) {
        FloatingParticles(SageGreen)

        // --- DARK PANEL (Sign Up) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(animatedSplit)
                .clip(RoundedCornerShape(bottomStart = if (animatedSplit < 0.5f) 48.dp else 0.dp, bottomEnd = if (animatedSplit < 0.5f) 48.dp else 0.dp))
                .background(PureBlack)
                .align(Alignment.TopCenter)
        ) {
            AuthPanelContent(
                isDark = true,
                currentSplit = animatedSplit,
                isCommitted = splitTarget >= 0.7f,
                title = "SIGN UP",
                sub = "Establish identity corridor",
                hint = "↓ Swipe down to register",
                formTitle = "Create Persona",
                formSub = "Welcome to CampusConnect",
                name = registerName,
                realName = registerRealName,
                onNameChange = { registerName = it },
                onRealNameChange = { registerRealName = it },
                email = registerEmail,
                password = registerPassword,
                onEmailChange = { registerEmail = it },
                onPasswordChange = { registerPassword = it },
                isLoading = registerLoading,
                
                focusRequester1 = focusRequester1,
                focusRequester2 = focusRequester2,
                focusRequester3 = focusRequester3,
                focusRequester4 = focusRequester4,

                onAction = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    registerLoading = true
                    authRepository.register(registerEmail, registerPassword, registerName, registerRealName) { success, error ->
                        registerLoading = false
                        if (success) onRegisterSuccess()
                        else {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val msg = error ?: "Registration Failed"
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    }
                },
                authRepository = authRepository,
                onLoginSuccess = onLoginSuccess,
                onGoogleSignIn = { googleSignInState.startFlow() }
            )
        }

        // --- WHITE PANEL (Login) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(1f - animatedSplit)
                .clip(RoundedCornerShape(topStart = if (animatedSplit > 0.5f) 48.dp else 0.dp, topEnd = if (animatedSplit > 0.5f) 48.dp else 0.dp))
                .background(PureWhite)
                .align(Alignment.BottomCenter)
        ) {
            AuthPanelContent(
                isDark = false,
                currentSplit = animatedSplit,
                isCommitted = splitTarget <= 0.3f,
                title = "LOGIN",
                sub = "Enter identity corridor",
                hint = "↑ Swipe up to log in",
                formTitle = "Welcome Back",
                formSub = "Log in to CampusConnect",
                name = "",
                realName = "",
                email = loginEmail,
                password = loginPassword,
                rememberMe = rememberMe,
                onRememberMeChange = { rememberMe = it },
                onEmailChange = { loginEmail = it },
                onPasswordChange = { loginPassword = it },
                onNameChange = { },
                onRealNameChange = { },
                isLoading = loginLoading,
                
                focusRequester1 = focusRequester1,
                focusRequester2 = focusRequester2,
                focusRequester3 = focusRequester3,
                focusRequester4 = focusRequester4,

                onAction = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    loginLoading = true
                    authRepository.login(loginEmail, loginPassword) { success, error ->
                        loginLoading = false
                        if (success) onLoginSuccess()
                        else {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val msg = error ?: "Login Failed"
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    }
                },
                isResetting = isResettingPassword,
                onResetToggle = { isResettingPassword = it },
                onForgotPassword = {
                    if (loginEmail.isEmpty()) {
                        Toast.makeText(context, "Please enter your email first", Toast.LENGTH_SHORT).show()
                    } else {
                        loginLoading = true
                        authRepository.resetPassword(loginEmail) { success, error ->
                            loginLoading = false
                            if (success) {
                                Toast.makeText(context, "Reset link sent to your email!", Toast.LENGTH_LONG).show()
                                isResettingPassword = false
                            } else {
                                Toast.makeText(context, error ?: "Failed to send reset link", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                authRepository = authRepository,
                onLoginSuccess = onLoginSuccess,
                onGoogleSignIn = { googleSignInState.startFlow() }
            )
        }

        // --- SOLID PEEK LABELS (12% Logic) ---
        if (animatedSplit < 0.2f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureBlack, RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp))
                    .statusBarsPadding()
                    .height(72.dp)
                    .align(Alignment.TopCenter),
                contentAlignment = Alignment.Center
            ) {
                Text("SIGN UP", color = PureWhite, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            }
        }

        if (animatedSplit > 0.8f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite, RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp))
                    .navigationBarsPadding()
                    .height(72.dp)
                    .align(Alignment.BottomCenter),
                contentAlignment = Alignment.Center
            ) {
                Text("LOGIN", color = PureBlack, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            }
        }
    }
}

@Composable
fun FloatingParticles(color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Reverse),
        label = "alpha"
    )
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(color = color, alpha = alphaAnim, radius = 120.dp.toPx(), center = Offset(size.width * 0.2f, size.height * 0.15f))
        drawCircle(color = color, alpha = alphaAnim, radius = 80.dp.toPx(), center = Offset(size.width * 0.85f, size.height * 0.8f))
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthPanelContent(
    isDark: Boolean,
    currentSplit: Float,
    isCommitted: Boolean,
    title: String,
    sub: String,
    hint: String,
    formTitle: String,
    formSub: String,
    email: String,
    password: String,
    rememberMe: Boolean = false,
    onRememberMeChange: (Boolean) -> Unit = {},
    name: String,
    realName: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onRealNameChange: (String) -> Unit,
    isLoading: Boolean,
    isResetting: Boolean = false,
    onResetToggle: (Boolean) -> Unit = {},
    onForgotPassword: () -> Unit = {},
    
    focusRequester1: androidx.compose.ui.focus.FocusRequester,
    focusRequester2: androidx.compose.ui.focus.FocusRequester,
    focusRequester3: androidx.compose.ui.focus.FocusRequester,
    focusRequester4: androidx.compose.ui.focus.FocusRequester,

    onAction: () -> Unit,
    authRepository: AuthRepository,
    onLoginSuccess: () -> Unit,
    onGoogleSignIn: () -> Unit
) {
    val contentColor = if (isDark) PureWhite else Color(0xFF111111)
    val introAlpha = if (currentSplit > 0.3f && currentSplit < 0.7f) 1f else 0f

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (introAlpha > 0f) {
            Column(modifier = Modifier.alpha(introAlpha), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, color = contentColor, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text(sub, color = contentColor.copy(alpha = 0.7f), fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(hint, color = SageGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        AnimatedVisibility(visible = isCommitted, enter = fadeIn(tween(400, 200)), exit = fadeOut(tween(200))) {
            Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(
                    painter = painterResource(id = if (isDark) R.drawable.logo_olive else R.drawable.logo_black),
                    contentDescription = null, modifier = Modifier.size(120.dp), tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.height(28.dp))
                Text(formTitle, color = contentColor, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text(formSub, color = contentColor.copy(alpha = 0.7f), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(32.dp))
                
                if (isDark) {
                    AuthField(
                        value = name, 
                        onValueChange = onNameChange, 
                        placeholder = "Display Name (Username)", 
                        isDark = isDark,
                        modifier = Modifier.focusRequester(focusRequester1),
                        onAction = { focusRequester2.requestFocus() }
                    )
                    AuthField(
                        value = realName, 
                        onValueChange = onRealNameChange, 
                        placeholder = "Real Legal Name", 
                        isDark = isDark,
                        modifier = Modifier.focusRequester(focusRequester2),
                        onAction = { focusRequester3.requestFocus() }
                    )
                }
                AuthField(
                    value = email, 
                    onValueChange = onEmailChange, 
                    placeholder = "Email Address", 
                    isDark = isDark,
                    modifier = Modifier.focusRequester(if (isDark) focusRequester3 else focusRequester1),
                    onAction = { if (isDark) focusRequester4.requestFocus() else if (!isResetting) focusRequester2.requestFocus() else onAction() }
                )
                
                if (!isResetting) {
                    AuthField(
                        value = password, 
                        onValueChange = onPasswordChange, 
                        placeholder = "Password", 
                        isDark = isDark, 
                        isPassword = true,
                        modifier = Modifier.focusRequester(if (isDark) focusRequester4 else focusRequester2),
                        imeAction = androidx.compose.ui.text.input.ImeAction.Done,
                        onAction = onAction
                    )
                }
                
                if (!isDark) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = onRememberMeChange,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = SageGreen,
                                    uncheckedColor = Color.Gray
                                )
                            )
                            Text("Remember me", color = contentColor.copy(alpha = 0.6f), fontSize = 12.sp)
                        }
                        
                        TextButton(onClick = { onResetToggle(!isResetting) }) {
                            Text(
                                if (isResetting) "Back to Login" else "Forgot Password?", 
                                color = SageGreen, 
                                fontSize = 12.sp, 
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                
                val panelHaptic = LocalHapticFeedback.current
                Button(
                    onClick = {
                        panelHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (!isLoading) {
                            if (isResetting) onForgotPassword() else onAction()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) PureWhite else PureBlack,
                        contentColor = if (isDark) PureBlack else PureWhite
                    )
                ) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = if (isDark) PureBlack else PureWhite)
                    else Text(if (isDark) "Create Account" else if (isResetting) "Send Reset Link" else "Log In", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("— Or login with —", color = contentColor.copy(alpha = 0.5f), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SocialButton(
                        iconRes = R.drawable.ic_google, 
                        label = "Google", 
                        isDark = isDark, 
                        onAction = onGoogleSignIn,
                        modifier = Modifier.weight(1f)
                    )
                    SocialButton(
                        iconRes = R.drawable.ic_facebook, 
                        label = "Facebook", 
                        isDark = isDark, 
                        onAction = { authRepository.socialLogin("facebook") { success, _ -> if (success) onLoginSuccess() } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun SocialButton(@androidx.annotation.DrawableRes iconRes: Int, label: String, isDark: Boolean, onAction: () -> Unit, modifier: Modifier = Modifier) {
    val socialHaptic = LocalHapticFeedback.current
    Surface(
        onClick = {
            socialHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onAction()
        },
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(26.dp),
        color = if (isDark) PureWhite else PureBlack,
        border = if (!isDark) BorderStroke(1.dp, PureBlack.copy(alpha = 0.2f)) else null
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(painter = painterResource(id = iconRes), contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.Unspecified)
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, color = if (isDark) PureBlack else PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthField(
    value: String, 
    onValueChange: (String) -> Unit, 
    placeholder: String, 
    isDark: Boolean, 
    isPassword: Boolean = false,
    imeAction: androidx.compose.ui.text.input.ImeAction = androidx.compose.ui.text.input.ImeAction.Next,
    modifier: Modifier = Modifier,
    onAction: () -> Unit = {}
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp).height(56.dp).clip(RoundedCornerShape(14.dp)),
        placeholder = { Text(placeholder, color = if (isDark) PureWhite.copy(alpha = 0.5f) else Color.Gray) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = imeAction),
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onAny = { onAction() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = if (isDark) PureWhite.copy(alpha = 0.12f) else Color(0xFFF5F5F5),
            unfocusedContainerColor = if (isDark) PureWhite.copy(alpha = 0.12f) else Color(0xFFF5F5F5),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = if (isDark) PureWhite else Color.Black,
            unfocusedTextColor = if (isDark) PureWhite else Color.Black
        )
    )
}
