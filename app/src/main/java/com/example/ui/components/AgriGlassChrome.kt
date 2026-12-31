package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials

/**
 * CompositionLocal providing HazeState across all frosted liquid glass surfaces throughout the app.
 */
val LocalAppGlassHazeState = compositionLocalOf<HazeState?> { null }

private val loggedMissingHazeConsumers = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

/** Logs a missing HazeState/hazeSource once per consumer in debug builds under tag "GlassWiring". */
internal fun logMissingHazeSource(consumer: String) {
    if (com.example.BuildConfig.DEBUG && loggedMissingHazeConsumers.add(consumer)) {
        android.util.Log.w("GlassWiring", "Missing hazeSource/HazeState for $consumer")
    }
}

/**
 * Clean flat default page background aligned with the active Material 3 palette:
 * Color.Black in AMOLED mode and MaterialTheme.colorScheme.background otherwise.
 * Keeps a lightweight [hazeSource] background layer so existing Haze and
 * Liquid Glass surfaces continue to sample cleanly with zero Canvas overdraw.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun DynamicPatternedLiquidBackground(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    scrollOffset: Float = 0f,
    content: @Composable BoxScope.() -> Unit
) {
    val parentHazeState = hazeState ?: LocalAppGlassHazeState.current
    val realGlass = com.example.ui.theme.isRealGlassActive()
    val effectiveHazeState = parentHazeState
    if (realGlass && effectiveHazeState == null) {
        logMissingHazeSource("DynamicPatternedLiquidBackground")
    }
    val isAmoled = isAppInAmoledMode()
    val solidBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(solidBg)
    ) {
        if (effectiveHazeState != null && (realGlass || hazeState != null)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = effectiveHazeState)
            )
        }

        CompositionLocalProvider(
            LocalAppGlassHazeState provides (if (realGlass) effectiveHazeState else null)
        ) {
            content()
        }
    }
}

/**
 * Core Frosted Liquid Glass Surface modifier.
 * Uses real-time backdrop blur, subtle liquid translucency, and a two-tone specular rim border.
 */
@Composable
fun Modifier.frostedLiquidGlassSurface(
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    shape: Shape = RoundedCornerShape(20.dp),
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    elevation: Dp = 1.dp
): Modifier {
    if (!com.example.ui.theme.isRealGlassActive()) {
        return this
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer, shape)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), shape)
    }
    val effectiveHazeState = hazeState ?: LocalAppGlassHazeState.current
    if (effectiveHazeState == null) {
        logMissingHazeSource("frostedLiquidGlassSurface")
    }

    val hazeStyle = remember(isDark, isAmoled) {
        HazeStyle(
            backgroundColor = Color.Transparent,
            blurRadius = 24.dp,
            tints = listOf(
                HazeTint(
                    color = if (isAmoled) Color.Black.copy(alpha = 0.10f)
                    else if (isDark) Color(0xFF14121B).copy(alpha = 0.12f)
                    else Color.White.copy(alpha = 0.06f)
                )
            ),
            noiseFactor = 0f
        )
    }

    val bgBrush = remember(isDark, isAmoled) {
        val topAlpha = if (isAmoled) 0.08f else if (isDark) 0.12f else 0.14f
        val bottomAlpha = if (isAmoled) 0.02f else if (isDark) 0.04f else 0.05f
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = topAlpha),
                Color.White.copy(alpha = bottomAlpha)
            )
        )
    }

    val rimBrush = remember(isDark, isAmoled) {
        val rimTop = if (isAmoled) 0.35f else if (isDark) 0.45f else 0.55f
        val rimBottom = if (isAmoled) 0.08f else if (isDark) 0.10f else 0.14f
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = rimTop),
                Color.White.copy(alpha = rimBottom)
            )
        )
    }

    return this
        .then(
            if (elevation > 0.dp) {
                Modifier.shadow(
                    elevation = elevation,
                    shape = shape,
                    clip = false,
                    spotColor = Color.Black.copy(alpha = if (isAmoled) 0.40f else if (isDark) 0.25f else 0.08f),
                    ambientColor = Color.Black.copy(alpha = if (isAmoled) 0.25f else if (isDark) 0.15f else 0.04f)
                )
            } else {
                Modifier
            }
        )
        .clip(shape)
        .then(
            if (effectiveHazeState != null) {
                Modifier.hazeEffect(state = effectiveHazeState, style = hazeStyle)
            } else {
                Modifier
            }
        )
        .background(bgBrush, shape = shape)
        .drawWithContent {
            drawContent()
            val w = size.width
            val highlightH = 1.dp.toPx()
            val margin = 12.dp.toPx()
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = if (isAmoled) 0.20f else if (isDark) 0.25f else 0.30f),
                        Color.Transparent
                    ),
                    startX = margin,
                    endX = w - margin
                ),
                topLeft = Offset(margin, 0.5.dp.toPx()),
                size = Size(w - (margin * 2), highlightH)
            )
        }
        .border(BorderStroke(1.dp, rimBrush), shape = shape)
}

/**
 * Frosted Liquid Glass Tile modifier for executive 2-column tiles, sub-cards, and metric pods.
 */
@Composable
fun Modifier.frostedLiquidGlassTile(
    hazeState: HazeState? = LocalAppGlassHazeState.current,
    shape: Shape = RoundedCornerShape(16.dp),
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode()
): Modifier = frostedLiquidGlassSurface(
    hazeState = hazeState,
    shape = shape,
    isDark = isDark,
    isAmoled = isAmoled,
    elevation = 1.dp
)

/**
 * Material 3 Chrome / Container modifier for floating headers, chips, and overlays.
 * Provides a rich glossy frosted liquid glass bevel surface with a crisp specular top rim.
 */
@Composable
fun Modifier.frostedGlassChrome(
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = RoundedCornerShape(percent = 50),
    elevation: Dp = 3.dp,
    borderWidth: Dp = 1.dp,
    blurRadius: Dp = 0.dp,
    frostTintAlpha: Float = 0f,
    surfaceOpacity: Float = 1f,
    refractionStrength: Float = 0f,
    chromaticAberration: Float = 0f,
    highlightStrength: Float = 0f,
    innerDepthStrength: Float = 0f
): Modifier {
    if (!com.example.ui.theme.isRealGlassActive()) {
        return this
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, shape)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), shape)
    }
    val hazeState = LocalAppGlassHazeState.current
    if (hazeState == null) {
        logMissingHazeSource("frostedGlassChrome")
    }

    val bgBrush = if (isDark || isAmoled) {
        if (isAmoled) {
            Brush.verticalGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.20f),
                    Color(0xFF0C0B0E).copy(alpha = 0.65f),
                    Color(0xFF000000).copy(alpha = 0.75f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.18f),
                    Color(0xFF221F28).copy(alpha = 0.60f),
                    Color(0xFF19171E).copy(alpha = 0.70f)
                )
            )
        }
    } else {
        // Light Mode: background: rgba(255, 255, 255, 0.25); tinted to the active palette shade
        Brush.verticalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.15f),
                Color.White.copy(alpha = 0.25f),
                Color.White.copy(alpha = 0.20f)
            )
        )
    }

    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isAmoled) 0.35f else if (isDark) 0.35f else 0.45f),
            accentColor.copy(alpha = 0.20f),
            Color.White.copy(alpha = if (isAmoled) 0.10f else if (isDark) 0.15f else 0.25f)
        )
    )

    return this
        .then(
            if (elevation > 0.dp) {
                Modifier.shadow(
                    elevation = elevation,
                    shape = shape,
                    clip = false,
                    spotColor = Color.Black.copy(alpha = if (isAmoled) 0.20f else if (isDark) 0.15f else 0.05f),
                    ambientColor = Color.Black.copy(alpha = if (isAmoled) 0.10f else if (isDark) 0.08f else 0.02f)
                )
            } else {
                Modifier
            }
        )
        .clip(shape)
        .then(
            if (hazeState != null) {
                val hazeStyle = HazeStyle(
                    backgroundColor = Color.Transparent,
                    blurRadius = 12.dp,
                    tints = listOf(
                        HazeTint(
                            color = accentColor.copy(alpha = if (isAmoled) 0.10f else if (isDark) 0.12f else 0.08f)
                        )
                    ),
                    noiseFactor = 0f
                )
                Modifier.hazeEffect(state = hazeState, style = hazeStyle)
            } else {
                Modifier
            }
        )
        .background(brush = bgBrush, shape = shape)
        .drawWithContent {
            drawContent()
            val w = size.width
            val highlightH = 1.5.dp.toPx()
            val margin = 16.dp.toPx()
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = if (isAmoled) 0.28f else if (isDark) 0.32f else 0.40f),
                        Color.Transparent
                    ),
                    startX = margin,
                    endX = w - margin
                ),
                topLeft = Offset(margin, 1.dp.toPx()),
                size = Size(w - (margin * 2), highlightH)
            )
        }
        .border(width = borderWidth, brush = borderBrush, shape = shape)
}

private val GLASS_SECTION_HEADER_SHAPE = RoundedCornerShape(percent = 50)

/**
 * New Entry form section-heading label, rendered as a floating glass pill using
 * the exact same material as the bottom nav bar: real liquidGlassNav backdrop
 * blur where the device/backdrop supports it, falling back to Haze
 * HazeMaterials.regular with a glassEdge rim otherwise.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun GlassSectionHeaderLabel(
    text: String,
    hazeState: HazeState?,
    isDark: Boolean = isAppInDarkMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val container = MaterialTheme.colorScheme.surface
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = accentColor,
        letterSpacing = 1.sp,
        modifier = modifier
            .clip(GLASS_SECTION_HEADER_SHAPE)
            .liquidGlassNav(shape = GLASS_SECTION_HEADER_SHAPE)
            .then(
                if (com.example.ui.theme.MaterialLookPreference.enabled) {
                    Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh, GLASS_SECTION_HEADER_SHAPE)
                } else if (com.example.ui.theme.isRealGlassActive() && !isGlassSupported()) {
                    if (hazeState != null) {
                        Modifier
                            .hazeEffect(state = hazeState, style = HazeMaterials.regular(container))
                            .glassEdge(GLASS_SECTION_HEADER_SHAPE)
                    } else {
                        logMissingHazeSource("GlassSectionHeaderLabel")
                        Modifier
                    }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

/** No-op placeholder kept for scroll containers; `com.wexpa.liquidglass` uses the root host. */
@Composable
fun Modifier.scrollGlassSource(): Modifier = this



