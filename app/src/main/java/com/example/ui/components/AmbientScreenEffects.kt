package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.SettingsInsetDivider
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.animation.IosMotion
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appSmallShape
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Ambient visual screen effects rendered as a non-interactive top-level overlay.
 */
enum class AmbientScreenEffect(
    val displayName: String,
    val subtitle: String
) {
    NONE("Off", "Clean, distraction-free screen"),
    KASHMIR_SNOW("Kashmir Snow", "Gentle drifting snowflakes"),
    MONSOON_RAIN("Monsoon Rain", "Calm slanted rain streaks"),
    AUTUMN_CHINAR("Autumn Chinar", "Warm falling maple leaves"),
    SPRING_BLOSSOMS("Spring Blossoms", "Soft apple blossom petals"),
    NIGHT_FIREFLIES("Night Fireflies", "Warm floating glow pulses");

    companion object {
        fun fromName(name: String?): AmbientScreenEffect =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

/**
 * Particle density and visual presence multiplier for [AmbientScreenEffect].
 */
enum class AmbientEffectIntensity(
    val displayName: String,
    val particleMultiplier: Float
) {
    SUBTLE("Subtle", 0.55f),
    BALANCED("Balanced", 1.0f),
    RICH("Rich", 1.55f);

    companion object {
        fun fromName(name: String?): AmbientEffectIntensity =
            entries.firstOrNull { it.name == name } ?: BALANCED
    }
}

private const val MAX_PARTICLES = 96

private val SNOW_DARK_COLORS = arrayOf(
    Color(0xFFF8FAFC),
    Color(0xFFE2E8F0),
    Color(0xFFBAE6FD)
)
private val SNOW_LIGHT_COLORS = arrayOf(
    Color(0xFFCBD5E1),
    Color(0xFF94A3B8),
    Color(0xFF7DD3FC)
)

private val RAIN_DARK_COLORS = arrayOf(
    Color(0xFF93C5FD),
    Color(0xFFCBD5E1),
    Color(0xFF7DD3FC)
)
private val RAIN_LIGHT_COLORS = arrayOf(
    Color(0xFF60A5FA),
    Color(0xFF64748B),
    Color(0xFF38BDF8)
)

private val CHINAR_DARK_COLORS = arrayOf(
    Color(0xFFEF4444),
    Color(0xFFF97316),
    Color(0xFFF59E0B),
    Color(0xFFDC2626)
)
private val CHINAR_LIGHT_COLORS = arrayOf(
    Color(0xFFB91C1C),
    Color(0xFFC2410C),
    Color(0xFFD97706),
    Color(0xFF9A3412)
)

private val BLOSSOM_DARK_COLORS = arrayOf(
    Color(0xFFFBCFE8),
    Color(0xFFF9A8D4),
    Color(0xFFFFF1F2),
    Color(0xFFF472B6)
)
private val BLOSSOM_LIGHT_COLORS = arrayOf(
    Color(0xFFF472B6),
    Color(0xFFEC4899),
    Color(0xFFFDA4AF),
    Color(0xFFF9A8D4)
)

private val FIREFLY_DARK_COLORS = arrayOf(
    Color(0xFFFDE047),
    Color(0xFFFBBF24),
    Color(0xFFBEF264)
)
private val FIREFLY_LIGHT_COLORS = arrayOf(
    Color(0xFFD97706),
    Color(0xFFCA8A04),
    Color(0xFF65A30D)
)

/**
 * Zero-allocation particle pool using primitive arrays. Particles are updated in-place
 * each frame and drawn without creating per-frame Compose/Graphics objects.
 */
private class AmbientParticlePool(capacity: Int = MAX_PARTICLES) {
    val x = FloatArray(capacity)
    val y = FloatArray(capacity)
    val vx = FloatArray(capacity)
    val vy = FloatArray(capacity)
    val size = FloatArray(capacity)
    val phase = FloatArray(capacity)
    val baseAlpha = FloatArray(capacity)
    val rot = FloatArray(capacity)
    val rotSpeed = FloatArray(capacity)
    val colorIdx = IntArray(capacity)

    private val rng = Random(20260711)
    private var widthPx = 1f
    private var heightPx = 1f
    private var configuredEffect: AmbientScreenEffect = AmbientScreenEffect.NONE
    private var elapsed = 0f

    // Reusable paths so onDraw allocates nothing.
    val chinarPath = Path().apply {
        moveTo(0f, -1.0f)
        lineTo(0.24f, -0.45f)
        lineTo(0.68f, -0.68f)
        lineTo(0.46f, -0.18f)
        lineTo(0.95f, -0.10f)
        lineTo(0.50f, 0.24f)
        lineTo(0.66f, 0.62f)
        lineTo(0.14f, 0.44f)
        lineTo(0.05f, 0.98f)
        lineTo(-0.05f, 0.98f)
        lineTo(-0.14f, 0.44f)
        lineTo(-0.66f, 0.62f)
        lineTo(-0.50f, 0.24f)
        lineTo(-0.95f, -0.10f)
        lineTo(-0.46f, -0.18f)
        lineTo(-0.68f, -0.68f)
        lineTo(-0.24f, -0.45f)
        close()
    }

    val petalPath = Path().apply {
        moveTo(0f, -1.0f)
        cubicTo(0.65f, -0.75f, 0.72f, 0.25f, 0f, 0.95f)
        cubicTo(-0.72f, 0.25f, -0.65f, -0.75f, 0f, -1.0f)
        close()
    }

    fun configure(effect: AmbientScreenEffect, w: Float, h: Float) {
        if (w <= 1f || h <= 1f) return
        val sizeChanged = (widthPx <= 1f || heightPx <= 1f)
        widthPx = w
        heightPx = h
        if (configuredEffect != effect || sizeChanged) {
            configuredEffect = effect
            for (i in 0 until MAX_PARTICLES) {
                resetParticle(i, effect, scatterY = true)
            }
        }
    }

    fun step(effect: AmbientScreenEffect, activeCount: Int, dt: Float) {
        if (widthPx <= 1f || heightPx <= 1f) return
        val clampedDt = dt.coerceIn(0f, 0.05f)
        elapsed += clampedDt
        val count = activeCount.coerceIn(0, MAX_PARTICLES)
        for (i in 0 until count) {
            when (effect) {
                AmbientScreenEffect.NONE -> Unit
                AmbientScreenEffect.KASHMIR_SNOW -> {
                    val sway = sin(elapsed * 0.9f + phase[i]) * 18f
                    x[i] += (vx[i] + sway) * clampedDt
                    y[i] += vy[i] * clampedDt
                    if (y[i] > heightPx + 24f) resetParticle(i, effect, scatterY = false)
                    if (x[i] < -24f) x[i] = widthPx + 20f
                    else if (x[i] > widthPx + 24f) x[i] = -20f
                }
                AmbientScreenEffect.MONSOON_RAIN -> {
                    x[i] += vx[i] * clampedDt
                    y[i] += vy[i] * clampedDt
                    if (y[i] > heightPx + 60f || x[i] < -60f) {
                        resetParticle(i, effect, scatterY = false)
                    }
                }
                AmbientScreenEffect.AUTUMN_CHINAR -> {
                    val flutter = sin(elapsed * 1.15f + phase[i]) * 38f
                    x[i] += (vx[i] + flutter) * clampedDt
                    y[i] += vy[i] * clampedDt
                    rot[i] += rotSpeed[i] * clampedDt
                    if (y[i] > heightPx + 42f) resetParticle(i, effect, scatterY = false)
                    if (x[i] < -40f) x[i] = widthPx + 36f
                    else if (x[i] > widthPx + 40f) x[i] = -36f
                }
                AmbientScreenEffect.SPRING_BLOSSOMS -> {
                    val drift = sin(elapsed * 1.35f + phase[i]) * 32f
                    x[i] += (vx[i] + drift) * clampedDt
                    y[i] += vy[i] * clampedDt
                    rot[i] += rotSpeed[i] * clampedDt
                    if (y[i] > heightPx + 32f) resetParticle(i, effect, scatterY = false)
                    if (x[i] < -32f) x[i] = widthPx + 28f
                    else if (x[i] > widthPx + 32f) x[i] = -28f
                }
                AmbientScreenEffect.NIGHT_FIREFLIES -> {
                    val wx = sin(elapsed * 0.55f + phase[i]) * 24f
                    val wy = sin(elapsed * 0.42f + phase[i] * 1.7f) * 18f
                    x[i] += (vx[i] + wx) * clampedDt
                    y[i] += (vy[i] + wy) * clampedDt
                    if (x[i] < -30f) x[i] = widthPx + 26f
                    else if (x[i] > widthPx + 30f) x[i] = -26f
                    if (y[i] < -30f) y[i] = heightPx + 26f
                    else if (y[i] > heightPx + 30f) y[i] = -26f
                }
            }
        }
    }

    private fun resetParticle(i: Int, effect: AmbientScreenEffect, scatterY: Boolean) {
        val w = widthPx.coerceAtLeast(100f)
        val h = heightPx.coerceAtLeast(100f)
        x[i] = rng.nextFloat() * w
        phase[i] = rng.nextFloat() * (2f * PI.toFloat())
        rot[i] = rng.nextFloat() * 360f
        when (effect) {
            AmbientScreenEffect.NONE -> Unit
            AmbientScreenEffect.KASHMIR_SNOW -> {
                y[i] = if (scatterY) rng.nextFloat() * h else -18f - rng.nextFloat() * 48f
                vx[i] = -8f + rng.nextFloat() * 16f
                vy[i] = 28f + rng.nextFloat() * 52f
                size[i] = 2.6f + rng.nextFloat() * 4.8f
                baseAlpha[i] = 0.28f + rng.nextFloat() * 0.46f
                rotSpeed[i] = 0f
                colorIdx[i] = rng.nextInt(3)
            }
            AmbientScreenEffect.MONSOON_RAIN -> {
                x[i] = rng.nextFloat() * (w + 180f) - 40f
                y[i] = if (scatterY) rng.nextFloat() * h else -70f - rng.nextFloat() * 140f
                vx[i] = -140f - rng.nextFloat() * 90f
                vy[i] = 680f + rng.nextFloat() * 380f
                size[i] = 22f + rng.nextFloat() * 26f
                baseAlpha[i] = 0.14f + rng.nextFloat() * 0.26f
                rotSpeed[i] = 0f
                colorIdx[i] = rng.nextInt(3)
            }
            AmbientScreenEffect.AUTUMN_CHINAR -> {
                y[i] = if (scatterY) rng.nextFloat() * h else -38f - rng.nextFloat() * 90f
                vx[i] = -16f + rng.nextFloat() * 32f
                vy[i] = 36f + rng.nextFloat() * 44f
                size[i] = 10f + rng.nextFloat() * 11f
                baseAlpha[i] = 0.30f + rng.nextFloat() * 0.34f
                rotSpeed[i] = -55f + rng.nextFloat() * 110f
                colorIdx[i] = rng.nextInt(4)
            }
            AmbientScreenEffect.SPRING_BLOSSOMS -> {
                y[i] = if (scatterY) rng.nextFloat() * h else -26f - rng.nextFloat() * 70f
                vx[i] = 10f + rng.nextFloat() * 24f
                vy[i] = 28f + rng.nextFloat() * 40f
                size[i] = 6.5f + rng.nextFloat() * 7.5f
                baseAlpha[i] = 0.34f + rng.nextFloat() * 0.36f
                rotSpeed[i] = -70f + rng.nextFloat() * 140f
                colorIdx[i] = rng.nextInt(4)
            }
            AmbientScreenEffect.NIGHT_FIREFLIES -> {
                y[i] = rng.nextFloat() * h
                vx[i] = -6f + rng.nextFloat() * 12f
                vy[i] = -5f + rng.nextFloat() * 10f
                size[i] = 3.2f + rng.nextFloat() * 3.8f
                baseAlpha[i] = 0.35f + rng.nextFloat() * 0.45f
                rotSpeed[i] = 0.7f + rng.nextFloat() * 1.1f
                colorIdx[i] = rng.nextInt(3)
            }
        }
    }

    fun draw(
        scope: DrawScope,
        effect: AmbientScreenEffect,
        activeCount: Int,
        isDark: Boolean
    ) {
        val count = activeCount.coerceIn(0, MAX_PARTICLES)
        when (effect) {
            AmbientScreenEffect.NONE -> Unit
            AmbientScreenEffect.KASHMIR_SNOW -> {
                val palette = if (isDark) SNOW_DARK_COLORS else SNOW_LIGHT_COLORS
                val scaleAlpha = if (isDark) 0.9f else 0.72f
                for (i in 0 until count) {
                    val r = size[i]
                    val cx = x[i]
                    val cy = y[i]
                    val c = palette[colorIdx[i]]
                    val a = baseAlpha[i] * scaleAlpha
                    // Soft outer halo + crisp snow core
                    scope.drawCircle(
                        color = c,
                        radius = r * 1.65f,
                        center = Offset(cx, cy),
                        alpha = a * 0.25f
                    )
                    scope.drawCircle(
                        color = c,
                        radius = r,
                        center = Offset(cx, cy),
                        alpha = a
                    )
                }
            }
            AmbientScreenEffect.MONSOON_RAIN -> {
                val palette = if (isDark) RAIN_DARK_COLORS else RAIN_LIGHT_COLORS
                val scaleAlpha = if (isDark) 0.85f else 0.62f
                for (i in 0 until count) {
                    val len = size[i]
                    val sx = x[i]
                    val sy = y[i]
                    val ex = sx - len * 0.22f
                    val ey = sy + len
                    scope.drawLine(
                        color = palette[colorIdx[i]],
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = if (colorIdx[i] == 0) 2.1f else 1.4f,
                        cap = StrokeCap.Round,
                        alpha = baseAlpha[i] * scaleAlpha
                    )
                }
            }
            AmbientScreenEffect.AUTUMN_CHINAR -> {
                val palette = if (isDark) CHINAR_DARK_COLORS else CHINAR_LIGHT_COLORS
                val scaleAlpha = if (isDark) 0.86f else 0.68f
                for (i in 0 until count) {
                    val lx = x[i]
                    val ly = y[i]
                    val s = size[i]
                    val deg = rot[i]
                    val a = baseAlpha[i] * scaleAlpha
                    val c = palette[colorIdx[i]]
                    scope.withTransform({
                        translate(left = lx, top = ly)
                        rotate(degrees = deg, pivot = Offset.Zero)
                        scale(scaleX = s, scaleY = s, pivot = Offset.Zero)
                    }) {
                        drawPath(path = chinarPath, color = c, alpha = a)
                    }
                }
            }
            AmbientScreenEffect.SPRING_BLOSSOMS -> {
                val palette = if (isDark) BLOSSOM_DARK_COLORS else BLOSSOM_LIGHT_COLORS
                val scaleAlpha = if (isDark) 0.88f else 0.72f
                for (i in 0 until count) {
                    val px = x[i]
                    val py = y[i]
                    val s = size[i]
                    val deg = rot[i]
                    val a = baseAlpha[i] * scaleAlpha
                    val c = palette[colorIdx[i]]
                    scope.withTransform({
                        translate(left = px, top = py)
                        rotate(degrees = deg, pivot = Offset.Zero)
                        scale(scaleX = s * 0.82f, scaleY = s, pivot = Offset.Zero)
                    }) {
                        drawPath(path = petalPath, color = c, alpha = a)
                    }
                }
            }
            AmbientScreenEffect.NIGHT_FIREFLIES -> {
                val palette = if (isDark) FIREFLY_DARK_COLORS else FIREFLY_LIGHT_COLORS
                val scaleAlpha = if (isDark) 0.95f else 0.56f
                for (i in 0 until count) {
                    val pulse = 0.25f + 0.75f * (0.5f + 0.5f * sin(elapsed * rotSpeed[i] * 2.2f + phase[i]))
                    val a = baseAlpha[i] * pulse * scaleAlpha
                    val r = size[i]
                    val cx = x[i]
                    val cy = y[i]
                    val c = palette[colorIdx[i]]
                    // Layered halo drawn without Brush allocation for zero-GC smoothness.
                    scope.drawCircle(color = c, radius = r * 4.4f, center = Offset(cx, cy), alpha = a * 0.12f)
                    scope.drawCircle(color = c, radius = r * 2.2f, center = Offset(cx, cy), alpha = a * 0.30f)
                    scope.drawCircle(color = c, radius = r * 0.95f, center = Offset(cx, cy), alpha = a)
                }
            }
        }
    }
}

private fun baseParticleCountFor(effect: AmbientScreenEffect): Int = when (effect) {
    AmbientScreenEffect.NONE -> 0
    AmbientScreenEffect.KASHMIR_SNOW -> 42
    AmbientScreenEffect.MONSOON_RAIN -> 54
    AmbientScreenEffect.AUTUMN_CHINAR -> 22
    AmbientScreenEffect.SPRING_BLOSSOMS -> 28
    AmbientScreenEffect.NIGHT_FIREFLIES -> 22
}

/**
 * Pure visual ambient overlay mounted at the app root OUTSIDE any `layerBackdrop` or
 * `hazeSource`. Never intercepts touches and pauses automatically when backgrounded.
 */
@Composable
fun AmbientScreenEffectOverlay(
    effect: AmbientScreenEffect,
    intensity: AmbientEffectIntensity,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isReducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val animationsEnabled = DisplayPreferences.animationsEnabled

    if (effect == AmbientScreenEffect.NONE || isReducedMotion || !animationsEnabled) {
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val pool = remember { AmbientParticlePool(MAX_PARTICLES) }
    val activeCount = remember(effect, intensity) {
        (baseParticleCountFor(effect) * intensity.particleMultiplier)
            .toInt()
            .coerceIn(0, MAX_PARTICLES)
    }

    val latestEffect by rememberUpdatedState(effect)
    val latestActiveCount by rememberUpdatedState(activeCount)
    var frameTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(effect, intensity, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        pool.step(latestEffect, latestActiveCount, dt)
                    }
                    lastNanos = frameNanos
                    frameTick = frameNanos
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Read frameTick strictly inside onDraw to avoid Compose recomposition per frame.
        if (frameTick >= 0L) {
            pool.configure(latestEffect, size.width, size.height)
            pool.draw(this, latestEffect, latestActiveCount, isDark)
        }
    }
}

private data class ScreenEffectSpec(
    val effect: AmbientScreenEffect,
    val icon: ImageVector,
    val tileColor: Color
)

/**
 * Dedicated Liquid Glass sub-page inside Appearance Studio to pick live ambient
 * screen effects and tune their intensity with instant on-screen preview.
 */
@Composable
fun ScreenEffectsSubPage(
    isDark: Boolean,
    isAmoled: Boolean,
    currentAccentColor: Color,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    val context = LocalContext.current
    val customHaptics = rememberHaptics()
    val scrollState = rememberScrollState()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val isReducedMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val animationsDisabled = !DisplayPreferences.animationsEnabled

    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val primaryTextColor = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant

    val activeEffect = DisplayPreferences.ambientScreenEffect
    val activeIntensity = DisplayPreferences.ambientEffectIntensity
    val isLiquidGlass = LiquidGlassPreference.enabled
    val isMaterialLook = MaterialLookPreference.enabled

    val wpActive = isWallpaperActiveFor(WallpaperScreen.APPEARANCE, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else flatBgColor
    val headerHazeState = remember { HazeState() }
    val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)

    val specs = remember {
        listOf(
            ScreenEffectSpec(AmbientScreenEffect.NONE, Icons.Default.Block, Color(0xFF64748B)),
            ScreenEffectSpec(AmbientScreenEffect.KASHMIR_SNOW, Icons.Default.AcUnit, Color(0xFF38BDF8)),
            ScreenEffectSpec(AmbientScreenEffect.MONSOON_RAIN, Icons.Default.WaterDrop, Color(0xFF3B82F6)),
            ScreenEffectSpec(AmbientScreenEffect.AUTUMN_CHINAR, Icons.Default.Eco, Color(0xFFEA580C)),
            ScreenEffectSpec(AmbientScreenEffect.SPRING_BLOSSOMS, Icons.Default.LocalFlorist, Color(0xFFEC4899)),
            ScreenEffectSpec(AmbientScreenEffect.NIGHT_FIREFLIES, Icons.Default.AutoAwesome, Color(0xFFEAB308))
        )
    }

    androidx.compose.runtime.CompositionLocalProvider(
        com.example.ui.components.LocalAppGlassHazeState provides (if (com.example.ui.theme.isRealGlassActive()) headerHazeState else null)
    ) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .testTag("screen_effects_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
                    .then(
                        if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                            Modifier.hazeSource(state = headerHazeState, zIndex = 0f)
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = currentAccentColor,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.APPEARANCE
                    )
                }
            }

            CompositionLocalProvider(
                LocalWallpaperScreen provides WallpaperScreen.APPEARANCE
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                                Modifier.hazeSource(state = headerHazeState, zIndex = 1f)
                            } else {
                                Modifier
                            }
                        )
                        .verticalScroll(scrollState)
                        .statusBarsPadding()
                        .padding(top = 60.dp, bottom = navBarBottom + 36.dp)
                        .padding(horizontal = 16.dp)
                        .widthIn(max = 600.dp)
                        .align(Alignment.TopCenter),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    IosLargeTitleBlock(
                        title = "Screen Effects",
                        isCollapsed = isLargeTitleCollapsed,
                        subtitle = "Live ambient weather & seasonal atmosphere"
                    )

                    // Live status preview pill card
                    val previewBg = when {
                        isLiquidGlass && LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS) ->
                            if (isDark || isAmoled) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.62f)
                        isMaterialLook -> MaterialTheme.colorScheme.surfaceContainerLow
                        else -> if (isAmoled) Color(0xFF101012) else if (isDark) Color(0xFF1E222A) else Color.White
                    }
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = previewBg,
                        border = BorderStroke(
                            width = 0.6.dp,
                            color = if (activeEffect != AmbientScreenEffect.NONE) {
                                currentAccentColor.copy(alpha = 0.42f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val activeSpec = specs.firstOrNull { it.effect == activeEffect } ?: specs.first()
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(activeSpec.tileColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = activeSpec.icon,
                                    contentDescription = null,
                                    tint = activeSpec.tileColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (activeEffect == AmbientScreenEffect.NONE) {
                                        "No active effect"
                                    } else {
                                        "Live: ${activeEffect.displayName}"
                                    },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when {
                                        isReducedMotion -> "Paused while system Reduce Motion is on"
                                        animationsDisabled -> "Paused while app animations are turned off"
                                        activeEffect == AmbientScreenEffect.NONE -> "Tap any scene below to preview live"
                                        else -> "${activeIntensity.displayName} · pauses automatically in background"
                                    },
                                    fontSize = 12.5.sp,
                                    color = secondaryTextColor,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Effect picker list
                    SettingsInsetGroup(
                        title = "Atmosphere",
                        isDark = isDark,
                        isAmoled = isAmoled
                    ) {
                        specs.forEachIndexed { index, spec ->
                            val isSelected = activeEffect == spec.effect
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        if (spec.effect == AmbientScreenEffect.NONE) {
                                            customHaptics.play(Haptic.Tick, HapticArea.SWITCHES_AND_SLIDERS)
                                        } else {
                                            customHaptics.play(Haptic.Select, HapticArea.SWITCHES_AND_SLIDERS)
                                        }
                                        DisplayPreferences.setAmbientScreenEffect(context, spec.effect)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("screen_effect_${spec.effect.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(appSmallShape())
                                        .background(
                                            spec.tileColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = spec.icon,
                                        contentDescription = null,
                                        tint = spec.tileColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = spec.effect.displayName,
                                        fontSize = 15.5.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = primaryTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = spec.effect.subtitle,
                                        fontSize = 12.5.sp,
                                        color = secondaryTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(currentAccentColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = if (currentAccentColor.luminance() > 0.5f) Color.Black else Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                            if (index < specs.lastIndex) {
                                SettingsInsetDivider()
                            }
                        }
                    }

                    // Intensity segmented pills
                    val intensityEnabled = activeEffect != AmbientScreenEffect.NONE
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (intensityEnabled) 1f else 0.52f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "INTENSITY",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            color = secondaryTextColor,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        val trackColor = when {
                            isLiquidGlass -> if (isDark || isAmoled) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.58f)
                            isMaterialLook -> MaterialTheme.colorScheme.surfaceContainerHigh
                            else -> if (isAmoled) Color(0xFF141418) else if (isDark) Color(0xFF232832) else Color(0xFFE9ECEF)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(percent = 50))
                                .background(trackColor)
                                .border(
                                    width = 0.6.dp,
                                    color = if (isDark || isAmoled) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(percent = 50)
                                )
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AmbientEffectIntensity.entries.forEach { level ->
                                val selected = activeIntensity == level
                                val pillBg by animateColorAsState(
                                    targetValue = if (selected) currentAccentColor else Color.Transparent,
                                    animationSpec = tween(180),
                                    label = "IntensityPillBg"
                                )
                                val pillText by animateColorAsState(
                                    targetValue = if (selected) {
                                        if (currentAccentColor.luminance() > 0.5f) Color.Black else Color.White
                                    } else {
                                        primaryTextColor.copy(alpha = 0.82f)
                                    },
                                    animationSpec = tween(180),
                                    label = "IntensityPillText"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(percent = 50))
                                        .background(pillBg)
                                        .clickable(enabled = intensityEnabled) {
                                            customHaptics.play(Haptic.Select, HapticArea.SWITCHES_AND_SLIDERS)
                                            DisplayPreferences.setAmbientEffectIntensity(context, level)
                                        }
                                        .padding(vertical = 12.dp)
                                        .testTag("screen_effect_intensity_${level.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = level.displayName,
                                        fontSize = 14.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = pillText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        IosCompactFloatingTopBar(
            title = "Screen Effects",
            isCollapsed = isLargeTitleCollapsed,
            onBack = onBack,
            hazeState = headerHazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "screen_effects_back_button",
            titleTestTag = "screen_effects_title",
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
    }
}
