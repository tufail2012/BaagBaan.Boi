package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogWindowProvider
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import java.util.UUID
import kotlinx.coroutines.launch

/**
 * Provided inside [LiquidGlassBottomSheet] so sheets with `showDragHandle = false`
 * (such as NotificationCenterSheet) can attach smooth drag-down-to-dismiss physics
 * to their own custom capsule drag handle or header row.
 */
val LocalLiquidSheetDragModifier = compositionLocalOf<Modifier> { Modifier }

/**
 * Lightweight ref-counted state holder tracking active in-window [LiquidGlassBottomSheet]s
 * so the root app surface can smoothly push back with iOS 26 depth scaling.
 */
class LiquidSheetPushBackState {
    private var activeCount by mutableIntStateOf(0)

    val isActive: Boolean
        get() = activeCount > 0

    fun acquire() {
        activeCount += 1
    }

    fun release() {
        if (activeCount > 0) {
            activeCount -= 1
        }
    }
}

val LocalSheetPushBackState = staticCompositionLocalOf<LiquidSheetPushBackState?> { null }

/**
 * In-window Liquid Glass bottom sheet that renders inside [LocalInWindowDialogHost]
 * (same Activity window as the app) so it can truthfully refract the live screen
 * behind it using Haze 2.2.0 glass/blur modifiers.
 *
 * Gracefully falls back to Material 3 [ModalBottomSheet] when Liquid Glass is off,
 * Material Look is active, MENUS_AND_DIALOGS glass scope is disabled, the device does
 * not support glass, or the caller is already inside a separate Dialog window.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiquidGlassBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    showDragHandle: Boolean = true,
    fallbackContainerColor: Color? = null,
    applyNavigationBarsPadding: Boolean = true,
    area: LiquidGlassArea = LiquidGlassArea.MENUS_AND_DIALOGS,
    content: @Composable ColumnScope.() -> Unit
) {
    val inWindowHost = LocalInWindowDialogHost.current
    val inWindowGlassHostAvailable = LocalInWindowGlassHostAvailable.current
    val isAlreadyInSeparateWindow = (LocalView.current.parent as? DialogWindowProvider) != null

    val useLiquidSheet = isGlassSupported() &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(area) &&
        inWindowHost != null &&
        inWindowGlassHostAvailable &&
        !isAlreadyInSeparateWindow

    val topSheetShape = remember { RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp) }

    if (useLiquidSheet && inWindowHost != null) {
        val context = LocalContext.current
        val density = LocalDensity.current
        val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
        val skipSheetAnim = reduceMotion ||
            !DisplayPreferences.animationsEnabled ||
            !DisplayPreferences.dialogAnimationsEnabled

        val currentOnDismiss by rememberUpdatedState(onDismissRequest)
        val currentModifier by rememberUpdatedState(modifier)
        val currentTitle by rememberUpdatedState(title)
        val currentShowDragHandle by rememberUpdatedState(showDragHandle)
        val currentFallbackContainerColor by rememberUpdatedState(fallbackContainerColor)
        val currentContent by rememberUpdatedState(content)
        val currentSkipAnim by rememberUpdatedState(skipSheetAnim)
        val currentApplyNavBarsPadding by rememberUpdatedState(applyNavigationBarsPadding)
        val currentArea by rememberUpdatedState(area)

        val sheetId = remember { UUID.randomUUID().toString() }
        val progress = remember { Animatable(if (skipSheetAnim) 1f else 0f) }
        val dragOffsetY = remember { Animatable(0f) }
        var isClosing by remember { mutableStateOf(false) }
        var sheetHeightPx by remember { mutableFloatStateOf(0f) }
        val defaultSlidePx = with(density) { 420.dp.toPx() }
        val dismissThresholdPx = with(density) { 112.dp.toPx() }
        val dismissVelocityPxPerSec = with(density) { 950.dp.toPx() }

        val coroutineScope = rememberCoroutineScope()
        val requestDismiss: () -> Unit = remember(coroutineScope) {
            {
                if (!isClosing) {
                    isClosing = true
                    coroutineScope.launch {
                        if (!currentSkipAnim) {
                            progress.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 190)
                            )
                        } else {
                            progress.snapTo(0f)
                        }
                        currentOnDismiss()
                    }
                }
            }
        }

        LaunchedEffect(sheetId, skipSheetAnim) {
            if (skipSheetAnim) {
                progress.snapTo(1f)
            } else {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f)
                )
            }
        }

        DisposableEffect(inWindowHost, sheetId) {
            inWindowHost.upsert(sheetId) {
                BackHandler(enabled = !isClosing) {
                    requestDismiss()
                }

                val isDark = isAppInDarkMode()
                val isAmoled = isAppInAmoledMode()
                val resolvedFallbackBg = currentFallbackContainerColor
                    ?: if (isAmoled) Color(0xD80E1016)
                    else if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
                    else Color.White.copy(alpha = 0.88f)
                val handleColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = if (isDark) 0.42f else 0.30f
                )

                val scrimProgress = (progress.value * (1f - (dragOffsetY.value / (sheetHeightPx.takeIf { it > 0f } ?: defaultSlidePx)).coerceIn(0f, 1f))).coerceIn(0f, 1f)

                Box(modifier = Modifier.fillMaxSize()) {
                    // Dimmed scrim swallowing background taps
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.18f * scrimProgress))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = requestDismiss
                            )
                    )

                    // Sliding Liquid Glass sheet container
                    val handleDragModifier = Modifier.pointerInput(isClosing, dismissThresholdPx, dismissVelocityPxPerSec) {
                        if (isClosing) return@pointerInput
                        val velocityTracker = VelocityTracker()
                        detectVerticalDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                            },
                            onDragCancel = {
                                coroutineScope.launch {
                                    dragOffsetY.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f)
                                    )
                                }
                            },
                            onDragEnd = {
                                val velocityY = velocityTracker.calculateVelocity().y
                                val threshold = if (sheetHeightPx > 0f) {
                                    minOf(dismissThresholdPx, sheetHeightPx * 0.30f)
                                } else {
                                    dismissThresholdPx
                                }
                                if (dragOffsetY.value >= threshold || velocityY >= dismissVelocityPxPerSec) {
                                    requestDismiss()
                                } else {
                                    coroutineScope.launch {
                                        dragOffsetY.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f)
                                        )
                                    }
                                }
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                coroutineScope.launch {
                                    val next = (dragOffsetY.value + dragAmount).coerceAtLeast(0f)
                                    dragOffsetY.snapTo(next)
                                }
                            }
                        )
                    }

                    Box(
                        modifier = currentModifier
                            .align(Alignment.BottomCenter)
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .onSizeChanged { sheetHeightPx = it.height.toFloat() }
                            .graphicsLayer {
                                val travel = sheetHeightPx.takeIf { it > 0f } ?: defaultSlidePx
                                translationY = ((1f - progress.value) * travel + dragOffsetY.value).coerceAtLeast(0f)
                            }
                            .imePadding()
                            .then(
                                when {
                                    sheetHeightPx > 0f && progress.value >= 0.96f && dragOffsetY.value <= 1f -> {
                                        Modifier.navLiquidGlass(
                                            shape = topSheetShape,
                                            isMenu = true,
                                            area = currentArea,
                                            isSheet = false
                                        )
                                    }
                                    sheetHeightPx > 0f && progress.value > 0.02f -> {
                                        Modifier.navLiquidGlass(
                                            shape = topSheetShape,
                                            isMenu = false,
                                            area = currentArea,
                                            isSheet = true
                                        )
                                    }
                                    else -> {
                                        Modifier
                                            .clip(topSheetShape)
                                            .background(resolvedFallbackBg, topSheetShape)
                                    }
                                }
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { /* consume taps inside the sheet */ }
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (currentApplyNavBarsPadding) Modifier.navigationBarsPadding() else Modifier)
                        ) {
                            if (currentShowDragHandle) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(handleDragModifier)
                                        .padding(top = 12.dp, bottom = if (currentTitle != null) 8.dp else 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(40.dp)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(handleColor)
                                    )
                                }
                            }

                            currentTitle?.let { headerText ->
                                Text(
                                    text = headerText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(handleDragModifier)
                                        .padding(horizontal = 20.dp)
                                        .padding(bottom = 8.dp)
                                )
                            }

                            CompositionLocalProvider(
                                LocalLiquidSheetDragModifier provides handleDragModifier,
                                LocalInsideGlassOverlay provides true
                            ) {
                                currentContent(this)
                            }
                        }
                    }
                }
            }
            onDispose {
                inWindowHost.remove(sheetId)
            }
        }
    } else {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val resolvedContainerColor = fallbackContainerColor
            ?: if (isAppInAmoledMode()) Color(0xFF121214) else MaterialTheme.colorScheme.surfaceContainerLow

        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            shape = topSheetShape,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
            containerColor = resolvedContainerColor,
            dragHandle = if (showDragHandle) {
                {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = if (title != null) 8.dp else 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                        alpha = if (isAppInDarkMode()) 0.42f else 0.30f
                                    )
                                )
                        )
                    }
                }
            } else {
                null
            },
            modifier = modifier
        ) {
            CompositionLocalProvider(
                LocalAppGlassHazeState provides null,
                LocalInsideGlassOverlay provides true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .then(if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier)
                ) {
                    title?.let { headerText ->
                        Text(
                            text = headerText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(bottom = 8.dp)
                        )
                    }
                    content(this)
                }
            }
        }
    }
}
