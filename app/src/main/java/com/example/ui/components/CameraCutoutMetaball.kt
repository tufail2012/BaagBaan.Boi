package com.example.ui.components

import android.graphics.Paint
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import kotlin.math.abs

/**
 * Measured front-camera punch-hole cutout geometry in window-local pixels.
 */
@Immutable
data class CameraCutoutGeometry(
    val centerXInWindow: Float,
    val centerYInWindow: Float,
    val radiusPx: Float,
    val hasHardwareCutout: Boolean
)

/**
 * Reads the device's real front-camera punch-hole cutout center from `WindowInsets.displayCutout`
 * on API 28+, falling back cleanly to top-center of the status bar when no punch-hole rect exists.
 */
@Composable
fun rememberCameraCutoutGeometry(overlayWidthPx: Float): CameraCutoutGeometry {
    val view = LocalView.current
    val density = LocalDensity.current
    val statusBarTopPx = with(density) {
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding().toPx()
    }
    val fallbackRadiusPx = with(density) { 12.dp.toPx() }
    val fallbackCenterYPx = (statusBarTopPx * 0.5f).coerceAtLeast(with(density) { 14.dp.toPx() })

    return remember(view, overlayWidthPx, statusBarTopPx, fallbackRadiusPx, fallbackCenterYPx) {
        val cutoutRect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            view.rootWindowInsets?.displayCutout?.boundingRects?.firstOrNull { rect ->
                rect.width() > 0 && rect.height() > 0 && rect.top < (statusBarTopPx * 2.5f).coerceAtLeast(160f)
            }
        } else {
            null
        }
        if (cutoutRect != null) {
            val viewPos = IntArray(2)
            view.getLocationOnScreen(viewPos)
            val cx = cutoutRect.exactCenterX() - viewPos[0]
            val cy = cutoutRect.exactCenterY() - viewPos[1]
            val r = (minOf(cutoutRect.width(), cutoutRect.height()) * 0.5f)
                .coerceIn(with(density) { 9.dp.toPx() }, with(density) { 18.dp.toPx() })
            CameraCutoutGeometry(
                centerXInWindow = cx.coerceAtLeast(0f),
                centerYInWindow = cy.coerceAtLeast(0f),
                radiusPx = r,
                hasHardwareCutout = true
            )
        } else {
            val fallbackX = if (overlayWidthPx > 0f) overlayWidthPx * 0.5f else view.width * 0.5f
            CameraCutoutGeometry(
                centerXInWindow = fallbackX.coerceAtLeast(0f),
                centerYInWindow = fallbackCenterYPx,
                radiusPx = fallbackRadiusPx,
                hasHardwareCutout = false
            )
        }
    }
}

/**
 * Extracts crisp 1–2 uppercase initials from a farmer's name for the detail avatar metaball.
 */
fun extractFarmerInitials(rawName: String): String {
    val parts = rawName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "FB"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

private const val CAMERA_METABALL_AGSL = """
    uniform float2 resolution;
    uniform float2 cutoutCenter;
    uniform float cutoutRadius;
    uniform float2 pillCenter;
    uniform float2 pillHalfSize;
    uniform float pillCornerRadius;
    uniform float smoothK;
    uniform float4 fillColor;
    uniform float4 sheenColor;
    uniform float4 rimColor;
    uniform float rimWidth;
    uniform float masterAlpha;

    float sdCircle(float2 p, float r) {
        return length(p) - r;
    }

    float sdRoundBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + float2(r);
        return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
    }

    float smin(float a, float b, float k) {
        if (k <= 0.001) return min(a, b);
        float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);
        return mix(b, a, h) - k * h * (1.0 - h);
    }

    half4 main(float2 fragCoord) {
        float dPill = sdRoundBox(fragCoord - pillCenter, pillHalfSize, pillCornerRadius);
        float d;
        if (cutoutRadius <= 0.05) {
            d = dPill;
        } else {
            float dCut = sdCircle(fragCoord - cutoutCenter, cutoutRadius);
            d = smin(dCut, dPill, smoothK);
        }

        // Analytic anti-aliased coverage
        float coverage = clamp(1.0 - smoothstep(-0.85, 0.85, d), 0.0, 1.0);
        if (coverage <= 0.001) {
            return half4(0.0);
        }

        // Vertical specular sheen inside the liquid droplet
        float normY = clamp((fragCoord.y - (pillCenter.y - pillHalfSize.y)) / max(pillHalfSize.y * 2.0, 1.0), 0.0, 1.0);
        float sheenWeight = pow(1.0 - normY, 2.2) * sheenColor.a;

        float3 rgb = mix(fillColor.rgb, sheenColor.rgb, sheenWeight);
        float alpha = clamp(fillColor.a + sheenWeight * 0.25, 0.0, 1.0);

        // Crisp 1px luminous border rim along the smooth-union contour
        float rw = max(rimWidth, 0.75);
        float rimMask = clamp(1.0 - smoothstep(0.0, rw, abs(d + rw * 0.45)), 0.0, 1.0);
        float rimStrength = rimMask * rimColor.a;
        rgb = mix(rgb, rimColor.rgb, rimStrength);
        alpha = max(alpha, rimStrength * 0.92);

        float finalA = alpha * coverage * masterAlpha;
        return half4(rgb * finalA, finalA);
    }
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class CameraMetaballShaderHolder {
    val shader = RuntimeShader(CAMERA_METABALL_AGSL)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.shader = this@CameraMetaballShaderHolder.shader
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun DrawScope.drawCameraMetaballShader(
    holder: CameraMetaballShaderHolder,
    cutoutCenterX: Float,
    cutoutCenterY: Float,
    cutoutRadius: Float,
    pillCenterX: Float,
    pillCenterY: Float,
    pillHalfW: Float,
    pillHalfH: Float,
    pillCornerRadius: Float,
    smoothK: Float,
    fillColor: Color,
    sheenColor: Color,
    rimColor: Color,
    rimWidthPx: Float,
    masterAlpha: Float
) {
    if (size.width <= 1f || size.height <= 1f || masterAlpha <= 0.005f) return
    val s = holder.shader
    s.setFloatUniform("resolution", size.width, size.height)
    s.setFloatUniform("cutoutCenter", cutoutCenterX, cutoutCenterY)
    s.setFloatUniform("cutoutRadius", cutoutRadius.coerceAtLeast(0f))
    s.setFloatUniform("pillCenter", pillCenterX, pillCenterY)
    s.setFloatUniform("pillHalfSize", pillHalfW.coerceAtLeast(0.5f), pillHalfH.coerceAtLeast(0.5f))
    s.setFloatUniform("pillCornerRadius", pillCornerRadius.coerceIn(0f, minOf(pillHalfW, pillHalfH).coerceAtLeast(0f)))
    s.setFloatUniform("smoothK", smoothK.coerceAtLeast(0f))
    s.setFloatUniform("fillColor", fillColor.red, fillColor.green, fillColor.blue, fillColor.alpha)
    s.setFloatUniform("sheenColor", sheenColor.red, sheenColor.green, sheenColor.blue, sheenColor.alpha)
    s.setFloatUniform("rimColor", rimColor.red, rimColor.green, rimColor.blue, rimColor.alpha)
    s.setFloatUniform("rimWidth", rimWidthPx.coerceAtLeast(0.75f))
    s.setFloatUniform("masterAlpha", masterAlpha.coerceIn(0f, 1f))
    // Update paint shader binding (already bound) and draw clipped to canvas bounds
    drawContext.canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, holder.paint)
}

@Immutable
private data class MetaballVisualPalette(
    val fillColor: Color,
    val sheenColor: Color,
    val rimColor: Color,
    val rimWidthDp: Float,
    val contentColor: Color
)

@Composable
private fun rememberMetaballVisualPalette(
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    isAvatarMode: Boolean
): MetaballVisualPalette {
    val isMaterialLook = MaterialLookPreference.enabled
    val isLiquidGlass = !isMaterialLook && LiquidGlassPreference.enabled
    val glassConfig = LocalLiquidGlassConfig.current
    val m3SecondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val m3OnSecondaryContainer = MaterialTheme.colorScheme.onSecondaryContainer
    val m3OutlineVariant = MaterialTheme.colorScheme.outlineVariant

    return remember(
        accentColor,
        isDark,
        isAmoled,
        isAvatarMode,
        isMaterialLook,
        isLiquidGlass,
        glassConfig.surfaceOpacity,
        glassConfig.highlightOpacity,
        m3SecondaryContainer,
        m3OnSecondaryContainer,
        m3OutlineVariant
    ) {
        when {
            isAvatarMode -> {
                val baseFill = when {
                    isLiquidGlass -> lerp(
                        if (isDark || isAmoled) Color(0xFF141820) else Color(0xFFFFFFFF),
                        accentColor,
                        if (isDark || isAmoled) 0.72f else 0.80f
                    ).copy(alpha = (0.86f + glassConfig.surfaceOpacity * 0.12f).coerceIn(0.86f, 0.96f))
                    isMaterialLook -> lerp(m3SecondaryContainer, accentColor, 0.65f)
                    isAmoled -> lerp(Color(0xFF111216), accentColor, 0.82f)
                    isDark -> lerp(Color(0xFF1B1F27), accentColor, 0.82f)
                    else -> accentColor
                }
                val sheen = if (isLiquidGlass) {
                    Color.White.copy(alpha = (0.28f + glassConfig.highlightOpacity * 0.16f).coerceIn(0.22f, 0.44f))
                } else {
                    Color.White.copy(alpha = 0.18f)
                }
                val rim = when {
                    isLiquidGlass -> Color.White.copy(alpha = (0.28f + glassConfig.highlightOpacity * 0.22f).coerceIn(0.26f, 0.52f))
                    isDark || isAmoled -> Color.White.copy(alpha = 0.22f)
                    else -> Color.White.copy(alpha = 0.36f)
                }
                MetaballVisualPalette(
                    fillColor = baseFill,
                    sheenColor = sheen,
                    rimColor = rim,
                    rimWidthDp = if (isLiquidGlass) 1.1f else 0.9f,
                    contentColor = Color.White
                )
            }

            isLiquidGlass -> {
                val fill = if (isDark || isAmoled) {
                    Color(if (isAmoled) 0xFF0A0C10 else 0xFF141820)
                        .copy(alpha = (0.80f + glassConfig.surfaceOpacity * 0.14f).coerceIn(0.82f, 0.94f))
                } else {
                    Color(0xFFFFFFFF)
                        .copy(alpha = (0.84f + glassConfig.surfaceOpacity * 0.12f).coerceIn(0.86f, 0.95f))
                }
                val sheen = Color.White.copy(
                    alpha = (if (isDark || isAmoled) 0.16f else 0.35f) + glassConfig.highlightOpacity * 0.10f
                )
                val rim = if (isDark || isAmoled) {
                    lerp(Color.White, accentColor, 0.22f)
                        .copy(alpha = (0.22f + glassConfig.highlightOpacity * 0.20f).coerceIn(0.22f, 0.46f))
                } else {
                    Color(0xFF0F172A).copy(alpha = 0.14f)
                }
                MetaballVisualPalette(
                    fillColor = fill,
                    sheenColor = sheen,
                    rimColor = rim,
                    rimWidthDp = 1.0f,
                    contentColor = if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
                )
            }

            isMaterialLook -> MetaballVisualPalette(
                fillColor = m3SecondaryContainer,
                sheenColor = Color.White.copy(alpha = if (isDark || isAmoled) 0.08f else 0.16f),
                rimColor = m3OutlineVariant.copy(alpha = if (isDark || isAmoled) 0.40f else 0.32f),
                rimWidthDp = 0.9f,
                contentColor = m3OnSecondaryContainer
            )

            else -> MetaballVisualPalette(
                fillColor = when {
                    isAmoled -> Color(0xFF111216)
                    isDark -> Color(0xFF1C2029)
                    else -> Color(0xFFFFFFFF)
                },
                sheenColor = Color.White.copy(alpha = if (isDark || isAmoled) 0.06f else 0.12f),
                rimColor = if (isDark || isAmoled) {
                    Color.White.copy(alpha = 0.18f)
                } else {
                    Color(0xFF0F172A).copy(alpha = 0.14f)
                },
                rimWidthDp = 0.9f,
                contentColor = if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
            )
        }
    }
}

/**
 * Records List Scroll-to-Top Camera Metaball Pill.
 *
 * When scrolling past item 2, a sleek liquid pill (`↑ Top · <count>`) stretches downward out of the
 * phone's front-camera punch-hole cutout via an AGSL smooth-union liquid neck and snaps cleanly into
 * a floating pill. Tapping scrolls smoothly to top and merges the pill back into the camera cutout.
 */
@Composable
fun CameraCutoutScrollTopMetaball(
    visible: Boolean,
    count: Int,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "camera_cutout_scroll_top_pill"
) {
    if (!DisplayPreferences.cameraMetaballEnabled) return

    val context = LocalContext.current
    val haptics = rememberHaptics()
    val density = LocalDensity.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled

    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (skipMotion) snap() else spring(dampingRatio = 0.74f, stiffness = 340f),
        label = "cameraCutoutScrollTopProgress"
    )

    if (!visible && progress <= 0.005f) return

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val statusBarTopPx = with(density) { statusBarTop.toPx() }
    val pillHeightDp = 30.dp
    val pillHeightPx = with(density) { pillHeightDp.toPx() }
    val restTopYPx = statusBarTopPx + with(density) { 10.dp.toPx() }
    val overlayHeightDp = statusBarTop + pillHeightDp + 30.dp

    var overlayWidthPx by remember { mutableFloatStateOf(0f) }
    var overlayOriginYInWindow by remember { mutableFloatStateOf(0f) }
    var overlayOriginXInWindow by remember { mutableFloatStateOf(0f) }
    var pillWidthPx by remember { mutableFloatStateOf(with(density) { 94.dp.toPx() }) }

    val cutout = rememberCameraCutoutGeometry(overlayWidthPx)
    val palette = rememberMetaballVisualPalette(
        accentColor = accentColor,
        isDark = isDark,
        isAmoled = isAmoled,
        isAvatarMode = false
    )
    val rimWidthPx = with(density) { palette.rimWidthDp.dp.toPx() }
    val maxSmoothKPx = with(density) { 26.dp.toPx() }

    val shaderHolder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember { CameraMetaballShaderHolder() }
    } else {
        null
    }

    val shape = remember { RoundedCornerShape(percent = 50) }
    val restCenterYLocal = (restTopYPx + pillHeightPx * 0.5f)
    val labelText = remember(count) { "Top · $count" }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(overlayHeightDp)
            .onGloballyPositioned { coords ->
                overlayWidthPx = coords.size.width.toFloat()
                val pos = coords.positionInWindow()
                overlayOriginXInWindow = pos.x
                overlayOriginYInWindow = pos.y
            }
            .drawBehind {
                val p = progress.coerceIn(0f, 1.15f)
                if (p <= 0.005f) return@drawBehind
                val cx = (cutout.centerXInWindow - overlayOriginXInWindow).coerceIn(0f, size.width)
                val cy = (cutout.centerYInWindow - overlayOriginYInWindow).coerceIn(0f, size.height)

                val pClamped = p.coerceIn(0f, 1f)
                // Neck widens between 0.15..0.60 and pinches cleanly to 0 past 0.72
                val neckFactor = when {
                    pClamped < 0.15f -> (pClamped / 0.15f)
                    pClamped < 0.55f -> 1f
                    pClamped < 0.72f -> 1f - ((pClamped - 0.55f) / 0.17f)
                    else -> 0f
                }.coerceIn(0f, 1f)

                // Cutout bubble shrinks away after detachment so nothing lingers over the real camera
                val cutPresence = when {
                    pClamped < 0.55f -> 1f
                    pClamped < 0.74f -> 1f - ((pClamped - 0.55f) / 0.19f)
                    else -> 0f
                }.coerceIn(0f, 1f)

                val travelY = cy + (restCenterYLocal - cy) * p
                val widthProgress = (p * 1.18f).coerceIn(0f, 1f)
                val startHalfW = cutout.radiusPx.coerceAtLeast(8f)
                val targetHalfW = (pillWidthPx * 0.5f).coerceAtLeast(startHalfW)
                val curHalfW = startHalfW + (targetHalfW - startHalfW) * widthProgress
                val startHalfH = cutout.radiusPx.coerceAtLeast(8f)
                val targetHalfH = pillHeightPx * 0.5f
                val curHalfH = startHalfH + (targetHalfH - startHalfH) * widthProgress
                val cornerR = minOf(curHalfW, curHalfH)

                val masterAlpha = (pClamped * 2.2f).coerceIn(0f, 1f)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shaderHolder != null) {
                    drawCameraMetaballShader(
                        holder = shaderHolder,
                        cutoutCenterX = cx,
                        cutoutCenterY = cy,
                        cutoutRadius = cutout.radiusPx * cutPresence,
                        pillCenterX = cx,
                        pillCenterY = travelY,
                        pillHalfW = curHalfW,
                        pillHalfH = curHalfH,
                        pillCornerRadius = cornerR,
                        smoothK = maxSmoothKPx * neckFactor,
                        fillColor = palette.fillColor,
                        sheenColor = palette.sheenColor,
                        rimColor = palette.rimColor,
                        rimWidthPx = rimWidthPx,
                        masterAlpha = masterAlpha
                    )
                } else {
                    // API < 33 spring fade/scale fallback capsule
                    val topLeft = Offset(cx - curHalfW, travelY - curHalfH)
                    val boxSize = Size(curHalfW * 2f, curHalfH * 2f)
                    val radius = CornerRadius(cornerR, cornerR)
                    drawRoundRect(
                        color = palette.fillColor.copy(alpha = palette.fillColor.alpha * masterAlpha),
                        topLeft = topLeft,
                        size = boxSize,
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        color = palette.rimColor.copy(alpha = palette.rimColor.alpha * masterAlpha),
                        topLeft = topLeft,
                        size = boxSize,
                        cornerRadius = radius,
                        style = Stroke(width = rimWidthPx)
                    )
                }
            },
        contentAlignment = Alignment.TopCenter
    ) {
        val cutoutCenterYLocal = (cutout.centerYInWindow - overlayOriginYInWindow)
        // Position the label/touch hitbox at its resting slot; vertical travel uses graphicsLayer only
        Box(
            modifier = Modifier
                .padding(top = statusBarTop + 10.dp)
                .minimumInteractiveComponentSize()
                .height(pillHeightDp)
                .onGloballyPositioned { coords ->
                    if (coords.size.width > 0) {
                        pillWidthPx = coords.size.width.toFloat()
                    }
                }
                .graphicsLayer {
                    val p = progress.coerceIn(0f, 1.15f)
                    val pClamped = p.coerceIn(0f, 1f)
                    translationY = (cutoutCenterYLocal - restCenterYLocal) * (1f - p)
                    val textAlpha = ((pClamped - 0.35f) / 0.45f).coerceIn(0f, 1f)
                    alpha = textAlpha
                    val s = (0.72f + 0.28f * pClamped).coerceIn(0.6f, 1.06f)
                    scaleX = s
                    scaleY = s
                }
                .then(
                    if (visible) {
                        Modifier
                            .testTag(testTag)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                    onClick()
                                }
                            )
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = "Scroll to top",
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = labelText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.contentColor,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Booking Detail Farmer Avatar Camera Metaball.
 *
 * When resting at the top of the detail dossier, displays the farmer's initials inside a crisp
 * accented liquid circle. Scrolling down pulls the avatar smoothly up into the device's front-camera
 * punch-hole cutout through an AGSL smooth-union liquid neck (`scrollProgressProvider` is read only
 * inside `drawBehind` and `graphicsLayer`, ensuring zero recompositions per scroll frame).
 */
@Composable
fun CameraCutoutAvatarMetaball(
    initials: String,
    scrollProgressProvider: () -> Float,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = "camera_cutout_avatar_metaball"
) {
    if (!DisplayPreferences.cameraMetaballEnabled) return

    val context = LocalContext.current
    val density = LocalDensity.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val statusBarTopPx = with(density) { statusBarTop.toPx() }
    val avatarSizeDp = 36.dp
    val avatarSizePx = with(density) { avatarSizeDp.toPx() }
    val restTopOffsetDp = statusBarTop + 8.dp
    val restTopOffsetPx = with(density) { restTopOffsetDp.toPx() }
    val restCenterYLocal = restTopOffsetPx + avatarSizePx * 0.5f
    val overlayHeightDp = restTopOffsetDp + avatarSizeDp + 16.dp

    var overlayWidthPx by remember { mutableFloatStateOf(0f) }
    var overlayOriginXInWindow by remember { mutableFloatStateOf(0f) }
    var overlayOriginYInWindow by remember { mutableFloatStateOf(0f) }

    val cutout = rememberCameraCutoutGeometry(overlayWidthPx)
    val palette = rememberMetaballVisualPalette(
        accentColor = accentColor,
        isDark = isDark,
        isAmoled = isAmoled,
        isAvatarMode = true
    )
    val rimWidthPx = with(density) { palette.rimWidthDp.dp.toPx() }
    val maxSmoothKPx = with(density) { 28.dp.toPx() }

    val shaderHolder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember { CameraMetaballShaderHolder() }
    } else {
        null
    }

    val normalizedInitials = remember(initials) { initials.ifBlank { "FB" }.take(2).uppercase() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(overlayHeightDp)
            .onGloballyPositioned { coords ->
                overlayWidthPx = coords.size.width.toFloat()
                val pos = coords.positionInWindow()
                overlayOriginXInWindow = pos.x
                overlayOriginYInWindow = pos.y
            }
            .drawBehind {
                val rawP = scrollProgressProvider().coerceIn(0f, 1f)
                // If user disabled animations, hide cleanly once scrolled past midpoint
                if (skipMotion) {
                    if (rawP >= 0.5f) return@drawBehind
                }
                val p = if (skipMotion) 0f else rawP
                if (p >= 0.995f) return@drawBehind

                val cx = (cutout.centerXInWindow - overlayOriginXInWindow).coerceIn(0f, size.width)
                val cy = (cutout.centerYInWindow - overlayOriginYInWindow).coerceIn(0f, size.height)

                val curCenterY = restCenterYLocal + (cy - restCenterYLocal) * p
                val startRadius = avatarSizePx * 0.5f
                val targetRadius = (cutout.radiusPx * 0.72f).coerceAtLeast(6f)
                val curRadius = startRadius + (targetRadius - startRadius) * (p * 0.95f)

                // Liquid bridge stretches smoothly between 0.08..0.82 then absorbs into cutout
                val neckFactor = when {
                    p < 0.08f -> 0f
                    p < 0.25f -> (p - 0.08f) / 0.17f
                    p < 0.65f -> 1f
                    p < 0.92f -> 1f - ((p - 0.65f) / 0.27f)
                    else -> 0f
                }.coerceIn(0f, 1f)

                // Cutout target only lights up once avatar starts pulling upward
                val cutPresence = when {
                    p < 0.08f -> 0f
                    p < 0.24f -> (p - 0.08f) / 0.16f
                    p < 0.80f -> 1f
                    else -> 1f - ((p - 0.80f) / 0.20f)
                }.coerceIn(0f, 1f)

                val masterAlpha = when {
                    p < 0.72f -> 1f
                    else -> 1f - ((p - 0.72f) / 0.28f)
                }.coerceIn(0f, 1f)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shaderHolder != null) {
                    drawCameraMetaballShader(
                        holder = shaderHolder,
                        cutoutCenterX = cx,
                        cutoutCenterY = cy,
                        cutoutRadius = cutout.radiusPx * cutPresence,
                        pillCenterX = cx,
                        pillCenterY = curCenterY,
                        pillHalfW = curRadius,
                        pillHalfH = curRadius,
                        pillCornerRadius = curRadius,
                        smoothK = maxSmoothKPx * neckFactor,
                        fillColor = palette.fillColor,
                        sheenColor = palette.sheenColor,
                        rimColor = palette.rimColor,
                        rimWidthPx = rimWidthPx,
                        masterAlpha = masterAlpha
                    )
                } else {
                    drawCircle(
                        color = palette.fillColor.copy(alpha = palette.fillColor.alpha * masterAlpha),
                        radius = curRadius,
                        center = Offset(cx, curCenterY)
                    )
                    drawCircle(
                        color = palette.rimColor.copy(alpha = palette.rimColor.alpha * masterAlpha),
                        radius = curRadius,
                        center = Offset(cx, curCenterY),
                        style = Stroke(width = rimWidthPx)
                    )
                }
            },
        contentAlignment = Alignment.TopCenter
    ) {
        val cutoutCenterYLocal = cutout.centerYInWindow - overlayOriginYInWindow
        Box(
            modifier = Modifier
                .padding(top = restTopOffsetDp)
                .size(avatarSizeDp)
                .testTag(testTag)
                .graphicsLayer {
                    val rawP = scrollProgressProvider().coerceIn(0f, 1f)
                    val p = if (skipMotion) (if (rawP >= 0.5f) 1f else 0f) else rawP
                    translationY = (cutoutCenterYLocal - restCenterYLocal) * p
                    val scale = (1f - 0.58f * p).coerceIn(0.35f, 1f)
                    scaleX = scale
                    scaleY = scale
                    // Dissolve initials smoothly as avatar merges into the camera cutout
                    alpha = when {
                        p < 0.30f -> 1f
                        p < 0.72f -> 1f - ((p - 0.30f) / 0.42f)
                        else -> 0f
                    }.coerceIn(0f, 1f)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = normalizedInitials,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = palette.contentColor,
                maxLines = 1
            )
        }
    }
}
