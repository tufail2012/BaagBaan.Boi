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
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.cardShadowElevationDp
import com.example.ui.components.backdrop.drawBackdrop as drawVendoredBackdrop
import com.example.ui.components.backdrop.effects.blur as vendoredBlur
import java.util.Random
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Liquid Glass modifier strictly for Records section components
 * reusing the canonical LiquidGlassNav implementation (vibrancy, blur 8.dp,
 * lens on API 33+, Highlight.Default, Shadow.Default, and surface tint).
 */
@Composable
fun Modifier.recordsLiquidGlass(
    backdrop: Backdrop?,
    shape: Shape,
    customSurfaceTint: Color? = null,
    area: com.example.ui.theme.LiquidGlassArea = com.example.ui.theme.LiquidGlassArea.RECORDS_AND_CARDS
): Modifier {
    val cornerShape = shape as? CornerBasedShape ?: RoundedCornerShape(percent = 50)
    if ((!com.example.ui.theme.LiquidGlassPreference.enabled && !com.example.ui.theme.MaterialLookPreference.enabled) ||
        (com.example.ui.theme.LiquidGlassPreference.enabled && !com.example.ui.theme.MaterialLookPreference.enabled && !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(area)) ||
        backdrop == null
    ) {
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
    if (com.example.ui.theme.LiquidGlassPreference.enabled &&
        !com.example.ui.theme.MaterialLookPreference.enabled &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(area) &&
        config.glassEngine == com.example.ui.theme.LiquidGlassEngine.KYANT0_LIQUID_GLASS
    ) {
        return this.kyant0LiquidGlass(
            shape = cornerShape,
            backdrop = backdrop,
            config = config,
            isMenu = false,
            area = area
        )
    }
    return this.liquidGlassNav(shape = cornerShape, backdrop = backdrop, area = area)
}

/**
 * Liquid Glass modifier specifically for dropdown menus in the Records and Garden Planning sections:
 * - Seamless frosted translucent surface using Haze and custom gradients
 * - Designed specifically for popup/dropdown windows where cross-window hardware backdrop
 *   sampling causes BLASTBufferQueue transaction leaks on window destruction (dtor)
 * - Safe across all Android versions (including Android 16 / SDK 36 on Samsung)
 * - Multi-stop rim light border and soft depth shadow
 */
@Composable
fun Modifier.recordsDropdownLiquidGlass(
    backdrop: Backdrop? = null,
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
    val hazeStyle = HazeStyle(
        backgroundColor = surfaceTintColor.copy(alpha = if (isAmoled) 0.55f else if (isDark) 0.50f else 0.58f),
        blurRadius = 32.dp,
        tints = listOf(
            HazeTint(
                color = if (isAmoled) Color.Black.copy(alpha = 0.25f)
                        else if (isDark) Color(0xFF0F172A).copy(alpha = 0.22f)
                        else Color.White.copy(alpha = 0.35f)
            )
        ),
        noiseFactor = 0.05f
    )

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
                Modifier.hazeEffect(state = hazeState, style = hazeStyle)
            } else Modifier
        )
        .background(
            color = surfaceTintColor.copy(alpha = if (isAmoled) 0.55f else if (isDark) 0.48f else 0.55f),
            shape = shape
        )
        .border(0.8.dp, rimBrush, shape)
}

internal const val DROPDOWN_REAL_GLASS_ENABLED = true   // kill switch: false = old Haze-only look everywhere

val LocalDropdownGlassBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * Cached 64x64 procedural monochrome film-grain tile matching Mochy-Music's
 * frosted chrome texture (deterministic seed 0x6A55, drawn at alpha = 0.035f).
 */
internal val FrostGrainBrush: ShaderBrush by lazy {
    val size = 64
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(size * size)
    val rng = Random(0x6A55L)
    for (i in pixels.indices) {
        val v = rng.nextInt(256)
        pixels[i] = android.graphics.Color.argb(255, v, v, v)
    }
    bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
    val shader = BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    ShaderBrush(shader)
}

/**
 * Clamps backdrop blur radius on API 31–34 to 54f px to stay within RenderNode limits.
 */
internal fun mochyClampedBlurPx(rawPx: Float): Float {
    return if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        rawPx.coerceAtMost(54f)
    } else {
        rawPx
    }
}

/**
 * Mochy-Music GPU downscale rule for backdrop capture layers.
 */
internal fun mochyBackdropScale(blurPx: Float): Float = when {
    blurPx >= 64f -> 0.25f
    blurPx >= 16f -> 0.5f
    else -> 1.0f
}

/**
 * Shared Material 3 blur-only frosted surface using the vendored LayerBackdrop pipeline
 * calibrated to Mochy-Music's frosted chrome parameters (16.dp default blur, 0.78f tint
 * alpha, 0.035f film grain overlay, 0.75.dp hairline border with subtle top highlight,
 * and 6.3.dp ambient drop shadow).
 *
 * Uses [Build.VERSION_CODES.S] (API 31+) directly because [isGlassSupported] returns false
 * when Material look is enabled.
 */
@Composable
fun Modifier.material3SoftBlurSurface(
    backdrop: Backdrop?,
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
        val darkBase = if (isAmoled) Color.Black else Color(0xFF131313)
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
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    if (backdrop != null && supportsBlur) {
        val density = LocalDensity.current
        val vendoredBackdrop = remember(backdrop) { backdrop.asVendoredBackdrop() }
        val rawBlurPx = with(density) { blurRadius.toPx() }
        val clampedRawPx = mochyClampedBlurPx(rawBlurPx)
        val scale = mochyBackdropScale(clampedRawPx)
        val effectiveBlurPx = clampedRawPx * scale
        return this
            .then(shadowModifier)
            .drawVendoredBackdrop(
                backdrop = vendoredBackdrop,
                shape = { cornerShape },
                effects = {
                    if (effectiveBlurPx > 0.5f) {
                        vendoredBlur(
                            radius = effectiveBlurPx,
                            edgeTreatment = TileMode.Clamp
                        )
                    }
                },
                onDrawSurface = {
                    drawRect(color = surfaceTint, size = size)
                    drawRect(brush = FrostGrainBrush, alpha = 0.035f, size = size)
                },
                backdropScale = scale
            )
            .then(borderModifier)
    }
    val fallbackTint = if (isDarkOrAmoled) {
        (if (isAmoled) Color.Black else Color(0xFF131313))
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
 * Shared Material 3 soft frosted blur modifier for Records booking cards, summary metric cards,
 * and floating actions across both FarmerRecordsScreen and GardenPlanningScreen.
 */
@Composable
fun Modifier.material3SoftBlurCard(
    backdrop: Backdrop? = null,
    shape: Shape = appCardShape()
): Modifier = material3SoftBlurSurface(
    backdrop = backdrop,
    shape = shape,
    blurRadius = 16.dp,
    darkAlpha = 0.78f,
    lightAlpha = 0.78f
)

@Composable
fun Modifier.dropdownLiquidGlass(
    hazeState: HazeState? = null,
    shape: CornerBasedShape = appMediumShape()
): Modifier {
    val popupBackdrop = LocalDropdownGlassBackdrop.current
    val menusGlassEnabled = com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
        com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
    )
    return if (DROPDOWN_REAL_GLASS_ENABLED && popupBackdrop != null && isGlassSupported() && menusGlassEnabled) {
        this.profileMenuLiquidGlass(backdrop = popupBackdrop, hazeState = hazeState, shape = shape)
    } else {
        this.recordsDropdownLiquidGlass(hazeState = hazeState, shape = shape)
    }
}
