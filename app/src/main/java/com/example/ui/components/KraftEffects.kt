package com.example.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import kotlin.math.cos
import kotlin.math.sin

private const val LIQUID_METAL_SHEEN_AGSL = """
    uniform float2 size;
    uniform float cornerRadius;
    uniform float phase;
    uniform float intensity;
    uniform float maxAlpha;
    uniform float4 baseTint;

    float sdRoundedBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + float2(r);
        return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
    }

    half4 main(float2 fragCoord) {
        float2 halfSize = size * 0.5;
        float2 p = fragCoord - halfSize;
        float r = clamp(cornerRadius, 0.0, min(halfSize.x, halfSize.y));
        float d = sdRoundedBox(p, halfSize, r);
        float mask = 1.0 - smoothstep(-0.75, 0.75, d);
        if (mask <= 0.002) {
            return half4(0.0);
        }

        // Normalized coordinates inside the pill silhouette
        float nx = p.x / max(halfSize.x, 1.0);
        float ny = p.y / max(halfSize.y, 1.0);

        // Smooth periodic caustic / mercury interference wave along diagonal sweep
        float theta = phase * 6.28318530;
        float wave = sin(nx * 3.1 + ny * 1.9 - theta) * cos(nx * 1.8 - ny * 2.7 + theta);
        float diag = nx * 0.68 + ny * 0.32 + wave * 0.14;

        // Gliding specular mercury band + gentle secondary harmonic
        float sweepPos = fract(phase) * 3.4 - 1.7;
        float distMain = abs(diag - sweepPos);
        float bandMain = exp(-distMain * distMain * 9.5);
        float bandEcho = exp(-pow(abs(diag - (sweepPos - 0.55)), 2.0) * 18.0) * 0.42;

        // Subtle chrome rim top highlight
        float topEdge = pow(clamp(0.5 - ny * 0.5, 0.0, 1.0), 3.0) * 0.28;

        float sheen = clamp((bandMain + bandEcho + topEdge * 0.55) * intensity, 0.0, 1.0);
        float outA = clamp(sheen * maxAlpha * mask, 0.0, 1.0);
        if (outA <= 0.002) {
            return half4(0.0);
        }

        float3 metalRgb = mix(baseTint.rgb, float3(1.0), clamp(0.68 + bandMain * 0.30, 0.0, 1.0));
        return half4(metalRgb * outA, outA);
    }
"""

private const val KRAFT_THINKING_ORB_AGSL = """
    uniform float2 size;
    uniform float phase;
    uniform float4 primaryColor;
    uniform float4 secondaryColor;

    half4 main(float2 fragCoord) {
        float2 center = size * 0.5;
        float radius = min(center.x, center.y);
        float2 uv = (fragCoord - center) / max(radius, 1.0);
        float dist = length(uv);
        if (dist > 1.02) {
            return half4(0.0);
        }

        // Periodic orbital phase so animation loops seamlessly forever
        float a = phase * 6.28318530;

        float2 p1 = float2(cos(a) * 0.34, sin(a) * 0.28);
        float2 p2 = float2(cos(-a * 2.0 + 2.094) * 0.30, sin(-a + 1.047) * 0.32);
        float2 p3 = float2(cos(a * 2.0 + 4.188) * 0.22, sin(a * 3.0) * 0.24);

        float l1 = exp(-dot(uv - p1, uv - p1) * 4.8);
        float l2 = exp(-dot(uv - p2, uv - p2) * 5.2);
        float l3 = exp(-dot(uv - p3, uv - p3) * 8.0);

        // Soft circular sphere mask + subtle outer halo glow
        float sphereMask = 1.0 - smoothstep(0.76, 0.86, dist);
        float halo = exp(-max(dist - 0.74, 0.0) * 7.5) * 0.28 * (1.0 - smoothstep(0.84, 1.0, dist));

        float3 orbRgb = primaryColor.rgb * 0.42;
        orbRgb = mix(orbRgb, primaryColor.rgb, clamp(l1 * 1.15, 0.0, 1.0));
        orbRgb = mix(orbRgb, secondaryColor.rgb, clamp(l2 * 1.05, 0.0, 1.0));
        // Bright luminous inner core
        orbRgb = mix(orbRgb, float3(1.0), clamp(l3 * 0.88, 0.0, 0.92));

        // Subtle Fresnel liquid-glass rim glow
        float nz = sqrt(max(0.0, 1.0 - clamp((dist / 0.86) * (dist / 0.86), 0.0, 1.0)));
        float fresnel = pow(1.0 - nz, 2.5);
        float3 rimTint = mix(primaryColor.rgb, float3(1.0), 0.55);
        orbRgb = mix(orbRgb, rimTint, clamp(fresnel * 0.58, 0.0, 0.65));

        float alpha = clamp(sphereMask * 0.96 + halo, 0.0, 1.0);
        return half4(orbRgb * alpha, alpha);
    }
"""

/**
 * Subtle single-pass liquid-metal sheen sweeping diagonally across Paid/Settled status pills.
 *
 * Uses an AGSL caustic/mercury `RuntimeShader` on Android 13+ (API 33+) and a clipped
 * sweeping gradient fallback on API 26–32. Skips all animation and drawing when disabled.
 */
fun Modifier.liquidMetalSheen(
    enabled: Boolean = true,
    cornerRadius: Dp = 999.dp,
    baseTint: Color = Color(0xFF10B981),
    intensity: Float = 0.65f,
    durationMillis: Int = 3600
): Modifier = composed {
    if (!enabled || !DisplayPreferences.kraftEffectsEnabled) {
        return@composed this
    }

    val context = LocalContext.current
    val isDark = isAppInDarkMode() || isAppInAmoledMode()
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val staticOnly = !DisplayPreferences.animationsEnabled || reduceMotion
    val maxAlpha = if (isDark) 0.28f else 0.30f

    if (staticOnly) {
        val staticTint = remember(baseTint) { lerp(baseTint, Color.White, 0.72f) }
        val staticBrush = remember(staticTint, intensity, maxAlpha) {
            Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.36f to staticTint.copy(alpha = (maxAlpha * 0.75f * intensity).coerceIn(0f, 0.30f)),
                    0.62f to Color.Transparent,
                    1.0f to Color.Transparent
                )
            )
        }
        return@composed this.drawWithContent {
            drawContent()
            if (size.width <= 1f || size.height <= 1f) return@drawWithContent
            val r = cornerRadius.toPx().coerceIn(0f, minOf(size.width, size.height) * 0.5f)
            drawRoundRect(
                brush = staticBrush,
                cornerRadius = CornerRadius(r, r)
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "liquidMetalSheen")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis.coerceAtLeast(1200), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "liquidMetalPhase"
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(LIQUID_METAL_SHEEN_AGSL) }
        val shaderBrush = remember(shader) { ShaderBrush(shader) }
        this.drawWithContent {
            drawContent()
            if (size.width <= 1f || size.height <= 1f) return@drawWithContent
            val r = cornerRadius.toPx().coerceIn(0f, minOf(size.width, size.height) * 0.5f)
            shader.setFloatUniform("size", size.width, size.height)
            shader.setFloatUniform("cornerRadius", r)
            shader.setFloatUniform("phase", phase)
            shader.setFloatUniform("intensity", intensity.coerceIn(0f, 1.2f))
            shader.setFloatUniform("maxAlpha", maxAlpha)
            shader.setFloatUniform("baseTint", baseTint.red, baseTint.green, baseTint.blue, baseTint.alpha)
            drawRect(brush = shaderBrush)
        }
    } else {
        // API 26–32 Canvas fallback: diagonal sweeping metallic gradient clipped to pill shape
        val highlight = remember(baseTint) { lerp(baseTint, Color.White, 0.78f) }
        val clipPath = remember { Path() }
        this.drawWithContent {
            drawContent()
            if (size.width <= 1f || size.height <= 1f) return@drawWithContent
            val r = cornerRadius.toPx().coerceIn(0f, minOf(size.width, size.height) * 0.5f)
            clipPath.reset()
            clipPath.addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    cornerRadius = CornerRadius(r, r)
                )
            )
            val sweepStart = (phase * 2.6f - 0.8f) * size.width
            val sweepEnd = sweepStart + size.width * 0.65f
            val peakAlpha = (maxAlpha * intensity).coerceIn(0f, 0.30f)
            clipPath(clipPath) {
                drawRect(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.5f to highlight.copy(alpha = peakAlpha),
                            1.0f to Color.Transparent
                        ),
                        start = Offset(sweepStart, 0f),
                        end = Offset(sweepEnd, size.height)
                    ),
                    size = Size(size.width, size.height)
                )
            }
        }
    }
}

/**
 * Glowing fluid liquid-glass orb for Backup, Restore, and Cloud Sync loading states.
 *
 * Uses a single-pass AGSL 3-lobe metaball shader on Android 13+ (API 33+) and a layered
 * breathing radial gradient sphere fallback on API 26–32 or reduced motion.
 */
@Composable
fun KraftThinkingOrb(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.tertiary,
    active: Boolean = true
) {
    val context = LocalContext.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val animate = active && DisplayPreferences.animationsEnabled && !reduceMotion && DisplayPreferences.kraftEffectsEnabled

    val phase = if (animate) {
        val infiniteTransition = rememberInfiniteTransition(label = "kraftThinkingOrb")
        val animatedPhase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "kraftOrbPhase"
        )
        animatedPhase
    } else {
        0.15f
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { RuntimeShader(KRAFT_THINKING_ORB_AGSL) }
        val shaderBrush = remember(shader) { ShaderBrush(shader) }
        Canvas(modifier = modifier.size(size)) {
            if (this.size.width <= 1f || this.size.height <= 1f) return@Canvas
            shader.setFloatUniform("size", this.size.width, this.size.height)
            shader.setFloatUniform("phase", phase)
            shader.setFloatUniform("primaryColor", primaryColor.red, primaryColor.green, primaryColor.blue, primaryColor.alpha)
            shader.setFloatUniform("secondaryColor", secondaryColor.red, secondaryColor.green, secondaryColor.blue, secondaryColor.alpha)
            drawRect(brush = shaderBrush)
        }
    } else {
        // API 26–32 Canvas fallback: layered breathing radial gradient sphere
        Canvas(modifier = modifier.size(size)) {
            val radius = minOf(this.size.width, this.size.height) * 0.44f
            val angle = phase * 6.28318530
            val pulse = if (animate) 1f + (sin(angle * 2.0).toFloat() * 0.06f) else 1f
            val r = radius * pulse
            val orbitOffset = Offset(
                x = (cos(angle) * radius * 0.24f).toFloat(),
                y = (sin(angle) * radius * 0.20f).toFloat()
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.35f), Color.Transparent),
                    center = center,
                    radius = radius * 1.15f
                ),
                radius = radius * 1.15f,
                center = center
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lerp(primaryColor, Color.White, 0.72f),
                        primaryColor,
                        secondaryColor.copy(alpha = 0.90f)
                    ),
                    center = center + orbitOffset,
                    radius = r * 1.2f
                ),
                radius = r,
                center = center
            )
        }
    }
}
