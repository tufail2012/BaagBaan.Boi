package com.example.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences

private const val BORDER_BEAM_AGSL = """
    uniform float2 center;
    uniform float2 halfSize;
    uniform float cornerRadius;
    uniform float strokeWidth;
    uniform float glowWidth;
    uniform float phase;
    uniform float alpha;
    uniform float intensity;
    uniform float4 color0;
    uniform float4 color1;
    uniform float4 color2;

    float sdRoundedBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + float2(r);
        return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
    }

    half4 main(float2 fragCoord) {
        float2 p = fragCoord - center;
        float r = clamp(cornerRadius, 0.0, min(halfSize.x, halfSize.y));
        float d = sdRoundedBox(p, halfSize, r);

        // Wrap angle smoothly into [0, 1) rotating by phase
        float angle = atan(p.y, p.x);
        float t = fract((angle + 3.14159265) / 6.28318530 - phase);

        // Comet head + soft trailing tail (seam-free at t = 0 / 1)
        float tail = smoothstep(0.30, 0.96, t) * (1.0 - smoothstep(0.96, 1.0, t));
        float head = pow(smoothstep(0.76, 0.97, t), 2.0) * (1.0 - smoothstep(0.97, 1.0, t));
        float beamWeight = clamp(tail + head * 0.72, 0.0, 1.0);
        if (beamWeight <= 0.002) {
            return half4(0.0);
        }

        // Blend across the 3 supplied harmonious colors along the comet
        float colorPos = clamp((t - 0.30) / 0.70, 0.0, 1.0);
        float3 beamRgb = mix(color2.rgb, color0.rgb, smoothstep(0.0, 0.56, colorPos));
        beamRgb = mix(beamRgb, color1.rgb, smoothstep(0.56, 0.96, colorPos));

        // Crisp core border + soft outer/inner halo in one single GPU pass
        float sw = max(strokeWidth, 0.5);
        float gw = max(glowWidth, 1.0);
        float core = 1.0 - smoothstep(sw * 0.25, sw * 0.90, abs(d));
        float glow = exp(-abs(d) / (gw * 0.52)) * 0.48;
        float shapeAlpha = clamp((core + glow) * beamWeight * intensity * alpha, 0.0, 1.0);
        return half4(beamRgb * shapeAlpha, shapeAlpha);
    }
"""

/**
 * Derives 3 harmonious beam colors from the active accent color so Border Beam
 * automatically adapts across Color Palettes, Dark/Light/AMOLED, and Liquid Glass.
 */
@Composable
fun rememberAccentBeamColors(accentColor: Color): List<Color> {
    val tertiary = MaterialTheme.colorScheme.tertiary
    return remember(accentColor, tertiary) {
        val luminous = lerp(accentColor, Color.White, 0.48f)
        val secondary = lerp(tertiary, accentColor, 0.35f)
        listOf(accentColor, luminous, secondary)
    }
}

/**
 * Single-pass GPU AGSL border beam modifier (API 33+) with a rotating sweep-gradient
 * Canvas fallback on API 26–32.
 *
 * When inactive (after fade-out completes), stops the frame clock completely so idle
 * fields consume zero GPU/CPU. When animations are disabled or reduced motion is on,
 * renders a subtle static gradient border while active.
 */
fun Modifier.borderBeam(
    active: Boolean,
    cornerRadius: Dp = 18.dp,
    colors: List<Color>,
    strokeWidth: Dp = 1.75.dp,
    glowWidth: Dp = 5.dp,
    durationMillis: Int = 2600,
    intensity: Float = 0.85f,
): Modifier = composed {
    if (!DisplayPreferences.borderBeamEnabled || colors.isEmpty()) {
        return@composed this
    }

    val context = LocalContext.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val staticOnly = !DisplayPreferences.animationsEnabled || reduceMotion

    val c0 = colors[0]
    val c1 = colors.getOrElse(1) { lerp(c0, Color.White, 0.45f) }
    val c2 = colors.getOrElse(2) { c0 }

    if (staticOnly) {
        if (!active) return@composed this
        val staticBrush = remember(c0, c1, c2) {
            Brush.linearGradient(colors = listOf(c0, c1, c2))
        }
        return@composed this.drawWithContent {
            drawContent()
            if (size.width <= 1f || size.height <= 1f) return@drawWithContent
            val sw = strokeWidth.toPx()
            val inset = sw * 0.5f
            val r = cornerRadius.toPx().coerceIn(0f, minOf(size.width, size.height) * 0.5f)
            drawRoundRect(
                brush = staticBrush,
                topLeft = Offset(inset, inset),
                size = Size((size.width - sw).coerceAtLeast(0f), (size.height - sw).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(r, r),
                alpha = (0.55f * intensity).coerceIn(0f, 1f),
                style = Stroke(width = sw)
            )
        }
    }

    val beamAlpha by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "borderBeamAlpha"
    )

    // Completely detach infinite transition when hidden so idle fields use zero GPU/CPU
    if (!active && beamAlpha <= 0.005f) {
        return@composed this
    }

    val infiniteTransition = rememberInfiniteTransition(label = "borderBeamTransition")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis.coerceAtLeast(600), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "borderBeamPhase"
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(BORDER_BEAM_AGSL) }
        val shaderBrush = remember(shader) { ShaderBrush(shader) }
        this.drawWithContent {
            drawContent()
            val a = beamAlpha.coerceIn(0f, 1f)
            if (a <= 0.005f || size.width <= 1f || size.height <= 1f) return@drawWithContent

            val sw = strokeWidth.toPx()
            val gw = glowWidth.toPx()
            val pad = gw + sw
            val halfW = (size.width - sw) * 0.5f
            val halfH = (size.height - sw) * 0.5f
            val cr = cornerRadius.toPx().coerceIn(0f, minOf(halfW, halfH).coerceAtLeast(0f))

            shader.setFloatUniform("center", size.width * 0.5f, size.height * 0.5f)
            shader.setFloatUniform("halfSize", halfW.coerceAtLeast(0.5f), halfH.coerceAtLeast(0.5f))
            shader.setFloatUniform("cornerRadius", cr)
            shader.setFloatUniform("strokeWidth", sw)
            shader.setFloatUniform("glowWidth", gw)
            shader.setFloatUniform("phase", phase)
            shader.setFloatUniform("alpha", a)
            shader.setFloatUniform("intensity", intensity.coerceIn(0f, 1.5f))
            shader.setFloatUniform("color0", c0.red, c0.green, c0.blue, c0.alpha)
            shader.setFloatUniform("color1", c1.red, c1.green, c1.blue, c1.alpha)
            shader.setFloatUniform("color2", c2.red, c2.green, c2.blue, c2.alpha)

            drawRect(
                brush = shaderBrush,
                topLeft = Offset(-pad, -pad),
                size = Size(size.width + pad * 2f, size.height + pad * 2f)
            )
        }
    } else {
        // API 26–32 Canvas fallback: rotating sweep-gradient border
        val sweepBrush = remember(c0, c1, c2) {
            Brush.sweepGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.35f to Color.Transparent,
                    0.62f to c2.copy(alpha = 0.65f),
                    0.84f to c0,
                    0.96f to c1,
                    1.0f to Color.Transparent
                )
            )
        }
        this.drawWithContent {
            drawContent()
            val a = beamAlpha.coerceIn(0f, 1f)
            if (a <= 0.005f || size.width <= 1f || size.height <= 1f) return@drawWithContent

            val sw = strokeWidth.toPx()
            val inset = sw * 0.5f
            val cr = cornerRadius.toPx().coerceIn(0f, minOf(size.width, size.height) * 0.5f)
            val rectSize = Size((size.width - sw).coerceAtLeast(0f), (size.height - sw).coerceAtLeast(0f))
            rotate(degrees = phase * 360f, pivot = center) {
                drawRoundRect(
                    brush = sweepBrush,
                    topLeft = Offset(inset, inset),
                    size = rectSize,
                    cornerRadius = CornerRadius(cr, cr),
                    alpha = (a * intensity).coerceIn(0f, 1f),
                    style = Stroke(width = sw)
                )
            }
        }
    }
}
