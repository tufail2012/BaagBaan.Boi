package com.example.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Passive finger-follow specular highlight for Liquid Glass bottom navigation bars.
 * Uses an AGSL RuntimeShader on API 33+ with a soft additive fallback on older APIs,
 * and observes PointerEventPass.Initial without ever consuming pointer events so clicks
 * and horizontal drag gestures remain completely unaffected.
 */
class LiquidInteractiveHighlight(private val scope: CoroutineScope) {

    private val pressProgress = Animatable(0f, 0.001f)
    private val touchPosition = Animatable(
        initialValue = Offset.Zero,
        typeConverter = Offset.VectorConverter,
        visibilityThreshold = Offset.VisibilityThreshold
    )

    private val pressSpec = spring<Float>(
        dampingRatio = 0.65f,
        stiffness = 360f,
        visibilityThreshold = 0.001f
    )
    private val posSpec = spring<Offset>(
        dampingRatio = 0.65f,
        stiffness = 360f,
        visibilityThreshold = Offset.VisibilityThreshold
    )

    private val runtimeShader: RuntimeShader? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        runCatching { RuntimeShader(HIGHLIGHT_SHADER_SRC) }.getOrNull()
    } else {
        null
    }

    private val shaderBrush: ShaderBrush? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        runtimeShader?.let { ShaderBrush(it) }
    } else {
        null
    }

    fun drawModifier(isDark: Boolean, enabled: Boolean): Modifier {
        if (!enabled) return Modifier
        return Modifier.drawWithContent {
            drawContent()
            val progress = pressProgress.value
            if (progress <= 0.001f || size.width <= 0f || size.height <= 0f) {
                return@drawWithContent
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && runtimeShader != null && shaderBrush != null) {
                val pos = touchPosition.value
                val alpha = (if (isDark) 0.16f else 0.14f) * progress
                runtimeShader.setFloatUniform("size", size.width, size.height)
                runtimeShader.setColorUniform("color", Color.White.copy(alpha = alpha).toArgb())
                runtimeShader.setFloatUniform("radius", size.minDimension * 1.45f)
                runtimeShader.setFloatUniform(
                    "position",
                    pos.x.coerceIn(0f, size.width),
                    pos.y.coerceIn(0f, size.height)
                )
                drawRect(
                    brush = shaderBrush,
                    blendMode = BlendMode.Plus
                )
            } else {
                drawRect(
                    color = Color.White.copy(alpha = 0.08f * progress),
                    blendMode = BlendMode.Plus
                )
            }
        }
    }

    fun passiveGestureModifier(enabled: Boolean): Modifier {
        if (!enabled) return Modifier
        return Modifier.pointerInput(enabled) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val trackedId = down.id
                scope.launch { touchPosition.snapTo(down.position) }
                scope.launch { pressProgress.animateTo(1f, pressSpec) }

                try {
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val activeChange = event.changes.firstOrNull { it.id == trackedId && it.pressed }
                            ?: event.changes.firstOrNull { it.pressed }
                            ?: break
                        val targetPos = activeChange.position
                        scope.launch { touchPosition.snapTo(targetPos) }
                    }
                } finally {
                    scope.launch { pressProgress.animateTo(0f, pressSpec) }
                }
            }
        }
    }

    private companion object {
        // Uses 1.0 - smoothstep(edgeLow, edgeHigh, dist) for GPU-safe radial falloff equivalent to smoothstep(r, r*0.45, dist).
        const val HIGHLIGHT_SHADER_SRC = """
            uniform float2 size;
            layout(color) uniform half4 color;
            uniform float radius;
            uniform float2 position;
            half4 main(float2 coord) {
                float dist = distance(coord, position);
                float intensity = 1.0 - smoothstep(radius * 0.45, radius, dist);
                return color * intensity;
            }
        """
    }
}
