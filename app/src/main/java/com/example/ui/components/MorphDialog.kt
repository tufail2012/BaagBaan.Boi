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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
import com.example.ui.animation.glassMaterialize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.ui.animation.IosMotion
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appDialogShape
import java.util.UUID
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val MORPH_DIALOG_START_SCALE = 0.12f

data class InWindowDialogEntry(
    val id: String,
    val content: @Composable () -> Unit,
)

@Stable
class InWindowDialogHostState {
    val entries = mutableStateListOf<InWindowDialogEntry>()

    fun upsert(id: String, content: @Composable () -> Unit) {
        val existingIdx = entries.indexOfFirst { it.id == id }
        if (existingIdx >= 0) {
            entries[existingIdx] = InWindowDialogEntry(id = id, content = content)
        } else {
            entries.add(InWindowDialogEntry(id = id, content = content))
        }
    }

    fun remove(id: String) {
        entries.removeAll { it.id == id }
    }
}

val LocalInWindowDialogHost = compositionLocalOf<InWindowDialogHostState?> { null }
val LocalInWindowGlassHostAvailable = compositionLocalOf { false }

@Composable
fun InWindowDialogOverlayHost(
    hostState: InWindowDialogHostState,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        hostState.entries.forEach { entry ->
            key(entry.id) {
                entry.content()
            }
        }
    }
}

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
    val currentModifier by rememberUpdatedState(modifier)
    val currentProperties by rememberUpdatedState(properties)
    val currentContent by rememberUpdatedState(content)

    var closeRequested by remember { mutableStateOf(false) }
    var pendingAfterClose by remember { mutableStateOf<(() -> Unit)?>(null) }
    val requestClose: ((() -> Unit)?) -> Unit = remember(haptics) {
        { after ->
            if (!closeRequested) {
                haptics.play(Haptic.Tap)
                pendingAfterClose = after
                closeRequested = true
            }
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
                            animationSpec = tween(durationMillis = 80),
                        )
                    }
                    launch {
                        scaleX.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.68f, stiffness = 620f),
                        )
                    }
                    launch {
                        scaleY.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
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
                            animationSpec = spring(dampingRatio = 1f, stiffness = 980f),
                        )
                    }
                    launch {
                        scaleY.animateTo(
                            targetValue = MORPH_DIALOG_START_SCALE,
                            animationSpec = spring(dampingRatio = 1f, stiffness = 980f),
                        )
                    }
                    launch {
                        alpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 110, delayMillis = 25),
                        )
                    }
                }
                closeRequested = false
                finishClose()
            }
        }
    }

    val scrimAlpha = DisplayPreferences.dialogScrimAlpha.coerceIn(
        DisplayPreferences.MIN_DIALOG_SCRIM_ALPHA,
        DisplayPreferences.MAX_DIALOG_SCRIM_ALPHA
    )
    val blurBehindEnabled = isGlassSupported() &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.MENUS_AND_DIALOGS)

    val inWindowHost = LocalInWindowDialogHost.current
    val isAlreadyInSeparateWindow = (LocalView.current.parent as? DialogWindowProvider) != null

    if (inWindowHost != null && !isAlreadyInSeparateWindow) {
        val entryId = remember { UUID.randomUUID().toString() }
        val callerHazeState = LocalAppGlassHazeState.current
        val scrimAlphaForGlass = if (blurBehindEnabled) 0.34f else scrimAlpha
        val currentScrimAlpha by rememberUpdatedState(scrimAlphaForGlass)
        val currentSkipAnim by rememberUpdatedState(skipDialogAnim)

        DisposableEffect(inWindowHost, entryId, callerHazeState) {
            inWindowHost.upsert(entryId) {
                CompositionLocalProvider(LocalMorphDialogRequestClose provides requestClose) {
                    BackHandler(enabled = currentProperties.dismissOnBackPress && !closeRequested) {
                        requestClose(null)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                val a = if (currentSkipAnim) 1f else alpha.value
                                drawRect(Color.Black.copy(alpha = (currentScrimAlpha * a).coerceIn(0f, 1f)))
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    if (currentProperties.dismissOnClickOutside) {
                                        requestClose(null)
                                    }
                                },
                            )
                            .imePadding(),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (currentSkipAnim || alpha.value > 0.12f) {
                            Box(
                                modifier = currentModifier
                                    .graphicsLayer {
                                        this.scaleX = if (currentSkipAnim) 1f else scaleX.value
                                        this.scaleY = if (currentSkipAnim) 1f else scaleY.value
                                        this.alpha = 1f
                                        this.transformOrigin = TransformOrigin.Center
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {},
                                    ),
                            ) {
                                CompositionLocalProvider(
                                    LocalAppGlassHazeState provides (callerHazeState ?: LocalAppGlassHazeState.current)
                                ) {
                                    currentContent()
                                }
                            }
                        }
                    }
                }
            }
            onDispose {
                inWindowHost.remove(entryId)
            }
        }
        return
    }

    Dialog(
        onDismissRequest = {
            requestClose(null)
        },
        properties = properties,
    ) {
        val glassConfig = LocalLiquidGlassConfig.current
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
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
        CompositionLocalProvider(
            LocalMorphDialogRequestClose provides requestClose,
            LocalAppGlassHazeState provides null,
            LocalInsideGlassOverlay provides true
        ) {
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

/**
 * Returns true when in-window [MorphDialog] popups should render with the
 * translucent Liquid Glass surface (respecting Liquid Glass, Material 3
 * Expressive, Pure Flat, and Menus & Dialogs scope preferences).
 */
@Composable
fun isMorphDialogGlassActive(): Boolean {
    return isGlassSupported() &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.MENUS_AND_DIALOGS)
}

/**
 * Shared 3-tier Liquid Glass surface modifier for all custom [MorphDialog] cards
 * and migrated overlays:
 * - Tier 1 (in-window live glass): uses the root Haze source host via [navLiquidGlass].
 * - Tier 2 (separate dialog window / no host): frosted fill + specular sheen + rim border.
 * - Tier 3 (Material 3 Expressive / Pure Flat / glass disabled): clean solid surface + subtle border.
 *
 * Never uses cross-window glass when already inside a separate [DialogWindowProvider] window.
 */
@Composable
fun Modifier.morphDialogGlassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    solidFallbackColor: Color? = null,
): Modifier {
    val inWindowGlassHostAvailable = LocalInWindowGlassHostAvailable.current
    val isInSeparateWindow = (LocalView.current.parent as? DialogWindowProvider) != null
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val glassConfig = LocalLiquidGlassConfig.current
    val glassEnabled = isMorphDialogGlassActive()
    val useRealBackdropGlass = glassEnabled && inWindowGlassHostAvailable && !isInSeparateWindow
    val cornerShape: CornerBasedShape = (shape as? CornerBasedShape) ?: appDialogShape()

    return when {
        useRealBackdropGlass -> this
            .navLiquidGlass(
                shape = cornerShape,
                isMenu = true,
                area = LiquidGlassArea.MENUS_AND_DIALOGS
            )

        glassEnabled -> {
            val supportsWindowBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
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
            this
                .clip(cornerShape)
                .background(frostedFillColor, cornerShape)
                .background(specularSheenBrush, cornerShape)
                .border(1.25.dp, glassRimBrush, cornerShape)
        }

        else -> {
            val solidColor = solidFallbackColor
                ?: if (isAmoled) Color(0xFF121214) else MaterialTheme.colorScheme.surface
            val solidBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                alpha = if (isDark || isAmoled) 0.45f else 0.65f
            )
            this
                .clip(cornerShape)
                .background(solidColor, cornerShape)
                .border(0.75.dp, solidBorderColor, cornerShape)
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
    stackActions: Boolean = false,
) {
    val haptics = rememberHaptics()
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val cornerShape: CornerBasedShape = (shape as? CornerBasedShape) ?: appDialogShape()

    val glassEnabled = isMorphDialogGlassActive()

    val solidContainerColor = when {
        isAmoled -> Color(0xFF141416)
        containerColor != AlertDialogDefaults.containerColor && containerColor != Color.Transparent -> containerColor
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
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
                .glassMaterialize(visible = true, initialScale = 0.94f)
                .morphDialogGlassSurface(
                    shape = cornerShape,
                    solidFallbackColor = solidContainerColor
                ),
            shape = cornerShape,
            color = effectiveContainerColor,
            tonalElevation = effectiveTonalElevation,
        ) {
            CompositionLocalProvider(LocalInsideGlassOverlay provides true) {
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
                if (stackActions) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.primary) {
                            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                                confirmButton()
                                dismissButton?.invoke()
                            }
                        }
                    }
                } else {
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
    }
}
