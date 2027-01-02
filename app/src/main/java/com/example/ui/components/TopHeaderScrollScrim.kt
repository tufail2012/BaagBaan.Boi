package com.example.ui.components

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.getAppDimBackgroundColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * CompositionLocal providing scroll offset for top header scrim when available.
 */
val LocalHeaderScrollOffset = compositionLocalOf { 0f }

/**
 * Calculates dynamic top padding for scrollable containers so that in resting state,
 * the first item is positioned naturally below the floating header without extra gap,
 * while allowing content to scroll smoothly underneath the header.
 */
@Composable
fun rememberScrollUnderHeaderTopPadding(extraPadding: Dp = 68.dp): Dp {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    return statusBarTop + extraPadding
}

private val FADE_RUN = 16.dp

/**
 * Reusable Global Top Header Scroll Scrim.
 *
 * Behavior:
 * - Pure, tint-free progressive blur fading smoothly from top to bottom with zero dark band.
 * - Identical clean blur behavior across both Material 3 Soft Blur and Liquid Glass modes.
 * - Smoothly animates in/out when scrolling begins/stops to avoid abrupt visual pop-in.
 */
@Composable
fun TopHeaderScrollScrim(
    modifier: Modifier = Modifier,
    isScrolling: Boolean = false,
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    accentColor: Color? = null,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    customHeight: Dp? = null,
    scrollOffset: Float = 0f,
    scrollOffsetProvider: (() -> Float)? = null,
    pageColorOverride: Color? = null,
    blurOnly: Boolean = false
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarHeightEquivalent = customHeight ?: (statusBarTop + 52.dp)
    val height = topBarHeightEquivalent + FADE_RUN

    val effectiveHazeState = hazeState ?: LocalAppGlassHazeState.current

    val isMaterialLook = MaterialLookPreference.enabled
    val themeBgColor = MaterialTheme.colorScheme.background
    val scrimAccent = accentColor ?: MaterialTheme.colorScheme.primary
    val baseColor = remember(isDark, isAmoled, themeBgColor, scrimAccent, pageColorOverride, isMaterialLook) {
        pageColorOverride ?: when {
            isMaterialLook -> themeBgColor
            isAmoled -> Color.Black
            isDark -> getAppDimBackgroundColor(scrimAccent, isDark = true, isAmoled = false)
            else -> themeBgColor
        }
    }

    val effectiveIsScrolling by remember(isScrolling, scrollOffset, scrollOffsetProvider) {
        androidx.compose.runtime.derivedStateOf {
            isScrolling || scrollOffset > 0f || ((scrollOffsetProvider?.invoke() ?: 0f) > 0f)
        }
    }
    val scrimAlpha by animateFloatAsState(
        targetValue = if (effectiveIsScrolling) 1f else 0f,
        animationSpec = tween(durationMillis = 180, easing = EaseOutCubic),
        label = "TopHeaderScrollScrimAlpha"
    )

    val isLiquidGlass = com.example.ui.theme.isRealGlassActive()
    if (isLiquidGlass && effectiveHazeState == null) {
        logMissingHazeSource("TopHeaderScrollScrim")
    }
    val useProgressiveBlur = effectiveHazeState != null &&
        (isMaterialLook || isLiquidGlass) &&
        android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S


    // Smooth vertical background-color gradient fade used in Pure Flat / AMOLED / no-Haze modes
    // so there is never a hard edge or horizontal line beneath the compact floating header.
    val flatFadeScrim = remember(baseColor) {
        Brush.verticalGradient(
            colorStops = Array(14) { i ->
                val t = i / 13f
                t to baseColor.copy(
                    alpha = 0.92f * (1f - EaseOutCubic.transform(t))
                )
            }
        )
    }

    // Whisper-soft top mist over progressive blur (zero dark band, seamless melt).
    val blurMistScrim = remember(baseColor, isAmoled, isDark) {
        val peak = when {
            isAmoled -> 0.28f
            isDark -> 0.16f
            else -> 0.12f
        }
        Brush.verticalGradient(
            colorStops = Array(14) { i ->
                val t = i / 13f
                t to baseColor.copy(
                    alpha = peak * (1f - EaseOutCubic.transform(t))
                )
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .then(
                if (useProgressiveBlur && effectiveHazeState != null && scrimAlpha > 0.001f) {
                    val pureBlurStyle = remember(scrimAlpha) {
                        HazeBlurStyle {
                            backgroundColor(Color.Transparent)
                            blurRadius(18.dp)
                            colorEffects(emptyList())
                            noiseFactor(0f)
                            progressive(
                                HazeProgressive.verticalGradient(
                                    easing = EaseOutCubic,
                                    startIntensity = 1f * scrimAlpha,
                                    endIntensity = 0f
                                )
                            )
                        }
                    }
                    Modifier.hazeBlur(
                        input = HazeInput.Sources(effectiveHazeState),
                        style = pureBlurStyle,
                        performanceMode = HazePerformanceMode.Fixed(0.33f)
                    )
                } else {
                    Modifier
                }
            )
            .drawBehind {
                if (scrimAlpha > 0.001f) {
                    if (useProgressiveBlur && effectiveHazeState != null) {
                        drawRect(brush = blurMistScrim, alpha = scrimAlpha)
                    } else {
                        drawRect(brush = flatFadeScrim, alpha = scrimAlpha)
                    }
                }
            }
    )
}

/**
 * Reusable non-interactive Bottom Progressive Edge Blur placed directly behind floating
 * bottom navigation bars (e.g., `AgriBottomNav`).
 *
 * - Liquid Glass & Material 3 Soft Blur: pure bottom-to-top progressive blur fading smoothly
 *   upward to 0% blur with a whisper-soft edge mist (zero harsh dark band).
 * - Pure Flat / AMOLED / no Haze: clean subtle vertical fade matching the page background.
 */
@Composable
fun BottomEdgeProgressiveScrim(
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    height: Dp = 96.dp,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    pageColorOverride: Color? = null,
) {
    val isMaterialLook = MaterialLookPreference.enabled
    val useProgressiveBlur = hazeState != null &&
        isMaterialLook &&
        android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S

    val themeBgColor = MaterialTheme.colorScheme.background
    val baseColor = remember(isDark, isAmoled, themeBgColor, pageColorOverride, isMaterialLook) {
        pageColorOverride ?: when {
            isAmoled -> Color.Black
            isMaterialLook -> themeBgColor
            isDark -> getAppDimBackgroundColor(Color.Black, isDark = true, isAmoled = false)
            else -> themeBgColor
        }
    }

    val pureBottomBlurStyle = remember {
        HazeBlurStyle {
            backgroundColor(Color.Transparent)
            blurRadius(16.dp)
            colorEffects(emptyList())
            noiseFactor(0f)
            progressive(
                HazeProgressive.verticalGradient(
                    easing = EaseOutCubic,
                    startIntensity = 0f,
                    endIntensity = 0.80f
                )
            )
        }
    }

    val mistPeakAlpha = when {
        useProgressiveBlur && isAmoled -> 0.22f
        useProgressiveBlur && isDark -> 0.14f
        useProgressiveBlur -> 0.10f
        isAmoled -> 0.78f
        isDark -> 0.62f
        else -> 0.64f
    }

    val edgeFadeBrush = remember(baseColor, mistPeakAlpha) {
        Brush.verticalGradient(
            colorStops = Array(12) { i ->
                val t = i / 11f
                t to baseColor.copy(alpha = mistPeakAlpha * (t * t))
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .then(
                if (useProgressiveBlur && hazeState != null) {
                    Modifier.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = pureBottomBlurStyle,
                        performanceMode = HazePerformanceMode.Fixed(0.33f)
                    )
                } else {
                    Modifier
                }
            )
            .drawBehind {
                drawRect(brush = edgeFadeBrush)
            }
    )
}

