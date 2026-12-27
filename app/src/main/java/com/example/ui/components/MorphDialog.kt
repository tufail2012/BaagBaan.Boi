package com.example.ui.components

import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.ui.animation.IosMotion
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.appDialogShape
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val MORPH_DIALOG_START_SCALE = 0.12f

val LocalMorphDialogRequestClose = compositionLocalOf<((() -> Unit)?) -> Unit> {
    { after -> after?.invoke() }
}

@Composable
fun MorphDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    // Skip dialog open and close animations when global or dialog animations are disabled.
    val skipDialogAnim = reduceMotion || !DisplayPreferences.animationsEnabled || !DisplayPreferences.dialogAnimationsEnabled
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)

    var closeRequested by remember { mutableStateOf(false) }
    var pendingAfterClose by remember { mutableStateOf<(() -> Unit)?>(null) }
    val requestClose: ((() -> Unit)?) -> Unit = { after ->
        if (!closeRequested) {
            haptics.play(Haptic.Tap)
            pendingAfterClose = after
            closeRequested = true
        }
    }
    val finishClose: () -> Unit = {
        val after = pendingAfterClose
        pendingAfterClose = null
        if (after != null) after() else currentOnDismissRequest()
    }

    val scaleX = remember { Animatable(if (skipDialogAnim) 1f else MORPH_DIALOG_START_SCALE) }
    val scaleY = remember { Animatable(if (skipDialogAnim) 1f else MORPH_DIALOG_START_SCALE) }
    val alpha = remember { Animatable(if (skipDialogAnim) 1f else 0f) }

    LaunchedEffect(closeRequested, skipDialogAnim) {
        if (!closeRequested) {
            if (skipDialogAnim) {
                scaleX.snapTo(1f)
                scaleY.snapTo(1f)
                alpha.snapTo(1f)
            } else {
                scaleX.snapTo(MORPH_DIALOG_START_SCALE)
                scaleY.snapTo(MORPH_DIALOG_START_SCALE)
                alpha.snapTo(0f)
                coroutineScope {
                    launch {
                        alpha.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 90),
                        )
                    }
                    launch {
                        scaleX.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 700f),
                        )
                    }
                    launch {
                        scaleY.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                        )
                    }
                }
            }
        } else {
            if (skipDialogAnim) {
                closeRequested = false
                finishClose()
            } else {
                coroutineScope {
                    launch {
                        scaleX.animateTo(
                            targetValue = MORPH_DIALOG_START_SCALE,
                            animationSpec = spring(dampingRatio = 1f, stiffness = 900f),
                        )
                    }
                    launch {
                        scaleY.animateTo(
                            targetValue = MORPH_DIALOG_START_SCALE,
                            animationSpec = spring(dampingRatio = 1f, stiffness = 900f),
                        )
                    }
                    launch {
                        alpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 140, delayMillis = 40),
                        )
                    }
                }
                closeRequested = false
                finishClose()
            }
        }
    }

    Dialog(
        onDismissRequest = {
            requestClose(null)
        },
        properties = properties,
    ) {
        val scrimAlpha = DisplayPreferences.dialogScrimAlpha.coerceIn(
            DisplayPreferences.MIN_DIALOG_SCRIM_ALPHA,
            DisplayPreferences.MAX_DIALOG_SCRIM_ALPHA
        )
        val glassConfig = com.example.ui.theme.LocalLiquidGlassConfig.current
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        val blurBehindEnabled = isGlassSupported() &&
            LiquidGlassPreference.enabled &&
            !com.example.ui.theme.MaterialLookPreference.enabled &&
            com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
                com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
            )
        SideEffect {
            if (dialogWindow != null) {
                dialogWindow.setDimAmount(if (blurBehindEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.38f else scrimAlpha)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    try {
                        if (blurBehindEnabled) {
                            val blurPx = (glassConfig.blurRadius * 3.2f).toInt().coerceIn(48, 80)
                            dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                            dialogWindow.attributes = dialogWindow.attributes.apply {
                                blurBehindRadius = blurPx
                            }
                        } else {
                            dialogWindow.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                            dialogWindow.attributes = dialogWindow.attributes.apply {
                                blurBehindRadius = 0
                            }
                        }
                    } catch (_: Exception) {
                        // Safe no-op on OEM ROMs that restrict cross-window blur
                    }
                }
            }
        }
        CompositionLocalProvider(LocalMorphDialogRequestClose provides requestClose) {
            BackHandler(enabled = properties.dismissOnBackPress && !closeRequested) {
                requestClose(null)
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                if (properties.dismissOnClickOutside) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    requestClose(null)
                                },
                            ),
                    )
                }

                Box(
                    modifier = modifier
                        .graphicsLayer {
                            this.scaleX = if (skipDialogAnim) 1f else scaleX.value
                            this.scaleY = if (skipDialogAnim) 1f else scaleY.value
                            this.alpha = if (skipDialogAnim) 1f else alpha.value
                            this.transformOrigin = TransformOrigin.Center
                        },
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
fun MorphAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: Shape = appDialogShape(),
    containerColor: Color = AlertDialogDefaults.containerColor,
    tonalElevation: Dp = AlertDialogDefaults.TonalElevation,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
) {
    val haptics = rememberHaptics()
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val cornerShape: CornerBasedShape = (shape as? CornerBasedShape) ?: appDialogShape()

    val isMaterialLook = com.example.ui.theme.MaterialLookPreference.enabled
    val menusGlassEnabled = com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
        com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
    )
    val glassEnabled = isGlassSupported() && LiquidGlassPreference.enabled && !isMaterialLook && menusGlassEnabled

    val glassConfig = com.example.ui.theme.LocalLiquidGlassConfig.current
    val supportsWindowBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    // Self-contained translucent Liquid Glass fill paired with API 31+ native FLAG_BLUR_BEHIND window blur.
    // On API < 31 (no native cross-window blur), fall back to a safe 92% frosted fill so dialogs stay legible.
    val baseGlassTint = if (glassConfig.surfaceTintColor != Color.Unspecified && glassConfig.surfaceTintColor.alpha > 0f) {
        glassConfig.surfaceTintColor.copy(alpha = 1f)
    } else when {
        isAmoled -> Color(0xFF101216)
        isDark -> Color(0xFF181B22)
        else -> Color.White
    }
    val frostedAlpha = if (supportsWindowBlur) {
        if (isDark || isAmoled) {
            (0.78f + glassConfig.surfaceOpacity * 0.14f).coerceIn(0.84f, 0.92f)
        } else {
            (0.84f + glassConfig.surfaceOpacity * 0.10f).coerceIn(0.88f, 0.94f)
        }
    } else {
        0.95f
    }
    val frostedFillColor = baseGlassTint.copy(alpha = frostedAlpha)
    val specularSheenBrush = Brush.verticalGradient(
        colors = if (isDark || isAmoled) {
            listOf(
                Color.White.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.03f),
                Color.White.copy(alpha = 0.09f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.72f),
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.36f)
            )
        }
    )
    val rimColor = if (glassConfig.highlightColor != Color.Unspecified && glassConfig.highlightColor.alpha > 0f) {
        glassConfig.highlightColor.copy(alpha = 1f)
    } else {
        Color.White
    }
    val rimStrength = glassConfig.highlightOpacity.coerceIn(0.35f, 1f)
    val glassRimBrush = if (isDark || isAmoled) {
        Brush.verticalGradient(
            colors = listOf(
                rimColor.copy(alpha = (0.48f * rimStrength).coerceIn(0.22f, 0.65f)),
                rimColor.copy(alpha = (0.14f * rimStrength).coerceIn(0.08f, 0.25f)),
                rimColor.copy(alpha = (0.28f * rimStrength).coerceIn(0.14f, 0.40f))
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.88f),
                Color(0x260F172A),
                Color.White.copy(alpha = 0.52f)
            )
        )
    }

    val solidContainerColor = when {
        isAmoled -> Color(0xFF141416)
        containerColor != AlertDialogDefaults.containerColor && containerColor != Color.Transparent -> containerColor
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val solidBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (isDark || isAmoled) 0.45f else 0.65f
    )

    val dialogGlassModifier = if (glassEnabled) {
        Modifier
            .clip(cornerShape)
            .background(frostedFillColor, cornerShape)
            .background(specularSheenBrush, cornerShape)
            .border(1.25.dp, glassRimBrush, cornerShape)
    } else {
        // Material 3 Soft Blur / Pure Flat / MENUS_AND_DIALOGS scope OFF
        Modifier
            .clip(cornerShape)
            .background(solidContainerColor, cornerShape)
            .border(0.75.dp, solidBorderColor, cornerShape)
    }

    val effectiveContainerColor = if (glassEnabled) Color.Transparent else solidContainerColor
    val effectiveTonalElevation = if (glassEnabled || isAmoled) 0.dp else tonalElevation

    val iconColor = if (glassEnabled || isDark || isAmoled) {
        if (isDark || isAmoled) Color.White else Color(0xFF111827)
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val titleColor = if (glassEnabled || isDark || isAmoled) {
        if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val bodyColor = if (glassEnabled || isDark || isAmoled) {
        if (isDark || isAmoled) Color(0xFFE5E7EB) else Color(0xFF334155)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    MorphDialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        Surface(
            modifier = modifier
                .padding(horizontal = 24.dp)
                .widthIn(min = 280.dp, max = 560.dp)
                .fillMaxWidth()
                .then(dialogGlassModifier),
            shape = cornerShape,
            color = effectiveContainerColor,
            tonalElevation = effectiveTonalElevation,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 16.dp),
                    ) {
                        CompositionLocalProvider(LocalContentColor provides iconColor) {
                            icon()
                        }
                    }
                }
                if (title != null) {
                    Box(
                        modifier = Modifier
                            .align(if (icon == null) Alignment.Start else Alignment.CenterHorizontally)
                            .padding(bottom = 16.dp),
                    ) {
                        CompositionLocalProvider(LocalContentColor provides titleColor) {
                            ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
                                title()
                            }
                        }
                    }
                }
                if (text != null) {
                    Box(
                        modifier = Modifier
                            .weight(weight = 1f, fill = false)
                            .padding(bottom = 24.dp)
                            .align(Alignment.Start),
                    ) {
                        CompositionLocalProvider(LocalContentColor provides bodyColor) {
                            ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                                text()
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                                if (up != null) {
                                    haptics.play(Haptic.Tap)
                                }
                            }
                        },
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.primary) {
                        ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                            dismissButton?.invoke()
                            confirmButton()
                        }
                    }
                }
            }
        }
    }
}
