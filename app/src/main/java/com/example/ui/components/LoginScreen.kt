package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.ui.animation.IosMotion
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.getAppDimBackgroundBrush
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLoginSuccess: (userEmail: String) -> Unit,
    onContinueAsGuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotEmailInput by remember { mutableStateOf("") }
    var forgotSuccessMessage by remember { mutableStateOf<String?>(null) }

    var isSignUpMode by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var verificationEmail by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isSignUpMode) {
        errorMessage = null
    }

    val context = LocalContext.current
    val haptics = rememberHaptics()
    @Suppress("UNUSED_VARIABLE")
    val hostActivity = remember(context) { context.findActivity() ?: context }
    @Suppress("UNUSED_VARIABLE")
    val credentialManager = remember(context) { CredentialManager.create(context) }
    fun getAuth() = com.example.util.SafeFirebase.getAuth(context)
    @Suppress("UNUSED_VARIABLE")
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val isDarkLogin = isAppInDarkMode()
    val isAmoledLogin = isAppInAmoledMode()
    val accentColor = MaterialTheme.colorScheme.primary
    val wpActive = isWallpaperActiveFor(WallpaperScreen.APP_LOCK_AND_LOGIN, isDark = isDarkLogin, isAmoled = isAmoledLogin)
    val isMaterialLook = MaterialLookPreference.enabled
    val useRealGlass = !isMaterialLook &&
        LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS)

    // Staggered GPU entrance animation (emblem -> title -> card)
    val reduceMotion = remember(context) {
        IosMotion.isReducedMotion(context) || !DisplayPreferences.animationsEnabled
    }
    val emblemProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val titleProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val cardProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            emblemProgress.snapTo(1f)
            titleProgress.snapTo(1f)
            cardProgress.snapTo(1f)
            return@LaunchedEffect
        }
        launch {
            emblemProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 340f)
            )
        }
        launch {
            delay(75L)
            titleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(145L)
            cardProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
            )
        }
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        com.example.util.SafeFirebase.logTrace("googleSignInLauncher result code: ${result.resultCode}")
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            try {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                val account = task.getResult(ApiException::class.java)
                val idToken = account?.idToken
                if (idToken != null) {
                    com.example.util.SafeFirebase.logTrace("GoogleSignIn idToken received, signing into Firebase...")
                    val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                    val auth = getAuth()
                    if (auth != null) {
                        auth.signInWithCredential(firebaseCredential)
                            .addOnCompleteListener { signInTask ->
                                isGoogleLoading = false
                                if (signInTask.isSuccessful) {
                                    com.example.util.SafeFirebase.logTrace("Firebase sign-in succeeded")
                                    haptics.play(Haptic.Success)
                                    val user = signInTask.result?.user ?: auth.currentUser
                                    onLoginSuccess(user?.email ?: "google.user@gmail.com")
                                } else {
                                    com.example.util.SafeFirebase.logTrace("Firebase sign-in failed: ${signInTask.exception?.message}")
                                    haptics.play(Haptic.Error)
                                    errorMessage = "${signInTask.exception?.localizedMessage ?: "Google sign-in failed"}\n\n${com.example.util.SafeFirebase.getTraceString()}"
                                }
                            }
                    } else {
                        isGoogleLoading = false
                        haptics.play(Haptic.Error)
                        val err = com.example.util.SafeFirebase.lastAuthError ?: com.example.util.SafeFirebase.lastInitError
                        val baseErr = if (err != null) "Firebase Auth Error: ${err.javaClass.simpleName}: ${err.message}" else "Firebase Authentication is unavailable on this device."
                        errorMessage = "$baseErr\n\n${com.example.util.SafeFirebase.getTraceString()}"
                    }
                } else {
                    isGoogleLoading = false
                    haptics.play(Haptic.Error)
                    errorMessage = "Failed to retrieve Google ID token from sign-in result.\n\n${com.example.util.SafeFirebase.getTraceString()}"
                }
            } catch (e: ApiException) {
                isGoogleLoading = false
                com.example.util.SafeFirebase.logTrace("GoogleSignIn ApiException code: ${e.statusCode}, message: ${e.message}")
                if (e.statusCode == 12501) { // Sign-in cancelled by user
                    com.example.util.SafeFirebase.logTrace("Google sign-in cancelled by user")
                } else {
                    haptics.play(Haptic.Error)
                    errorMessage = "Google sign-in error (code ${e.statusCode}): ${e.localizedMessage ?: "Sign-in failed"}\n\n${com.example.util.SafeFirebase.getTraceString()}"
                }
            } catch (e: Exception) {
                isGoogleLoading = false
                com.example.util.SafeFirebase.logTrace("GoogleSignIn Exception: ${e.javaClass.simpleName}: ${e.message}")
                haptics.play(Haptic.Error)
                errorMessage = "${e.localizedMessage ?: "Google sign-in failed"}\n\n${com.example.util.SafeFirebase.getTraceString()}"
            }
        } else {
            isGoogleLoading = false
            com.example.util.SafeFirebase.logTrace("Google sign-in cancelled or failed result code: ${result.resultCode}")
        }
    }

    // ============================================================
    // CRITICAL: Google Sign-In trigger function
    // ============================================================
    val performGoogleSignIn: () -> Unit = performGoogleSignIn@ {
        if (isGoogleLoading) return@performGoogleSignIn
        isGoogleLoading = true
        errorMessage = null

        com.example.util.SafeFirebase.clearTrace()
        com.example.util.SafeFirebase.logTrace("performGoogleSignIn started")

        val webClientId = "858579936461-usbgrgcsf6tlko3ga91nnlaud874dp1g.apps.googleusercontent.com"
        val webClientIdResId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        val serverClientId = if (webClientIdResId != 0) {
            val resValue = context.getString(webClientIdResId)
            if (resValue.isNotBlank()) resValue else webClientId
        } else {
            webClientId
        }

        try {
            com.example.util.SafeFirebase.logTrace("Launching GoogleSignIn intent with serverClientId: $serverClientId")
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(serverClientId)
                .requestEmail()
                .build()
            val client = GoogleSignIn.getClient(context, gso)
            googleSignInLauncher.launch(client.signInIntent)
        } catch (e: Exception) {
            isGoogleLoading = false
            haptics.play(Haptic.Error)
            com.example.util.SafeFirebase.logTrace("Failed to launch GoogleSignIn intent: ${e.message}")
            errorMessage = "${e.localizedMessage ?: "Google sign-in failed"}\n\n${com.example.util.SafeFirebase.getTraceString()}"
        }
    }

    // Non-cyclic closed background-only sibling backdrop captured for optical Liquid Glass cards/pills
    val loginBackdrop = rememberLayerBackdrop()
    val fallbackBrush = remember(accentColor, isDarkLogin, isAmoledLogin) {
        getAppDimBackgroundBrush(accentColor = accentColor, isDark = isDarkLogin, isAmoled = isAmoledLogin)
    }

    val cardShape = remember { RoundedCornerShape(26.dp) }
    val pillShape = remember { RoundedCornerShape(percent = 50) }
    val buttonShape = remember { RoundedCornerShape(16.dp) }
    val inputShape = remember { RoundedCornerShape(14.dp) }
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant

    val cardBorderBrush = remember(isAmoledLogin, isDarkLogin, accentColor, outlineVariant) {
        Brush.verticalGradient(
            when {
                isAmoledLogin -> listOf(
                    Color.White.copy(alpha = 0.24f),
                    accentColor.copy(alpha = 0.16f),
                    Color.White.copy(alpha = 0.08f)
                )
                isDarkLogin -> listOf(
                    Color.White.copy(alpha = 0.26f),
                    accentColor.copy(alpha = 0.12f),
                    Color.White.copy(alpha = 0.07f)
                )
                else -> listOf(
                    Color.White.copy(alpha = 0.90f),
                    accentColor.copy(alpha = 0.14f),
                    outlineVariant.copy(alpha = 0.35f)
                )
            }
        )
    }

    val cardSurfaceModifier = Modifier
        .fillMaxWidth()
        .clip(cardShape)
        .then(
            when {
                useRealGlass -> Modifier
                    .recordsLiquidGlass(
                        backdrop = loginBackdrop,
                        shape = cardShape,
                        area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                    )
                    .background(
                        color = when {
                            isAmoledLogin -> Color.White.copy(alpha = 0.05f)
                            isDarkLogin -> Color(0xFF141923).copy(alpha = 0.34f)
                            else -> Color.White.copy(alpha = 0.56f)
                        },
                        shape = cardShape
                    )
                    .border(0.9.dp, cardBorderBrush, cardShape)
                isMaterialLook -> Modifier
                    .material3SoftBlurSurface(
                        backdrop = loginBackdrop,
                        shape = cardShape,
                        blurRadius = 22.dp,
                        darkAlpha = if (isAmoledLogin) 0.84f else 0.76f,
                        lightAlpha = 0.86f
                    )
                    .border(0.85.dp, cardBorderBrush, cardShape)
                else -> Modifier
                    .background(
                        color = if (isAmoledLogin) Color(0xFF0E1014) else MaterialTheme.colorScheme.surface,
                        shape = cardShape
                    )
                    .border(0.85.dp, cardBorderBrush, cardShape)
            }
        )

    val topPillModifier: Modifier = Modifier
        .clip(pillShape)
        .then(
            when {
                useRealGlass -> Modifier
                    .recordsLiquidGlass(
                        backdrop = loginBackdrop,
                        shape = pillShape,
                        area = LiquidGlassArea.NAV_AND_HEADER
                    )
                    .border(0.75.dp, cardBorderBrush, pillShape)
                isMaterialLook -> Modifier
                    .material3SoftBlurSurface(
                        backdrop = loginBackdrop,
                        shape = pillShape,
                        blurRadius = 16.dp,
                        darkAlpha = if (isAmoledLogin) 0.78f else 0.68f,
                        lightAlpha = 0.80f
                    )
                    .border(0.75.dp, cardBorderBrush, pillShape)
                else -> Modifier
                    .background(
                        color = if (isAmoledLogin) Color(0xFF14161A) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = pillShape
                    )
                    .border(0.75.dp, cardBorderBrush, pillShape)
            }
        )

    val fieldContainerColor = when {
        useRealGlass && isAmoledLogin -> Color.White.copy(alpha = 0.06f)
        useRealGlass && isDarkLogin -> Color.White.copy(alpha = 0.08f)
        useRealGlass -> Color.White.copy(alpha = 0.62f)
        isMaterialLook && isAmoledLogin -> Color(0xFF14161A).copy(alpha = 0.82f)
        isMaterialLook && isDarkLogin -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
        isMaterialLook -> Color.White.copy(alpha = 0.76f)
        isAmoledLogin -> Color(0xFF121418)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }

    val glassFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = fieldContainerColor,
        unfocusedContainerColor = fieldContainerColor,
        focusedBorderColor = accentColor,
        unfocusedBorderColor = if (isDarkLogin || isAmoledLogin) {
            Color.White.copy(alpha = if (useRealGlass) 0.18f else 0.14f)
        } else {
            outlineVariant.copy(alpha = if (useRealGlass) 0.55f else 0.65f)
        },
        focusedLabelColor = accentColor,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = accentColor
    )

    val googlePillModifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .clip(buttonShape)
        .then(
            when {
                useRealGlass -> Modifier
                    .recordsLiquidGlass(
                        backdrop = loginBackdrop,
                        shape = buttonShape,
                        area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                    )
                    .background(
                        color = if (isDarkLogin || isAmoledLogin) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.74f),
                        shape = buttonShape
                    )
                isMaterialLook -> Modifier
                    .background(
                        color = if (isAmoledLogin) Color(0xFF16191F) else if (isDarkLogin) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.88f),
                        shape = buttonShape
                    )
                else -> Modifier
                    .background(
                        color = if (isAmoledLogin) Color(0xFF14161A) else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = buttonShape
                    )
            }
        )

    Box(modifier = modifier.fillMaxSize()) {
        // Closed background-only sibling captured by Liquid Glass cards & pills
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(loginBackdrop)
        ) {
            if (wpActive) {
                PremiumGlassAmbientBackdrop(
                    accentColor = accentColor,
                    isDark = isDarkLogin,
                    isAmoled = isAmoledLogin,
                    screen = WallpaperScreen.APP_LOCK_AND_LOGIN
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(fallbackBrush)
                )
                // Soft ambient radial depth orbs for Liquid Glass refraction when no wallpaper is active
                if (!isAmoledLogin) {
                    val secondaryAccent = MaterialTheme.colorScheme.tertiary
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = if (isDarkLogin) 0.22f else 0.14f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.18f, size.height * 0.18f),
                                radius = size.minDimension * 0.72f
                            ),
                            center = Offset(size.width * 0.18f, size.height * 0.18f),
                            radius = size.minDimension * 0.72f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    secondaryAccent.copy(alpha = if (isDarkLogin) 0.16f else 0.11f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.85f, size.height * 0.78f),
                                radius = size.minDimension * 0.68f
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.78f),
                            radius = size.minDimension * 0.68f
                        )
                    }
                }
            }
        }

        if (verificationEmail != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = cardSurfaceModifier
                        .widthIn(max = 460.dp)
                        .padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = if (isDarkLogin || isAmoledLogin) 0.22f else 0.14f))
                            .border(1.dp, accentColor.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Email Verification",
                            tint = accentColor,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = "Verify Your Email",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "We have sent a verification email to $verificationEmail. Please verify it and log in.",
                        fontSize = 14.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    Button(
                        onClick = {
                            haptics.play(Haptic.Select)
                            email = verificationEmail ?: email
                            verificationEmail = null
                            isSignUpMode = false
                            password = ""
                            errorMessage = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("verification_login_button"),
                        shape = buttonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Back to Login",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Top Header Row with glass Back and Guest Skip pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 480.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = topPillModifier
                        ) {
                            IconButton(
                                onClick = {
                                    haptics.play(Haptic.Tap)
                                    onContinueAsGuest()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("login_back_button")
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Main",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Box(modifier = topPillModifier) {
                            TextButton(
                                onClick = {
                                    haptics.play(Haptic.Tap)
                                    onContinueAsGuest()
                                },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("skip_login_button")
                            ) {
                                Text(
                                    text = "Skip • Guest Mode",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // App Logo & Title Section with staggered GPU entrance
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.widthIn(max = 480.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    val p = emblemProgress.value
                                    alpha = p
                                    val s = 0.84f + 0.16f * p
                                    scaleX = s
                                    scaleY = s
                                    translationY = (1f - p) * 20f
                                }
                                .size(96.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .then(
                                    if (useRealGlass) {
                                        Modifier
                                            .recordsLiquidGlass(
                                                backdrop = loginBackdrop,
                                                shape = RoundedCornerShape(28.dp),
                                                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                                            )
                                            .border(1.dp, cardBorderBrush, RoundedCornerShape(28.dp))
                                    } else {
                                        Modifier
                                            .background(
                                                color = if (isAmoledLogin) Color(0xFF14161A) else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                                shape = RoundedCornerShape(28.dp)
                                            )
                                            .border(1.dp, cardBorderBrush, RoundedCornerShape(28.dp))
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            AppBrandLogo(
                                size = 76.dp,
                                shape = RoundedCornerShape(22.dp),
                                elevation = 0.dp,
                                contentDescription = "BaagBaan Boi Logo"
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.graphicsLayer {
                                val p = titleProgress.value
                                alpha = p
                                translationY = (1f - p) * 16f
                            }
                        ) {
                            Text(
                                text = "BaagBaan Boi",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp,
                                    letterSpacing = 0.4.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("app_logo_title")
                            )

                            Text(
                                text = "Orchard & Horticulture Management System",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(26.dp))

                    // Main Optical Liquid Glass Login Card
                    Box(
                        modifier = Modifier
                            .widthIn(max = 480.dp)
                            .graphicsLayer {
                                val p = cardProgress.value
                                alpha = p
                                translationY = (1f - p) * 28f
                            }
                            .then(cardSurfaceModifier)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isSignUpMode) "Create Account" else "Welcome Back",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isSignUpMode) {
                                        "Sync your orchard records safely to the cloud"
                                    } else {
                                        "Sign in to sync bookings, payments & contacts"
                                    },
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            AnimatedVisibility(
                                visible = errorMessage != null,
                                enter = fadeIn(tween(180)) + expandVertically(),
                                exit = fadeOut(tween(140)) + shrinkVertically()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.92f),
                                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 220.dp)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    Text(
                                        text = errorMessage ?: "",
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isSignUpMode,
                                enter = fadeIn(tween(180)) + expandVertically(),
                                exit = fadeOut(tween(140)) + shrinkVertically()
                            ) {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text("Full Name") },
                                    placeholder = { Text("Enter your name") },
                                    leadingIcon = {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Name Icon",
                                            tint = accentColor
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_name_input"),
                                    shape = inputShape,
                                    colors = glassFieldColors
                                )
                            }

                            // Email Field
                            OutlinedTextField(
                                value = email,
                                onValueChange = {
                                    email = it
                                    errorMessage = null
                                },
                                label = { Text("Email Address") },
                                placeholder = { Text("e.g. farmer@baagbaan.com") },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = "Email Icon",
                                        tint = accentColor
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_email_input"),
                                shape = inputShape,
                                colors = glassFieldColors
                            )

                            // Password Field
                            OutlinedTextField(
                                value = password,
                                onValueChange = {
                                    password = it
                                    errorMessage = null
                                },
                                label = { Text("Password") },
                                placeholder = { Text("Enter password") },
                                leadingIcon = {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Lock Icon",
                                        tint = accentColor
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            haptics.play(Haptic.Tick)
                                            passwordVisible = !passwordVisible
                                        }
                                    ) {
                                        ThemedIcon(
                                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                singleLine = true,
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input"),
                                shape = inputShape,
                                colors = glassFieldColors
                            )

                            // Forgot Password Link
                            if (!isSignUpMode) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    TextButton(
                                        onClick = {
                                            haptics.play(Haptic.Tap)
                                            forgotEmailInput = email
                                            showForgotPasswordDialog = true
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("forgot_password_button")
                                    ) {
                                        Text(
                                            text = "Forgot Password?",
                                            color = accentColor,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            // Primary Login / Sign Up Glass-Accented Button
                            Button(
                                onClick = {
                                    if (email.isBlank() || password.isBlank()) {
                                        haptics.play(Haptic.Error)
                                        errorMessage = "Please enter email and password"
                                        return@Button
                                    }
                                    haptics.play(Haptic.Select)
                                    isLoading = true
                                    errorMessage = null
                                    val cleanEmail = email.trim()
                                    val auth = getAuth()

                                    if (auth == null) {
                                        isLoading = false
                                        haptics.play(Haptic.Error)
                                        val err = com.example.util.SafeFirebase.lastAuthError ?: com.example.util.SafeFirebase.lastInitError
                                        val baseErr = if (err != null) "Firebase Auth Error: ${err.javaClass.simpleName}: ${err.message}" else "Firebase Authentication is unavailable on this device."
                                        errorMessage = "$baseErr\n\n${com.example.util.SafeFirebase.getTraceString()}"
                                        return@Button
                                    }

                                    if (isSignUpMode) {
                                        val nameToSave = fullName.trim()
                                        auth.createUserWithEmailAndPassword(cleanEmail, password)
                                            .addOnCompleteListener { task ->
                                                isLoading = false
                                                if (task.isSuccessful) {
                                                    haptics.play(Haptic.Success)
                                                    val user = task.result?.user ?: auth.currentUser
                                                    if (user != null && nameToSave.isNotEmpty()) {
                                                        val profileUpdates = UserProfileChangeRequest.Builder()
                                                            .setDisplayName(nameToSave)
                                                            .build()
                                                        user.updateProfile(profileUpdates)
                                                    }
                                                    user?.sendEmailVerification()
                                                    auth.signOut()
                                                    verificationEmail = cleanEmail
                                                } else {
                                                    haptics.play(Haptic.Error)
                                                    val exception = task.exception
                                                    if (exception is FirebaseAuthUserCollisionException) {
                                                        errorMessage = "User already exists. Please sign in"
                                                    } else {
                                                        val msg = exception?.message ?: ""
                                                        if (msg.contains("already in use", ignoreCase = true) || msg.contains("exists", ignoreCase = true)) {
                                                            errorMessage = "User already exists. Please sign in"
                                                        } else if (password.length < 6) {
                                                            errorMessage = "Password should be at least 6 characters"
                                                        } else {
                                                            errorMessage = exception?.localizedMessage ?: "Sign up failed"
                                                        }
                                                    }
                                                }
                                            }
                                    } else {
                                        auth.signInWithEmailAndPassword(cleanEmail, password)
                                            .addOnCompleteListener { task ->
                                                isLoading = false
                                                if (task.isSuccessful) {
                                                    haptics.play(Haptic.Success)
                                                    val user = task.result?.user ?: auth.currentUser
                                                    if (user != null && !user.isEmailVerified) {
                                                        user.sendEmailVerification()
                                                        auth.signOut()
                                                        verificationEmail = user.email ?: cleanEmail
                                                    } else {
                                                        onLoginSuccess(user?.email ?: cleanEmail)
                                                    }
                                                } else {
                                                    haptics.play(Haptic.Error)
                                                    errorMessage = "Email or password is incorrect"
                                                }
                                            }
                                    }
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("login_primary_button"),
                                shape = buttonShape,
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = if (useRealGlass) 0.dp else 2.dp,
                                    pressedElevation = 0.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = Color.White
                                )
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Text(
                                        text = if (isSignUpMode) "Create Account" else "Login",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Divider OR
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                                Text(
                                    text = "OR",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                            }

                            // Sign in with Google Optical Liquid Glass Pill
                            OutlinedButton(
                                onClick = {
                                    haptics.play(Haptic.Select)
                                    performGoogleSignIn()
                                },
                                enabled = !isGoogleLoading,
                                modifier = googlePillModifier.testTag("google_sign_in_button"),
                                shape = buttonShape,
                                border = BorderStroke(
                                    width = 0.9.dp,
                                    brush = cardBorderBrush
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.Transparent
                                )
                            ) {
                                if (isGoogleLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = accentColor,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White,
                                            shadowElevation = 1.dp,
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "G",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 15.sp,
                                                    color = Color(0xFF4285F4)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Sign in with Google",
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Bottom Toggle mode with 48dp touch target
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.graphicsLayer {
                            alpha = cardProgress.value
                        }
                    ) {
                        Text(
                            text = if (isSignUpMode) "Already have an account?" else "Don't have an account?",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                haptics.play(Haptic.Select)
                                isSignUpMode = !isSignUpMode
                                errorMessage = null
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("toggle_signup_login_button")
                        ) {
                            Text(
                                text = if (isSignUpMode) "Log In" else "Sign Up",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    // Forgot Password Dialog
    if (showForgotPasswordDialog) {
        MorphAlertDialog(
            onDismissRequest = {
                showForgotPasswordDialog = false
                forgotSuccessMessage = null
            },
            title = {
                Text("Reset Password", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your registered email address below. We'll send you a password reset link.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = forgotEmailInput,
                        onValueChange = { forgotEmailInput = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = inputShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("forgot_email_input")
                    )

                    if (forgotSuccessMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = forgotSuccessMessage ?: "",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanEmail = forgotEmailInput.trim()
                        if (cleanEmail.isBlank()) {
                            haptics.play(Haptic.Error)
                            forgotSuccessMessage = "Please enter an email address"
                            return@Button
                        }
                        val auth = getAuth()
                        if (auth == null) {
                            haptics.play(Haptic.Error)
                            forgotSuccessMessage = "Authentication service is unavailable."
                            return@Button
                        }
                        haptics.play(Haptic.Select)
                        auth.sendPasswordResetEmail(cleanEmail)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    haptics.play(Haptic.Success)
                                    forgotSuccessMessage = "Password reset link sent to $cleanEmail"
                                } else {
                                    haptics.play(Haptic.Error)
                                    forgotSuccessMessage = task.exception?.localizedMessage ?: "Failed to send reset email"
                                }
                            }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.testTag("send_reset_link_button")
                ) {
                    Text("Send Reset Link")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptics.play(Haptic.Tap)
                        showForgotPasswordDialog = false
                        forgotSuccessMessage = null
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
