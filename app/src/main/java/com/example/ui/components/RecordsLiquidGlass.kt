package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.cardShadowElevationDp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * Liquid Glass modifier for Records and app-wide card surfaces, routed through
 * the central [opticalFoldLiquidGlass] adapter powered by Haze 2.2.0 `Modifier.hazeGlass`.
 */
@Composable
fun Modifier.recordsLiquidGlass(
    shape: Shape,
    customSurfaceTint: Color? = null,
    area: com.example.ui.theme.LiquidGlassArea = com.example.ui.theme.LiquidGlassArea.RECORDS_AND_CARDS
): Modifier {
    val cornerShape = shape as? CornerBasedShape ?: RoundedCornerShape(percent = 50)
    val useLiquidGlass = com.example.ui.theme.LiquidGlassPreference.enabled &&
        !com.example.ui.theme.MaterialLookPreference.enabled &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(area)
    if (!useLiquidGlass) {
        val isAmoled = isAppInAmoledMode()
        val isDark = isAppInDarkMode()
        val flatBg = when {
            isAmoled -> Color(0xFF141416)
            isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
            else -> Color.White
        }
        val flatBorder = when {
            isAmoled -> Color.White.copy(alpha = 0.08f)
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        }
        return this
            .clip(cornerShape)
            .background(customSurfaceTint ?: flatBg, cornerShape)
            .border(0.75.dp, flatBorder, cornerShape)
    }
    val config = com.example.ui.theme.LocalLiquidGlassConfig.current
    return this.opticalFoldLiquidGlass(
        shape = cornerShape,
        config = config,
        isMenu = false,
        area = area
    )
}

/**
 * Frosted dropdown menu modifier using Haze for separate popup/dropdown windows.
 */
@Composable
fun Modifier.recordsDropdownLiquidGlass(
    hazeState: HazeState? = null,
    shape: Shape = appMediumShape()
): Modifier {
    if (com.example.ui.theme.MaterialLookPreference.enabled ||
        !com.example.ui.theme.LiquidGlassPreference.enabled ||
        !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS)
    ) {
        val solidBg = if (isAppInAmoledMode()) {
            Color(0xFF141416)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
        return this
            .clip(shape)
            .background(solidBg, shape)
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), shape)
    }
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()

    val surfaceTintColor = if (isAmoled) {
        Color(0xFF0F0F14)
    } else if (isDark) {
        Color(0xFF1E293B)
    } else {
        Color(0xFFF8FAFC)
    }
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark || isAmoled) 0.45f else 0.75f),
            Color.White.copy(alpha = if (isDark || isAmoled) 0.18f else 0.35f),
            Color.White.copy(alpha = if (isDark || isAmoled) 0.06f else 0.12f)
        )
    )
    val hazeBgColor = surfaceTintColor.copy(alpha = if (isAmoled) 0.55f else if (isDark) 0.50f else 0.58f)
    val hazeTintColor = if (isAmoled) Color.Black.copy(alpha = 0.25f)
        else if (isDark) Color(0xFF0F172A).copy(alpha = 0.22f)
        else Color.White.copy(alpha = 0.35f)
    val hazeStyle = HazeBlurStyle {
        backgroundColor(hazeBgColor)
        blurRadius(32.dp)
        colorEffects(listOf(HazeColorEffect.tint(hazeTintColor)))
        noiseFactor(0.05f)
    }

    return this
        .shadow(
            elevation = 16.dp,
            shape = shape,
            spotColor = Color.Black.copy(alpha = if (isDark || isAmoled) 0.45f else 0.18f),
            ambientColor = Color.Black.copy(alpha = if (isDark || isAmoled) 0.25f else 0.08f)
        )
        .clip(shape)
        .then(
            if (hazeState != null) {
                Modifier.hazeBlur(input = HazeInput.Sources(hazeState), style = hazeStyle)
            } else {
                logMissingHazeSource("recordsDropdownLiquidGlass")
                Modifier
            }
        )
        .background(
            color = surfaceTintColor.copy(alpha = if (isAmoled) 0.55f else if (isDark) 0.48f else 0.55f),
            shape = shape
        )
        .border(0.8.dp, rimBrush, shape)
}

/**
 * Cached 64x64 procedural monochrome film-grain tile.
 */
internal val FrostGrainBrush: ShaderBrush by lazy {
    val size = 64
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(size * size)
    val rng = java.util.Random(0x6A55L)
    for (i in pixels.indices) {
        val v = rng.nextInt(256)
        pixels[i] = android.graphics.Color.argb(255, v, v, v)
    }
    bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
    val shader = BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    ShaderBrush(shader)
}

internal fun mochyClampedBlurPx(rawPx: Float): Float {
    return if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        rawPx.coerceAtMost(54f)
    } else {
        rawPx
    }
}

internal fun mochyBackdropScale(blurPx: Float): Float = when {
    blurPx >= 64f -> 0.25f
    blurPx >= 16f -> 0.5f
    else -> 1.0f
}

/**
 * Shared soft translucent surface modifier. Uses Haze 2.2.0 `Modifier.hazeGlass` in Liquid Glass
 * mode and clean elevated tonal surface in Material 3 Expressive / Pure Flat modes.
 */
@Composable
fun Modifier.material3SoftBlurSurface(
    shape: Shape = appCardShape(),
    blurRadius: Dp = 16.dp,
    darkAlpha: Float = 0.78f,
    lightAlpha: Float = 0.78f
): Modifier {
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isAppInDarkMode() || isAmoled
    val cornerShape = shape as? CornerBasedShape ?: appCardShape()
    val borderBrush = if (isDarkOrAmoled) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.08f)
            )
        )
    } else {
        val lightBorder = lerp(MaterialTheme.colorScheme.outlineVariant, Color.White, 0.55f).copy(alpha = 0.85f)
        Brush.verticalGradient(colors = listOf(lightBorder, lightBorder))
    }
    val effectiveLightAlpha = lightAlpha.coerceIn(0f, 1f)
    val effectiveDarkAlpha = darkAlpha.coerceIn(0f, 1f)
    val surfaceTint = if (isDarkOrAmoled) {
        val darkBase = if (isAmoled) Color.Black else MaterialTheme.colorScheme.surfaceContainerLow
        darkBase.copy(alpha = effectiveDarkAlpha)
    } else {
        lerp(MaterialTheme.colorScheme.surfaceContainerLowest, Color.White, 0.72f)
            .copy(alpha = effectiveLightAlpha)
    }
    val effectiveShadowDp = cardShadowElevationDp(softDefault = 6.3.dp)
    val shadowModifier = if (effectiveShadowDp > 0.dp) {
        Modifier.shadow(
            elevation = effectiveShadowDp,
            shape = cornerShape,
            spotColor = Color.Black.copy(alpha = 0.12f),
            ambientColor = Color.Black.copy(alpha = 0.12f)
        )
    } else {
        Modifier
    }
    val borderModifier = if (DisplayPreferences.cardBorderEnabled) {
        Modifier.border(0.75.dp, borderBrush, cornerShape)
    } else {
        Modifier
    }
    val useWexpaGlass = com.example.ui.theme.LiquidGlassPreference.enabled &&
        !com.example.ui.theme.MaterialLookPreference.enabled
    if (useWexpaGlass) {
        val lightDarkEdgesActive = isLightDarkGlassEdgeActive(isDark = isDarkOrAmoled, isAmoled = isAmoled)
        val cardSurfaceColor = if (isDarkOrAmoled) {
            Color(0xFF161A22).copy(alpha = if (isAmoled) 0.78f else 0.72f)
        } else {
            Color.White.copy(alpha = 0.84f)
        }
        val cardRimBrush = when {
            isDarkOrAmoled -> Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.22f),
                    Color.White.copy(alpha = 0.06f),
                    Color.White.copy(alpha = 0.12f)
                )
            )
            lightDarkEdgesActive -> lightDarkGlassEdgeBrush()
            else -> Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.10f),
                    Color.Black.copy(alpha = 0.05f),
                    Color.Black.copy(alpha = 0.12f)
                )
            )
        }
        return this
            .then(shadowModifier)
            .clip(cornerShape)
            .background(cardSurfaceColor, cornerShape)
            .border(width = 0.75.dp, brush = cardRimBrush, shape = cornerShape)
    }
    val fallbackTint = if (isDarkOrAmoled) {
        (if (isAmoled) Color.Black else MaterialTheme.colorScheme.surfaceContainerLow)
            .copy(alpha = maxOf(effectiveDarkAlpha, 0.88f))
    } else {
        lerp(MaterialTheme.colorScheme.surfaceContainerLowest, Color.White, 0.78f)
            .copy(alpha = maxOf(effectiveLightAlpha, 0.90f))
    }
    return this
        .then(shadowModifier)
        .clip(cornerShape)
        .background(
            color = fallbackTint,
            shape = cornerShape
        )
        .then(borderModifier)
}

/**
 * Shared soft blur card modifier for Records booking cards, summary metric cards,
 * and floating actions across both FarmerRecordsScreen and GardenPlanningScreen.
 */
@Composable
fun Modifier.material3SoftBlurCard(
    shape: Shape = appCardShape()
): Modifier = material3SoftBlurSurface(
    shape = shape,
    blurRadius = 16.dp,
    darkAlpha = 0.78f,
    lightAlpha = 0.78f
)

@Composable
fun Modifier.dropdownLiquidGlass(
    hazeState: HazeState? = null,
    shape: CornerBasedShape = appMediumShape()
): Modifier = this.recordsDropdownLiquidGlass(hazeState = hazeState, shape = shape)
