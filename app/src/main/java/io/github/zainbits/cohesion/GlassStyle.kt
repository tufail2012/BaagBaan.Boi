package io.github.zainbits.cohesion

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import kotlin.math.sqrt

/**
 * How a glass surface looks. All lengths are in dp so a style works on any screen density.
 *
 * @property blurRadius frost of the content behind; 0 turns the blur pass off entirely.
 * @property refractionBand how far in from the edge the content bends.
 * @property refractionDepth how far (at the very edge) content is pulled in from.
 * @property saturation colour boost of what shows through; 1 = unchanged.
 * @property tint colour laid over the glass.
 * @property tintAlpha strength of [tint]; 0 = clear glass, 1 = solid.
 * @property rim strength of the light catching the edge; 0 = none.
 * @property rimWidth width of the lit edge.
 * @property lightAngle direction the light comes from, in degrees (0 = from the right,
 *   -90 = from the top).
 * @property edge colour of the thin outline around the glass, like the hairline on Apple's glass: dark on a
 *   light theme, light on a dark theme. It reads as the glass bending at its border.
 * @property edgeAlpha strength of [edge]; 0 = no outline.
 * @property edgeWidth width of the outline.
 * @property reflection how much the border mirrors what lies just outside the glass; 0 = none.
 * @property evenLight 0 = one light from [lightAngle]; 1 = four equal lights from the corners, so the
 *   highlight and edge shading are the same all round.
 * @property lightDistance how far away the [evenLight] corner lights are: 0 = close, the highlight stays on the
 *   corners; 1 = far, it spreads evenly along the whole edge.
 * @property dispersion colour fringing at the edge (costs two extra samples per pixel when > 0).
 * @property shadow strength of the soft shadow just outside the glass, which lifts it off the content
 *   (a little stronger below, as if lit from above); 0 = none.
 * @property shadowRadius width of the shadow's soft edge (its penumbra): it fades out half of this past its outline.
 * @property shadowOffset how far down the shadow sits, as if lit from above.
 * @property solidColor what is drawn instead of glass in [GlassMode.Solid].
 * @property accentTint tint where a scene marks an accent (for example a selected tab);
 *   unspecified = same as [tint].
 * @property accentTintAlpha strength of [accentTint].
 * @property accentSolidColor [solidColor] for the accent; unspecified = same as [solidColor].
 */
@Immutable
public data class GlassStyle(
    val blurRadius: Dp = 10.dp,
    val refractionBand: Dp = 16.dp,
    val refractionDepth: Dp = 12.dp,
    val saturation: Float = 1.5f,
    val tint: Color = Color.White,
    val tintAlpha: Float = 0.10f,
    val rim: Float = 0.55f,
    val rimWidth: Dp = 1.2.dp,
    val lightAngle: Float = -120f,
    val dispersion: Float = 0f,
    val edge: Color = Color.Black,
    val edgeAlpha: Float = 0f,
    val edgeWidth: Dp = 0.8.dp,
    val reflection: Float = 0f,
    val evenLight: Float = 0f,
    val lightDistance: Float = 0.5f,
    val shadow: Float = 0f,
    val shadowRadius: Dp = 12.dp,
    val shadowOffset: Dp = 4.dp,
    val solidColor: Color = Color(0xF2F4F4F6),
    val accentTint: Color = Color.Unspecified,
    val accentTintAlpha: Float = 0.35f,
    val accentSolidColor: Color = Color.Unspecified,
) {
    public companion object {
        /** The default look for a light theme. */
        public val Light: GlassStyle = forClarity(0.35f, dark = false)

        /** The default look for a dark theme. */
        public val Dark: GlassStyle = forClarity(0.35f, dark = true)

        /**
         * A look on one slider, like the iOS 27 Liquid Glass setting.
         *
         * @param clarity 0 = clear (no frost and no blur pass: only a light veil of the theme's tint, the bent
         *   edge, its lit rim and the outline), 1 = fully tinted (also no blur pass).
         *
         * The veil ([TINT]) and the light border ([EDGE_LIGHT_LIGHT], [EDGE_LIGHT_DARK]) are fixed: the owner
         * tuned them by eye, and no app changes them.
         *
         * @param contrast the phone's accessibility contrast (0 = normal, 1 = high; [rememberGlassContrast]):
         *   the glass gets more tinted (more of the way from [clarity] to fully tinted) and a stronger, wider
         *   outline, like iOS with Increase Contrast or Reduce Transparency.
         * @param tint the glass colour, usually the theme's surface container (Material You / Monet), so the glass
         *   takes the wallpaper's hue and fully tinted glass is that colour, not black or white. Unspecified = a
         *   neutral near-black (dark) or white (light).
         *
         * The tint rises over the whole slider (fully opaque only at the end) and the blur with it, so every step
         * changes the look. A scene's accent (a selected tab) gets stronger with it and is solid at 1, so it never
         * looks clearer than the glass around it.
         */
        public fun forClarity(clarity: Float, dark: Boolean, contrast: Float = 0f, tint: Color = Color.Unspecified): GlassStyle {
            val k = contrast.coerceIn(0f, 1f)
            val c = (clarity.coerceIn(0f, 1f) + (1f - clarity.coerceIn(0f, 1f)) * CONTRAST_CLARITY * k).coerceIn(0f, 1f)
            val tintColor = when {
                tint.isSpecified -> tint.copy(alpha = 1f)
                dark -> Color(0xFF101012)
                else -> Color(0xFFFFFFFF)
            }
            val solid = c >= SOLID_AT
            // The first part of the slider fades in the colour boost from nothing.
            val r = (c / 0.15f).coerceAtMost(1f)
            // Even clear glass keeps a light veil of the theme's tint (whitish on light, dark on dark),
            // so it reads as glass and text on it stays legible.
            val veil = TINT
            // A thin light wrapped evenly round the shape. The outline goes with it (as tuned: its full
            // strength belongs to a border of 0.9).
            val rim = if (dark) EDGE_LIGHT_DARK else EDGE_LIGHT_LIGHT
            val edgeScale = rim / 0.9f
            // Blur rises with tint until the glass is nearly opaque, then switches off:
            // a fully tinted surface hides the content anyway, so the pass would be wasted.
            val blur = if (solid) 0.dp else lerp(0.dp, 18.dp, (c / 0.9f).coerceAtMost(1f))
            return GlassStyle(
                blurRadius = blur,
                // A wide band with a deep bend, so the glass reads a little like a pebble: rounded all the
                // way in from its edge, not just at the rim.
                refractionBand = 20.dp,
                refractionDepth = lerp(18.dp, 8.dp, c),
                // The colour boost eases off only a little, so tinted glass keeps the colours behind it.
                saturation = 1f + 0.6f * r - 0.2f * c,
                tint = tintColor,
                // From the veil to opaque over the whole slider (slow at first, so the low half stays glassy).
                tintAlpha = if (solid) 1f else (veil + (1f - veil) * c * sqrt(c)).coerceAtMost(1f),
                rim = rim,
                rimWidth = 1.5.dp,
                lightAngle = -120f,
                dispersion = 0f,
                edge = if (dark) Color.White else Color.Black,
                edgeAlpha = maxOf((if (dark) 0.24f else 0.22f) * edgeScale, CONTRAST_EDGE * k),
                edgeWidth = lerp(1.5.dp, 2.dp, k),
                reflection = lerp(0.55f, 0.15f, c),
                evenLight = 1f,
                lightDistance = 1f,
                // A faint lift off the content: barely there on white, a soft darkening on dark content.
                shadow = if (dark) 0.30f else 0.12f,
                shadowRadius = 28.dp,
                shadowOffset = 4.dp,
                solidColor = lerp(tintColor, if (dark) Color.Black else Color.White, 0.04f).copy(alpha = 0.95f),
                accentTintAlpha = if (solid) 1f else ACCENT_CLEAR + (1f - ACCENT_CLEAR) * c,
            )
        }

        /** The veil of clear glass, whitish on a light theme and dark on a dark one. */
        public const val TINT: Float = 0.50f

        /** Brightness of the light border on a light theme. */
        public const val EDGE_LIGHT_LIGHT: Float = 0.75f

        /** Brightness of the light border on a dark theme: just a hint. */
        public const val EDGE_LIGHT_DARK: Float = 0.05f

        /** At full accessibility contrast, how much of the way from the clarity setting to fully tinted. */
        public const val CONTRAST_CLARITY: Float = 0.6f

        /** From this clarity on, the glass is fully tinted (one flat colour, no blur pass). */
        public const val SOLID_AT: Float = 0.97f

        /** Strength of a scene's accent tint (a selected tab) on clear glass; it rises to 1 with the clarity. */
        public const val ACCENT_CLEAR: Float = 0.45f

        /** At full accessibility contrast, the least strength of the outline. */
        public const val CONTRAST_EDGE: Float = 0.45f

        private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
    }
}

/** Where glass surfaces get their look when none is passed explicitly. */
public val LocalGlassStyle: androidx.compose.runtime.ProvidableCompositionLocal<GlassStyle> =
    compositionLocalOf { GlassStyle.Light }

/** How much rendering work glass surfaces do. */
public enum class GlassMode {
    /** Blur, refraction, tint and lit edge. */
    Full,

    /** Refraction, tint and lit edge without the blur pass. */
    NoBlur,

    /** A plain tinted shape: no offscreen pass at all. Used for battery saver and heat. */
    Solid,
}

/** The mode glass surfaces use when none is passed explicitly. */
public val LocalGlassMode: androidx.compose.runtime.ProvidableCompositionLocal<GlassMode> =
    compositionLocalOf { GlassMode.Full }
