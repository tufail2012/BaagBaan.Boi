package com.example.ui.components.security

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.components.ThemedIcon
import com.example.ui.components.TopHeaderScrollScrim
import com.example.ui.components.glassEdge
import com.example.ui.components.liquidGlassNav
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.components.rememberScrollUnderHeaderTopPadding
import com.example.data.DeviceSession
import com.example.data.DeviceSessionManager
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appSmallShape
import com.example.ui.AppThemeMode
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountSettingsScreen(
    user: FirebaseUser,
    themeMode: AppThemeMode,
    onBack: () -> Unit,
    onSwitchAccount: () -> Unit,
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit,
    onSyncNow: suspend () -> Result<Unit>,
    onUserUpdated: () -> Unit = {},
    customPaletteColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firebaseAuth = remember { FirebaseAuth.getInstance() }

    BackHandler(onBack = onBack)

    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
    }
    val isAmoled = themeMode == AppThemeMode.AMOLED ||
        (isDark && MaterialTheme.colorScheme.background == Color(0xFF000000))
    val pageBgColor = when {
        isAmoled -> Color.Black
        isDark -> MaterialTheme.colorScheme.background
        else -> Color(0xFFF2F2F7)
    }
    val isMaterialLook = MaterialLookPreference.enabled
    val isLiquidGlass = LiquidGlassPreference.enabled
    val accentTint = customPaletteColor ?: MaterialTheme.colorScheme.primary

    // Live refreshed profile state
    var displayName by remember(user.uid) {
        mutableStateOf(
            user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                ?: "BaagBaan User"
        )
    }
    val userEmail = user.email.orEmpty()
    val hasPasswordProvider = remember(user.providerData) {
        user.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
    }
    val isGoogleAccount = remember(user.providerData) {
        user.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }
    }
    val isGoogleOnly = isGoogleAccount && !hasPasswordProvider
    val memberSinceLabel = remember(user.metadata?.creationTimestamp) {
        val ts = user.metadata?.creationTimestamp ?: 0L
        if (ts > 0L) {
            SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date(ts))
        } else null
    }

    // Sync & action states
    var isSyncing by remember { mutableStateOf(false) }
    var lastSyncNote by remember(userEmail) { mutableStateOf<String?>(null) }
    var isSendingVerifyEmail by remember { mutableStateOf(false) }

    // Dialog states
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showChangeEmailDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showResetPasswordConfirm by remember { mutableStateOf(false) }
    var showSwitchAccountConfirm by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showDeleteStep1 by remember { mutableStateOf(false) }
    var showDeleteStep2 by remember { mutableStateOf(false) }
    var showReauthPromptMessage by remember { mutableStateOf<String?>(null) }

    // Active Devices & Remote Logout state
    val haptics = rememberHaptics()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentDeviceFallback = remember(context) {
        DeviceSession(
            deviceId = DeviceSessionManager.getDeviceId(context),
            deviceName = DeviceSessionManager.getDeviceName(),
            androidVersion = DeviceSessionManager.getAndroidVersionLabel(),
            appVersion = DeviceSessionManager.getAppVersionLabel(context),
            active = true,
            revoked = false,
            lastActiveAt = System.currentTimeMillis(),
            isCurrentDevice = true
        )
    }
    var activeSessions by remember(user.uid) { mutableStateOf(listOf(currentDeviceFallback)) }
    var deviceToRevoke by remember { mutableStateOf<DeviceSession?>(null) }
    var showRevokeAllConfirm by remember { mutableStateOf(false) }
    var revokingDeviceId by remember { mutableStateOf<String?>(null) }
    var isRevokingAll by remember { mutableStateOf(false) }

    DisposableEffect(user.uid) {
        val registration = DeviceSessionManager.observeActiveSessions(context, user.uid) { sessions ->
            activeSessions = if (sessions.isEmpty()) {
                listOf(currentDeviceFallback)
            } else {
                sessions
            }
        }
        onDispose {
            registration?.remove()
        }
    }

    // Non-cyclic backdrop + haze for floating pill header & progressive scroll scrim
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listState = rememberLazyListState()
    val hazeState = remember { HazeState() }
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(pageBgColor) {
        {
            drawRect(pageBgColor)
            drawContent()
        }
    }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val isHeaderScrolled by remember {
        derivedStateOf { listState.canScrollBackward }
    }
    val headerShape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pageBgColor)
            .testTag("account_settings_screen")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBgColor)
                .hazeSource(state = hazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            DisablePlatformOverscroll {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .iosElasticOverscroll(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = rememberScrollUnderHeaderTopPadding() + 8.dp,
                    bottom = navBarBottomPadding + 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ==========================================
                // TOP PROFILE HERO CARD
                // ==========================================
                item(key = "hero_profile_card") {
                    AccountHeroProfileCard(
                        displayName = displayName,
                        email = userEmail,
                        photoUrl = user.photoUrl?.toString(),
                        isEmailVerified = user.isEmailVerified,
                        isGoogleAccount = isGoogleAccount,
                        hasPasswordProvider = hasPasswordProvider,
                        memberSince = memberSinceLabel,
                        isSendingVerify = isSendingVerifyEmail,
                        accentColor = accentTint,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onVerifyEmail = {
                            if (!isSendingVerifyEmail) {
                                isSendingVerifyEmail = true
                                user.sendEmailVerification()
                                    .addOnSuccessListener {
                                        isSendingVerifyEmail = false
                                        Toast.makeText(
                                            context,
                                            "Verification link sent to $userEmail",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                    .addOnFailureListener { e ->
                                        isSendingVerifyEmail = false
                                        Toast.makeText(
                                            context,
                                            e.localizedMessage ?: "Could not send verification email",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            }
                        }
                    )
                }

                // ==========================================
                // GROUP 1: PROFILE
                // ==========================================
                item(key = "group_profile") {
                    SettingsInsetGroup(
                        title = "Profile",
                        isAmoled = isAmoled,
                        isDark = isDark
                    ) {
                        SettingsInsetRow(
                            icon = Icons.Default.Badge,
                            tileColor = Color(0xFF0A84FF),
                            title = "Edit Display Name",
                            subtitle = displayName,
                            onClick = { showEditNameDialog = true },
                            testTag = "account_edit_name_row"
                        )
                    }
                }

                // ==========================================
                // GROUP 2: SIGN-IN & SECURITY
                // ==========================================
                item(key = "group_security") {
                    SettingsInsetGroup(
                        title = "Sign-In & Security",
                        isAmoled = isAmoled,
                        isDark = isDark
                    ) {
                        SettingsInsetRow(
                            icon = Icons.Default.Email,
                            tileColor = Color(0xFF5856D6),
                            title = "Change Email Address",
                            subtitle = if (isGoogleOnly) "Managed by Google" else userEmail,
                            onClick = { showChangeEmailDialog = true },
                            testTag = "account_change_email_row"
                        )
                        SettingsInsetDivider()
                        SettingsInsetRow(
                            icon = Icons.Default.Password,
                            tileColor = Color(0xFFFF9500),
                            title = "Change Password",
                            subtitle = if (isGoogleOnly) "Set up a password via email" else "Update your login password",
                            onClick = { showChangePasswordDialog = true },
                            testTag = "account_change_password_row"
                        )
                        SettingsInsetDivider()
                        SettingsInsetRow(
                            icon = Icons.Default.LockReset,
                            tileColor = Color(0xFF30B0C7),
                            title = "Send Password Reset Email",
                            subtitle = "Email a reset link to yourself",
                            onClick = { showResetPasswordConfirm = true },
                            testTag = "account_reset_password_row"
                        )
                    }
                }

                // ==========================================
                // GROUP 3: CLOUD SYNC
                // ==========================================
                item(key = "group_cloud_sync") {
                    SettingsInsetGroup(
                        title = "Cloud Sync",
                        isAmoled = isAmoled,
                        isDark = isDark
                    ) {
                        SettingsInsetRow(
                            icon = Icons.Default.CloudSync,
                            tileColor = Color(0xFF34C759),
                            title = "Sync Data Now",
                            subtitle = when {
                                isSyncing -> "Syncing..."
                                !lastSyncNote.isNullOrBlank() -> lastSyncNote
                                userEmail.isNotBlank() -> "Synced to $userEmail"
                                else -> "Refresh your cloud records"
                            },
                            trailingContent = if (isSyncing) {
                                {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = Color(0xFF34C759)
                                    )
                                }
                            } else null,
                            onClick = {
                                if (!isSyncing) {
                                    isSyncing = true
                                    scope.launch {
                                        val result = onSyncNow()
                                        isSyncing = false
                                        if (result.isSuccess) {
                                            val timeLabel = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
                                            lastSyncNote = "Last synced at $timeLabel"
                                            Toast.makeText(context, "Data synced successfully!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                result.exceptionOrNull()?.localizedMessage ?: "Sync failed. Please try again.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            },
                            testTag = "account_sync_now_row"
                        )
                        SettingsInsetDivider()
                        SettingsInsetRow(
                            icon = Icons.Default.SwitchAccount,
                            tileColor = Color(0xFF32ADE6),
                            title = "Switch Account",
                            subtitle = "Sign in with a different account",
                            onClick = { showSwitchAccountConfirm = true },
                            testTag = "account_switch_row"
                        )
                    }
                }

                // ==========================================
                // GROUP 3B: ACTIVE DEVICES & REMOTE LOGOUT
                // ==========================================
                item(key = "group_active_devices") {
                    ActiveDevicesCard(
                        sessions = activeSessions,
                        revokingDeviceId = revokingDeviceId,
                        isRevokingAll = isRevokingAll,
                        accentColor = accentTint,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        onRevokeSingle = { device ->
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            deviceToRevoke = device
                        },
                        onRevokeAllOthers = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            showRevokeAllConfirm = true
                        }
                    )
                }

                // ==========================================
                // GROUP 4: ACCOUNT ACTIONS
                // ==========================================
                item(key = "group_actions") {
                    SettingsInsetGroup(
                        title = "Account Actions",
                        isAmoled = isAmoled,
                        isDark = isDark
                    ) {
                        SettingsInsetRow(
                            icon = Icons.AutoMirrored.Filled.ExitToApp,
                            tileColor = Color(0xFFFF3B30),
                            title = "Logout",
                            subtitle = "Sign out of this device",
                            isDestructive = true,
                            onClick = { showLogoutConfirm = true },
                            testTag = "account_logout_row"
                        )
                        SettingsInsetDivider()
                        SettingsInsetRow(
                            icon = Icons.Default.DeleteForever,
                            tileColor = Color(0xFFDC2626),
                            title = "Delete Account",
                            subtitle = "Permanently remove your account",
                            isDestructive = true,
                            onClick = { showDeleteStep1 = true },
                            testTag = "account_delete_row"
                        )
                    }
                }
            }
            }
        }

        // Progressive top scroll blur scrim
        TopHeaderScrollScrim(
            isScrolling = isHeaderScrolled,
            scrollOffset = 0f,
            hazeState = hazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBarBottomPadding + 16.dp, start = 16.dp, end = 16.dp)
        )

        // Floating pill header ("Account") respecting all 3 visual modes
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .align(Alignment.TopCenter)
                .clip(headerShape)
                .then(
                    when {
                        isLiquidGlass -> Modifier
                            .liquidGlassNav(shape = headerShape, backdrop = headerBackdrop)
                            .glassEdge(headerShape)
                        isMaterialLook -> Modifier.material3SoftBlurSurface(
                            backdrop = headerBackdrop,
                            shape = headerShape
                        )
                        else -> Modifier
                            .background(
                                color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = headerShape
                            )
                            .border(
                                width = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                shape = headerShape
                            )
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("account_settings_back_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isDark) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentTint.copy(alpha = if (isDark) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.ManageAccounts,
                        contentDescription = null,
                        tint = accentTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Account",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = (-0.3).sp
                    ),
                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    // ==========================================
    // DIALOGS
    // ==========================================

    deviceToRevoke?.let { target ->
        AlertDialog(
            onDismissRequest = { if (revokingDeviceId == null) deviceToRevoke = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = Color(0xFFFF3B30)
                )
            },
            title = { Text("Log out ${target.deviceName}?") },
            text = {
                Text("That device will be signed out of your account immediately.")
            },
            confirmButton = {
                Button(
                    enabled = revokingDeviceId == null,
                    onClick = {
                        revokingDeviceId = target.deviceId
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        scope.launch {
                            val result = runCatching {
                                DeviceSessionManager.revokeDeviceSession(user.uid, target.deviceId)
                            }
                            revokingDeviceId = null
                            deviceToRevoke = null
                            if (result.isSuccess) {
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                snackbarHostState.showSnackbar("${target.deviceName} logged out")
                            } else {
                                haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                snackbarHostState.showSnackbar(
                                    result.exceptionOrNull()?.localizedMessage ?: "Failed to log out device"
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF3B30),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_revoke_single_device_button")
                ) {
                    if (revokingDeviceId == target.deviceId) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text("Log out")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = revokingDeviceId == null,
                    onClick = { deviceToRevoke = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showRevokeAllConfirm) {
        val otherCount = activeSessions.count { !it.isCurrentDevice }
        val pluralLabel = if (otherCount == 1) "1 other device" else "$otherCount other devices"
        AlertDialog(
            onDismissRequest = { if (!isRevokingAll) showRevokeAllConfirm = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Devices,
                    contentDescription = null,
                    tint = Color(0xFFFF3B30)
                )
            },
            title = { Text("Log out from $pluralLabel?") },
            text = {
                Text("They will be signed out immediately. This device will stay logged in.")
            },
            confirmButton = {
                Button(
                    enabled = !isRevokingAll,
                    onClick = {
                        isRevokingAll = true
                        scope.launch {
                            val result = runCatching {
                                DeviceSessionManager.revokeAllOtherDevices(context, user.uid)
                            }
                            isRevokingAll = false
                            showRevokeAllConfirm = false
                            result.onSuccess { count ->
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                val label = if (count == 1) "1 other device" else "$count other devices"
                                snackbarHostState.showSnackbar("Logged out from $label")
                            }.onFailure { err ->
                                haptics.play(Haptic.Error, HapticArea.SUCCESS_AND_ALERTS)
                                snackbarHostState.showSnackbar(
                                    err.localizedMessage ?: "Could not log out other devices"
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF3B30),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_revoke_all_devices_button")
                ) {
                    if (isRevokingAll) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text("Log out all")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isRevokingAll,
                    onClick = { showRevokeAllConfirm = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showEditNameDialog) {
        EditDisplayNameDialog(
            currentName = displayName,
            onDismiss = { showEditNameDialog = false },
            onSave = { newName, onResult ->
                val request = userProfileChangeRequest {
                    this.displayName = newName
                }
                user.updateProfile(request)
                    .addOnSuccessListener {
                        displayName = newName
                        onUserUpdated()
                        onResult(null)
                        showEditNameDialog = false
                        Toast.makeText(context, "Display name updated!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        onResult(e.localizedMessage ?: "Failed to update display name")
                    }
            }
        )
    }

    if (showChangeEmailDialog) {
        if (isGoogleOnly) {
            AlertDialog(
                onDismissRequest = { showChangeEmailDialog = false },
                icon = { Icon(Icons.Default.Email, contentDescription = null) },
                title = { Text("Managed by Google") },
                text = {
                    Text(
                        "This account is linked via Google Sign-In. To change your email address, update it in your Google Account settings or switch to a different account."
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showChangeEmailDialog = false }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showChangeEmailDialog = false
                            showSwitchAccountConfirm = true
                        }
                    ) {
                        Text("Switch Account")
                    }
                }
            )
        } else {
            ChangeEmailDialog(
                currentEmail = userEmail,
                onDismiss = { showChangeEmailDialog = false },
                onSubmit = { currentPassword, newEmail, onResult ->
                    val cred = EmailAuthProvider.getCredential(userEmail, currentPassword)
                    user.reauthenticate(cred)
                        .addOnSuccessListener {
                            user.verifyBeforeUpdateEmail(newEmail)
                                .addOnSuccessListener {
                                    onResult(null)
                                    showChangeEmailDialog = false
                                    Toast.makeText(
                                        context,
                                        "Verification link sent to $newEmail. Confirm it to complete the change.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                                .addOnFailureListener { e ->
                                    onResult(e.localizedMessage ?: "Could not update email address")
                                }
                        }
                        .addOnFailureListener { e ->
                            onResult(e.localizedMessage ?: "Current password is incorrect")
                        }
                }
            )
        }
    }

    if (showChangePasswordDialog) {
        if (isGoogleOnly) {
            AlertDialog(
                onDismissRequest = { showChangePasswordDialog = false },
                icon = { Icon(Icons.Default.Password, contentDescription = null) },
                title = { Text("Set Up a Password?") },
                text = {
                    Text(
                        "You signed in with Google. We can send a password setup/reset email to $userEmail so you can also sign in with email and password."
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showChangePasswordDialog = false
                            if (userEmail.isNotBlank()) {
                                firebaseAuth.sendPasswordResetEmail(userEmail)
                                    .addOnSuccessListener {
                                        Toast.makeText(
                                            context,
                                            "Password setup email sent to $userEmail",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                    .addOnFailureListener { e ->
                                        Toast.makeText(
                                            context,
                                            e.localizedMessage ?: "Could not send email",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            }
                        }
                    ) {
                        Text("Send Email")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showChangePasswordDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        } else {
            ChangePasswordDialog(
                onDismiss = { showChangePasswordDialog = false },
                onSubmit = { currentPassword, newPassword, onResult ->
                    val cred = EmailAuthProvider.getCredential(userEmail, currentPassword)
                    user.reauthenticate(cred)
                        .addOnSuccessListener {
                            user.updatePassword(newPassword)
                                .addOnSuccessListener {
                                    onResult(null)
                                    showChangePasswordDialog = false
                                    Toast.makeText(context, "Password updated successfully!", Toast.LENGTH_SHORT).show()
                                }
                                .addOnFailureListener { e ->
                                    onResult(e.localizedMessage ?: "Could not update password")
                                }
                        }
                        .addOnFailureListener { e ->
                            onResult(e.localizedMessage ?: "Current password is incorrect")
                        }
                }
            )
        }
    }

    if (showResetPasswordConfirm) {
        AlertDialog(
            onDismissRequest = { showResetPasswordConfirm = false },
            icon = { Icon(Icons.Default.LockReset, contentDescription = null) },
            title = { Text("Send Reset Email?") },
            text = {
                Text("A password reset link will be sent to $userEmail.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetPasswordConfirm = false
                        if (userEmail.isNotBlank()) {
                            firebaseAuth.sendPasswordResetEmail(userEmail)
                                .addOnSuccessListener {
                                    Toast.makeText(
                                        context,
                                        "Password reset link sent to $userEmail",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(
                                        context,
                                        e.localizedMessage ?: "Failed to send reset email",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }
                    }
                ) {
                    Text("Send")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetPasswordConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showSwitchAccountConfirm) {
        AlertDialog(
            onDismissRequest = { showSwitchAccountConfirm = false },
            icon = { Icon(Icons.Default.SwitchAccount, contentDescription = null) },
            title = { Text("Switch Account?") },
            text = { Text("You will be signed out of $userEmail and taken to the sign-in screen.") },
            confirmButton = {
                Button(
                    onClick = {
                        showSwitchAccountConfirm = false
                        onSwitchAccount()
                    }
                ) {
                    Text("Switch")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSwitchAccountConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            icon = {
                Icon(
                    Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = Color(0xFFFF3B30)
                )
            },
            title = { Text("Logout?") },
            text = { Text("Are you sure you want to sign out of $userEmail?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF3B30),
                        contentColor = Color.White
                    )
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Account — Step 1 warning
    if (showDeleteStep1) {
        AlertDialog(
            onDismissRequest = { showDeleteStep1 = false },
            icon = {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFDC2626)
                )
            },
            title = { Text("Delete Account?") },
            text = {
                Text(
                    "Deleting your account permanently removes your sign-in credentials for $userEmail. This action cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteStep1 = false
                        showDeleteStep2 = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    )
                ) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteStep1 = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Account — Step 2 final confirmation (with password re-auth if applicable)
    if (showDeleteStep2) {
        DeleteAccountConfirmDialog(
            email = userEmail,
            requiresPassword = hasPasswordProvider,
            onDismiss = { showDeleteStep2 = false },
            onConfirmDelete = { password, onResult ->
                val performDelete = {
                    user.delete()
                        .addOnSuccessListener {
                            onResult(null)
                            showDeleteStep2 = false
                            Toast.makeText(context, "Account deleted.", Toast.LENGTH_SHORT).show()
                            onAccountDeleted()
                        }
                        .addOnFailureListener { e ->
                            if (e is FirebaseAuthRecentLoginRequiredException) {
                                onResult(null)
                                showDeleteStep2 = false
                                showReauthPromptMessage =
                                    "For security reasons, please sign out and sign in again with Google before deleting your account."
                            } else {
                                onResult(e.localizedMessage ?: "Failed to delete account")
                            }
                        }
                }
                if (hasPasswordProvider) {
                    val cred = EmailAuthProvider.getCredential(userEmail, password)
                    user.reauthenticate(cred)
                        .addOnSuccessListener { performDelete() }
                        .addOnFailureListener { e ->
                            onResult(e.localizedMessage ?: "Incorrect password")
                        }
                } else {
                    performDelete()
                }
            }
        )
    }

    if (showReauthPromptMessage != null) {
        AlertDialog(
            onDismissRequest = { showReauthPromptMessage = null },
            icon = { Icon(Icons.Default.SwitchAccount, contentDescription = null) },
            title = { Text("Recent Sign-In Required") },
            text = { Text(showReauthPromptMessage.orEmpty()) },
            confirmButton = {
                Button(
                    onClick = {
                        showReauthPromptMessage = null
                        onSwitchAccount()
                    }
                ) {
                    Text("Sign In Again")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReauthPromptMessage = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountHeroProfileCard(
    displayName: String,
    email: String,
    photoUrl: String?,
    isEmailVerified: Boolean,
    isGoogleAccount: Boolean,
    hasPasswordProvider: Boolean,
    memberSince: String?,
    isSendingVerify: Boolean,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onVerifyEmail: () -> Unit
) {
    val surfaceColor = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val initial = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "B"
    val borderStroke = BorderStroke(
        width = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = when {
                isAmoled -> 0.34f
                isDark -> 0.28f
                else -> 0.26f
            }
        )
    )

    Surface(
        shape = appCardShape(),
        color = surfaceColor,
        border = borderStroke,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("account_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accentColor, accentColor.copy(alpha = 0.72f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = initial,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = displayName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (email.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = email,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isEmailVerified) {
                    StatusBadgePill(
                        text = "Verified ✓",
                        containerColor = Color(0xFF16A34A).copy(alpha = if (isDark) 0.22f else 0.14f),
                        contentColor = if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D)
                    )
                } else {
                    StatusBadgePill(
                        text = "Unverified",
                        containerColor = Color(0xFFD97706).copy(alpha = if (isDark) 0.22f else 0.14f),
                        contentColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
                    )
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = accentColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable(enabled = !isSendingVerify, onClick = onVerifyEmail)
                    ) {
                        Text(
                            text = if (isSendingVerify) "Sending..." else "Verify Email",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                if (isGoogleAccount) {
                    StatusBadgePill(
                        text = "Google Account",
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.85f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                } else if (hasPasswordProvider) {
                    StatusBadgePill(
                        text = "Email & Password",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (isDark) 0.55f else 0.85f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            if (!memberSince.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Member since $memberSince",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun StatusBadgePill(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = containerColor
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun EditDisplayNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String, (String?) -> Unit) -> Unit
) {
    var nameInput by remember { mutableStateOf(currentName) }
    var isSaving by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        icon = { Icon(Icons.Default.Badge, contentDescription = null) },
        title = { Text("Edit Display Name") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        errorText = null
                    },
                    label = { Text("Display Name") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving && nameInput.trim().isNotEmpty(),
                onClick = {
                    val trimmed = nameInput.trim()
                    if (trimmed.isEmpty()) {
                        errorText = "Name cannot be empty"
                        return@Button
                    }
                    isSaving = true
                    onSave(trimmed) { err ->
                        isSaving = false
                        errorText = err
                    }
                }
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ChangeEmailDialog(
    currentEmail: String,
    onDismiss: () -> Unit,
    onSubmit: (currentPassword: String, newEmail: String, onResult: (String?) -> Unit) -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isWorking by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isWorking) onDismiss() },
        icon = { Icon(Icons.Default.Email, contentDescription = null) },
        title = { Text("Change Email Address") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "A verification link will be sent to your new email before it updates.",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = {
                        currentPassword = it
                        errorText = null
                    },
                    label = { Text("Current Password") },
                    singleLine = true,
                    enabled = !isWorking,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newEmail,
                    onValueChange = {
                        newEmail = it
                        errorText = null
                    },
                    label = { Text("New Email Address") },
                    singleLine = true,
                    enabled = !isWorking,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isWorking && currentPassword.isNotEmpty() && newEmail.trim().isNotEmpty(),
                onClick = {
                    val trimmedEmail = newEmail.trim()
                    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                        errorText = "Enter a valid email address"
                        return@Button
                    }
                    if (trimmedEmail.equals(currentEmail, ignoreCase = true)) {
                        errorText = "New email must be different from current email"
                        return@Button
                    }
                    isWorking = true
                    onSubmit(currentPassword, trimmedEmail) { err ->
                        isWorking = false
                        errorText = err
                    }
                }
            ) {
                if (isWorking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Send Link")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isWorking, onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onSubmit: (currentPassword: String, newPassword: String, onResult: (String?) -> Unit) -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPasswords by remember { mutableStateOf(false) }
    var isWorking by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val transformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation()

    AlertDialog(
        onDismissRequest = { if (!isWorking) onDismiss() },
        icon = { Icon(Icons.Default.Password, contentDescription = null) },
        title = { Text("Change Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = {
                        currentPassword = it
                        errorText = null
                    },
                    label = { Text("Current Password") },
                    singleLine = true,
                    enabled = !isWorking,
                    visualTransformation = transformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showPasswords = !showPasswords }) {
                            Icon(
                                imageVector = if (showPasswords) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showPasswords) "Hide passwords" else "Show passwords"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        errorText = null
                    },
                    label = { Text("New Password (min 6 chars)") },
                    singleLine = true,
                    enabled = !isWorking,
                    visualTransformation = transformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorText = null
                    },
                    label = { Text("Confirm New Password") },
                    singleLine = true,
                    enabled = !isWorking,
                    visualTransformation = transformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isWorking && currentPassword.isNotEmpty() && newPassword.isNotEmpty() && confirmPassword.isNotEmpty(),
                onClick = {
                    if (newPassword.length < 6) {
                        errorText = "New password must be at least 6 characters"
                        return@Button
                    }
                    if (newPassword != confirmPassword) {
                        errorText = "New passwords do not match"
                        return@Button
                    }
                    isWorking = true
                    onSubmit(currentPassword, newPassword) { err ->
                        isWorking = false
                        errorText = err
                    }
                }
            ) {
                if (isWorking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Update")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isWorking, onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DeleteAccountConfirmDialog(
    email: String,
    requiresPassword: Boolean,
    onDismiss: () -> Unit,
    onConfirmDelete: (password: String, onResult: (String?) -> Unit) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        icon = {
            Icon(
                Icons.Default.DeleteForever,
                contentDescription = null,
                tint = Color(0xFFDC2626)
            )
        },
        title = { Text("Final Confirmation") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (requiresPassword) {
                        "Enter your current password to permanently delete $email."
                    } else {
                        "Tap \"Delete Permanently\" to remove $email."
                    },
                    fontSize = 13.sp
                )
                if (requiresPassword) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorText = null
                        },
                        label = { Text("Current Password") },
                        singleLine = true,
                        enabled = !isDeleting,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password"
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isDeleting && (!requiresPassword || password.isNotEmpty()),
                onClick = {
                    isDeleting = true
                    onConfirmDelete(password) { err ->
                        isDeleting = false
                        errorText = err
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC2626),
                    contentColor = Color.White
                )
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("Delete Permanently")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isDeleting, onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ActiveDevicesCard(
    sessions: List<DeviceSession>,
    revokingDeviceId: String?,
    isRevokingAll: Boolean,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onRevokeSingle: (DeviceSession) -> Unit,
    onRevokeAllOthers: () -> Unit
) {
    val currentSession = sessions.firstOrNull { it.isCurrentDevice } ?: sessions.firstOrNull()
    val otherSessions = sessions.filter { !it.isCurrentDevice }
    val totalCount = sessions.size.coerceAtLeast(1)
    val countLabel = if (totalCount == 1) "1 device" else "$totalCount devices"
    val surfaceColor = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val primaryTextColor = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val subtleBorder = BorderStroke(
        width = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.36f else 0.28f)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_devices_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header row matching SettingsInsetGroup titles with live count badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.Devices,
                    contentDescription = null,
                    tint = secondaryTextColor,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "ACTIVE DEVICES",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = secondaryTextColor
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = countLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier.testTag("active_devices_count_badge")
                )
            }
        }

        Surface(
            shape = appCardShape(),
            color = surfaceColor,
            border = subtleBorder,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Current Device Row (pinned at top)
                if (currentSession != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("active_device_current_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(appSmallShape())
                                .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = "Current device",
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = currentSession.deviceName,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "This device · ${currentSession.androidVersion} · Active now",
                                fontSize = 12.sp,
                                color = secondaryTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(Color(0xFF34C759).copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Current",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark || isAmoled) Color(0xFF4ADE80) else Color(0xFF15803D)
                            )
                        }
                    }
                }

                // Other Logged-In Devices
                if (otherSessions.isNotEmpty()) {
                    otherSessions.forEach { device ->
                        SettingsInsetDivider()
                        val isBusy = revokingDeviceId == device.deviceId || isRevokingAll
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("active_device_row_${device.deviceId}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(appSmallShape())
                                    .background(
                                        if (isDark || isAmoled) Color.White.copy(alpha = 0.08f)
                                        else Color.Black.copy(alpha = 0.05f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.PhoneAndroid,
                                    contentDescription = device.deviceName,
                                    tint = secondaryTextColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = device.deviceName,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = primaryTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val relTime = DeviceSessionManager.formatRelativeLastActive(
                                    lastActiveAt = device.lastActiveAt,
                                    isCurrentDevice = false
                                )
                                Text(
                                    text = "${device.androidVersion} · $relTime",
                                    fontSize = 12.sp,
                                    color = secondaryTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = Color(0xFFFF3B30).copy(alpha = if (isDark || isAmoled) 0.18f else 0.10f),
                                border = BorderStroke(
                                    0.75.dp,
                                    Color(0xFFFF3B30).copy(alpha = if (isDark || isAmoled) 0.36f else 0.25f)
                                ),
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable(enabled = !isBusy) { onRevokeSingle(device) }
                                    .testTag("revoke_device_button_${device.deviceId}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (revokingDeviceId == device.deviceId) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(13.dp),
                                            strokeWidth = 1.8.dp,
                                            color = Color(0xFFFF3B30)
                                        )
                                    } else {
                                        Text(
                                            text = "Log out",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark || isAmoled) Color(0xFFFF6961) else Color(0xFFDC2626)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SettingsInsetDivider()

                    // Full-width "Log out from all other devices" pill button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = Color(0xFFFF3B30).copy(alpha = if (isDark || isAmoled) 0.18f else 0.10f),
                            border = BorderStroke(
                                1.dp,
                                Color(0xFFFF3B30).copy(alpha = if (isDark || isAmoled) 0.42f else 0.30f)
                            ),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable(enabled = !isRevokingAll && revokingDeviceId == null) {
                                    onRevokeAllOthers()
                                }
                                .testTag("revoke_all_other_devices_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isRevokingAll) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = if (isDark || isAmoled) Color(0xFFFF6961) else Color(0xFFDC2626)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                        contentDescription = null,
                                        tint = if (isDark || isAmoled) Color(0xFFFF6961) else Color(0xFFDC2626),
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Log out from all other devices",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark || isAmoled) Color(0xFFFF6961) else Color(0xFFDC2626)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    SettingsInsetDivider()
                    Text(
                        text = "Only this device is currently signed in.",
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}
