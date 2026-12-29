package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.glassMaterialize
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

enum class GlassToastType { INFO, SUCCESS, WARNING, ERROR }

data class GlassToastMessage(
    val id: Long,
    val text: String,
    val type: GlassToastType = GlassToastType.INFO,
    val durationMs: Long = 2600L
)

/**
 * App-wide controller for the top floating Liquid Glass capsule toast.
 * Safe to invoke from any coroutine, ViewModel, or UI callback.
 */
object LiquidGlassToastController {
    private val idGenerator = AtomicLong(1L)
    private val _currentToast = MutableStateFlow<GlassToastMessage?>(null)
    val currentToast: StateFlow<GlassToastMessage?> = _currentToast.asStateFlow()

    fun show(
        text: String,
        type: GlassToastType = GlassToastType.INFO,
        durationMs: Long = 2600L
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        _currentToast.value = GlassToastMessage(
            id = idGenerator.getAndIncrement(),
            text = trimmed,
            type = type,
            durationMs = durationMs.coerceAtLeast(800L)
        )
    }

    fun showSuccess(text: String) = show(text = text, type = GlassToastType.SUCCESS)
    fun showWarning(text: String) = show(text = text, type = GlassToastType.WARNING)
    fun showError(text: String) = show(text = text, type = GlassToastType.ERROR)
    fun dismiss() {
        _currentToast.value = null
    }
}

private val ToastEmerald = Color(0xFF10B981)
private val ToastAmber = Color(0xFFF59E0B)

/**
 * Top floating capsule toast host mounted in the root Activity window right after
 * [InWindowDialogOverlayHost] so it sits above dialogs/sheets with live non-cyclic
 * optical Liquid Glass refraction when active.
 */
@Composable
fun LiquidGlassToastHost(
    modifier: Modifier = Modifier
) {
    val activeToast by LiquidGlassToastController.currentToast.collectAsState()
    var lastRenderedToast by remember { mutableStateOf<GlassToastMessage?>(null) }
    if (activeToast != null) {
        lastRenderedToast = activeToast
    }
    val haptics = rememberHaptics()

    LaunchedEffect(activeToast?.id) {
        val current = activeToast ?: return@LaunchedEffect
        val haptic = when (current.type) {
            GlassToastType.SUCCESS -> Haptic.Success
            GlassToastType.ERROR -> Haptic.Error
            GlassToastType.INFO, GlassToastType.WARNING -> Haptic.Tap
        }
        haptics.play(haptic, HapticArea.SUCCESS_AND_ALERTS)
        delay(current.durationMs)
        if (LiquidGlassToastController.currentToast.value?.id == current.id) {
            LiquidGlassToastController.dismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 10.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = activeToast != null,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f)
            ) { -it } + fadeIn() + scaleIn(initialScale = 0.92f),
            exit = slideOutVertically(
                animationSpec = spring(dampingRatio = 1f, stiffness = 500f)
            ) { -it } + fadeOut() + scaleOut(targetScale = 0.94f)
        ) {
            val toast = lastRenderedToast ?: return@AnimatedVisibility
            val capsuleShape = RoundedCornerShape(999.dp)
            val isDark = isAppInDarkMode()
            val isAmoled = isAppInAmoledMode()
            val iconTint = when (toast.type) {
                GlassToastType.SUCCESS -> ToastEmerald
                GlassToastType.INFO -> MaterialTheme.colorScheme.primary
                GlassToastType.WARNING -> ToastAmber
                GlassToastType.ERROR -> MaterialTheme.colorScheme.error
            }
            val iconVector = when (toast.type) {
                GlassToastType.SUCCESS -> Icons.Rounded.CheckCircle
                GlassToastType.INFO -> Icons.Rounded.Info
                GlassToastType.WARNING -> Icons.Rounded.Warning
                GlassToastType.ERROR -> Icons.Rounded.Error
            }
            val textColor = when {
                isAmoled || isDark -> Color.White
                else -> MaterialTheme.colorScheme.onSurface
            }

            Row(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .glassMaterialize(visible = activeToast != null, initialScale = 0.94f)
                    .morphDialogGlassSurface(shape = capsuleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { LiquidGlassToastController.dismiss() }
                    )
                    .padding(horizontal = 16.dp, vertical = 11.dp)
                    .testTag("liquid_glass_toast_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThemedIcon(
                    imageVector = iconVector,
                    contentDescription = toast.type.name,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = toast.text,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
