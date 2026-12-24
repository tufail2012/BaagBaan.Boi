package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.os.PowerManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CustomBackgroundPreference
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScopePreferences
import com.example.ui.theme.WallpaperScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Slow ambient motion. Disabled automatically in battery-saver. */
private const val SCENE_ANIMATED = true

/**
 * Thread-safe in-memory cache storing the most recently decoded light and dark
 * wallpaper ImageBitmaps keyed by version so screen push/pop transitions never
 * re-decode JPEG files from disk (zero frame drops, low RAM).
 */
private object WallpaperBitmapCache {
    private val lock = Any()
    private var cachedLightVersion: Long = -1L
    private var cachedLightBitmap: ImageBitmap? = null
    private var cachedDarkVersion: Long = -1L
    private var cachedDarkBitmap: ImageBitmap? = null

    fun get(isDark: Boolean, version: Long): ImageBitmap? = synchronized(lock) {
        if (isDark) {
            if (cachedDarkVersion == version) cachedDarkBitmap else null
        } else {
            if (cachedLightVersion == version) cachedLightBitmap else null
        }
    }

    fun put(isDark: Boolean, version: Long, bitmap: ImageBitmap?) = synchronized(lock) {
        if (isDark) {
            cachedDarkVersion = version
            cachedDarkBitmap = bitmap
        } else {
            cachedLightVersion = version
            cachedLightBitmap = bitmap
        }
    }

    fun clearIfNeeded(isDark: Boolean, version: Long) = synchronized(lock) {
        if (version <= 0L) {
            if (isDark && cachedDarkBitmap != null) {
                cachedDarkBitmap = null
                cachedDarkVersion = -1L
            } else if (!isDark && cachedLightBitmap != null) {
                cachedLightBitmap = null
                cachedLightVersion = -1L
            }
        }
    }
}

/**
 * Returns true when a custom wallpaper is enabled globally, enabled for [screen],
 * and has a saved image for the current light/dark mode. Screens can use this to
 * make their root container background [Color.Transparent] when wallpaper renders
 * behind them, and keep a solid theme/AMOLED surface when wallpaper is OFF.
 */
@Composable
fun isWallpaperActiveFor(
    screen: WallpaperScreen,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode()
): Boolean {
    val dark = isDark || isAmoled
    val version = if (dark) CustomBackgroundPreference.darkVersion else CustomBackgroundPreference.lightVersion
    return CustomBackgroundPreference.enabled &&
        WallpaperScopePreferences.isEnabled(screen) &&
        version > 0L
}

/**
 * Slightly frosted/elevated card fill when a custom wallpaper is visible behind
 * the screen so text, icons, switches, and numbers stay crisp and readable.
 * Falls back to [solidFallback] when wallpaper is off or Pure Flat mode is active.
 */
@Composable
fun wallpaperLegibleCardColor(
    screen: WallpaperScreen,
    solidFallback: Color,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode()
): Color {
    val active = isWallpaperActiveFor(screen = screen, isDark = isDark, isAmoled = isAmoled)
    if (!active) return solidFallback
    val isPureFlat = !LiquidGlassPreference.enabled && !MaterialLookPreference.enabled
    if (isPureFlat) return solidFallback
    return when {
        isAmoled -> Color(0xFF0A0A0D).copy(alpha = 0.80f)
        isDark -> solidFallback.copy(alpha = 0.78f)
        else -> solidFallback.copy(alpha = 0.82f)
    }
}

/**
 * Premium glass ambient backdrop: renders cached custom wallpaper when enabled
 * globally and allowed for [screen], or the clean standard/AMOLED/ambient
 * backdrop with zero wallpaper bleed when disabled for [screen].
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun PremiumGlassAmbientBackdrop(
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean = false,
    modifier: Modifier = Modifier,
    screen: WallpaperScreen? = null
) {
    val context = LocalContext.current
    val dark = isDark || isAmoled
    val screenAllowed = screen == null || WallpaperScopePreferences.isEnabled(screen)

    val customVersion = if (dark) CustomBackgroundPreference.darkVersion else CustomBackgroundPreference.lightVersion
    WallpaperBitmapCache.clearIfNeeded(dark, customVersion)

    if (CustomBackgroundPreference.enabled && screenAllowed && customVersion > 0L) {
        val cached = remember(customVersion, dark) {
            WallpaperBitmapCache.get(dark, customVersion)
        }
        var customBitmap by remember(customVersion, dark) { mutableStateOf(cached) }
        LaunchedEffect(customVersion, dark) {
            val hit = WallpaperBitmapCache.get(dark, customVersion)
            if (hit != null) {
                customBitmap = hit
            } else {
                val decoded = withContext(Dispatchers.IO) {
                    val file = if (dark) CustomBackgroundPreference.darkFile(context) else CustomBackgroundPreference.lightFile(context)
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
                }
                if (decoded != null) {
                    WallpaperBitmapCache.put(dark, customVersion, decoded)
                }
                customBitmap = decoded
            }
        }
        val bmp = customBitmap
        if (bmp != null) {
            val blurRadius = CustomBackgroundPreference.blurDp
            val dim = CustomBackgroundPreference.dimAlpha
            Box(modifier = modifier.fillMaxSize()) {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (blurRadius > 0.5f) {
                                Modifier.blur(
                                    radius = blurRadius.dp,
                                    edgeTreatment = BlurredEdgeTreatment.Rectangle
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentScale = ContentScale.Crop
                )
                if (dim > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = dim))
                    )
                }
            }
            return
        }
    }

    // Standard fallback when wallpaper is disabled for this screen or not set.
    if (!screenAllowed) {
        val solid = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
        Box(modifier = modifier.fillMaxSize().background(solid))
        return
    }

    if (!LiquidGlassPreference.enabled || MaterialLookPreference.enabled) {
        val solid = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
        Box(modifier = modifier.fillMaxSize().background(solid))
        return
    }

    val palette = LocalAppPalette.current
    val usePalette = palette.isPredefinedPalette

    val animate = remember {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        SCENE_ANIMATED && pm?.isPowerSaveMode != true
    }
    var phase by remember { mutableFloatStateOf(0f) }
    if (animate) {
        LaunchedEffect(Unit) {
            while (true) {
                delay(100)
                phase = (phase + 0.00008f) % 1f
            }
        }
    }

    val stops: List<Color> = if (usePalette) {
        if (palette.isTwoColor) {
            val p = palette.getPrimary(isDark, isAmoled)
            val t = palette.getTertiary(isDark, isAmoled)
            listOf(p, t, p)
        } else {
            val p = palette.getPrimary(isDark, isAmoled)
            val s = palette.getSecondary(isDark, isAmoled)
            val t = palette.getTertiary(isDark, isAmoled)
            val n = palette.getNeutral(isDark, isAmoled)
            listOf(p, s, t, n, p)
        }
    } else {
        listOf(
            accentColor,
            paletteHueShift(accentColor, 32f),
            paletteHueShift(accentColor, 64f),
            paletteHueShift(accentColor, -32f),
            accentColor
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val angle = (phase * 360f) * (kotlin.math.PI.toFloat() / 180f)
        val dx = kotlin.math.cos(angle) * w * 0.65f
        val dy = kotlin.math.sin(angle) * h * 0.65f
        val cx = w / 2f
        val cy = h / 2f

        drawRect(
            brush = Brush.linearGradient(
                colors = stops,
                start = Offset(cx - dx, cy - dy),
                end = Offset(cx + dx, cy + dy)
            )
        )
        drawRect(color = if (dark) Color.Black.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.45f))
    }
}

private fun paletteHueShift(base: Color, degrees: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(base.toArgb(), hsv)
    hsv[0] = (hsv[0] + degrees + 360f) % 360f
    return Color(android.graphics.Color.HSVToColor(hsv))
}
