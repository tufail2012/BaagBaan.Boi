package com.example.ui.components.security

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.fragment.app.FragmentActivity
import com.example.security.AppLockManager
import com.example.security.BiometricHelper
import com.example.security.UnlockMethod
import com.example.ui.components.MorphDialog
import com.example.ui.components.ThemedIcon
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun AuthenticateVerificationDialog(
    title: String,
    subtitle: String,
    appLockManager: AppLockManager,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val fragmentActivity = context as? FragmentActivity
    val currentMethod = appLockManager.preferences.unlockMethod

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val accentColor = MaterialTheme.colorScheme.primary
    val dialogBaseBg = when {
        isAmoled -> Color(0xFF0E1016)
        isDark -> Color(0xFF151821)
        else -> Color(0xFFF6F7FA)
    }
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(dialogBaseBg) {
        {
            drawRect(dialogBaseBg)
            drawContent()
        }
    }
    val authDialogBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val dialogShape = RoundedCornerShape(28.dp)

    var enteredPin by remember { mutableStateOf("") }
    var enteredPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPatternError by remember { mutableStateOf(false) }

    fun triggerBiometric() {
        if (fragmentActivity != null && BiometricHelper.isBiometricAvailable(context)) {
            BiometricHelper.authenticate(
                activity = fragmentActivity,
                title = title,
                subtitle = subtitle,
                negativeButtonText = "Cancel",
                onSuccess = {
                    onSuccess()
                },
                onError = { _, err ->
                    errorMessage = err.toString()
                },
                onFailed = {
                    errorMessage = "Authentication failed"
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        if (currentMethod == UnlockMethod.BIOMETRIC) {
            triggerBiometric()
        }
    }

    MorphDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .clip(dialogShape)
            ) {
                // Safe in-dialog closed background-only sibling Box (zero cross-window sampling)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .layerBackdrop(authDialogBackdrop)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.11f),
                                        dialogBaseBg,
                                        Color(0xFF5E5CE6).copy(alpha = if (isDark || isAmoled) 0.12f else 0.06f)
                                    )
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .appLockGlassSurface(
                            shape = dialogShape,
                            backdrop = authDialogBackdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            area = LiquidGlassArea.MENUS_AND_DIALOGS,
                            fallbackBg = MaterialTheme.colorScheme.surface,
                            fallbackBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            isMenu = true
                        )
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    when (currentMethod) {
                        UnlockMethod.BIOMETRIC -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .appLockGlassSurface(
                                            shape = CircleShape,
                                            backdrop = authDialogBackdrop,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            fallbackBg = accentColor.copy(alpha = 0.12f),
                                            fallbackBorder = accentColor.copy(alpha = 0.30f)
                                        )
                                        .clickable { triggerBiometric() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Fingerprint,
                                        contentDescription = "Verify fingerprint",
                                        tint = accentColor,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                                Text(
                                    text = "Please verify your fingerprint",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!errorMessage.isNullOrBlank()) {
                                    Text(
                                        text = errorMessage ?: "",
                                        color = MaterialTheme.colorScheme.error,
                                        fontSize = 13.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .appLockGlassSurface(
                                            shape = CircleShape,
                                            backdrop = authDialogBackdrop,
                                            isDark = isDark,
                                            isAmoled = isAmoled,
                                            fallbackBg = accentColor.copy(alpha = 0.12f),
                                            fallbackBorder = accentColor.copy(alpha = 0.30f),
                                            accentBorder = accentColor.copy(alpha = 0.45f)
                                        )
                                        .clickable { triggerBiometric() }
                                        .padding(horizontal = 18.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Retry Biometric",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                }
                            }
                        }

                        UnlockMethod.PIN -> {
                            PinKeypadView(
                                pinLength = 4,
                                currentPin = enteredPin,
                                onPinChange = { newPin ->
                                    errorMessage = null
                                    enteredPin = newPin
                                    if (newPin.length == 4) {
                                        if (appLockManager.verifyCredential(newPin)) {
                                            onSuccess()
                                        } else {
                                            errorMessage = "Incorrect PIN"
                                            enteredPin = ""
                                        }
                                    }
                                },
                                errorMessage = errorMessage,
                                backdrop = authDialogBackdrop
                            )
                        }

                        UnlockMethod.PATTERN -> {
                            PatternLockView(
                                onPatternCompleted = { patternNodes ->
                                    val patternString = patternNodes.joinToString("-")
                                    if (appLockManager.verifyCredential(patternString)) {
                                        isPatternError = false
                                        errorMessage = null
                                        onSuccess()
                                    } else {
                                        isPatternError = true
                                        errorMessage = "Incorrect pattern"
                                    }
                                },
                                isError = isPatternError,
                                errorMessage = errorMessage,
                                backdrop = authDialogBackdrop
                            )
                        }

                        UnlockMethod.PASSWORD -> {
                            PasswordLockView(
                                password = enteredPassword,
                                onPasswordChange = {
                                    enteredPassword = it
                                    errorMessage = null
                                },
                                onUnlock = {
                                    if (appLockManager.verifyCredential(enteredPassword)) {
                                        onSuccess()
                                    } else {
                                        errorMessage = "Incorrect password"
                                    }
                                },
                                errorMessage = errorMessage,
                                backdrop = authDialogBackdrop
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

