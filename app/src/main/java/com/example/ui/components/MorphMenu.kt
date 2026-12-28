package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import com.example.ui.animation.IosMotion
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.profileMenuLiquidGlass
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LocalLiquidGlassConfig
import dev.chrisbanes.haze.HazeState
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val MORPH_BLOB_SCALE = 0.20f

internal enum class MorphRecoilKind { OPEN, CLOSE }

internal data class MorphRecoilEvent(val kind: MorphRecoilKind, val id: Int)

/**
 * Animatable-backed state holder driving a crisp iOS 27 liquid jelly recoil / micro-shake
 * on a dropdown trigger button when its menu absorbs back into it, plus a subtle
 * press-release lift when opening.
 *
 * Strictly non-blocking: tapping the button mid-recoil always responds immediately.
 */
@Stable
class MorphTriggerRecoilController(
    internal val intensity: Float = 1f,
) {
    internal val scaleX = Animatable(1f)
    internal val scaleY = Animatable(1f)
    internal val translationX = Animatable(0f)
    internal val translationY = Animatable(0f)
    internal val rotationZ = Animatable(0f)

    internal var event by mutableStateOf<MorphRecoilEvent?>(null)
        private set
    private var nextId = 0

    fun triggerOpen() {
        event = MorphRecoilEvent(MorphRecoilKind.OPEN, ++nextId)
    }

    fun triggerClose() {
        event = MorphRecoilEvent(MorphRecoilKind.CLOSE, ++nextId)
    }

    internal suspend fun playOpen() {
        val startScale = 1f - 0.06f * intensity
        scaleX.snapTo(startScale)
        scaleY.snapTo(startScale)
        translationX.snapTo(0f)
        translationY.snapTo(0f)
        rotationZ.snapTo(0f)
        coroutineScope {
            launch {
                scaleX.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.58f, stiffness = 640f),
                )
            }
            launch {
                scaleY.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.58f, stiffness = 640f),
                )
            }
        }
    }

    internal suspend fun playClose(density: Density) {
        val s = intensity.coerceIn(0f, 1f)
        val impulseScaleX = 1f - 0.14f * s // 0.86f at full intensity
        val impulseScaleY = 1f + 0.10f * s // 1.10f at full intensity
        val dipPx = with(density) { (2.5f * s).dp.toPx() }
        val shakeLeftPx = with(density) { (-1.8f * s).dp.toPx() }
        val shakeRightPx = with(density) { (1.4f * s).dp.toPx() }
        val shakeRecoverPx = with(density) { (-0.6f * s).dp.toPx() }
        val impulseRotation = 2.4f * s

        scaleX.snapTo(impulseScaleX)
        scaleY.snapTo(impulseScaleY)
        translationX.snapTo(0f)
        translationY.snapTo(dipPx)
        rotationZ.snapTo(impulseRotation)
        coroutineScope {
            launch {
                scaleX.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.36f, stiffness = 620f),
                )
            }
            launch {
                scaleY.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.38f, stiffness = 580f),
                )
            }
            launch {
                translationY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.40f, stiffness = 560f),
                )
            }
            launch {
                translationX.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 180
                        0f at 0
                        shakeLeftPx at 38
                        shakeRightPx at 86
                        shakeRecoverPx at 136
                        0f at 180
                    },
                )
            }
            launch {
                rotationZ.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.38f, stiffness = 520f),
                )
            }
        }
    }

    internal suspend fun snapRest() {
        scaleX.snapTo(1f)
        scaleY.snapTo(1f)
        translationX.snapTo(0f)
        translationY.snapTo(0f)
        rotationZ.snapTo(0f)
    }
}

@Composable
fun rememberMorphTriggerRecoilController(intensity: Float = 1f): MorphTriggerRecoilController {
    return remember(intensity) { MorphTriggerRecoilController(intensity = intensity) }
}

/**
 * Standalone trigger recoil modifier driven purely by [expanded] transitions.
 * For exact collision sync on outside-tap and Back dismissals, prefer passing a
 * [MorphTriggerRecoilController] to both [morphMenuTriggerRecoil] and [MorphPopupMenu].
 */
@Composable
fun rememberMorphTriggerRecoil(expanded: Boolean): Modifier {
    return Modifier.morphMenuTriggerRecoil(expanded = expanded, controller = null)
}

/**
 * Applies the synchronized iOS 27 liquid jelly recoil / micro-shake to a dropdown trigger button
 * using `graphicsLayer` so all frame updates run at 120Hz with zero recomposition.
 */
@Composable
fun Modifier.morphMenuTriggerRecoil(
    expanded: Boolean,
    controller: MorphTriggerRecoilController? = null,
): Modifier {
    val context = LocalContext.current
    val density = LocalDensity.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipAnim = reduceMotion || !DisplayPreferences.animationsEnabled || !DisplayPreferences.popupAnimationsEnabled
    val resolvedController = controller ?: remember { MorphTriggerRecoilController() }
    val isStandalone = controller == null

    if (isStandalone) {
        var wasExpanded by remember { mutableStateOf(expanded) }
        LaunchedEffect(expanded, skipAnim) {
            if (expanded == wasExpanded) return@LaunchedEffect
            val transitionToOpen = expanded && !wasExpanded
            wasExpanded = expanded
            if (skipAnim) {
                resolvedController.snapRest()
            } else if (transitionToOpen) {
                resolvedController.playOpen()
            } else {
                // Delay so recoil aligns with the shrinking menu landing back on the button.
                delay(90L)
                resolvedController.playClose(density)
            }
        }
    } else {
        val currentEvent = resolvedController.event
        LaunchedEffect(currentEvent?.id, skipAnim) {
            val ev = currentEvent ?: return@LaunchedEffect
            if (skipAnim) {
                resolvedController.snapRest()
                return@LaunchedEffect
            }
            when (ev.kind) {
                MorphRecoilKind.OPEN -> resolvedController.playOpen()
                MorphRecoilKind.CLOSE -> resolvedController.playClose(density)
            }
        }
    }

    return this.graphicsLayer {
        if (skipAnim) {
            this.scaleX = 1f
            this.scaleY = 1f
            this.translationX = 0f
            this.translationY = 0f
            this.rotationZ = 0f
        } else {
            this.scaleX = resolvedController.scaleX.value
            this.scaleY = resolvedController.scaleY.value
            this.translationX = resolvedController.translationX.value
            this.translationY = resolvedController.translationY.value
            this.rotationZ = resolvedController.rotationZ.value
        }
    }
}

/**
 * Convenience overload when synchronized directly with a [MorphTriggerRecoilController]
 * attached to [MorphPopupMenu] or [MorphMenu].
 */
@Composable
fun Modifier.morphMenuTriggerRecoil(
    controller: MorphTriggerRecoilController,
): Modifier = morphMenuTriggerRecoil(expanded = false, controller = controller)

/**
 * Provides the sibling backdrop layer (such as the chat screen's `chatGlass`)
 * so [MorphMenu] can apply the same `glassModifier` without changing its
 * required parameter signature.
 */
val LocalMorphMenuBackdrop = compositionLocalOf<Backdrop?> { null }

/**
 * In-window overlay controller allowing [MorphPopupMenu] to render inside the
 * Activity window above all screens and outside every `layerBackdrop` / `hazeSource`
 * so Liquid Glass refraction stays real without cross-window RenderNode crashes.
 */
class MorphMenuOverlayController {
    internal val overlays = mutableStateMapOf<Any, @Composable () -> Unit>()

    fun put(key: Any, content: @Composable () -> Unit) {
        overlays[key] = content
    }

    fun remove(key: Any) {
        overlays.remove(key)
    }
}

val LocalMorphMenuOverlayController = staticCompositionLocalOf<MorphMenuOverlayController?> { null }

@Composable
fun MorphMenuOverlayHost(
    controller: MorphMenuOverlayController,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        controller.overlays.values.forEach { overlayContent ->
            overlayContent()
        }
    }
}

private data class MorphMenuPlacement(
    val leftPx: Float,
    val topPx: Float,
    val transformOrigin: TransformOrigin,
    val originDeltaX: Float = 0f,
    val originDeltaY: Float = 0f,
)

private fun computeMorphMenuPlacement(
    density: Density,
    width: Dp,
    anchorBounds: Rect,
    hostWindowOffset: Offset,
    hostSize: IntSize,
    panelSize: IntSize,
): MorphMenuPlacement {
    val panelWidthPx = if (panelSize.width > 0) {
        panelSize.width
    } else {
        with(density) { width.roundToPx() }
    }
    val panelHeightPx = panelSize.height
    val gapPx = with(density) { 8.dp.toPx() }
    val marginPx = with(density) { 10.dp.toPx() }

    val hasValidAnchor = anchorBounds.width > 0f && anchorBounds.height > 0f
    val localAnchor = if (hasValidAnchor) {
        anchorBounds.translate(-hostWindowOffset.x, -hostWindowOffset.y)
    } else {
        Rect.Zero
    }

    val minX = marginPx
    val maxX = if (hostSize.width > 0) {
        (hostSize.width - panelWidthPx - marginPx).coerceAtLeast(minX)
    } else {
        Float.MAX_VALUE
    }
    val panelLeftPx = if (hasValidAnchor) {
        (localAnchor.right - panelWidthPx).coerceIn(minX, maxX)
    } else if (hostSize.width > 0) {
        maxX
    } else {
        minX
    }

    val minY = marginPx
    val maxY = if (hostSize.height > 0 && panelHeightPx > 0) {
        (hostSize.height - panelHeightPx - marginPx).coerceAtLeast(minY)
    } else {
        Float.MAX_VALUE
    }
    val panelTopPx = if (hasValidAnchor) {
        val belowTop = localAnchor.bottom + gapPx
        val runsPastBottom = hostSize.height > 0 &&
            panelHeightPx > 0 &&
            belowTop + panelHeightPx > hostSize.height - marginPx
        val desiredTop = if (runsPastBottom) {
            localAnchor.top - gapPx - panelHeightPx
        } else {
            belowTop
        }
        desiredTop.coerceIn(minY, maxY)
    } else {
        minY
    }

    val originX = if (panelWidthPx > 0 && hasValidAnchor) {
        ((localAnchor.center.x - panelLeftPx) / panelWidthPx.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }
    val originY = if (panelHeightPx > 0 && hasValidAnchor) {
        ((localAnchor.center.y - panelTopPx) / panelHeightPx.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    // Offset the shrinking/expanding blob so its pivot meets the exact trigger center despite the resting gap.
    val maxDeltaPx = with(density) { 64.dp.toPx() }
    val originDeltaX = if (panelWidthPx > 0 && hasValidAnchor) {
        val pivotScreenX = panelLeftPx + originX * panelWidthPx
        (localAnchor.center.x - pivotScreenX).coerceIn(-maxDeltaPx, maxDeltaPx)
    } else {
        0f
    }
    val originDeltaY = if (panelHeightPx > 0 && hasValidAnchor) {
        val pivotScreenY = panelTopPx + originY * panelHeightPx
        (localAnchor.center.y - pivotScreenY).coerceIn(-maxDeltaPx, maxDeltaPx)
    } else {
        0f
    }
    return MorphMenuPlacement(
        leftPx = panelLeftPx,
        topPx = panelTopPx,
        transformOrigin = TransformOrigin(originX, originY),
        originDeltaX = originDeltaX,
        originDeltaY = originDeltaY,
    )
}

@Composable
fun MorphPopupMenu(
    expanded: Boolean,
    anchorBounds: Rect = Rect.Zero,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    panelModifier: Modifier = Modifier,
    width: Dp = 220.dp,
    panelShape: CornerBasedShape = RoundedCornerShape(20.dp),
    backdrop: Backdrop? = null,
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    triggerRecoil: MorphTriggerRecoilController? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayController = LocalMorphMenuOverlayController.current
    val dropdownBackdrop = LocalDropdownGlassBackdrop.current
    val resolvedDropdownBackdrop = dropdownBackdrop
    val callerBackdrop = backdrop ?: LocalMorphMenuBackdrop.current ?: resolvedDropdownBackdrop
    val callerHazeState = hazeState ?: LocalAppGlassHazeState.current

    val density = LocalDensity.current
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val currentExpanded by rememberUpdatedState(expanded)
    val currentAnchorBounds by rememberUpdatedState(anchorBounds)
    val currentModifier by rememberUpdatedState(modifier)
    val currentPanelModifier by rememberUpdatedState(panelModifier)
    val currentWidth by rememberUpdatedState(width)
    val currentPanelShape by rememberUpdatedState(panelShape)
    val currentCallerBackdrop by rememberUpdatedState(callerBackdrop)
    val currentCallerHazeState by rememberUpdatedState(callerHazeState)
    val currentTriggerRecoil by rememberUpdatedState(triggerRecoil)
    val currentContent by rememberUpdatedState(content)
    val menuKey = remember { Any() }

    val haptics = rememberHaptics()
    LaunchedEffect(expanded) {
        if (expanded) haptics.play(Haptic.Expand)
    }

    var isPresent by remember { mutableStateOf(expanded) }
    var closeRequested by remember { mutableStateOf(false) }
    var previousExpanded by remember { mutableStateOf(expanded) }

    if (expanded && !previousExpanded) {
        isPresent = true
        closeRequested = false
    }
    previousExpanded = expanded

    val shouldBeOpen = expanded && !closeRequested

    if (overlayController != null) {
        val overlayContent: @Composable () -> Unit = remember(menuKey, density) {
            {
                val overlayShouldBeOpen = currentExpanded && !closeRequested
                var hostWindowOffset by remember { mutableStateOf(Offset.Zero) }
                var hostSize by remember { mutableStateOf(IntSize.Zero) }
                var panelSize by remember { mutableStateOf(IntSize.Zero) }

                val placement = computeMorphMenuPlacement(
                    density = density,
                    width = currentWidth,
                    anchorBounds = currentAnchorBounds,
                    hostWindowOffset = hostWindowOffset,
                    hostSize = hostSize,
                    panelSize = panelSize,
                )

                BackHandler(enabled = isPresent && overlayShouldBeOpen) {
                    closeRequested = true
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { coords ->
                            hostWindowOffset = coords.positionInWindow()
                            hostSize = coords.size
                        },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { closeRequested = true },
                            ),
                    )

                    MorphPanel(
                        expanded = overlayShouldBeOpen,
                        transformOrigin = placement.transformOrigin,
                        originDeltaX = placement.originDeltaX,
                        originDeltaY = placement.originDeltaY,
                        onOpenImpact = { currentTriggerRecoil?.triggerOpen() },
                        onCloseImpact = { currentTriggerRecoil?.triggerClose() },
                        onCloseFinished = {
                            isPresent = false
                            closeRequested = false
                            currentOnDismissRequest()
                        },
                        modifier = currentModifier
                            .offset { IntOffset(placement.leftPx.roundToInt(), placement.topPx.roundToInt()) },
                        panelModifier = currentPanelModifier,
                        width = currentWidth,
                        useGlassBackdrop = true,
                        requireChatGlass = false,
                        explicitBackdrop = currentCallerBackdrop,
                        popupHazeState = currentCallerHazeState,
                        isInSeparatePopupWindow = false,
                        panelShape = currentPanelShape,
                        respectPopupPref = true,
                        onSizeMeasured = { panelSize = it },
                        content = currentContent,
                    )
                }
            }
        }

        DisposableEffect(overlayController, menuKey, isPresent) {
            if (isPresent) {
                overlayController.put(menuKey, overlayContent)
            } else {
                overlayController.remove(menuKey)
            }
            onDispose {
                overlayController.remove(menuKey)
            }
        }
        return
    }

    if (!isPresent) return

    var hostWindowOffset by remember { mutableStateOf(Offset.Zero) }
    var hostSize by remember { mutableStateOf(IntSize.Zero) }
    var panelSize by remember { mutableStateOf(IntSize.Zero) }

    val placement = computeMorphMenuPlacement(
        density = density,
        width = width,
        anchorBounds = anchorBounds,
        hostWindowOffset = hostWindowOffset,
        hostSize = hostSize,
        panelSize = panelSize,
    )

    Popup(
        alignment = Alignment.TopStart,
        onDismissRequest = { closeRequested = true },
        properties = PopupProperties(
            focusable = true,
        ),
    ) {
        BackHandler(enabled = isPresent && shouldBeOpen) {
            closeRequested = true
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    hostWindowOffset = coords.positionInWindow()
                    hostSize = coords.size
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { closeRequested = true },
                    ),
            )

            MorphPanel(
                expanded = shouldBeOpen,
                transformOrigin = placement.transformOrigin,
                originDeltaX = placement.originDeltaX,
                originDeltaY = placement.originDeltaY,
                onOpenImpact = { currentTriggerRecoil?.triggerOpen() },
                onCloseImpact = { currentTriggerRecoil?.triggerClose() },
                onCloseFinished = {
                    isPresent = false
                    closeRequested = false
                    currentOnDismissRequest()
                },
                modifier = modifier
                    .offset { IntOffset(placement.leftPx.roundToInt(), placement.topPx.roundToInt()) },
                panelModifier = panelModifier,
                width = width,
                useGlassBackdrop = false,
                requireChatGlass = false,
                explicitBackdrop = null,
                popupHazeState = null,
                isInSeparatePopupWindow = true,
                panelShape = panelShape,
                respectPopupPref = true,
                onSizeMeasured = { panelSize = it },
                content = content,
            )
        }
    }
}

@Composable
fun MorphMenu(
    expanded: Boolean,
    anchorBounds: Rect,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    panelModifier: Modifier = Modifier,
    width: Dp = 220.dp,
    triggerRecoil: MorphTriggerRecoilController? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val currentTriggerRecoil by rememberUpdatedState(triggerRecoil)

    val haptics = rememberHaptics()
    LaunchedEffect(expanded) {
        if (expanded) haptics.play(Haptic.Expand)
    }

    var isPresent by remember { mutableStateOf(expanded) }
    var closeRequested by remember { mutableStateOf(false) }
    var previousExpanded by remember { mutableStateOf(expanded) }

    if (expanded && !previousExpanded) {
        isPresent = true
        closeRequested = false
    }
    previousExpanded = expanded

    val shouldBeOpen = expanded && !closeRequested

    BackHandler(enabled = isPresent && shouldBeOpen) {
        closeRequested = true
    }

    if (!isPresent) return

    var hostWindowOffset by remember { mutableStateOf(Offset.Zero) }
    var hostSize by remember { mutableStateOf(IntSize.Zero) }
    var panelSize by remember { mutableStateOf(IntSize.Zero) }

    val placement = computeMorphMenuPlacement(
        density = density,
        width = width,
        anchorBounds = anchorBounds,
        hostWindowOffset = hostWindowOffset,
        hostSize = hostSize,
        panelSize = panelSize,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(20f)
            .onGloballyPositioned { coords ->
                hostWindowOffset = coords.positionInWindow()
                hostSize = coords.size
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { closeRequested = true },
                )
                .testTag("conversation_more_menu_outside_dismiss"),
        )

        MorphPanel(
            expanded = shouldBeOpen,
            transformOrigin = placement.transformOrigin,
            originDeltaX = placement.originDeltaX,
            originDeltaY = placement.originDeltaY,
            onOpenImpact = { currentTriggerRecoil?.triggerOpen() },
            onCloseImpact = { currentTriggerRecoil?.triggerClose() },
            onCloseFinished = {
                isPresent = false
                closeRequested = false
                currentOnDismissRequest()
            },
            modifier = modifier
                .offset { IntOffset(placement.leftPx.roundToInt(), placement.topPx.roundToInt()) },
            panelModifier = panelModifier,
            width = width,
            isInSeparatePopupWindow = false,
            onSizeMeasured = { panelSize = it },
            content = content,
        )
    }
}

@Composable
private fun MorphPanel(
    expanded: Boolean,
    transformOrigin: TransformOrigin,
    onCloseFinished: () -> Unit,
    modifier: Modifier = Modifier,
    panelModifier: Modifier = Modifier,
    originDeltaX: Float = 0f,
    originDeltaY: Float = 0f,
    width: Dp = 220.dp,
    useGlassBackdrop: Boolean = true,
    requireChatGlass: Boolean = true,
    explicitBackdrop: Backdrop? = null,
    popupHazeState: HazeState? = null,
    isInSeparatePopupWindow: Boolean = false,
    panelShape: CornerBasedShape = RoundedCornerShape(20.dp),
    respectPopupPref: Boolean = false,
    onOpenImpact: (() -> Unit)? = null,
    onCloseImpact: (() -> Unit)? = null,
    onSizeMeasured: (IntSize) -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val density = LocalDensity.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    // Skip popup open and close animations when global or popup animations are disabled.
    val skipAnim = reduceMotion || !DisplayPreferences.animationsEnabled || (respectPopupPref && !DisplayPreferences.popupAnimationsEnabled)
    val currentOnCloseFinished by rememberUpdatedState(onCloseFinished)
    val currentOnOpenImpact by rememberUpdatedState(onOpenImpact)
    val currentOnCloseImpact by rememberUpdatedState(onCloseImpact)

    val initialContentOffsetYPx = with(density) { (-8).dp.toPx() }
    val exitContentOffsetYPx = with(density) { (-4).dp.toPx() }

    var isMeasured by remember { mutableStateOf(false) }

    val scaleX = remember { Animatable(MORPH_BLOB_SCALE) }
    val scaleY = remember { Animatable(MORPH_BLOB_SCALE) }
    val alpha = remember { Animatable(0f) }
    val cornerProgress = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val contentScale = remember { Animatable(0.94f) }
    val contentOffsetY = remember(initialContentOffsetYPx) { Animatable(initialContentOffsetYPx) }
    val cornerShapeCache = remember {
        object {
            var lastRadiusPx: Float = -1f
            var shape: RoundedCornerShape = RoundedCornerShape(0f)
        }
    }

    LaunchedEffect(expanded, isMeasured, skipAnim) {
        if (expanded) {
            if (!isMeasured) {
                scaleX.snapTo(MORPH_BLOB_SCALE)
                scaleY.snapTo(MORPH_BLOB_SCALE)
                alpha.snapTo(0f)
                cornerProgress.snapTo(0f)
                contentAlpha.snapTo(0f)
                contentScale.snapTo(0.94f)
                contentOffsetY.snapTo(initialContentOffsetYPx)
                return@LaunchedEffect
            }
            if (skipAnim) {
                scaleX.snapTo(1f)
                scaleY.snapTo(1f)
                alpha.snapTo(1f)
                cornerProgress.snapTo(1f)
                contentAlpha.snapTo(1f)
                contentScale.snapTo(1f)
                contentOffsetY.snapTo(0f)
            } else {
                scaleX.snapTo(MORPH_BLOB_SCALE)
                scaleY.snapTo(MORPH_BLOB_SCALE)
                alpha.snapTo(0f)
                cornerProgress.snapTo(0f)
                contentAlpha.snapTo(0f)
                contentScale.snapTo(0.94f)
                contentOffsetY.snapTo(initialContentOffsetYPx)
                // Fire subtle press-release lift on trigger in sync with launch.
                currentOnOpenImpact?.invoke()
                coroutineScope {
                    launch {
                        alpha.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 75),
                        )
                    }
                    launch {
                        scaleX.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.64f, stiffness = 580f),
                        )
                    }
                    launch {
                        scaleY.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.66f, stiffness = 480f),
                        )
                    }
                    launch {
                        cornerProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.70f, stiffness = 500f),
                        )
                    }
                    launch {
                        contentAlpha.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 110, delayMillis = 35),
                        )
                    }
                    launch {
                        delay(35L)
                        launch {
                            contentOffsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
                            )
                        }
                        launch {
                            contentScale.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
                            )
                        }
                    }
                }
            }
        } else {
            if (!isMeasured || skipAnim) {
                scaleX.snapTo(MORPH_BLOB_SCALE)
                scaleY.snapTo(MORPH_BLOB_SCALE)
                alpha.snapTo(0f)
                cornerProgress.snapTo(0f)
                contentAlpha.snapTo(0f)
                contentScale.snapTo(0.94f)
                contentOffsetY.snapTo(initialContentOffsetYPx)
                isMeasured = false
                currentOnCloseFinished()
            } else {
                coroutineScope {
                    // Synchronize trigger button jelly recoil with the blob impact frame (~70ms).
                    if (currentOnCloseImpact != null) {
                        launch {
                            delay(70L)
                            currentOnCloseImpact?.invoke()
                        }
                    }
                    launch {
                        contentAlpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 55, delayMillis = 0),
                        )
                    }
                    launch {
                        contentOffsetY.animateTo(
                            targetValue = exitContentOffsetYPx,
                            animationSpec = tween(durationMillis = 55, delayMillis = 0),
                        )
                    }
                    launch {
                        contentScale.animateTo(
                            targetValue = 0.96f,
                            animationSpec = tween(durationMillis = 55, delayMillis = 0),
                        )
                    }
                    launch {
                        // Pinch horizontally slightly faster into trigger width.
                        scaleX.animateTo(
                            targetValue = MORPH_BLOB_SCALE,
                            animationSpec = spring(dampingRatio = 0.96f, stiffness = 820f),
                        )
                    }
                    launch {
                        // Follow slightly behind vertically like a retracting droplet.
                        scaleY.animateTo(
                            targetValue = MORPH_BLOB_SCALE,
                            animationSpec = spring(dampingRatio = 0.94f, stiffness = 700f),
                        )
                    }
                    launch {
                        cornerProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.95f, stiffness = 740f),
                        )
                    }
                    launch {
                        // Keep the shrinking glass blob solid until right as it absorbs into the trigger.
                        alpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 70, delayMillis = 55),
                        )
                    }
                }
                isMeasured = false
                currentOnCloseFinished()
            }
        }
    }

    val isDark = isAppInDarkMode()
    val glassConfig = LocalLiquidGlassConfig.current
    val surfaceOpacity = glassConfig.surfaceOpacity.coerceIn(0f, 1f)
    val fallbackFill = if (glassConfig.surfaceTintColor != Color.Unspecified) {
        glassConfig.surfaceTintColor.copy(alpha = surfaceOpacity)
    } else {
        if (isDark) Color(0x991E293B) else Color(0xB3FFFFFF)
    }
    val edgeBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.05f),
        ),
    )
    val isAmoled = isAppInAmoledMode()
    val isMaterialLook = com.example.ui.theme.MaterialLookPreference.enabled
    val menusGlassEnabled = com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
        com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
    )
    // Never resolve or sample parent-window LayerBackdrop or HazeState inside a separate Popup window.
    val backdrop = if (isInSeparatePopupWindow) {
        null
    } else {
        val dropdownBackdrop = LocalDropdownGlassBackdrop.current
        val resolvedDropdownBackdrop = dropdownBackdrop
        explicitBackdrop ?: LocalMorphMenuBackdrop.current ?: resolvedDropdownBackdrop
    }
    val effectiveHazeState = if (isInSeparatePopupWindow) {
        null
    } else {
        popupHazeState ?: LocalAppGlassHazeState.current
    }
    val glassAllowed = (if (requireChatGlass) glassConfig.chatGlassEnabled else true) && menusGlassEnabled
    val glassOn = !isInSeparatePopupWindow && useGlassBackdrop && isGlassSupported() && glassAllowed && backdrop != null
    val menuFrostedBg = if (isDark || isAmoled) Color(0xE014171E) else Color(0xEBFFFFFF)
    val menuSpecularSheen = Brush.verticalGradient(
        colors = if (isDark || isAmoled) {
            listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)
        } else {
            listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
        }
    )
    val menuRimBorder = if (isDark || isAmoled) Color.White.copy(alpha = 0.22f) else Color(0x240F172A)
    val surfaceModifier = when {
        panelModifier != Modifier -> panelModifier
        isInSeparatePopupWindow -> {
            val useTranslucentPopup = isMaterialLook || (LiquidGlassPreference.enabled && menusGlassEnabled)
            if (useTranslucentPopup) {
                Modifier
                    .shadow(
                        elevation = 12.dp,
                        shape = panelShape,
                        spotColor = Color.Black.copy(alpha = if (isDark || isAmoled) 0.46f else 0.16f),
                        ambientColor = Color.Black.copy(alpha = if (isDark || isAmoled) 0.30f else 0.10f),
                    )
                    .clip(panelShape)
                    .background(menuFrostedBg, panelShape)
                    .background(menuSpecularSheen, panelShape)
                    .border(1.dp, menuRimBorder, panelShape)
            } else {
                val solidMenuBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
                Modifier
                    .shadow(
                        elevation = 10.dp,
                        shape = panelShape,
                        spotColor = Color.Black.copy(alpha = if (isDark || isAmoled) 0.45f else 0.14f),
                        ambientColor = Color.Black.copy(alpha = if (isDark || isAmoled) 0.30f else 0.08f),
                    )
                    .clip(panelShape)
                    .background(solidMenuBg, panelShape)
                    .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), panelShape)
            }
        }
        isMaterialLook -> Modifier.material3SoftBlurSurface(
            backdrop = backdrop,
            shape = panelShape,
            blurRadius = 22.dp,
            darkAlpha = 0.68f,
            lightAlpha = 0.78f
        )
        glassOn && backdrop != null -> Modifier
            .clip(panelShape)
            .background(menuFrostedBg, panelShape)
            .background(menuSpecularSheen, panelShape)
            .navLiquidGlass(
                shape = panelShape,
                backdrop = backdrop,
                isMenu = true,
            )
            .border(1.dp, menuRimBorder, panelShape)
        !LiquidGlassPreference.enabled || !isGlassSupported() || !menusGlassEnabled -> {
            val solidMenuBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
            Modifier
                .clip(panelShape)
                .background(solidMenuBg, panelShape)
                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), panelShape)
        }
        effectiveHazeState != null -> Modifier
            .clip(panelShape)
            .background(menuFrostedBg, panelShape)
            .background(menuSpecularSheen, panelShape)
            .profileMenuLiquidGlass(hazeState = effectiveHazeState, shape = panelShape)
            .border(1.dp, menuRimBorder, panelShape)
        else -> Modifier
            .clip(panelShape)
            .then(
                when (glassConfig.glassStyle) {
                    GlassStyle.LIQUID -> Modifier.background(fallbackFill, panelShape)
                    GlassStyle.BLUR, GlassStyle.TRANSPARENT -> Modifier
                }
            )
            .border(0.5.dp, edgeBrush, panelShape)
    }

    Column(
        modifier = modifier
            .width(width)
            .onSizeChanged { size ->
                onSizeMeasured(size)
                if (size.width > 0 && size.height > 0 && !isMeasured) {
                    isMeasured = true
                }
            }
            .graphicsLayer {
                val effectiveScaleX = when {
                    !isMeasured -> MORPH_BLOB_SCALE
                    skipAnim && expanded -> 1f
                    else -> scaleX.value.coerceAtLeast(0.08f)
                }
                val effectiveScaleY = when {
                    !isMeasured -> MORPH_BLOB_SCALE
                    skipAnim && expanded -> 1f
                    else -> scaleY.value.coerceAtLeast(0.08f)
                }
                val effectiveAlpha = when {
                    !isMeasured -> 0f
                    skipAnim && expanded -> 1f
                    else -> alpha.value
                }
                val effectiveCornerProgress = when {
                    !isMeasured -> 0f
                    skipAnim && expanded -> 1f
                    else -> cornerProgress.value.coerceIn(0f, 1f)
                }
                val scaleProgressX = ((effectiveScaleX - MORPH_BLOB_SCALE) / (1f - MORPH_BLOB_SCALE)).coerceIn(0f, 1f)
                val scaleProgressY = ((effectiveScaleY - MORPH_BLOB_SCALE) / (1f - MORPH_BLOB_SCALE)).coerceIn(0f, 1f)
                this.scaleX = effectiveScaleX
                this.scaleY = effectiveScaleY
                this.alpha = effectiveAlpha
                this.translationX = originDeltaX * (1f - scaleProgressX)
                this.translationY = originDeltaY * (1f - scaleProgressY)
                this.transformOrigin = transformOrigin
                if (effectiveCornerProgress < 0.999f) {
                    val restCornerPx = panelShape.topStart.toPx(size, this)
                    val blobCornerPx = minOf(40.dp.toPx(), minOf(size.width, size.height) * 0.5f)
                        .coerceAtLeast(restCornerPx)
                    val currentCornerPx = blobCornerPx + (restCornerPx - blobCornerPx) * effectiveCornerProgress
                    if (abs(currentCornerPx - cornerShapeCache.lastRadiusPx) > 0.5f) {
                        cornerShapeCache.lastRadiusPx = currentCornerPx
                        cornerShapeCache.shape = RoundedCornerShape(currentCornerPx)
                    }
                    this.shape = cornerShapeCache.shape
                    this.clip = true
                } else {
                    this.clip = false
                }
            }
            .then(surfaceModifier)
            .clip(panelShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    if (up != null) {
                        haptics.play(Haptic.Select)
                    }
                }
            }
            .padding(vertical = 8.dp)
            .testTag("conversation_overflow_glass_menu"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val resolvedContentScale = when {
                        !isMeasured -> 0.94f
                        skipAnim && expanded -> 1f
                        else -> contentScale.value
                    }
                    this.alpha = when {
                        !isMeasured -> 0f
                        skipAnim && expanded -> 1f
                        else -> contentAlpha.value
                    }
                    this.scaleX = resolvedContentScale
                    this.scaleY = resolvedContentScale
                    this.translationY = when {
                        !isMeasured -> initialContentOffsetYPx
                        skipAnim && expanded -> 0f
                        else -> contentOffsetY.value
                    }
                },
            content = content,
        )
    }
}


