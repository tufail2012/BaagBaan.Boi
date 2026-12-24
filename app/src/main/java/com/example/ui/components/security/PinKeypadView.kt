package com.example.ui.components.security

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ThemedIcon
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.kyant.backdrop.backdrops.LayerBackdrop

private val PinErrorRed = Color(0xFFFF453A)

private val KeySubLabels = mapOf(
    "2" to "ABC",
    "3" to "DEF",
    "4" to "GHI",
    "5" to "JKL",
    "6" to "MNO",
    "7" to "PQRS",
    "8" to "TUV",
    "9" to "WXYZ"
)

@Composable
fun PinKeypadView(
    pinLength: Int = 4,
    currentPin: String,
    onPinChange: (String) -> Unit,
    errorMessage: String? = null,
    onBiometricClick: (() -> Unit)? = null,
    backdrop: LayerBackdrop? = null,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val accentColor = MaterialTheme.colorScheme.primary
    val primaryText = if (isDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val subText = if (isDark || isAmoled) Color.White.copy(alpha = 0.55f) else Color(0xFF64748B)
    val dotEmptyBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.35f) else Color(0xFF0F172A).copy(alpha = 0.25f)

    val shakeOffset = remember { Animatable(0f) }
    val dotPopScales = remember(pinLength) { List(pinLength) { Animatable(1f) } }

    LaunchedEffect(currentPin.length) {
        val lastIdx = currentPin.length - 1
        if (lastIdx in dotPopScales.indices) {
            dotPopScales[lastIdx].snapTo(1f)
            dotPopScales[lastIdx].animateTo(
                targetValue = 1.25f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessHigh)
            )
            dotPopScales[lastIdx].animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium)
            )
        }
    }

    LaunchedEffect(errorMessage) {
        if (!errorMessage.isNullOrBlank()) {
            haptics.play(Haptic.Error)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    0f at 0
                    -14f at 50
                    14f at 110
                    -10f at 180
                    10f at 240
                    -5f at 300
                    0f at 360
                }
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Animated PIN Dots Indicator Pill (Liquid Glass) ───────────────────
        Box(
            modifier = Modifier
                .graphicsLayer { translationX = shakeOffset.value.dp.toPx() }
                .padding(vertical = 12.dp)
                .appLockGlassSurface(
                    shape = CircleShape,
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    fallbackBg = if (isDark || isAmoled) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.80f),
                    fallbackBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.07f),
                    accentBorder = if (!errorMessage.isNullOrBlank()) PinErrorRed.copy(alpha = 0.55f) else null
                )
                .padding(horizontal = 24.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until pinLength) {
                    val isFilled = i < currentPin.length
                    val scale = dotPopScales[i].value
                    val dotFill = when {
                        !errorMessage.isNullOrBlank() -> PinErrorRed
                        isFilled -> accentColor
                        else -> Color.Transparent
                    }
                    val dotBorder = when {
                        !errorMessage.isNullOrBlank() -> PinErrorRed
                        isFilled -> accentColor
                        else -> dotEmptyBorder
                    }

                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(CircleShape)
                            .background(dotFill, CircleShape)
                            .border(1.5.dp, dotBorder, CircleShape)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ── Apple iOS Circular Frosted Glass Keypad ───────────────────────────
        val keyRows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf(if (onBiometricClick != null) "BIO" else "", "0", "DEL")
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (row in keyRows) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (key in row) {
                        when (key) {
                            "DEL" -> {
                                GlassKeyCircle(
                                    onClick = {
                                        if (currentPin.isNotEmpty()) {
                                            haptics.play(Haptic.Tick)
                                            onPinChange(currentPin.dropLast(1))
                                        }
                                    },
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    isSubtle = true,
                                    backdrop = backdrop,
                                    testTag = "keypad_delete"
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Backspace",
                                        tint = primaryText.copy(alpha = if (currentPin.isNotEmpty()) 1f else 0.4f),
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                            "BIO" -> {
                                GlassKeyCircle(
                                    onClick = {
                                        haptics.play(Haptic.Tick)
                                        onBiometricClick?.invoke()
                                    },
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    isSubtle = true,
                                    backdrop = backdrop,
                                    testTag = "keypad_biometric"
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Fingerprint,
                                        contentDescription = "Biometric Unlock",
                                        tint = accentColor,
                                        modifier = Modifier.size(29.dp)
                                    )
                                }
                            }
                            "" -> {
                                Spacer(modifier = Modifier.size(72.dp))
                            }
                            else -> {
                                val sub = KeySubLabels[key]
                                GlassKeyCircle(
                                    onClick = {
                                        if (currentPin.length < pinLength) {
                                            haptics.play(Haptic.Tick)
                                            onPinChange(currentPin + key)
                                        }
                                    },
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    isSubtle = false,
                                    backdrop = backdrop,
                                    testTag = "keypad_digit_$key"
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = key,
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = primaryText,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                        if (sub != null) {
                                            Text(
                                                text = sub,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                letterSpacing = 1.4.sp,
                                                color = subText
                                            )
                                        }
                                    }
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
private fun GlassKeyCircle(
    onClick: () -> Unit,
    isDark: Boolean,
    isAmoled: Boolean,
    isSubtle: Boolean,
    backdrop: LayerBackdrop?,
    testTag: String,
    content: @Composable () -> Unit
) {
    val isDarkOrAmoled = isDark || isAmoled
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessHigh),
        label = "PinKeyScale"
    )

    val bgColor = when {
        isSubtle && isPressed -> if (isDarkOrAmoled) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.06f)
        isSubtle -> Color.Transparent
        isDarkOrAmoled -> Color.White.copy(alpha = if (isPressed) 0.22f else 0.10f)
        else -> if (isPressed) Color(0xFFE2E8F0) else Color.White
    }
    val borderColor = when {
        isSubtle -> Color.Transparent
        isDarkOrAmoled -> Color.White.copy(alpha = 0.18f)
        else -> Color.Black.copy(alpha = 0.08f)
    }

    Box(
        modifier = Modifier
            .size(72.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (!isSubtle) {
                    Modifier.appLockGlassSurface(
                        shape = CircleShape,
                        backdrop = backdrop,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        fallbackBg = bgColor,
                        fallbackBorder = borderColor,
                        borderWidth = 0.6.dp
                    )
                } else {
                    Modifier
                        .clip(CircleShape)
                        .background(bgColor, CircleShape)
                }
            )
            .then(
                if (!isSubtle && isPressed) {
                    Modifier.background(
                        if (isDarkOrAmoled) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.35f),
                        CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
