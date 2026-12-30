package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CustomBackgroundPreference
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScopePreferences
import com.example.ui.theme.WallpaperScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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

    // Clean flat solid fallback using active theme palette background when custom wallpaper is off.
    val effectiveAmoled = isAmoled || isAppInAmoledMode()
    val solidBg = if (effectiveAmoled) Color.Black else MaterialTheme.colorScheme.background
    Box(modifier = modifier.fillMaxSize().background(solidBg))
}
