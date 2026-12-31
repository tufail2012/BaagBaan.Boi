package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.FrameMetrics
import android.view.Window
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.example.ui.theme.CustomBackgroundPreference
import com.example.ui.theme.LocalLiquidGlassConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

private enum class WallpaperBand(val startFraction: Float, val endFraction: Float) {
    TOP(0f, 0.22f),
    MIDDLE(0.22f, 0.78f),
    BOTTOM(0.78f, 1.0f),
}

private data class BandSampleKey(
    val path: String,
    val version: Long,
    val band: WallpaperBand,
)

private val wallpaperBandColorCache = ConcurrentHashMap<BandSampleKey, Color>()

private fun sampleWallpaperBandColor(file: File, band: WallpaperBand): Color? {
    if (!file.exists()) return null
    return runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
        val w = boundsOpts.outWidth
        val h = boundsOpts.outHeight
        if (w <= 0 || h <= 0) return null

        var sampleSize = 1
        while (w / sampleSize > 64 || h / sampleSize > 64) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bmp = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return null
        try {
            val bw = bmp.width
            val bh = bmp.height
            val startY = (bh * band.startFraction).roundToInt().coerceIn(0, (bh - 1).coerceAtLeast(0))
            val endY = (bh * band.endFraction).roundToInt().coerceIn((startY + 1).coerceAtMost(bh), bh)
            var rSum = 0L
            var gSum = 0L
            var bSum = 0L
            var count = 0L
            for (y in startY until endY) {
                for (x in 0 until bw) {
                    val pixel = bmp.getPixel(x, y)
                    rSum += (pixel shr 16) and 0xFF
                    gSum += (pixel shr 8) and 0xFF
                    bSum += pixel and 0xFF
                    count++
                }
            }
            if (count == 0L) null else Color(
                red = (rSum.toFloat() / count) / 255f,
                green = (gSum.toFloat() / count) / 255f,
                blue = (bSum.toFloat() / count) / 255f,
                alpha = 1f
            )
        } finally {
            bmp.recycle()
        }
    }.getOrNull()
}

private fun compositeOver(foreground: Color, background: Color): Color {
    val a = foreground.alpha.coerceIn(0f, 1f)
    val inv = 1f - a
    return Color(
        red = foreground.red * a + background.red * inv,
        green = foreground.green * a + background.green * inv,
        blue = foreground.blue * a + background.blue * inv,
        alpha = 1f
    )
}

private fun contrastRatio(a: Color, b: Color): Float {
    val l1 = maxOf(a.luminance(), b.luminance())
    val l2 = minOf(a.luminance(), b.luminance())
    return (l1 + 0.05f) / (l2 + 0.05f)
}

private fun activeWallpaperFile(context: Context, isDark: Boolean): Pair<File, Long>? {
    if (!CustomBackgroundPreference.enabled) return null
    return if (isDark && CustomBackgroundPreference.hasDark(context)) {
        CustomBackgroundPreference.darkFile(context) to CustomBackgroundPreference.darkVersion
    } else if (!isDark && CustomBackgroundPreference.hasLight(context)) {
        CustomBackgroundPreference.lightFile(context) to CustomBackgroundPreference.lightVersion
    } else if (CustomBackgroundPreference.hasLight(context)) {
        CustomBackgroundPreference.lightFile(context) to CustomBackgroundPreference.lightVersion
    } else if (CustomBackgroundPreference.hasDark(context)) {
        CustomBackgroundPreference.darkFile(context) to CustomBackgroundPreference.darkVersion
    } else {
        null
    }
}

/**
 * Live backdrop-aware contrast helper for foreground icons and labels over glass surfaces.
 *
 * Uses regional sampling of the active custom wallpaper (cached on [Dispatchers.IO]) and the
 * composited glass tint over the theme background. Because `LocalGlassRegion`,
 * `LocalGlassDefaults`, and `rememberBackdropInversion` are `internal` in `liquidglass:1.0.0`,
 * this evaluates real WCAG contrast against the effective wallpaper/surface band and flips
 * low-contrast tints to crisp white or dark ink automatically.
 */
@Composable
fun GlassForeground(
    modifier: Modifier = Modifier,
    icon: Boolean = false,
    content: @Composable (readable: (Color) -> Color) -> Unit
) {
    val config = LocalLiquidGlassConfig.current
    if (!config.adaptiveContrast) {
        content { it }
        return
    }

    val context = LocalContext.current
    val view = LocalView.current
    val isDarkSurface = isAppInDarkMode() || isAppInAmoledMode()
    val fallbackBg = MaterialTheme.colorScheme.background

    var band by remember { mutableStateOf(WallpaperBand.MIDDLE) }
    val wallpaperEntry = activeWallpaperFile(context, isDarkSurface)
    var sampledWallpaperColor by remember(wallpaperEntry?.first?.absolutePath, wallpaperEntry?.second, band) {
        val key = wallpaperEntry?.let { BandSampleKey(it.first.absolutePath, it.second, band) }
        mutableStateOf(key?.let { wallpaperBandColorCache[it] })
    }

    LaunchedEffect(wallpaperEntry?.first?.absolutePath, wallpaperEntry?.second, band) {
        if (wallpaperEntry == null) {
            sampledWallpaperColor = null
            return@LaunchedEffect
        }
        val key = BandSampleKey(wallpaperEntry.first.absolutePath, wallpaperEntry.second, band)
        val cached = wallpaperBandColorCache[key]
        if (cached != null) {
            sampledWallpaperColor = cached
        } else {
            val measured = withContext(Dispatchers.IO) {
                sampleWallpaperBandColor(wallpaperEntry.first, band)
            }
            if (measured != null) {
                wallpaperBandColorCache[key] = measured
                sampledWallpaperColor = measured
            }
        }
    }

    val dimAlpha = if (sampledWallpaperColor != null) CustomBackgroundPreference.dimAlpha else 0f
    val rawBackdrop = sampledWallpaperColor?.let {
        if (dimAlpha > 0f) compositeOver(Color.Black.copy(alpha = dimAlpha), it) else it
    } ?: fallbackBg

    val effectiveGlassTint = config.surfaceTintColor.copy(
        alpha = (config.surfaceOpacity * if (config.glassClarity < 0f) 1.25f else 0.72f).coerceIn(0.05f, 0.78f)
    )
    val effectiveBackdrop = remember(rawBackdrop, effectiveGlassTint) {
        compositeOver(effectiveGlassTint, rawBackdrop)
    }

    val minContrast = remember(icon) {
        if (icon) 3.8f else 5.1f
    }

    val readable: (Color) -> Color = remember(effectiveBackdrop, minContrast) {
        { baseTint ->
            val actualBase = if (baseTint.alpha < 1f) compositeOver(baseTint, effectiveBackdrop) else baseTint
            if (contrastRatio(actualBase, effectiveBackdrop) >= minContrast) {
                baseTint
            } else {
                val darkInk = Color(0xFF0F172A)
                val lightInk = Color.White
                if (contrastRatio(lightInk, effectiveBackdrop) >= contrastRatio(darkInk, effectiveBackdrop)) {
                    lightInk
                } else {
                    darkInk
                }
            }
        }
    }

    var lastRootHeight by remember { mutableIntStateOf(0) }
    Box(
        modifier = modifier.onGloballyPositioned { coords ->
            if (!coords.isAttached) return@onGloballyPositioned
            val rootHeight = view.rootView.height
            if (rootHeight > 0) {
                lastRootHeight = rootHeight
            }
            val h = if (lastRootHeight > 0) lastRootHeight.toFloat() else return@onGloballyPositioned
            val centerY = coords.boundsInWindow().center.y
            val fracY = (centerY / h).coerceIn(0f, 1f)
            val nextBand = when {
                fracY < WallpaperBand.TOP.endFraction -> WallpaperBand.TOP
                fracY > WallpaperBand.BOTTOM.startFraction -> WallpaperBand.BOTTOM
                else -> WallpaperBand.MIDDLE
            }
            if (nextBand != band) {
                band = nextBand
            }
        }
    ) {
        content(readable)
    }
}

/**
 * Adaptive 120fps render-scale guard for `com.wexpa.liquidglass:1.0.0`'s [LiquidGlassTheme]
 * `renderScale` parameter.
 *
 * Uses [Window.OnFrameMetricsAvailableListener] (API 24+, minSdk 26) to watch actual frame
 * durations against the display refresh budget. Steps `renderScale` down (`1.0f -> 0.85f -> 0.70f`)
 * after repeated missed frames and steps smoothly back up after 3 seconds of clean frames,
 * never changing mid-gesture.
 */
@Composable
fun rememberAdaptiveGlassRenderScale(
    activity: Activity,
    enabled: Boolean,
    isGestureActive: () -> Boolean
): Float {
    var renderScale by remember { mutableFloatStateOf(1.0f) }

    DisposableEffect(activity, enabled) {
        if (!enabled) {
            renderScale = 1.0f
            return@DisposableEffect onDispose { }
        }
        val window: Window = activity.window
        val display: Display? = activity.getSystemService(android.hardware.display.DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY)
        val refreshRateHz = (display?.refreshRate ?: 60f).coerceIn(30f, 240f)
        val budgetNs = (1_000_000_000f / refreshRateHz) * 1.18f
        val tiers = floatArrayOf(1.0f, 0.85f, 0.70f)

        var tierIndex = 0
        var missedStreak = 0
        var cleanSinceMs = System.currentTimeMillis()
        val handler = Handler(Looper.getMainLooper())

        val listener = Window.OnFrameMetricsAvailableListener { _, frameMetrics, dropCountSinceLastInvocation ->
            val totalNs = frameMetrics.getMetric(FrameMetrics.TOTAL_DURATION)
            val nowMs = System.currentTimeMillis()
            val missed = dropCountSinceLastInvocation > 0 || totalNs > budgetNs

            if (missed) {
                missedStreak++
                cleanSinceMs = nowMs
                if (!isGestureActive() && missedStreak >= 4 && tierIndex < tiers.lastIndex) {
                    tierIndex++
                    missedStreak = 0
                    val nextScale = tiers[tierIndex]
                    if (renderScale != nextScale) {
                        renderScale = nextScale
                    }
                }
            } else {
                missedStreak = 0
                if (!isGestureActive() && tierIndex > 0 && (nowMs - cleanSinceMs) >= 3_000L) {
                    tierIndex--
                    cleanSinceMs = nowMs
                    val nextScale = tiers[tierIndex]
                    if (renderScale != nextScale) {
                        renderScale = nextScale
                    }
                }
            }
        }

        val registered = runCatching {
            window.addOnFrameMetricsAvailableListener(listener, handler)
            true
        }.getOrDefault(false)

        onDispose {
            if (registered) {
                runCatching { window.removeOnFrameMetricsAvailableListener(listener) }
            }
        }
    }

    return renderScale
}
