package com.example.ui.components

import android.os.Build
import android.view.ViewConfiguration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
import com.example.ui.components.backdrop.drawBackdrop
import com.example.ui.components.backdrop.effects.runtimeShaderEffect
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LOUPE_WIDTH_DP = 116f
private const val LOUPE_HEIGHT_DP = 56f
private const val LOUPE_OFFSET_Y_DP = -68f
private const val LOUPE_ZOOM = 1.38f
private const val LOUPE_RIM_RATIO = 0.22f
private const val LOUPE_HOLD_DELAY_MS = 230L

/**
 * AGSL iOS-style Liquid Glass Loupe shader (API 33+):
 * - Magnifies the live backdrop centered beneath the cursor (`zoom = 1.38`).
 * - Applies smooth SDF capsule meniscus edge refraction across the outer 22% rim.
 * - Adds subtle RGB chromatic dispersion along the curved rim.
 * - Renders a crisp directional Fresnel specular highlight & inner rim depth.
 */
private const val GLASS_LOUPE_AGSL_SHADER = """
uniform shader content;
uniform float2 size;
uniform float zoom;
uniform float rimWidthRatio;
uniform float isDark;

float sdCapsule(float2 p, float2 halfSize, float radius) {
    float2 q = abs(p) - (halfSize - float2(radius));
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - radius;
}

float2 safeClamp(float2 p, float2 maxSize) {
    return clamp(p, float2(0.5), max(maxSize - float2(0.5), float2(0.5)));
}

half4 main(float2 fragCoord) {
    float2 center = size * 0.5;
    float2 halfSize = max(center, float2(1.0));
    float radius = min(halfSize.x, halfSize.y);
    float2 p = fragCoord - center;

    float d = sdCapsule(p, halfSize, radius);
    if (d > 1.5) {
        return half4(0.0);
    }

    float rimPx = max(radius * rimWidthRatio * 2.0, 2.0);
    float edgeT = clamp(1.0 + d / rimPx, 0.0, 1.0);
    float bend = edgeT * edgeT * (3.0 - 2.0 * edgeT);

    // Numerical SDF outward normal for meniscus bending
    float dx = sdCapsule(p + float2(1.0, 0.0), halfSize, radius) - sdCapsule(p - float2(1.0, 0.0), halfSize, radius);
    float dy = sdCapsule(p + float2(0.0, 1.0), halfSize, radius) - sdCapsule(p - float2(0.0, 1.0), halfSize, radius);
    float2 grad = float2(dx, dy);
    float gradLen = max(length(grad), 0.0001);
    float2 n = grad / gradLen;

    // Base magnified sample centered directly on cursor anchor
    float2 baseSample = center + p / max(zoom, 1.0);

    // Meniscus refraction pulls samples slightly inward along the curved outer rim
    float refractStrength = min(radius * 0.42, 12.0);
    float2 refractOffset = -n * (bend * refractStrength);

    // Subtle optical chromatic dispersion right at the outer rim
    float dispAmount = bend * bend * 2.2;
    float2 uvR = safeClamp(baseSample + refractOffset + n * dispAmount, size);
    float2 uvG = safeClamp(baseSample + refractOffset, size);
    float2 uvB = safeClamp(baseSample + refractOffset - n * dispAmount, size);

    half4 sR = content.eval(uvR);
    half4 sG = content.eval(uvG);
    half4 sB = content.eval(uvB);
    half3 refracted = half3(sR.r, sG.g, sB.b);

    // Subtle optical tint lift for legibility over dark, AMOLED, and light surfaces
    half3 glassTint = mix(half3(1.0, 1.0, 1.0), half3(0.92, 0.96, 1.0), half(0.35));
    half tintAlpha = (isDark > 0.5) ? half(0.06) : half(0.09);
    half3 color = mix(refracted, glassTint, tintAlpha);

    // Directional Fresnel specular rim (top-left bright, bottom-right subtle cool bounce)
    float2 lightDir = normalize(float2(-0.55, -0.83));
    float ndl = dot(n, lightDir);
    float rimGlow = pow(edgeT, 3.0);
    float topHighlight = max(ndl, 0.0) * rimGlow;
    float bottomBounce = max(-ndl, 0.0) * rimGlow * 0.45;
    float innerEdge = smoothstep(0.68, 1.0, edgeT) * ((isDark > 0.5) ? 0.28 : 0.42);
    float specular = topHighlight * ((isDark > 0.5) ? 0.72 : 0.88) + bottomBounce * 0.35 + innerEdge * 0.32;

    color += half3(1.0, 1.0, 1.0) * half(specular);

    // Subtle dark inner meniscus shade along the bottom edge for tangible glass thickness
    float lowerShade = max(-ndl, 0.0) * smoothstep(0.45, 0.98, edgeT) * ((isDark > 0.5) ? 0.22 : 0.14);
    color *= half(1.0 - lowerShade);

    // Crisp anti-aliased capsule edge
    float mask = clamp(1.0 - d, 0.0, 1.0);
    return half4(color * half(mask), half(mask));
}
"""

@Stable
class GlassMagnifierController {
    var isVisible by mutableStateOf(false)
        private set

    var anchorInRootPx by mutableStateOf(Offset.Zero)
        private set

    private var activeOwnerId: Any? = null

    fun show(ownerId: Any, rootOffset: Offset) {
        activeOwnerId = ownerId
        anchorInRootPx = rootOffset
        isVisible = true
    }

    fun move(ownerId: Any, rootOffset: Offset) {
        if (activeOwnerId != null && activeOwnerId != ownerId) return
        activeOwnerId = ownerId
        anchorInRootPx = rootOffset
        if (!isVisible) isVisible = true
    }

    fun hide(ownerId: Any? = null) {
        if (ownerId != null && activeOwnerId != null && activeOwnerId != ownerId) return
        isVisible = false
        activeOwnerId = null
    }
}

val LocalGlassMagnifierController = compositionLocalOf<GlassMagnifierController?> { null }

/**
 * Translates a [LayerBackdrop] so [getAnchorInRootPx] maps directly to the center
 * of the loupe composable (`size.width / 2, size.height / 2`) with zero coordinate
 * drift during scale/fade spring animations.
 */
private class LoupeOffsetBackdrop(
    private val source: LayerBackdrop,
    private val getAnchorInRootPx: () -> Offset
) : Backdrop {
    override val isCoordinatesDependent: Boolean = true

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?
    ) {
        if (source.isRecording) return
        val layerOrigin = try {
            source.layerCoordinates?.takeIf { it.isAttached }?.positionInRoot() ?: Offset.Zero
        } catch (_: Exception) {
            Offset.Zero
        }
        val anchor = getAnchorInRootPx() - layerOrigin
        translate(
            left = size.width * 0.5f - anchor.x,
            top = size.height * 0.5f - anchor.y
        ) {
            drawLayer(source.graphicsLayer)
        }
    }
}

/**
 * Root-level floating Glass Text Magnifier overlay rendered ABOVE all liquid glass surfaces
 * (including dialogs) and OUTSIDE the sampled [backdrop] layer so there is zero cyclic crash.
 */
@Composable
fun GlassTextMagnifierOverlay(
    controller: GlassMagnifierController,
    backdrop: LayerBackdrop,
    modifier: Modifier = Modifier
) {
    val config = LocalLiquidGlassConfig.current
    val enabled = LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        config.glassTextMagnifierEnabled

    LaunchedEffect(enabled) {
        if (!enabled && controller.isVisible) {
            controller.hide()
        }
    }

    val animScale = remember { Animatable(0.72f) }
    val animAlpha = remember { Animatable(0f) }
    val visible = enabled && controller.isVisible

    LaunchedEffect(visible) {
        coroutineScope {
            if (visible) {
                launch {
                    animScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.68f,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                launch {
                    animAlpha.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 120)
                    )
                }
            } else {
                launch {
                    animScale.animateTo(
                        targetValue = 0.72f,
                        animationSpec = tween(durationMillis = 110)
                    )
                }
                launch {
                    animAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 95)
                    )
                }
            }
        }
    }

    if (!visible && animAlpha.value <= 0.01f) return

    val density = LocalDensity.current
    val isDark = isAppInDarkMode() || isAppInAmoledMode()
    val loupeShape = remember { RoundedCornerShape(percent = 50) }
    val anchorState = rememberUpdatedState(controller.anchorInRootPx)
    val loupeBackdrop = remember(backdrop) {
        LoupeOffsetBackdrop(
            source = backdrop,
            getAnchorInRootPx = { anchorState.value }
        )
    }

    val rimBrush = remember(isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.58f else 0.85f),
                Color.White.copy(alpha = if (isDark) 0.18f else 0.28f),
                Color.Black.copy(alpha = if (isDark) 0.30f else 0.12f)
            )
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val loupeWidthPx = with(density) { LOUPE_WIDTH_DP.dp.toPx() }
        val loupeHeightPx = with(density) { LOUPE_HEIGHT_DP.dp.toPx() }
        val offsetYPx = with(density) { LOUPE_OFFSET_Y_DP.dp.toPx() }
        val edgeMarginPx = with(density) { 10.dp.toPx() }
        val topSafeMarginPx = with(density) { 28.dp.toPx() }
        val containerWidthPx = with(density) { maxWidth.toPx() }
        val containerHeightPx = with(density) { maxHeight.toPx() }

        val anchor = controller.anchorInRootPx
        val desiredLeft = anchor.x - loupeWidthPx * 0.5f
        val topAbove = anchor.y + offsetYPx - loupeHeightPx * 0.5f
        val desiredTop = if (topAbove < topSafeMarginPx) {
            anchor.y - offsetYPx - loupeHeightPx * 0.5f
        } else {
            topAbove
        }
        val clampedLeft = desiredLeft.coerceIn(
            edgeMarginPx,
            (containerWidthPx - loupeWidthPx - edgeMarginPx).coerceAtLeast(edgeMarginPx)
        )
        val clampedTop = desiredTop.coerceIn(
            topSafeMarginPx,
            (containerHeightPx - loupeHeightPx - edgeMarginPx).coerceAtLeast(topSafeMarginPx)
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(clampedLeft.roundToInt(), clampedTop.roundToInt()) }
                .size(width = LOUPE_WIDTH_DP.dp, height = LOUPE_HEIGHT_DP.dp)
                .graphicsLayer {
                    val s = animScale.value
                    scaleX = s
                    scaleY = s
                    alpha = animAlpha.value.coerceIn(0f, 1f)
                }
                .shadow(
                    elevation = 14.dp,
                    shape = loupeShape,
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.28f),
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.35f else 0.16f)
                )
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBackdrop(
                            backdrop = loupeBackdrop,
                            shape = { loupeShape },
                            effects = {
                                runtimeShaderEffect(
                                    key = "GlassLoupeShader",
                                    shaderString = GLASS_LOUPE_AGSL_SHADER,
                                    uniformShaderName = "content"
                                ) {
                                    setFloatUniform("size", size.width, size.height)
                                    setFloatUniform("zoom", LOUPE_ZOOM)
                                    setFloatUniform("rimWidthRatio", LOUPE_RIM_RATIO)
                                    setFloatUniform("isDark", if (isDark) 1f else 0f)
                                }
                            },
                            highlight = null,
                            shadow = null,
                            backdropScale = 1f
                        )
                        .border(0.85.dp, rimBrush, loupeShape)
                )
            } else {
                // Clean Canvas magnified fallback for API 26–32
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(loupeShape)
                        .border(1.dp, rimBrush, loupeShape)
                ) {
                    if (!backdrop.isRecording) {
                        val layerOrigin = try {
                            backdrop.layerCoordinates?.takeIf { it.isAttached }?.positionInRoot()
                                ?: Offset.Zero
                        } catch (_: Exception) {
                            Offset.Zero
                        }
                        val localAnchor = anchorState.value - layerOrigin
                        val center = Offset(size.width * 0.5f, size.height * 0.5f)
                        scale(scaleX = LOUPE_ZOOM, scaleY = LOUPE_ZOOM, pivot = center) {
                            translate(
                                left = center.x - localAnchor.x,
                                top = center.y - localAnchor.y
                            ) {
                                drawLayer(backdrop.graphicsLayer)
                            }
                        }
                    }
                    drawRect(
                        color = if (isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.12f),
                        size = size
                    )
                }
            }
        }
    }
}

/**
 * Passively tracks pointer long-press / horizontal cursor drags on text input fields
 * (`PointerEventPass.Initial`, never consuming events) so cursor placement, text
 * selection handles, and the IME keyboard work identically while the iOS-style liquid
 * glass loupe floats crisply above the dragged finger.
 */
fun Modifier.glassTextMagnifier(enabled: Boolean = true): Modifier = composed {
    val controller = LocalGlassMagnifierController.current ?: return@composed this
    val config = LocalLiquidGlassConfig.current
    val active = enabled &&
        LiquidGlassPreference.enabled &&
        !MaterialLookPreference.enabled &&
        config.glassTextMagnifierEnabled

    val ownerId = remember { Any() }
    val view = LocalView.current
    val touchSlop = remember(view) { ViewConfiguration.get(view.context).scaledTouchSlop.toFloat() }
    val density = LocalDensity.current
    val horizActivationPx = remember(density) { with(density) { 10.dp.toPx() } }
    val scope = rememberCoroutineScope()
    var fieldCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    DisposableEffect(active, controller, ownerId) {
        onDispose {
            controller.hide(ownerId)
        }
    }

    if (!active) return@composed this

    this
        .onGloballyPositioned { coords ->
            fieldCoordinates = coords
        }
        .pointerInput(ownerId, controller, touchSlop, horizActivationPx) {
            awaitPointerEventScope {
                var trackingPointerId: PointerId? = null
                var downPosition = Offset.Zero
                var lastPosition = Offset.Zero
                var showingLoupe = false
                var canceledByVerticalScroll = false
                var holdJob: Job? = null

                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val changes = event.changes

                    if (trackingPointerId == null) {
                        val down = changes.firstOrNull { it.pressed && !it.previousPressed }
                        if (down != null) {
                            trackingPointerId = down.id
                            downPosition = down.position
                            lastPosition = down.position
                            showingLoupe = false
                            canceledByVerticalScroll = false
                            holdJob?.cancel()
                            val capturedId = down.id
                            holdJob = scope.launch {
                                delay(LOUPE_HOLD_DELAY_MS)
                                if (trackingPointerId == capturedId && !canceledByVerticalScroll && !showingLoupe) {
                                    val coords = fieldCoordinates?.takeIf { it.isAttached }
                                    if (coords != null) {
                                        showingLoupe = true
                                        controller.show(ownerId, coords.localToRoot(lastPosition))
                                    }
                                }
                            }
                        }
                        continue
                    }

                    val activeChange = changes.firstOrNull { it.id == trackingPointerId }
                    if (activeChange == null || !activeChange.pressed) {
                        holdJob?.cancel()
                        holdJob = null
                        if (showingLoupe) {
                            controller.hide(ownerId)
                        }
                        trackingPointerId = null
                        showingLoupe = false
                        canceledByVerticalScroll = false
                        continue
                    }

                    lastPosition = activeChange.position
                    if (canceledByVerticalScroll) continue

                    val dx = activeChange.position.x - downPosition.x
                    val dy = activeChange.position.y - downPosition.y

                    if (!showingLoupe) {
                        // Cancel cleanly on vertical scrolling so form drags never trigger the loupe
                        if (abs(dy) > touchSlop * 1.4f && abs(dy) > abs(dx) * 1.25f) {
                            canceledByVerticalScroll = true
                            holdJob?.cancel()
                            holdJob = null
                            continue
                        }
                        val isHorizontalDrag = abs(dx) >= horizActivationPx && abs(dx) >= abs(dy) * 1.1f
                        if (isHorizontalDrag) {
                            holdJob?.cancel()
                            holdJob = null
                            val coords = fieldCoordinates?.takeIf { it.isAttached }
                            if (coords != null) {
                                showingLoupe = true
                                controller.show(ownerId, coords.localToRoot(activeChange.position))
                            }
                        }
                    } else {
                        val coords = fieldCoordinates?.takeIf { it.isAttached }
                        if (coords != null) {
                            controller.move(ownerId, coords.localToRoot(activeChange.position))
                        } else {
                            controller.hide(ownerId)
                            showingLoupe = false
                        }
                    }
                }
            }
        }
}
