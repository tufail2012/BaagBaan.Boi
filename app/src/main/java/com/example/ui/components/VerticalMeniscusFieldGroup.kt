package com.example.ui.components

import android.graphics.Paint
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.LayoutCoordinates
import kotlin.math.abs

/**
 * Measured bounds & expansion state of one [GroupedFieldAccordionRow] inside a
 * [NewEntryGlassSectionBox]. Coordinates are relative to the group root Column.
 */
@Immutable
data class VerticalMeniscusSlot(
    val key: String,
    val topPx: Float,
    val bottomPx: Float,
    val isExpanded: Boolean,
    val accentColor: Color
)

/**
 * Coordinates up to 3 vertical capsule segments (upper fused group, active cut-out field,
 * lower fused group) inside a [NewEntryGlassSectionBox] so expanding a row pinches it out
 * vertically like a liquid droplet and merges it back seamlessly on close.
 */
@Stable
class VerticalMeniscusGroupState {
    var rootCoordinates: LayoutCoordinates? by mutableStateOf(null)
    val slots = mutableStateMapOf<String, VerticalMeniscusSlot>()

    val hasAnyExpanded: Boolean
        get() = slots.values.any { it.isExpanded }

    val activeSlotKey: String?
        get() = slots.values.firstOrNull { it.isExpanded }?.key

    fun updateSlot(
        key: String,
        topPx: Float,
        bottomPx: Float,
        isExpanded: Boolean,
        accentColor: Color
    ) {
        val existing = slots[key]
        if (existing != null &&
            abs(existing.topPx - topPx) < 0.25f &&
            abs(existing.bottomPx - bottomPx) < 0.25f &&
            existing.isExpanded == isExpanded &&
            existing.accentColor == accentColor
        ) {
            return
        }
        slots[key] = VerticalMeniscusSlot(
            key = key,
            topPx = topPx,
            bottomPx = bottomPx,
            isExpanded = isExpanded,
            accentColor = accentColor
        )
    }

    fun removeSlot(key: String) {
        slots.remove(key)
    }

    fun isFirstSlot(key: String): Boolean {
        if (slots.size <= 1) return true
        val first = slots.values.minByOrNull { it.topPx } ?: return true
        return first.key == key
    }

    fun isLastSlot(key: String): Boolean {
        if (slots.size <= 1) return true
        val last = slots.values.maxByOrNull { it.bottomPx } ?: return true
        return last.key == key
    }

    fun isAdjacentToExpanded(key: String): Boolean {
        val expanded = slots.values.firstOrNull { it.isExpanded } ?: return false
        if (expanded.key == key) return true
        val sorted = slots.values.sortedBy { it.topPx }
        val expandedIdx = sorted.indexOfFirst { it.key == expanded.key }
        val selfIdx = sorted.indexOfFirst { it.key == key }
        return expandedIdx >= 0 && selfIdx >= 0 && abs(expandedIdx - selfIdx) <= 1
    }

    internal data class SegmentBounds(
        val top: Float,
        val bottom: Float,
        val isAccent: Boolean
    )

    internal data class ComputedLayout(
        val segments: List<SegmentBounds>,
        val accentColor: Color
    )

    internal fun computeSegments(totalHeightPx: Float): ComputedLayout {
        if (totalHeightPx <= 0f || slots.isEmpty()) {
            return ComputedLayout(emptyList(), Color.Transparent)
        }
        val sorted = slots.values.sortedBy { it.topPx }
        val expandedIdx = sorted.indexOfFirst { it.isExpanded }
        if (expandedIdx < 0) {
            return ComputedLayout(
                segments = listOf(SegmentBounds(0f, totalHeightPx, isAccent = false)),
                accentColor = Color.Transparent
            )
        }
        val expanded = sorted[expandedIdx]
        val segments = ArrayList<SegmentBounds>(3)

        if (expandedIdx > 0) {
            val upperBottom = sorted[expandedIdx - 1].bottomPx.coerceIn(0f, totalHeightPx)
            if (upperBottom > 1f) {
                segments.add(SegmentBounds(0f, upperBottom, isAccent = false))
            }
        }

        val activeTop = expanded.topPx.coerceIn(0f, totalHeightPx)
        val activeBottom = expanded.bottomPx.coerceIn(activeTop, totalHeightPx)
        if (activeBottom - activeTop > 1f) {
            segments.add(SegmentBounds(activeTop, activeBottom, isAccent = true))
        }

        if (expandedIdx < sorted.lastIndex) {
            val lowerTop = sorted[expandedIdx + 1].topPx.coerceIn(0f, totalHeightPx)
            if (totalHeightPx - lowerTop > 1f) {
                segments.add(SegmentBounds(lowerTop, totalHeightPx, isAccent = false))
            }
        }

        return ComputedLayout(segments = segments, accentColor = expanded.accentColor)
    }
}

val LocalVerticalMeniscusGroupState = compositionLocalOf<VerticalMeniscusGroupState?> { null }

/**
 * Tracks capillary-bridge pinch-off hysteresis for each vertical gap between adjacent capsules.
 * - Opening: thins rapidly past 60% of [maxGapPx] and snaps cleanly to 0 (detached drop).
 * - Closing: remains pinched until gap drops below 70% of [maxGapPx], then re-forms smoothly.
 */
internal class VerticalBridgeHysteresis {
    private val prevGaps = FloatArray(2) { 0f }
    private val pinched = BooleanArray(2) { false }

    fun evaluate(bridgeIndex: Int, gapPx: Float, maxGapPx: Float): Float {
        if (bridgeIndex !in 0..1 || maxGapPx <= 0.5f) return 0f
        val safeGap = gapPx.coerceAtLeast(0f)
        val norm = safeGap / maxGapPx
        val prev = prevGaps[bridgeIndex]
        val isOpening = safeGap >= prev
        prevGaps[bridgeIndex] = safeGap

        if (isOpening) {
            if (norm >= 0.60f) {
                pinched[bridgeIndex] = true
            }
        } else {
            if (norm < 0.70f) {
                pinched[bridgeIndex] = false
            }
        }

        if (pinched[bridgeIndex] || norm >= 0.99f) return 0f
        if (norm <= 0.02f) return 1f

        // Smooth nonlinear thinning accelerating as gap approaches break threshold
        val threshold = if (isOpening) 0.60f else 0.70f
        val u = (norm / threshold).coerceIn(0f, 1f)
        return (1f - u * u * (3f - 2f * u)).coerceIn(0f, 1f)
    }

    fun reset(bridgeIndex: Int) {
        if (bridgeIndex in 0..1) {
            prevGaps[bridgeIndex] = 0f
            pinched[bridgeIndex] = false
        }
    }
}

/**
 * Zero-allocation API 33+ AGSL renderer for vertical capillary-bridge SDF pinch-off cutouts.
 * All text inputs, labels, and icons draw above this pass at full sharpness.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class VerticalMeniscusRenderer {
    private val shader = RuntimeShader(VERTICAL_MENISCUS_AGSL)
    private val paint = Paint().apply {
        isAntiAlias = true
        shader = this@VerticalMeniscusRenderer.shader
    }
    private val segs = FloatArray(12)
    private val bridges = FloatArray(8)
    private val hysteresis = VerticalBridgeHysteresis()

    private var lastFill = 0
    private var lastAccentFill = 0
    private var lastBorder = 0
    private var lastAccentBorder = 0
    private var colorsInitialized = false

    fun draw(
        scope: DrawScope,
        layout: VerticalMeniscusGroupState.ComputedLayout,
        cornerRadiusPx: Float,
        borderWidthPx: Float,
        maxGapPx: Float,
        fillColor: Color,
        accentFillColor: Color,
        borderColor: Color,
        accentBorderColor: Color,
        drawBridgesOnly: Boolean = false
    ) {
        val count = layout.segments.size.coerceAtMost(3)
        if (count == 0 || scope.size.width <= 1f || scope.size.height <= 1f) return

        val fillArgb = fillColor.toArgb()
        val accentFillArgb = accentFillColor.toArgb()
        val borderArgb = borderColor.toArgb()
        val accentBorderArgb = accentBorderColor.toArgb()

        if (!colorsInitialized ||
            fillArgb != lastFill ||
            accentFillArgb != lastAccentFill ||
            borderArgb != lastBorder ||
            accentBorderArgb != lastAccentBorder
        ) {
            shader.setColorUniform("uFill", fillArgb)
            shader.setColorUniform("uAccentFill", accentFillArgb)
            shader.setColorUniform("uBorderColor", borderArgb)
            shader.setColorUniform("uAccentBorderColor", accentBorderArgb)
            lastFill = fillArgb
            lastAccentFill = accentFillArgb
            lastBorder = borderArgb
            lastAccentBorder = accentBorderArgb
            colorsInitialized = true
        }

        segs.fill(0f)
        for (i in 0 until count) {
            val s = layout.segments[i]
            segs[i * 4] = s.top
            segs[i * 4 + 1] = s.bottom
            segs[i * 4 + 2] = if (s.isAccent) 1f else 0f
            segs[i * 4 + 3] = 0f
        }

        bridges.fill(0f)
        for (j in 0 until 2) {
            if (j < count - 1) {
                val upper = layout.segments[j]
                val lower = layout.segments[j + 1]
                val gap = (lower.top - upper.bottom).coerceAtLeast(0f)
                val progress = hysteresis.evaluate(j, gap, maxGapPx)
                val yMid = (upper.bottom + lower.top) * 0.5f
                val halfGap = gap * 0.5f
                // Smooth capillary bridge waist & tangent fillet parameters
                val filletK = if (progress > 0.001f) {
                    (cornerRadiusPx * (0.28f + 0.62f * progress)).coerceAtLeast(halfGap + 1f)
                } else {
                    0f
                }
                val neckHalfWidth = if (progress > 0.001f) {
                    (scope.size.width * 0.5f) * (0.18f + 0.82f * progress * progress)
                } else {
                    0f
                }
                bridges[j * 4] = yMid
                bridges[j * 4 + 1] = halfGap
                bridges[j * 4 + 2] = filletK
                bridges[j * 4 + 3] = neckHalfWidth
                // Store smooth progress in segment slot 3 of upper for accent blending
                segs[j * 4 + 3] = progress
            } else {
                hysteresis.reset(j)
            }
        }

        shader.setFloatUniform("uWidth", scope.size.width)
        shader.setFloatUniform("uHeight", scope.size.height)
        shader.setFloatUniform("uRadius", cornerRadiusPx)
        shader.setFloatUniform("uBorder", borderWidthPx)
        shader.setFloatUniform("uCount", count.toFloat())
        shader.setFloatUniform("uSegs", segs)
        shader.setFloatUniform("uBridges", bridges)
        shader.setFloatUniform("uBridgesOnly", if (drawBridgesOnly) 1f else 0f)

        scope.drawContext.canvas.nativeCanvas.drawRect(0f, 0f, scope.size.width, scope.size.height, paint)
    }
}

/**
 * Clean API < 33 fallback drawing separate rounded capsules matching the exact vertical cutout bounds.
 */
internal fun DrawScope.drawVerticalCutoutFallback(
    layout: VerticalMeniscusGroupState.ComputedLayout,
    cornerRadiusPx: Float,
    borderWidthPx: Float,
    fillColor: Color,
    accentFillColor: Color,
    borderColor: Color,
    accentBorderColor: Color
) {
    val halfStroke = borderWidthPx * 0.5f
    layout.segments.forEach { seg ->
        val segHeight = (seg.bottom - seg.top).coerceAtLeast(0f)
        if (segHeight <= 1f) return@forEach
        val clampedRadius = cornerRadiusPx.coerceAtMost(minOf(size.width, segHeight) * 0.5f)
        val radius = CornerRadius(clampedRadius, clampedRadius)
        drawRoundRect(
            color = if (seg.isAccent) accentFillColor else fillColor,
            topLeft = Offset(0f, seg.top),
            size = Size(size.width, segHeight),
            cornerRadius = radius
        )
        drawRoundRect(
            color = if (seg.isAccent) accentBorderColor else borderColor,
            topLeft = Offset(halfStroke, seg.top + halfStroke),
            size = Size((size.width - borderWidthPx).coerceAtLeast(0f), (segHeight - borderWidthPx).coerceAtLeast(0f)),
            cornerRadius = CornerRadius(
                (clampedRadius - halfStroke).coerceAtLeast(0f),
                (clampedRadius - halfStroke).coerceAtLeast(0f)
            ),
            style = Stroke(width = borderWidthPx)
        )
    }
}

/**
 * Vertical AGSL SDF shader rendering fused & pinched rounded capsule segments with
 * smooth tangent-fillet capillary bridges, crisp 1px analytic anti-aliased edge,
 * and subtle active-segment accent glow in one GPU draw call.
 */
private const val VERTICAL_MENISCUS_AGSL = """
uniform float uWidth;
uniform float uHeight;
uniform float uRadius;
uniform float uBorder;
uniform float uCount;
uniform float uBridgesOnly;
uniform float uSegs[12];
uniform float uBridges[8];
layout(color) uniform half4 uFill;
layout(color) uniform half4 uAccentFill;
layout(color) uniform half4 uBorderColor;
layout(color) uniform half4 uAccentBorderColor;

float sdVerticalSeg(float2 p, float top, float bot, float r) {
    float hh = max(0.5 * (bot - top), 0.5);
    float hw = max(0.5 * uWidth, 0.5);
    float rad = min(r, min(hw, hh));
    float2 q = float2(p.x - hw, p.y - 0.5 * (top + bot));
    float2 d = abs(q) - float2(hw, hh) + rad;
    return min(max(d.x, d.y), 0.0) + length(max(d, 0.0)) - rad;
}

float smin(float a, float b, float k) {
    float h = max(k - abs(a - b), 0.0) / max(k, 0.0001);
    return min(a, b) - h * h * k * 0.25;
}

float sdVerticalBridge(float2 p, float yMid, float halfGap, float k, float neckHalfW) {
    float hw = max(0.5 * uWidth, 0.5);
    float dx = abs(p.x - hw);
    float dy = abs(p.y - yMid);
    float hh = halfGap + k;
    // Vertical rectangular core narrowing cleanly to neckHalfW at the waist
    float2 d = float2(dx - neckHalfW, dy - hh);
    float box = min(max(d.x, d.y), 0.0) + length(max(d, 0.0));
    // Carve symmetric circular tangent fillets on left and right edges of the bridge
    float filletDist = k - length(float2(dx - (neckHalfW + k), dy));
    return max(box, filletDist);
}

half4 main(float2 p) {
    float d = 10000.0;
    float accentAmt = 0.0;

    float d0 = 10000.0;
    float d1 = 10000.0;
    float d2 = 10000.0;
    float bridgeVoid = 10000.0;
    bool hasAnyBridge = false;

    if (uCount > 0.5) {
        d0 = sdVerticalSeg(p, uSegs[0], uSegs[1], uRadius);
        d = d0;
        if (uSegs[2] > 0.5) accentAmt = 1.0;
    }
    if (uCount > 1.5) {
        d1 = sdVerticalSeg(p, uSegs[4], uSegs[5], uRadius);
        float k0 = uBridges[2];
        if (k0 > 0.5) {
            hasAnyBridge = true;
            float prog0 = uSegs[3];
            float neck0 = uBridges[3];
            float bridge0 = sdVerticalBridge(p, uBridges[0], uBridges[1], k0 * 0.55, neck0);
            float blended0 = smin(d0, d1, k0 * (0.45 + 0.55 * prog0));
            float gapUnion0 = min(blended0, bridge0);
            d = gapUnion0;
            // Mask strictly outside both capsule interiors so real Liquid Glass boxes are never double-filled
            bridgeVoid = min(bridgeVoid, max(gapUnion0, -min(d0, d1) - 0.5));
        } else {
            d = min(d, d1);
        }
        float mid0 = 0.5 * (uSegs[1] + uSegs[4]);
        float blend0 = smoothstep(mid0 - max(uRadius * 0.5, 4.0), mid0 + max(uRadius * 0.5, 4.0), p.y);
        accentAmt = mix(uSegs[2], uSegs[6], blend0);
    }
    if (uCount > 2.5) {
        d2 = sdVerticalSeg(p, uSegs[8], uSegs[9], uRadius);
        float k1 = uBridges[6];
        if (k1 > 0.5) {
            hasAnyBridge = true;
            float prog1 = uSegs[7];
            float neck1 = uBridges[7];
            float bridge1 = sdVerticalBridge(p, uBridges[4], uBridges[5], k1 * 0.55, neck1);
            float blended1 = smin(d, d2, k1 * (0.45 + 0.55 * prog1));
            float gapUnion1 = min(blended1, bridge1);
            float prevD = min(d0, d1);
            d = gapUnion1;
            bridgeVoid = min(bridgeVoid, max(gapUnion1, -min(prevD, d2) - 0.5));
        } else {
            d = min(d, d2);
        }
        float mid1 = 0.5 * (uSegs[5] + uSegs[8]);
        float blend1 = smoothstep(mid1 - max(uRadius * 0.5, 4.0), mid1 + max(uRadius * 0.5, 4.0), p.y);
        accentAmt = mix(accentAmt, uSegs[10], blend1);
    }

    if (uBridgesOnly > 0.5) {
        if (!hasAnyBridge) return half4(0.0);
        half bCov = half(clamp(0.5 - bridgeVoid, 0.0, 1.0));
        if (bCov <= 0.001) return half4(0.0);
        half bFill = half(clamp(0.5 - bridgeVoid - uBorder, 0.0, 1.0));
        half ba = half(clamp(accentAmt, 0.0, 1.0));
        half4 bBody = mix(uFill, uAccentFill, ba);
        half4 bStroke = mix(uBorderColor, uAccentBorderColor, ba);
        return mix(bStroke, bBody, bFill) * bCov;
    }

    half coverage = half(clamp(0.5 - d, 0.0, 1.0));
    half fill = half(clamp(0.5 - d - uBorder, 0.0, 1.0));
    half a = half(clamp(accentAmt, 0.0, 1.0));
    half4 body = mix(uFill, uAccentFill, a);
    half4 stroke = mix(uBorderColor, uAccentBorderColor, a);
    return mix(stroke, body, fill) * coverage;
}
"""
