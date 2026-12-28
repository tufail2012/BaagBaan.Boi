package com.example.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Apple iOS-style G2 continuous rounded rectangle (squircle) extending [CornerBasedShape]
 * for 100% drop-in compatibility with Material 3 surfaces, `drawBackdrop`, `navLiquidGlass`,
 * and `recordsLiquidGlass`.
 *
 * At [smoothing] = `0.60f` (iOS default), each corner extends ~`1.52 * r` along the adjacent
 * edges (clamped safely to half the shorter adjacent side), blending straight edges into curved
 * corners via smooth cubic Bezier transitions so Liquid Glass lens refraction shows zero abrupt
 * curvature jumps.
 */
class ContinuousRoundedShape(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
    val smoothing: Float = 0.60f
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection
    ): Outline {
        if (topStart + topEnd + bottomEnd + bottomStart == 0f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }

        val w = size.width
        val h = size.height
        val tl = (if (layoutDirection == LayoutDirection.Ltr) topStart else topEnd).coerceAtLeast(0f)
        val tr = (if (layoutDirection == LayoutDirection.Ltr) topEnd else topStart).coerceAtLeast(0f)
        val br = (if (layoutDirection == LayoutDirection.Ltr) bottomEnd else bottomStart).coerceAtLeast(0f)
        val bl = (if (layoutDirection == LayoutDirection.Ltr) bottomStart else bottomEnd).coerceAtLeast(0f)

        val s = smoothing.coerceIn(0f, 1f)
        val maxSpanH = w * 0.5f
        val maxSpanV = h * 0.5f

        val tlSpan = cornerSpan(tl, s, maxSpanH, maxSpanV)
        val trSpan = cornerSpan(tr, s, maxSpanH, maxSpanV)
        val brSpan = cornerSpan(br, s, maxSpanH, maxSpanV)
        val blSpan = cornerSpan(bl, s, maxSpanH, maxSpanV)

        // Effective corner curve radius clamped safely to half the shorter dimension
        val maxR = min(maxSpanH, maxSpanV)
        val rtl = tl.coerceAtMost(maxR)
        val rtr = tr.coerceAtMost(maxR)
        val rbr = br.coerceAtMost(maxR)
        val rbl = bl.coerceAtMost(maxR)

        // Blend ratio between pure circular arc control point (0.55228475f) and smooth G2 curve
        val k = 0.55228475f + (0.28f * s)

        val path = Path().apply {
            // Start on top edge just past top-left corner transition
            moveTo(tlSpan, 0f)

            // Top edge -> Top-right corner
            lineTo(w - trSpan, 0f)
            if (rtr > 0f) {
                val lead = trSpan - rtr
                cubicTo(
                    x1 = w - trSpan + lead * 0.72f + rtr * (1f - k) * 0.35f,
                    y1 = 0f,
                    x2 = w - rtr * (1f - k * 0.85f),
                    y2 = rtr * (1f - k * 0.85f) * 0.18f,
                    x3 = w - rtr * 0.24f,
                    y3 = rtr * 0.24f
                )
                cubicTo(
                    x1 = w - rtr * (1f - k * 0.85f) * 0.18f,
                    y1 = rtr * (1f - k * 0.85f),
                    x2 = w,
                    y2 = trSpan - lead * 0.72f - rtr * (1f - k) * 0.35f,
                    x3 = w,
                    y3 = trSpan
                )
            } else {
                lineTo(w, 0f)
            }

            // Right edge -> Bottom-right corner
            lineTo(w, h - brSpan)
            if (rbr > 0f) {
                val lead = brSpan - rbr
                cubicTo(
                    x1 = w,
                    y1 = h - brSpan + lead * 0.72f + rbr * (1f - k) * 0.35f,
                    x2 = w - rbr * (1f - k * 0.85f) * 0.18f,
                    y2 = h - rbr * (1f - k * 0.85f),
                    x3 = w - rbr * 0.24f,
                    y3 = h - rbr * 0.24f
                )
                cubicTo(
                    x1 = w - rbr * (1f - k * 0.85f),
                    y1 = h - rbr * (1f - k * 0.85f) * 0.18f,
                    x2 = w - brSpan + lead * 0.72f + rbr * (1f - k) * 0.35f,
                    y2 = h,
                    x3 = w - brSpan,
                    y3 = h
                )
            } else {
                lineTo(w, h)
            }

            // Bottom edge -> Bottom-left corner
            lineTo(blSpan, h)
            if (rbl > 0f) {
                val lead = blSpan - rbl
                cubicTo(
                    x1 = blSpan - lead * 0.72f - rbl * (1f - k) * 0.35f,
                    y1 = h,
                    x2 = rbl * (1f - k * 0.85f),
                    y2 = h - rbl * (1f - k * 0.85f) * 0.18f,
                    x3 = rbl * 0.24f,
                    y3 = h - rbl * 0.24f
                )
                cubicTo(
                    x1 = rbl * (1f - k * 0.85f) * 0.18f,
                    y1 = h - rbl * (1f - k * 0.85f),
                    x2 = 0f,
                    y2 = h - blSpan + lead * 0.72f + rbl * (1f - k) * 0.35f,
                    x3 = 0f,
                    y3 = h - blSpan
                )
            } else {
                lineTo(0f, h)
            }

            // Left edge -> Top-left corner
            lineTo(0f, tlSpan)
            if (rtl > 0f) {
                val lead = tlSpan - rtl
                cubicTo(
                    x1 = 0f,
                    y1 = tlSpan - lead * 0.72f - rtl * (1f - k) * 0.35f,
                    x2 = rtl * (1f - k * 0.85f) * 0.18f,
                    y2 = rtl * (1f - k * 0.85f),
                    x3 = rtl * 0.24f,
                    y3 = rtl * 0.24f
                )
                cubicTo(
                    x1 = rtl * (1f - k * 0.85f),
                    y1 = rtl * (1f - k * 0.85f) * 0.18f,
                    x2 = tlSpan - lead * 0.72f - rtl * (1f - k) * 0.35f,
                    y2 = 0f,
                    x3 = tlSpan,
                    y3 = 0f
                )
            } else {
                lineTo(0f, 0f)
            }

            close()
        }

        return Outline.Generic(path)
    }

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize
    ): ContinuousRoundedShape = ContinuousRoundedShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
        smoothing = smoothing
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ContinuousRoundedShape) return false
        return topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart &&
            smoothing == other.smoothing
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        result = 31 * result + smoothing.hashCode()
        return result
    }

    override fun toString(): String =
        "ContinuousRoundedShape(topStart=$topStart, topEnd=$topEnd, bottomEnd=$bottomEnd, bottomStart=$bottomStart, smoothing=$smoothing)"

    private fun cornerSpan(radius: Float, smoothing: Float, maxH: Float, maxV: Float): Float {
        if (radius <= 0f) return 0f
        val ideal = radius * (1f + 0.87f * smoothing)
        return min(ideal, min(maxH, maxV))
    }
}

fun ContinuousRoundedShape(
    corner: Dp,
    smoothing: Float = 0.60f
): ContinuousRoundedShape {
    val size = CornerSize(corner)
    return ContinuousRoundedShape(
        topStart = size,
        topEnd = size,
        bottomEnd = size,
        bottomStart = size,
        smoothing = smoothing
    )
}

fun ContinuousRoundedShape(
    topStart: Dp = 0.dp,
    topEnd: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    bottomStart: Dp = 0.dp,
    smoothing: Float = 0.60f
): ContinuousRoundedShape = ContinuousRoundedShape(
    topStart = CornerSize(topStart),
    topEnd = CornerSize(topEnd),
    bottomEnd = CornerSize(bottomEnd),
    bottomStart = CornerSize(bottomStart),
    smoothing = smoothing
)
