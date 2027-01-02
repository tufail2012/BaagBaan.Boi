package com.example.ui.components

import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wexpa.liquidglass.GlassTabBarStyle
import kotlin.math.max
import kotlin.math.min

private val GlassInkDark = Color(0xFF0A0F1A)
private val GlassInkLight = Color(0xFFF8FAFC)

/**
 * Shared optical glass style for Liquid Glass tab bars (`AgriBottomNav` and `RealGlassPillBar`).
 *
 * Starts from [GlassTabBarStyle.CalmClear] and overrides only values with a clear reason:
 * - `blurRadius = 7.dp` + `backdropBlur = 0.dp`: `blurRadius` drives the AGSL interior scatter (`uBlur`),
 *   while `backdropBlur` adds a separate `RenderEffect` blur pass; setting both double-blurs into a haze.
 * - `tint`: keeps dark-mode `CalmClear`'s `Black(0.10f)`; clears light-mode `calmLight`'s milky
 *   `White(0.41f)` to `Color.Transparent`.
 * - `tintLift = 0f`: removes dark-mode `Calm`'s `32/255` gray lift, light-mode `calmLight`'s `10/255` lift,
 *   and light-mode `CalmClear`'s `-19/255` pill darkening lift so colors stay clean.
 * - `legibility = 0.6f`: lowers dark-mode `CalmClear`'s `2f` (which adds up to +0.50 extra tint opacity
 *   over high-contrast content) back to the library `GlassStyle` default `0.6f`.
 * - Leaves `dimmingLayer`, `refractionDepth`, `capFold`, `edgeFold`, `dispersion`, `specular`, `fresnel`,
 *   `bevelPeak`, and `edgeLight` at `CalmClear` library defaults.
 * - `pill.tint`: applies a 22% tint of the active accent color.
 * - `settle`: crisp spring (`dampingRatio = 0.82f, stiffness = 950f`).
 */
internal fun navGlassTabBarStyle(
    isDark: Boolean,
    isAmoled: Boolean,
    accent: Color,
    height: Dp? = null,
    contentPadding: Dp? = null,
    pillInset: Dp? = null,
): GlassTabBarStyle {
    val isDarkOrAmoled = isDark || isAmoled
    val base = GlassTabBarStyle.CalmClear(dark = isDarkOrAmoled)
    val styledBar = base.bar.copy(
        blurRadius = 7.dp,
        backdropBlur = 0.dp,
        tint = if (isDarkOrAmoled) base.bar.tint else Color.Transparent,
        tintLift = 0f,
        legibility = 0.6f,
    )
    val styledPill = base.pill.copy(
        tint = accent.copy(alpha = 0.22f),
        tintLift = 0f,
    )
    return base.copy(
        bar = styledBar,
        pill = styledPill,
        height = height ?: base.height,
        contentPadding = contentPadding ?: base.contentPadding,
        pillInset = pillInset ?: base.pillInset,
        settle = spring(dampingRatio = 0.82f, stiffness = 950f),
    )
}

internal data class NavGlassLabelColors(
    val selected: Color,
    val unselected: Color,
)

/**
 * Computes WCAG-verified label colors against the composited glass background behind the bar
 * (unselected) and behind the active tinted pill (selected), avoiding fixed low-contrast hues.
 */
internal fun resolveNavGlassLabelColors(
    accent: Color,
    surfaceBehindBar: Color,
    onSurface: Color,
    barTint: Color,
    pillTint: Color,
    isDarkOrAmoled: Boolean,
    minContrast: Float = 4.5f,
): NavGlassLabelColors {
    val effectiveBarBg = barTint.compositeOver(surfaceBehindBar)
    val effectivePillBg = pillTint.compositeOver(effectiveBarBg)

    val unselected = when {
        contrastRatio(onSurface, effectiveBarBg) >= minContrast -> onSurface
        contrastRatio(GlassInkLight, effectiveBarBg) >= contrastRatio(GlassInkDark, effectiveBarBg) -> GlassInkLight
        else -> GlassInkDark
    }

    val adaptedAccent = adaptiveGlassPillAccent(accent = accent, isDarkOrAmoled = isDarkOrAmoled)
    val selected = ensureContrast(
        foreground = adaptedAccent,
        background = effectivePillBg,
        minContrast = minContrast,
    )

    return NavGlassLabelColors(
        selected = selected,
        unselected = unselected,
    )
}

@Composable
internal fun rememberNavGlassLabelColors(
    accent: Color,
    style: GlassTabBarStyle,
    isDark: Boolean,
    isAmoled: Boolean,
): NavGlassLabelColors {
    val isDarkOrAmoled = isDark || isAmoled
    val surfaceBehindBar = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val onSurface = MaterialTheme.colorScheme.onSurface
    val barTint = style.bar.tint
    val pillTint = style.pill.tint
    return remember(accent, surfaceBehindBar, onSurface, barTint, pillTint, isDarkOrAmoled) {
        resolveNavGlassLabelColors(
            accent = accent,
            surfaceBehindBar = surfaceBehindBar,
            onSurface = onSurface,
            barTint = barTint,
            pillTint = pillTint,
            isDarkOrAmoled = isDarkOrAmoled,
        )
    }
}

private fun contrastRatio(a: Color, b: Color): Float {
    val l1 = a.luminance()
    val l2 = b.luminance()
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05f) / (darker + 0.05f)
}

private fun ensureContrast(
    foreground: Color,
    background: Color,
    minContrast: Float,
): Color {
    if (contrastRatio(foreground, background) >= minContrast) return foreground
    val targetInk = if (contrastRatio(GlassInkLight, background) >= contrastRatio(GlassInkDark, background)) {
        GlassInkLight
    } else {
        GlassInkDark
    }
    var low = 0f
    var high = 1f
    var best = targetInk
    repeat(8) {
        val mid = (low + high) * 0.5f
        val candidate = lerp(foreground, targetInk, mid)
        if (contrastRatio(candidate, background) >= minContrast) {
            best = candidate
            high = mid
        } else {
            low = mid
        }
    }
    return best
}
