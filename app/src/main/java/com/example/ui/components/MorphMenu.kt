package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LocalLiquidGlassConfig
import dev.chrisbanes.haze.HazeState
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val MORPH_BLOB_SCALE = 0.20f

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
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayController = LocalMorphMenuOverlayController.current
    val dropdownBackdrop = LocalDropdownGlassBackdrop.current
    val resolvedDropdownBackdrop = remember(dropdownBackdrop) { dropdownBackdrop?.asVendoredBackdrop() }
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
    val currentContent by rememberUpdatedState(content)
    val menuKey = remember { Any() }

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
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)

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
    onSizeMeasured: (IntSize) -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    // Skip popup open and close animations when global or popup animations are disabled.
    val skipAnim = reduceMotion || !DisplayPreferences.animationsEnabled || (respectPopupPref && !DisplayPreferences.popupAnimationsEnabled)
    val currentOnCloseFinished by rememberUpdatedState(onCloseFinished)

    val initialContentOffsetYPx = with(density) { (-6).dp.toPx() }
    val exitContentOffsetYPx = with(density) { (-4).dp.toPx() }

    var isMeasured by remember { mutableStateOf(false) }

    val scaleX = remember { Animatable(MORPH_BLOB_SCALE) }
    val scaleY = remember { Animatable(MORPH_BLOB_SCALE) }
    val alpha = remember { Animatable(0f) }
    val cornerProgress = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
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
                contentOffsetY.snapTo(initialContentOffsetYPx)
                return@LaunchedEffect
            }
            if (skipAnim) {
                scaleX.snapTo(1f)
                scaleY.snapTo(1f)
                alpha.snapTo(1f)
                cornerProgress.snapTo(1f)
                contentAlpha.snapTo(1f)
                contentOffsetY.snapTo(0f)
            } else {
                scaleX.snapTo(MORPH_BLOB_SCALE)
                scaleY.snapTo(MORPH_BLOB_SCALE)
                alpha.snapTo(0f)
                cornerProgress.snapTo(0f)
                contentAlpha.snapTo(0f)
                contentOffsetY.snapTo(initialContentOffsetYPx)
                coroutineScope {
                    launch {
                        alpha.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 110),
                        )
                    }
                    launch {
                        scaleX.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.74f, stiffness = 680f),
                        )
                    }
                    launch {
                        scaleY.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                        )
                    }
                    launch {
                        cornerProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.80f, stiffness = 480f),
                        )
                    }
                    launch {
                        contentAlpha.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 140, delayMillis = 55),
                        )
                    }
                    launch {
                        contentOffsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 160, delayMillis = 55),
                        )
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
                contentOffsetY.snapTo(initialContentOffsetYPx)
                isMeasured = false
                currentOnCloseFinished()
            } else {
                coroutineScope {
                    launch {
                        contentAlpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 80, delayMillis = 0),
                        )
                    }
                    launch {
                        contentOffsetY.animateTo(
                            targetValue = exitContentOffsetYPx,
                            animationSpec = tween(durationMillis = 80, delayMillis = 0),
                        )
                    }
                    launch {
                        scaleX.animateTo(
                            targetValue = MORPH_BLOB_SCALE,
                            animationSpec = spring(dampingRatio = 1f, stiffness = 860f),
                        )
                    }
                    launch {
                        scaleY.animateTo(
                            targetValue = MORPH_BLOB_SCALE,
                            animationSpec = spring(dampingRatio = 1f, stiffness = 860f),
                        )
                    }
                    launch {
                        cornerProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 1f, stiffness = 860f),
                        )
                    }
                    launch {
                        alpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 130, delayMillis = 35),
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
        val resolvedDropdownBackdrop = remember(dropdownBackdrop) { dropdownBackdrop?.asVendoredBackdrop() }
        explicitBackdrop ?: LocalMorphMenuBackdrop.current ?: resolvedDropdownBackdrop
    }
    val effectiveHazeState = if (isInSeparatePopupWindow) {
        null
    } else {
        popupHazeState ?: LocalAppGlassHazeState.current
    }
    val glassAllowed = (if (requireChatGlass) glassConfig.chatGlassEnabled else true) && menusGlassEnabled
    val glassOn = !isInSeparatePopupWindow && useGlassBackdrop && isGlassSupported() && glassAllowed && backdrop != null
    val surfaceModifier = when {
        panelModifier != Modifier -> panelModifier
        isInSeparatePopupWindow -> {
            val useTranslucentPopup = !isAmoled && (
                isMaterialLook || (LiquidGlassPreference.enabled && menusGlassEnabled)
                )
            if (useTranslucentPopup) {
                val frostedBg = if (isDark) Color(0xEB1A1F26) else Color(0xF2FFFFFF)
                Modifier
                    .shadow(
                        elevation = 12.dp,
                        shape = panelShape,
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.42f else 0.16f),
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.28f else 0.10f),
                    )
                    .clip(panelShape)
                    .background(frostedBg, panelShape)
                    .border(0.75.dp, edgeBrush, panelShape)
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
            backdrop = backdrop?.asKyantBackdrop(),
            shape = panelShape,
            blurRadius = 22.dp,
            darkAlpha = 0.68f,
            lightAlpha = 0.78f
        )
        glassOn && backdrop != null -> Modifier.navLiquidGlass(
            shape = panelShape,
            backdrop = backdrop,
            isMenu = true,
        )
        !LiquidGlassPreference.enabled || !isGlassSupported() || !menusGlassEnabled -> {
            val solidMenuBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
            Modifier
                .clip(panelShape)
                .background(solidMenuBg, panelShape)
                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), panelShape)
        }
        effectiveHazeState != null ->
            Modifier.profileMenuLiquidGlass(hazeState = effectiveHazeState, shape = panelShape)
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
                    else -> scaleX.value
                }
                val effectiveScaleY = when {
                    !isMeasured -> MORPH_BLOB_SCALE
                    skipAnim && expanded -> 1f
                    else -> scaleY.value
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
            .padding(vertical = 8.dp)
            .testTag("conversation_overflow_glass_menu"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    this.alpha = when {
                        !isMeasured -> 0f
                        skipAnim && expanded -> 1f
                        else -> contentAlpha.value
                    }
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


