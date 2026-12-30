package com.example.ui.theme

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Display
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.example.R
import com.example.ui.components.AmbientEffectIntensity
import com.example.ui.components.AmbientScreenEffect
import java.io.DataInputStream
import kotlin.math.abs

enum class AppIconOption(
    val id: String,
    val label: String,
    val aliasClassName: String
) {
    CLASSIC("classic", "Classic", "com.example.LauncherClassic"),
    MIDNIGHT("midnight", "Midnight", "com.example.LauncherMidnight"),
    ROYAL_GOLD("royal_gold", "Gold", "com.example.LauncherRoyalGold"),
    MINIMAL_MONO("minimal_mono", "Mono", "com.example.LauncherMinimalMono"),
    KASHMIR_BLOSSOM("kashmir_blossom", "Blossom", "com.example.LauncherKashmirBlossom"),
    EMERALD_PRISM("emerald_prism", "Prism", "com.example.LauncherEmeraldPrism"),
    OBSIDIAN_GOLD("obsidian_gold", "Obsidian", "com.example.LauncherObsidianGold"),
    LIQUID_GLASS("liquid_glass", "Liquid Glass", "com.example.LauncherLiquidGlass");

    companion object {
        fun fromId(id: String?): AppIconOption =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class AppFontFamilyOption(val id: String, val label: String) {
    MODERN("modern", "Modern"),
    EDITORIAL("editorial", "Serif"),
    SOFT_ROUND("soft", "Rounded"),
    LEDGER_MONO("mono", "Mono"),
    PLAYFAIR_EDITORIAL("playfair", "Editorial"),
    GEOMETRIC_GROTESK("geometric", "Geometric"),
    ORGANIC_FRAUNCES("organic", "Organic"),
    DOT_MATRIX("dot", "Dot Matrix");

    fun toFontFamily(): FontFamily = when (this) {
        MODERN -> FontFamily.SansSerif
        EDITORIAL -> FontFamily.Serif
        SOFT_ROUND -> SOFT_ROUND_FONT_FAMILY
        LEDGER_MONO -> FontFamily.Monospace
        PLAYFAIR_EDITORIAL -> PLAYFAIR_FONT_FAMILY
        GEOMETRIC_GROTESK -> SPACE_GROTESK_FONT_FAMILY
        ORGANIC_FRAUNCES -> FRAUNCES_FONT_FAMILY
        DOT_MATRIX -> DOTO_FONT_FAMILY
    }

    companion object {
        private val SOFT_ROUND_FONT_FAMILY = FontFamily(
            Typeface.create("sans-serif-medium", Typeface.NORMAL)
        )

        @Volatile
        private var variableFontSupportMap: Map<Int, Boolean> = emptyMap()

        @Volatile
        private var playfairFontFamily: FontFamily = FontFamily(
            Font(R.font.playfair_display, FontWeight.Normal)
        )

        @Volatile
        private var spaceGroteskFontFamily: FontFamily = FontFamily(
            Font(R.font.space_grotesk, FontWeight.Normal)
        )

        @Volatile
        private var frauncesFontFamily: FontFamily = FontFamily(
            Font(R.font.fraunces, FontWeight.Normal)
        )

        @Volatile
        private var dotoFontFamily: FontFamily = FontFamily.Monospace

        private val PLAYFAIR_FONT_FAMILY: FontFamily
            get() = playfairFontFamily
        private val SPACE_GROTESK_FONT_FAMILY: FontFamily
            get() = spaceGroteskFontFamily
        private val FRAUNCES_FONT_FAMILY: FontFamily
            get() = frauncesFontFamily
        private val DOTO_FONT_FAMILY: FontFamily
            get() = dotoFontFamily

        internal fun initBundledFontFamilies(context: Context) {
            val map = hashMapOf<Int, Boolean>()
            map[R.font.playfair_display] = hasVariableWeightAxis(context, R.font.playfair_display)
            map[R.font.space_grotesk] = hasVariableWeightAxis(context, R.font.space_grotesk)
            map[R.font.fraunces] = hasVariableWeightAxis(context, R.font.fraunces)
            val dotoResId = context.applicationContext.resources.getIdentifier("doto", "font", context.packageName)
            if (dotoResId != 0) {
                map[dotoResId] = hasVariableWeightAxis(context, dotoResId)
            }
            variableFontSupportMap = map

            playfairFontFamily = buildWeightedFontFamily(R.font.playfair_display)
            spaceGroteskFontFamily = buildWeightedFontFamily(R.font.space_grotesk)
            frauncesFontFamily = buildWeightedFontFamily(R.font.fraunces)
            dotoFontFamily = if (dotoResId != 0) {
                buildWeightedFontFamily(dotoResId)
            } else {
                FontFamily.Monospace
            }
        }

        private fun hasVariableWeightAxis(context: Context, resId: Int): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            return try {
                context.applicationContext.resources.openRawResource(resId).use { raw ->
                    val input = DataInputStream(raw)
                    val header = ByteArray(12)
                    if (input.read(header) < 12) return false
                    val numTables = ((header[4].toInt() and 0xFF) shl 8) or (header[5].toInt() and 0xFF)
                    val entry = ByteArray(16)
                    for (i in 0 until numTables.coerceAtMost(64)) {
                        if (input.read(entry) < 16) break
                        if (
                            entry[0] == 'f'.code.toByte() &&
                            entry[1] == 'v'.code.toByte() &&
                            entry[2] == 'a'.code.toByte() &&
                            entry[3] == 'r'.code.toByte()
                        ) {
                            return true
                        }
                    }
                    false
                }
            } catch (_: Exception) {
                false
            }
        }

        @OptIn(ExperimentalTextApi::class)
        private fun buildWeightedFontFamily(resId: Int): FontFamily {
            val isVariable = variableFontSupportMap[resId] == true
            return if (isVariable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                FontFamily(
                    Font(
                        resId = resId,
                        weight = FontWeight.Normal,
                        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Normal.weight))
                    ),
                    Font(
                        resId = resId,
                        weight = FontWeight.Medium,
                        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Medium.weight))
                    ),
                    Font(
                        resId = resId,
                        weight = FontWeight.SemiBold,
                        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.SemiBold.weight))
                    ),
                    Font(
                        resId = resId,
                        weight = FontWeight.Bold,
                        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Bold.weight))
                    ),
                    Font(
                        resId = resId,
                        weight = FontWeight.ExtraBold,
                        variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.ExtraBold.weight))
                    )
                )
            } else {
                // Static single-weight (Regular 400) TTF fallback: keep only FontWeight.Normal
                // mapped so Android synthesizes crisp bold weight contrast for SemiBold/Bold/ExtraBold
                // headings, rupee totals, and Font Visibility: Crisp / Max instead of suppressing faux bold.
                FontFamily(Font(resId, FontWeight.Normal))
            }
        }

        fun fromId(id: String?): AppFontFamilyOption =
            entries.firstOrNull { it.id == id } ?: MODERN
    }
}

enum class CornerRoundnessPreset(
    val id: String,
    val label: String,
    val cardDp: Float,
    val mediumDp: Float,
    val smallDp: Float
) {
    EXPRESSIVE("expressive", "Expressive", 28f, 20f, 14f),
    SOFT("soft", "Soft", 20f, 14f, 10f),
    CRISP("crisp", "Crisp", 12f, 8f, 6f);

    companion object {
        fun fromId(id: String?): CornerRoundnessPreset =
            entries.firstOrNull { it.id == id } ?: EXPRESSIVE
    }
}

enum class MotionStyle(
    val id: String,
    val label: String,
    val dampingRatio: Float,
    val stiffnessMultiplier: Float
) {
    EXPRESSIVE("expressive", "Expressive", 0.78f, 1.0f),
    SNAPPY("snappy", "Snappy", 0.94f, 1.45f),
    GENTLE("gentle", "Gentle", 0.96f, 0.75f);

    companion object {
        fun fromId(id: String?): MotionStyle =
            entries.firstOrNull { it.id == id } ?: EXPRESSIVE
    }
}

enum class TabTransitionStyle(val id: String, val label: String) {
    DEPTH_GLIDE("depth_glide", "Depth Glide"),
    CLEAN_SLIDE("clean_slide", "Clean Slide"),
    ZOOM_FADE("zoom_fade", "Zoom Fade");

    companion object {
        fun fromId(id: String?): TabTransitionStyle =
            entries.firstOrNull { it.id == id } ?: DEPTH_GLIDE
    }
}

enum class NavIndicatorStyle(val id: String, val label: String) {
    PILL("pill", "Pill"),
    DOT("dot", "Dot"),
    NONE("none", "None");

    companion object {
        fun fromId(id: String?): NavIndicatorStyle =
            entries.firstOrNull { it.id == id } ?: PILL
    }
}

enum class CardShadowLevel(val id: String, val label: String) {
    FLAT("flat", "Flat"),
    SOFT("soft", "Soft"),
    STRONG("strong", "Strong");

    companion object {
        fun fromId(id: String?): CardShadowLevel =
            entries.firstOrNull { it.id == id } ?: SOFT
    }
}

enum class UiDensity(val id: String, val label: String, val scale: Float) {
    COMPACT("compact", "Compact", 0.8f),
    COMFORTABLE("comfortable", "Comfortable", 1.0f);

    companion object {
        fun fromId(id: String?): UiDensity =
            entries.firstOrNull { it.id == id } ?: COMFORTABLE
    }
}

enum class InputFieldStyleOption(val id: String, val label: String) {
    AUTO("auto", "Auto"),
    OUTLINED("outlined", "Outlined"),
    FILLED("filled", "Filled"),
    UNDERLINED("underlined", "Underlined");

    companion object {
        fun fromId(id: String?): InputFieldStyleOption =
            entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class NumberGrouping(val id: String, val label: String) {
    INDIAN("indian", "Indian"),
    INTERNATIONAL("international", "International");

    companion object {
        fun fromId(id: String?): NumberGrouping =
            entries.firstOrNull { it.id == id } ?: INDIAN
    }
}

enum class DateDisplayFormat(val id: String, val label: String, val pattern: String) {
    DD_MM_YYYY("dd_mm_yyyy", "DD/MM/YYYY", "dd/MM/yyyy"),
    DD_MMM_YYYY("dd_mmm_yyyy", "DD MMM YYYY", "dd MMM yyyy"),
    MM_DD_YYYY("mm_dd_yyyy", "MM/DD/YYYY", "MM/dd/yyyy");

    companion object {
        fun fromId(id: String?): DateDisplayFormat =
            entries.firstOrNull { it.id == id } ?: DD_MM_YYYY
    }
}

enum class AppearanceProfileId(val id: String, val label: String) {
    MORNING_DEW("morning_dew", "Morning Dew"),
    FIELD_SUNLIGHT("field_sunlight", "Field Sunlight"),
    NIGHT_STUDIO("night_studio", "Night Studio"),
    CUSTOM("custom", "My Custom Look");

    companion object {
        fun fromId(id: String?): AppearanceProfileId? =
            entries.firstOrNull { it.id == id }
    }
}

data class SavedCustomAppearanceProfile(
    val themeModeName: String = "SYSTEM",
    val pureBlackEnabled: Boolean = false,
    val materialLookEnabled: Boolean = true,
    val liquidGlassEnabled: Boolean = false,
    val selectedPaletteId: String? = null,
    val fontFamilyId: String = AppFontFamilyOption.MODERN.id,
    val fontScale: Float = 1.0f,
    val fontVisibilityId: String = FontVisibilityLevel.NORMAL.id,
    val customTextColorArgb: Int = 0,
    val cornerPresetId: String = CornerRoundnessPreset.EXPRESSIVE.id,
    val customCornerDp: Float? = null,
    val standardMaterialShapes: Boolean = false,
    val motionStyleId: String = MotionStyle.EXPRESSIVE.id,
    val animationSpeed: Float = 1.0f,
    val animationsEnabled: Boolean = true
)

enum class FontVisibilityLevel(val id: String, val label: String) {
    NORMAL("normal", "Normal"),
    CRISP("crisp", "Crisp"),
    HIGH_CONTRAST("high_contrast", "Max");

    companion object {
        fun fromId(id: String?): FontVisibilityLevel =
            entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

enum class HapticStrength(
    val id: String,
    val label: String,
    val scaleMultiplier: Float
) {
    SUBTLE("subtle", "Subtle", 0.55f),
    CRISP("crisp", "Crisp", 1.0f),
    RICH("rich", "Rich", 1.38f);

    companion object {
        fun fromId(id: String?): HapticStrength =
            entries.firstOrNull { it.id == id } ?: CRISP
    }
}

enum class ReceiptTemplateStyle(
    val id: String,
    val label: String,
    val subtitle: String
) {
    CLASSIC("classic", "Classic", "Traditional cream & forest green ledger"),
    EXECUTIVE_EMERALD("executive_emerald", "Executive Emerald", "Modern emerald gradient with gold bar"),
    MINIMAL_STUDIO("minimal_studio", "Minimal Studio", "Clean white canvas with bold total"),
    ROYAL_HERITAGE("royal_heritage", "Royal Heritage", "Ivory parchment with double border & seal");

    companion object {
        fun fromId(id: String?): ReceiptTemplateStyle =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class RefreshRateMode(
    val id: String,
    val label: String,
    val targetHz: Float
) {
    AUTO("auto", "Auto", 0f),
    HZ_60("60", "60Hz", 60f),
    HZ_90("90", "90Hz", 90f),
    HZ_120("120", "120Hz", 120f);

    companion object {
        fun fromId(id: String?): RefreshRateMode =
            entries.firstOrNull { it.id == id } ?: HZ_120
    }
}

enum class HeaderStyle(val id: String, val label: String) {
    SPLIT_ISLAND("split_island", "Split Island"),
    FLOATING_PILL("floating_pill", "Floating Pill");

    companion object {
        fun fromId(id: String?): HeaderStyle =
            entries.firstOrNull { it.id == id } ?: SPLIT_ISLAND
    }
}

enum class NavBarStyle(val id: String, val label: String) {
    CLASSIC_PILL("classic_pill", "Classic Pill"),
    EXPRESSIVE_EXPAND("expressive_expand", "Expressive"),
    LIQUID_MORPH("liquid_morph", "Liquid Morph"),
    MENISCUS("meniscus", "Droplet"),
    PRISM_GLASS("prism_glass", "Prism Glass");

    companion object {
        fun fromId(id: String?): NavBarStyle =
            entries.firstOrNull { it.id == id } ?: CLASSIC_PILL
    }
}

enum class TypingAnimationStyle(val id: String, val label: String) {
    CRISP_POP("crisp_pop", "Crisp"),
    SMOKE_PUFF("smoke_puff", "Smoke"),
    OFF("off", "Off");

    companion object {
        fun fromId(id: String?): TypingAnimationStyle =
            entries.firstOrNull { it.id == id } ?: SMOKE_PUFF
    }
}

/**
 * Persisted display, typography, launcher icon, haptic, and startup preferences
 * for the Appearance studio.
 */
object DisplayPreferences {
    private const val PREFS_NAME = "display_preferences"
    private const val KEY_DEFAULT_OPEN_TAB = "default_open_tab"
    private const val KEY_HIGH_REFRESH_RATE = "high_refresh_rate_enabled"
    private const val KEY_REFRESH_RATE_MODE = "refresh_rate_mode"
    private const val KEY_SELECTED_APP_ICON = "selected_app_icon_id"
    private const val KEY_FONT_FAMILY = "selected_font_family_id"
    private const val KEY_FONT_SCALE = "font_scale_multiplier"
    private const val KEY_FONT_VISIBILITY = "font_visibility_level_id"
    private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
    private const val KEY_HAPTIC_STRENGTH = "haptic_strength"
    private const val KEY_TACTILE_CLICK_SOUND_ENABLED = "tactile_click_sound_enabled"
    private const val KEY_CORNER_PRESET = "corner_roundness_preset"
    private const val KEY_CUSTOM_CORNER_DP = "custom_corner_dp"
    private const val KEY_STANDARD_MATERIAL_SHAPES = "standard_material_shapes"
    private const val KEY_MOTION_STYLE = "motion_style"
    private const val KEY_TAB_TRANSITION_STYLE = "tab_transition_style"
    private const val KEY_ANIMATION_SPEED = "animation_speed"
    private const val KEY_ANIMATIONS_ENABLED = "animations_enabled"
    private const val KEY_PAGE_ANIMATIONS_ENABLED = "page_animations_enabled"
    private const val KEY_POPUP_ANIMATIONS_ENABLED = "popup_animations_enabled"
    private const val KEY_DIALOG_ANIMATIONS_ENABLED = "dialog_animations_enabled"
    private const val KEY_KEYSTROKE_PULSE_ENABLED = "keystroke_pulse_enabled"
    private const val KEY_TYPING_ANIMATION_STYLE = "typing_animation_style"
    private const val KEY_FIELD_LIQUID_CUTOUT = "field_liquid_cutout_enabled"
    private const val KEY_BORDER_BEAM = "border_beam_enabled"
    private const val KEY_KRAFT_EFFECTS = "kraft_effects_enabled"
    private const val KEY_RUBBER_TEXT = "rubber_text_enabled"
    private const val KEY_SHARED_ELEMENT_CARD_MORPH = "shared_element_card_morph_enabled"
    private const val KEY_PAYMENT_BAR_ANIMATION = "payment_bar_animation_enabled"
    private const val KEY_SCROLL_CARD_ANIMATION = "scroll_card_animation_enabled"
    private const val KEY_COMPLETION_BURST_ANIMATION = "completion_burst_animation_enabled"
    private const val KEY_SQUISHY_CARD_OVERSCROLL = "squishy_card_overscroll_enabled"
    private const val KEY_PROGRESSIVE_EDGE_BLUR = "progressive_edge_blur_enabled"
    private const val KEY_CUSTOM_ACCENT_ARGB = "custom_accent_argb"
    private const val KEY_NAV_SHOW_LABELS = "nav_show_labels"
    private const val KEY_NAV_INDICATOR_STYLE = "nav_indicator_style"
    private const val KEY_HEADER_STYLE = "header_style"
    private const val KEY_NAV_BAR_STYLE = "nav_bar_style"
    private const val KEY_CARD_SHADOW_LEVEL = "card_shadow_level"
    private const val KEY_CARD_BORDER_ENABLED = "card_border_enabled"
    private const val KEY_DENSITY_LEVEL = "density_level"
    private const val KEY_INPUT_FIELD_STYLE = "input_field_style"
    private const val KEY_SECTION_ACCENT_ENABLED = "section_accent_enabled"
    private const val KEY_NUMBER_GROUPING = "number_grouping"
    private const val KEY_DATE_DISPLAY_FORMAT = "date_display_format"
    private const val KEY_DIALOG_SCRIM_ALPHA = "dialog_scrim_alpha"
    private const val KEY_CUSTOM_TEXT_COLOR_ARGB = "custom_text_color_argb"
    private const val KEY_RECEIPT_TEMPLATE_STYLE = "receipt_template_style"
    private const val KEY_AMBIENT_SCREEN_EFFECT = "ambient_screen_effect"
    private const val KEY_AMBIENT_EFFECT_INTENSITY = "ambient_effect_intensity"
    private const val KEY_ACTIVE_PROFILE_ID = "active_appearance_profile_id"
    private const val KEY_ACTIVE_LOOK_ID = "active_look_id"
    private const val KEY_HAS_SAVED_CUSTOM_PROFILE = "has_saved_custom_profile"
    private const val KEY_CP_THEME_MODE = "cp_theme_mode"
    private const val KEY_CP_PURE_BLACK = "cp_pure_black"
    private const val KEY_CP_MATERIAL_LOOK = "cp_material_look"
    private const val KEY_CP_LIQUID_GLASS = "cp_liquid_glass"
    private const val KEY_CP_PALETTE_ID = "cp_palette_id"
    private const val KEY_CP_FONT_FAMILY = "cp_font_family"
    private const val KEY_CP_FONT_SCALE = "cp_font_scale"
    private const val KEY_CP_FONT_VISIBILITY = "cp_font_visibility"
    private const val KEY_CP_TEXT_COLOR = "cp_text_color"
    private const val KEY_CP_CORNER_PRESET = "cp_corner_preset"
    private const val KEY_CP_CUSTOM_CORNER_DP = "cp_custom_corner_dp"
    private const val KEY_CP_STANDARD_SHAPES = "cp_standard_shapes"
    private const val KEY_CP_MOTION_STYLE = "cp_motion_style"
    private const val KEY_CP_ANIMATION_SPEED = "cp_animation_speed"
    private const val KEY_CP_ANIMATIONS_ENABLED = "cp_animations_enabled"

    const val MIN_FONT_SCALE = 0.85f
    const val MAX_FONT_SCALE = 1.25f
    const val MIN_CORNER_DP = 8f
    const val MAX_CORNER_DP = 32f
    const val MIN_ANIMATION_SPEED = 0.5f
    const val MAX_ANIMATION_SPEED = 2.0f
    const val MIN_DIALOG_SCRIM_ALPHA = 0.2f
    const val MAX_DIALOG_SCRIM_ALPHA = 0.8f
    const val DIALOG_SCRIM_STEP = 0.05f
    // Matches Android's default WindowManager.LayoutParams.dimAmount used by MorphDialog's Dialog window.
    const val DEFAULT_DIALOG_SCRIM_ALPHA = 0.6f

    val DEFAULT_OPEN_TABS = listOf(
        "Local Plants",
        "Imported",
        "Rootstocks",
        "Site Visit",
        "Pruning",
        "Garden Planning",
        "Dashboard"
    )

    private const val REFRESH_RATE_SETTLE_GRACE_MS = 300L

    private var initialized = false

    @Volatile
    private var lastManualRefreshToggleAtMs: Long = 0L

    var defaultOpenTab by mutableStateOf("Local Plants")
        private set

    var highRefreshRateEnabled by mutableStateOf(true)
        private set

    var refreshRateMode by mutableStateOf(RefreshRateMode.HZ_120)
        private set

    var activeRefreshRateHz by mutableStateOf(60f)
        private set

    var maxSupportedRefreshRateHz by mutableStateOf(120f)
        private set

    var selectedAppIconId by mutableStateOf(AppIconOption.CLASSIC.id)
        private set

    var selectedFontFamily by mutableStateOf(AppFontFamilyOption.MODERN)
        private set

    var fontScaleMultiplier by mutableFloatStateOf(1.0f)
        private set

    var fontVisibilityLevel by mutableStateOf(FontVisibilityLevel.NORMAL)
        private set

    var hapticsEnabled by mutableStateOf(true)
        private set

    var hapticStrength by mutableStateOf(HapticStrength.CRISP)
        private set

    var tactileClickSoundEnabled by mutableStateOf(false)
        private set

    var cornerRoundnessPreset by mutableStateOf(CornerRoundnessPreset.EXPRESSIVE)
        private set

    var customCornerDp by mutableStateOf<Float?>(null)
        private set

    var standardMaterialShapes by mutableStateOf(false)
        private set

    var motionStyle by mutableStateOf(MotionStyle.EXPRESSIVE)
        private set

    var tabTransitionStyle by mutableStateOf(TabTransitionStyle.DEPTH_GLIDE)
        private set

    var animationSpeed by mutableFloatStateOf(1.0f)
        private set

    var animationsEnabled by mutableStateOf(true)
        private set

    var pageAnimationsEnabled by mutableStateOf(true)
        private set

    var popupAnimationsEnabled by mutableStateOf(true)
        private set

    var dialogAnimationsEnabled by mutableStateOf(true)
        private set

    var keystrokePulseEnabled by mutableStateOf(true)
        private set

    var typingAnimationStyle by mutableStateOf(TypingAnimationStyle.SMOKE_PUFF)
        private set

    var fieldLiquidCutoutEnabled by mutableStateOf(true)
        private set

    var borderBeamEnabled by mutableStateOf(true)
        private set

    var kraftEffectsEnabled by mutableStateOf(true)
        private set

    var rubberTextEnabled by mutableStateOf(true)
        private set

    var sharedElementCardMorphEnabled by mutableStateOf(true)
        private set

    var paymentBarAnimationEnabled by mutableStateOf(true)
        private set

    var scrollCardAnimationEnabled by mutableStateOf(true)
        private set

    var completionBurstAnimationEnabled by mutableStateOf(true)
        private set

    var squishyCardOverscrollEnabled by mutableStateOf(true)
        private set

    var progressiveEdgeBlurEnabled by mutableStateOf(true)
        private set

    var customAccentArgb by mutableStateOf(0)
        private set

    // Default true to match current AgriBottomNav.kt behavior (tab labels are currently shown).
    var navShowLabels by mutableStateOf(true)
        private set

    var navIndicatorStyle by mutableStateOf(NavIndicatorStyle.PILL)
        private set

    var headerStyle by mutableStateOf(HeaderStyle.SPLIT_ISLAND)
        private set

    var navBarStyle by mutableStateOf(NavBarStyle.CLASSIC_PILL)
        private set

    var cardShadowLevel by mutableStateOf(CardShadowLevel.SOFT)
        private set

    var cardBorderEnabled by mutableStateOf(true)
        private set

    var densityLevel by mutableStateOf(UiDensity.COMFORTABLE)
        private set

    var inputFieldStyle by mutableStateOf(InputFieldStyleOption.AUTO)
        private set

    var sectionAccentEnabled by mutableStateOf(true)
        private set

    var numberGrouping by mutableStateOf(NumberGrouping.INDIAN)
        private set

    var dateDisplayFormat by mutableStateOf(DateDisplayFormat.DD_MM_YYYY)
        private set

    // Default 0.6f matches Android platform Dialog dimAmount (MorphDialog uses Dialog without custom dimAmount).
    var dialogScrimAlpha by mutableFloatStateOf(DEFAULT_DIALOG_SCRIM_ALPHA)
        private set

    var customTextColorArgb by mutableStateOf(0)
        private set

    var receiptTemplateStyle by mutableStateOf(ReceiptTemplateStyle.CLASSIC)
        private set

    var ambientScreenEffect by mutableStateOf(AmbientScreenEffect.NONE)
        private set

    var ambientEffectIntensity by mutableStateOf(AmbientEffectIntensity.BALANCED)
        private set

    var activeAppearanceProfileId by mutableStateOf<String?>(null)
        private set

    var activeLookId by mutableStateOf<String?>(null)
        private set

    var hasSavedCustomProfile by mutableStateOf(false)
        private set

    var savedCustomProfile by mutableStateOf<SavedCustomAppearanceProfile?>(null)
        private set

    fun effectiveCardCornerDp(): Float = when {
        standardMaterialShapes -> 12f
        else -> (customCornerDp ?: cornerRoundnessPreset.cardDp).coerceIn(MIN_CORNER_DP, MAX_CORNER_DP)
    }

    fun effectiveMediumCornerDp(): Float = when {
        standardMaterialShapes -> 10f
        else -> customCornerDp?.let { (it * 0.72f).coerceIn(6f, 24f) } ?: cornerRoundnessPreset.mediumDp
    }

    fun effectiveSmallCornerDp(): Float = when {
        standardMaterialShapes -> 8f
        else -> customCornerDp?.let { (it * 0.5f).coerceIn(4f, 18f) } ?: cornerRoundnessPreset.smallDp
    }

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        AppFontFamilyOption.initBundledFontFamilies(context)
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedTab = prefs.getString(KEY_DEFAULT_OPEN_TAB, "Local Plants") ?: "Local Plants"
        defaultOpenTab = if (savedTab in DEFAULT_OPEN_TABS) savedTab else "Local Plants"
        highRefreshRateEnabled = prefs.getBoolean(KEY_HIGH_REFRESH_RATE, true)
        val savedRefreshMode = prefs.getString(KEY_REFRESH_RATE_MODE, null)
        refreshRateMode = if (savedRefreshMode != null) {
            RefreshRateMode.fromId(savedRefreshMode)
        } else {
            if (highRefreshRateEnabled) RefreshRateMode.HZ_120 else RefreshRateMode.HZ_60
        }
        highRefreshRateEnabled = refreshRateMode != RefreshRateMode.HZ_60
        selectedAppIconId = AppIconOption.fromId(prefs.getString(KEY_SELECTED_APP_ICON, AppIconOption.CLASSIC.id)).id
        selectedFontFamily = AppFontFamilyOption.fromId(prefs.getString(KEY_FONT_FAMILY, AppFontFamilyOption.MODERN.id))
        fontScaleMultiplier = prefs.getFloat(KEY_FONT_SCALE, 1.0f).coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        fontVisibilityLevel = FontVisibilityLevel.fromId(prefs.getString(KEY_FONT_VISIBILITY, FontVisibilityLevel.NORMAL.id))
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS_ENABLED, true)
        hapticStrength = HapticStrength.fromId(prefs.getString(KEY_HAPTIC_STRENGTH, HapticStrength.CRISP.id))
        tactileClickSoundEnabled = prefs.getBoolean(KEY_TACTILE_CLICK_SOUND_ENABLED, false)
        cornerRoundnessPreset = CornerRoundnessPreset.fromId(
            prefs.getString(KEY_CORNER_PRESET, CornerRoundnessPreset.EXPRESSIVE.id)
        )
        customCornerDp = if (prefs.contains(KEY_CUSTOM_CORNER_DP)) {
            prefs.getFloat(KEY_CUSTOM_CORNER_DP, CornerRoundnessPreset.EXPRESSIVE.cardDp)
                .coerceIn(MIN_CORNER_DP, MAX_CORNER_DP)
        } else {
            null
        }
        standardMaterialShapes = prefs.getBoolean(KEY_STANDARD_MATERIAL_SHAPES, false)
        motionStyle = MotionStyle.fromId(prefs.getString(KEY_MOTION_STYLE, MotionStyle.EXPRESSIVE.id))
        tabTransitionStyle = TabTransitionStyle.fromId(
            prefs.getString(KEY_TAB_TRANSITION_STYLE, TabTransitionStyle.DEPTH_GLIDE.id)
        )
        animationSpeed = prefs.getFloat(KEY_ANIMATION_SPEED, 1.0f).coerceIn(MIN_ANIMATION_SPEED, MAX_ANIMATION_SPEED)
        animationsEnabled = prefs.getBoolean(KEY_ANIMATIONS_ENABLED, true)
        pageAnimationsEnabled = prefs.getBoolean(KEY_PAGE_ANIMATIONS_ENABLED, true)
        popupAnimationsEnabled = prefs.getBoolean(KEY_POPUP_ANIMATIONS_ENABLED, true)
        dialogAnimationsEnabled = prefs.getBoolean(KEY_DIALOG_ANIMATIONS_ENABLED, true)
        keystrokePulseEnabled = prefs.getBoolean(KEY_KEYSTROKE_PULSE_ENABLED, true)
        typingAnimationStyle = TypingAnimationStyle.fromId(
            prefs.getString(KEY_TYPING_ANIMATION_STYLE, TypingAnimationStyle.SMOKE_PUFF.id)
        )
        fieldLiquidCutoutEnabled = prefs.getBoolean(KEY_FIELD_LIQUID_CUTOUT, true)
        borderBeamEnabled = prefs.getBoolean(KEY_BORDER_BEAM, true)
        kraftEffectsEnabled = prefs.getBoolean(KEY_KRAFT_EFFECTS, true)
        rubberTextEnabled = prefs.getBoolean(KEY_RUBBER_TEXT, true)
        sharedElementCardMorphEnabled = prefs.getBoolean(KEY_SHARED_ELEMENT_CARD_MORPH, true)
        paymentBarAnimationEnabled = prefs.getBoolean(KEY_PAYMENT_BAR_ANIMATION, true)
        scrollCardAnimationEnabled = prefs.getBoolean(KEY_SCROLL_CARD_ANIMATION, true)
        completionBurstAnimationEnabled = prefs.getBoolean(KEY_COMPLETION_BURST_ANIMATION, true)
        squishyCardOverscrollEnabled = prefs.getBoolean(KEY_SQUISHY_CARD_OVERSCROLL, true)
        progressiveEdgeBlurEnabled = prefs.getBoolean(KEY_PROGRESSIVE_EDGE_BLUR, true)
        customAccentArgb = prefs.getInt(KEY_CUSTOM_ACCENT_ARGB, 0)
        navShowLabels = prefs.getBoolean(KEY_NAV_SHOW_LABELS, true)
        navIndicatorStyle = NavIndicatorStyle.fromId(
            prefs.getString(KEY_NAV_INDICATOR_STYLE, NavIndicatorStyle.PILL.id)
        )
        headerStyle = HeaderStyle.fromId(
            prefs.getString(KEY_HEADER_STYLE, HeaderStyle.SPLIT_ISLAND.id)
        )
        navBarStyle = NavBarStyle.fromId(
            prefs.getString(KEY_NAV_BAR_STYLE, NavBarStyle.CLASSIC_PILL.id)
        )
        cardShadowLevel = CardShadowLevel.fromId(
            prefs.getString(KEY_CARD_SHADOW_LEVEL, CardShadowLevel.SOFT.id)
        )
        cardBorderEnabled = prefs.getBoolean(KEY_CARD_BORDER_ENABLED, true)
        densityLevel = UiDensity.fromId(
            prefs.getString(KEY_DENSITY_LEVEL, UiDensity.COMFORTABLE.id)
        )
        inputFieldStyle = InputFieldStyleOption.fromId(
            prefs.getString(KEY_INPUT_FIELD_STYLE, InputFieldStyleOption.AUTO.id)
        )
        sectionAccentEnabled = prefs.getBoolean(KEY_SECTION_ACCENT_ENABLED, true)
        numberGrouping = NumberGrouping.fromId(
            prefs.getString(KEY_NUMBER_GROUPING, NumberGrouping.INDIAN.id)
        )
        dateDisplayFormat = DateDisplayFormat.fromId(
            prefs.getString(KEY_DATE_DISPLAY_FORMAT, DateDisplayFormat.DD_MM_YYYY.id)
        )
        dialogScrimAlpha = prefs.getFloat(KEY_DIALOG_SCRIM_ALPHA, DEFAULT_DIALOG_SCRIM_ALPHA)
            .coerceIn(MIN_DIALOG_SCRIM_ALPHA, MAX_DIALOG_SCRIM_ALPHA)
        customTextColorArgb = prefs.getInt(KEY_CUSTOM_TEXT_COLOR_ARGB, 0)
        receiptTemplateStyle = ReceiptTemplateStyle.fromId(
            prefs.getString(KEY_RECEIPT_TEMPLATE_STYLE, ReceiptTemplateStyle.CLASSIC.id)
        )
        ambientScreenEffect = AmbientScreenEffect.fromName(
            prefs.getString(KEY_AMBIENT_SCREEN_EFFECT, AmbientScreenEffect.NONE.name)
        )
        ambientEffectIntensity = AmbientEffectIntensity.fromName(
            prefs.getString(KEY_AMBIENT_EFFECT_INTENSITY, AmbientEffectIntensity.BALANCED.name)
        )
        val rawProfileId = prefs.getString(KEY_ACTIVE_PROFILE_ID, null)
        val rawLookId = prefs.getString(KEY_ACTIVE_LOOK_ID, null)
        val legacyLookIds = setOf("morning_dew", "field_sunlight", "night_studio")
        if (rawProfileId in legacyLookIds) {
            activeLookId = rawProfileId
            activeAppearanceProfileId = null
            prefs.edit()
                .putString(KEY_ACTIVE_LOOK_ID, rawProfileId)
                .remove(KEY_ACTIVE_PROFILE_ID)
                .apply()
        } else {
            activeAppearanceProfileId = rawProfileId
            activeLookId = rawLookId
        }
        hasSavedCustomProfile = prefs.getBoolean(KEY_HAS_SAVED_CUSTOM_PROFILE, false)
        savedCustomProfile = if (hasSavedCustomProfile) {
            SavedCustomAppearanceProfile(
                themeModeName = prefs.getString(KEY_CP_THEME_MODE, "SYSTEM") ?: "SYSTEM",
                pureBlackEnabled = prefs.getBoolean(KEY_CP_PURE_BLACK, false),
                materialLookEnabled = prefs.getBoolean(KEY_CP_MATERIAL_LOOK, true),
                liquidGlassEnabled = prefs.getBoolean(KEY_CP_LIQUID_GLASS, false),
                selectedPaletteId = prefs.getString(KEY_CP_PALETTE_ID, null),
                fontFamilyId = prefs.getString(KEY_CP_FONT_FAMILY, AppFontFamilyOption.MODERN.id)
                    ?: AppFontFamilyOption.MODERN.id,
                fontScale = prefs.getFloat(KEY_CP_FONT_SCALE, 1.0f).coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE),
                fontVisibilityId = prefs.getString(KEY_CP_FONT_VISIBILITY, FontVisibilityLevel.NORMAL.id)
                    ?: FontVisibilityLevel.NORMAL.id,
                customTextColorArgb = prefs.getInt(KEY_CP_TEXT_COLOR, 0),
                cornerPresetId = prefs.getString(KEY_CP_CORNER_PRESET, CornerRoundnessPreset.EXPRESSIVE.id)
                    ?: CornerRoundnessPreset.EXPRESSIVE.id,
                customCornerDp = if (prefs.contains(KEY_CP_CUSTOM_CORNER_DP)) {
                    prefs.getFloat(KEY_CP_CUSTOM_CORNER_DP, CornerRoundnessPreset.EXPRESSIVE.cardDp)
                        .coerceIn(MIN_CORNER_DP, MAX_CORNER_DP)
                } else {
                    null
                },
                standardMaterialShapes = prefs.getBoolean(KEY_CP_STANDARD_SHAPES, false),
                motionStyleId = prefs.getString(KEY_CP_MOTION_STYLE, MotionStyle.EXPRESSIVE.id)
                    ?: MotionStyle.EXPRESSIVE.id,
                animationSpeed = prefs.getFloat(KEY_CP_ANIMATION_SPEED, 1.0f)
                    .coerceIn(MIN_ANIMATION_SPEED, MAX_ANIMATION_SPEED),
                animationsEnabled = prefs.getBoolean(KEY_CP_ANIMATIONS_ENABLED, true)
            )
        } else {
            null
        }
    }

    fun setDefaultOpenTab(context: Context, tab: String) {
        val valid = if (tab in DEFAULT_OPEN_TABS) tab else "Local Plants"
        defaultOpenTab = valid
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DEFAULT_OPEN_TAB, valid)
            .apply()
    }

    fun setHighRefreshRateEnabled(context: Context, enabled: Boolean, activity: Activity? = null) {
        setRefreshRateMode(
            context = context,
            mode = if (enabled) RefreshRateMode.HZ_120 else RefreshRateMode.HZ_60,
            activity = activity
        )
    }

    fun setRefreshRateMode(context: Context, mode: RefreshRateMode, activity: Activity? = null) {
        refreshRateMode = mode
        highRefreshRateEnabled = mode != RefreshRateMode.HZ_60
        lastManualRefreshToggleAtMs = SystemClock.elapsedRealtime()
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_REFRESH_RATE_MODE, mode.id)
            .putBoolean(KEY_HIGH_REFRESH_RATE, highRefreshRateEnabled)
            .apply()
        activity?.let { applyRefreshRate(it) }
    }

    fun setAppIcon(context: Context, iconId: String): Boolean {
        val target = AppIconOption.fromId(iconId)
        val changed = target.id != selectedAppIconId
        selectedAppIconId = target.id
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SELECTED_APP_ICON, target.id)
            .apply()
        try {
            val appContext = context.applicationContext
            val pm = appContext.packageManager
            val pkg = appContext.packageName
            // Enable the newly chosen launcher alias FIRST so the launcher never sees zero entry points.
            pm.setComponentEnabledSetting(
                ComponentName(pkg, target.aliasClassName),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            AppIconOption.entries.forEach { option ->
                if (option != target) {
                    pm.setComponentEnabledSetting(
                        ComponentName(pkg, option.aliasClassName),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
        } catch (_: Exception) {
            // Safely ignore if the launcher or sandboxed environment restricts component toggling.
        }
        return changed
    }

    fun setFontFamily(context: Context, option: AppFontFamilyOption) {
        selectedFontFamily = option
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FONT_FAMILY, option.id)
            .apply()
    }

    fun setFontScaleMultiplier(context: Context, multiplier: Float) {
        val clamped = multiplier.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        fontScaleMultiplier = clamped
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_FONT_SCALE, clamped)
            .apply()
    }

    fun setFontVisibilityLevel(context: Context, level: FontVisibilityLevel) {
        fontVisibilityLevel = level
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FONT_VISIBILITY, level.id)
            .apply()
    }

    fun setHapticsEnabled(context: Context, enabled: Boolean) {
        hapticsEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HAPTICS_ENABLED, enabled)
            .apply()
    }

    fun setHapticStrength(context: Context, strength: HapticStrength) {
        hapticStrength = strength
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HAPTIC_STRENGTH, strength.id)
            .apply()
    }

    fun setTactileClickSoundEnabled(context: Context, enabled: Boolean) {
        tactileClickSoundEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_TACTILE_CLICK_SOUND_ENABLED, enabled)
            .apply()
    }

    fun setCornerRoundnessPreset(context: Context, preset: CornerRoundnessPreset) {
        cornerRoundnessPreset = preset
        customCornerDp = null
        standardMaterialShapes = false
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CORNER_PRESET, preset.id)
            .remove(KEY_CUSTOM_CORNER_DP)
            .putBoolean(KEY_STANDARD_MATERIAL_SHAPES, false)
            .apply()
    }

    fun setCustomCornerDp(context: Context, dp: Float?) {
        val clamped = dp?.coerceIn(MIN_CORNER_DP, MAX_CORNER_DP)
        customCornerDp = clamped
        if (clamped != null) {
            standardMaterialShapes = false
        }
        val editor = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
        if (clamped != null) {
            editor.putFloat(KEY_CUSTOM_CORNER_DP, clamped)
            editor.putBoolean(KEY_STANDARD_MATERIAL_SHAPES, false)
        } else {
            editor.remove(KEY_CUSTOM_CORNER_DP)
        }
        editor.apply()
    }

    fun setStandardMaterialShapes(context: Context, enabled: Boolean) {
        standardMaterialShapes = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_STANDARD_MATERIAL_SHAPES, enabled)
            .apply()
    }

    fun setMotionStyle(context: Context, style: MotionStyle) {
        motionStyle = style
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MOTION_STYLE, style.id)
            .apply()
    }

    fun setTabTransitionStyle(context: Context, style: TabTransitionStyle) {
        tabTransitionStyle = style
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TAB_TRANSITION_STYLE, style.id)
            .apply()
    }

    fun setAnimationSpeed(context: Context, speed: Float) {
        val clamped = speed.coerceIn(MIN_ANIMATION_SPEED, MAX_ANIMATION_SPEED)
        animationSpeed = clamped
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_ANIMATION_SPEED, clamped)
            .apply()
    }

    fun setAnimationsEnabled(context: Context, enabled: Boolean) {
        animationsEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ANIMATIONS_ENABLED, enabled)
            .apply()
    }

    fun setPageAnimationsEnabled(context: Context, enabled: Boolean) {
        pageAnimationsEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PAGE_ANIMATIONS_ENABLED, enabled)
            .apply()
    }

    fun setPopupAnimationsEnabled(context: Context, enabled: Boolean) {
        popupAnimationsEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_POPUP_ANIMATIONS_ENABLED, enabled)
            .apply()
    }

    fun setDialogAnimationsEnabled(context: Context, enabled: Boolean) {
        dialogAnimationsEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DIALOG_ANIMATIONS_ENABLED, enabled)
            .apply()
    }

    fun setKeystrokePulseEnabled(context: Context, enabled: Boolean) {
        keystrokePulseEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_KEYSTROKE_PULSE_ENABLED, enabled)
            .apply()
    }

    fun setTypingAnimationStyle(context: Context, style: TypingAnimationStyle) {
        typingAnimationStyle = style
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TYPING_ANIMATION_STYLE, style.id)
            .apply()
    }

    fun setFieldLiquidCutoutEnabled(context: Context, enabled: Boolean) {
        fieldLiquidCutoutEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_FIELD_LIQUID_CUTOUT, enabled)
            .apply()
    }

    fun setBorderBeamEnabled(context: Context, enabled: Boolean) {
        borderBeamEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_BORDER_BEAM, enabled)
            .apply()
    }

    fun setKraftEffectsEnabled(context: Context, enabled: Boolean) {
        kraftEffectsEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_KRAFT_EFFECTS, enabled)
            .apply()
    }

    fun setRubberTextEnabled(context: Context, enabled: Boolean) {
        rubberTextEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_RUBBER_TEXT, enabled)
            .apply()
    }

    fun setSharedElementCardMorphEnabled(context: Context, enabled: Boolean) {
        sharedElementCardMorphEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SHARED_ELEMENT_CARD_MORPH, enabled)
            .apply()
    }

    fun setPaymentBarAnimationEnabled(context: Context, enabled: Boolean) {
        paymentBarAnimationEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PAYMENT_BAR_ANIMATION, enabled)
            .apply()
    }

    fun setScrollCardAnimationEnabled(context: Context, enabled: Boolean) {
        scrollCardAnimationEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SCROLL_CARD_ANIMATION, enabled)
            .apply()
    }

    fun setCompletionBurstAnimationEnabled(context: Context, enabled: Boolean) {
        completionBurstAnimationEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_COMPLETION_BURST_ANIMATION, enabled)
            .apply()
    }

    fun setSquishyCardOverscrollEnabled(context: Context, enabled: Boolean) {
        squishyCardOverscrollEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SQUISHY_CARD_OVERSCROLL, enabled)
            .apply()
    }

    fun setProgressiveEdgeBlurEnabled(context: Context, enabled: Boolean) {
        progressiveEdgeBlurEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PROGRESSIVE_EDGE_BLUR, enabled)
            .apply()
    }

    fun setCustomAccentArgb(context: Context, argb: Int) {
        customAccentArgb = argb
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_CUSTOM_ACCENT_ARGB, argb)
            .apply()
    }

    fun setNavShowLabels(context: Context, show: Boolean) {
        navShowLabels = show
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NAV_SHOW_LABELS, show)
            .apply()
    }

    fun setNavIndicatorStyle(context: Context, style: NavIndicatorStyle) {
        navIndicatorStyle = style
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NAV_INDICATOR_STYLE, style.id)
            .apply()
    }

    fun setHeaderStyle(context: Context, style: HeaderStyle) {
        headerStyle = style
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HEADER_STYLE, style.id)
            .apply()
    }

    fun setNavBarStyle(context: Context, style: NavBarStyle) {
        navBarStyle = style
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NAV_BAR_STYLE, style.id)
            .apply()
    }

    fun setCardShadowLevel(context: Context, level: CardShadowLevel) {
        cardShadowLevel = level
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CARD_SHADOW_LEVEL, level.id)
            .apply()
    }

    fun setCardBorderEnabled(context: Context, enabled: Boolean) {
        cardBorderEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_CARD_BORDER_ENABLED, enabled)
            .apply()
    }

    fun setDensityLevel(context: Context, density: UiDensity) {
        densityLevel = density
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DENSITY_LEVEL, density.id)
            .apply()
    }

    fun setInputFieldStyle(context: Context, style: InputFieldStyleOption) {
        inputFieldStyle = style
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_INPUT_FIELD_STYLE, style.id)
            .apply()
    }

    fun setSectionAccentEnabled(context: Context, enabled: Boolean) {
        sectionAccentEnabled = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SECTION_ACCENT_ENABLED, enabled)
            .apply()
    }

    fun setNumberGrouping(context: Context, grouping: NumberGrouping) {
        numberGrouping = grouping
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NUMBER_GROUPING, grouping.id)
            .apply()
    }

    fun setDateDisplayFormat(context: Context, format: DateDisplayFormat) {
        dateDisplayFormat = format
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DATE_DISPLAY_FORMAT, format.id)
            .apply()
    }

    fun setDialogScrimAlpha(context: Context, alpha: Float) {
        val clamped = alpha.coerceIn(MIN_DIALOG_SCRIM_ALPHA, MAX_DIALOG_SCRIM_ALPHA)
        dialogScrimAlpha = clamped
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_DIALOG_SCRIM_ALPHA, clamped)
            .apply()
    }

    fun setCustomTextColor(context: Context, argb: Int) {
        customTextColorArgb = argb
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_CUSTOM_TEXT_COLOR_ARGB, argb)
            .apply()
    }

    fun resetCustomTextColor(context: Context) {
        setCustomTextColor(context, 0)
    }

    fun setReceiptTemplateStyle(context: Context, style: ReceiptTemplateStyle) {
        receiptTemplateStyle = style
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RECEIPT_TEMPLATE_STYLE, style.id)
            .apply()
    }

    fun setAmbientScreenEffect(context: Context, effect: AmbientScreenEffect) {
        ambientScreenEffect = effect
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_AMBIENT_SCREEN_EFFECT, effect.name)
            .apply()
    }

    fun setAmbientEffectIntensity(context: Context, intensity: AmbientEffectIntensity) {
        ambientEffectIntensity = intensity
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_AMBIENT_EFFECT_INTENSITY, intensity.name)
            .apply()
    }

    fun setActiveAppearanceProfileId(context: Context, id: String?) {
        activeAppearanceProfileId = id
        val editor = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
        if (id != null) editor.putString(KEY_ACTIVE_PROFILE_ID, id)
        else editor.remove(KEY_ACTIVE_PROFILE_ID)
        editor.apply()
    }

    fun setActiveLookId(context: Context, id: String?) {
        activeLookId = id
        val editor = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
        if (id != null) editor.putString(KEY_ACTIVE_LOOK_ID, id)
        else editor.remove(KEY_ACTIVE_LOOK_ID)
        editor.apply()
    }

    /**
     * Updates every [DisplayPreferences] field from [pack] and persists them in one single
     * SharedPreferences transaction so the UI never sees a half-applied state.
     */
    fun applyAppearancePackValues(context: Context, pack: AppearancePack) {
        val clampedCornerDp = pack.customCornerDp?.coerceIn(MIN_CORNER_DP, MAX_CORNER_DP)
        val clampedFontScale = pack.fontScaleMultiplier.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        val clampedSpeed = pack.animationSpeed.coerceIn(MIN_ANIMATION_SPEED, MAX_ANIMATION_SPEED)
        val clampedScrim = pack.dialogScrimAlpha.coerceIn(MIN_DIALOG_SCRIM_ALPHA, MAX_DIALOG_SCRIM_ALPHA)

        cornerRoundnessPreset = pack.cornerRoundnessPreset
        customCornerDp = clampedCornerDp
        standardMaterialShapes = pack.standardMaterialShapes
        selectedFontFamily = pack.fontFamily
        fontScaleMultiplier = clampedFontScale
        fontVisibilityLevel = pack.fontVisibilityLevel
        customTextColorArgb = pack.customTextColorArgb
        motionStyle = pack.motionStyle
        tabTransitionStyle = pack.tabTransitionStyle
        animationSpeed = clampedSpeed
        animationsEnabled = pack.animationsEnabled
        // Phase 1
        pageAnimationsEnabled = pack.pageAnimationsEnabled
        popupAnimationsEnabled = pack.popupAnimationsEnabled
        dialogAnimationsEnabled = pack.dialogAnimationsEnabled
        keystrokePulseEnabled = pack.keystrokePulseEnabled
        // Phase 2
        customAccentArgb = pack.customAccentArgb
        navShowLabels = pack.navShowLabels
        navIndicatorStyle = pack.navIndicatorStyle
        cardShadowLevel = pack.cardShadowLevel
        cardBorderEnabled = pack.cardBorderEnabled
        densityLevel = pack.densityLevel
        inputFieldStyle = pack.inputFieldStyle
        sectionAccentEnabled = pack.sectionAccentEnabled
        // Phase 3
        numberGrouping = pack.numberGrouping
        dateDisplayFormat = pack.dateDisplayFormat
        dialogScrimAlpha = clampedScrim
        activeAppearanceProfileId = pack.activeAppearanceProfileId

        val editor = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CORNER_PRESET, pack.cornerRoundnessPreset.id)
            .putBoolean(KEY_STANDARD_MATERIAL_SHAPES, pack.standardMaterialShapes)
            .putString(KEY_FONT_FAMILY, pack.fontFamily.id)
            .putFloat(KEY_FONT_SCALE, clampedFontScale)
            .putString(KEY_FONT_VISIBILITY, pack.fontVisibilityLevel.id)
            .putInt(KEY_CUSTOM_TEXT_COLOR_ARGB, pack.customTextColorArgb)
            .putString(KEY_MOTION_STYLE, pack.motionStyle.id)
            .putString(KEY_TAB_TRANSITION_STYLE, pack.tabTransitionStyle.id)
            .putFloat(KEY_ANIMATION_SPEED, clampedSpeed)
            .putBoolean(KEY_ANIMATIONS_ENABLED, pack.animationsEnabled)
            // Phase 1
            .putBoolean(KEY_PAGE_ANIMATIONS_ENABLED, pack.pageAnimationsEnabled)
            .putBoolean(KEY_POPUP_ANIMATIONS_ENABLED, pack.popupAnimationsEnabled)
            .putBoolean(KEY_DIALOG_ANIMATIONS_ENABLED, pack.dialogAnimationsEnabled)
            .putBoolean(KEY_KEYSTROKE_PULSE_ENABLED, pack.keystrokePulseEnabled)
            // Phase 2
            .putInt(KEY_CUSTOM_ACCENT_ARGB, pack.customAccentArgb)
            .putBoolean(KEY_NAV_SHOW_LABELS, pack.navShowLabels)
            .putString(KEY_NAV_INDICATOR_STYLE, pack.navIndicatorStyle.id)
            .putString(KEY_CARD_SHADOW_LEVEL, pack.cardShadowLevel.id)
            .putBoolean(KEY_CARD_BORDER_ENABLED, pack.cardBorderEnabled)
            .putString(KEY_DENSITY_LEVEL, pack.densityLevel.id)
            .putString(KEY_INPUT_FIELD_STYLE, pack.inputFieldStyle.id)
            .putBoolean(KEY_SECTION_ACCENT_ENABLED, pack.sectionAccentEnabled)
            // Phase 3
            .putString(KEY_NUMBER_GROUPING, pack.numberGrouping.id)
            .putString(KEY_DATE_DISPLAY_FORMAT, pack.dateDisplayFormat.id)
            .putFloat(KEY_DIALOG_SCRIM_ALPHA, clampedScrim)

        if (clampedCornerDp != null) {
            editor.putFloat(KEY_CUSTOM_CORNER_DP, clampedCornerDp)
        } else {
            editor.remove(KEY_CUSTOM_CORNER_DP)
        }
        if (pack.activeAppearanceProfileId != null) {
            editor.putString(KEY_ACTIVE_PROFILE_ID, pack.activeAppearanceProfileId)
        } else {
            editor.remove(KEY_ACTIVE_PROFILE_ID)
        }
        editor.apply()
    }

    fun saveCustomAppearanceProfile(context: Context, profile: SavedCustomAppearanceProfile) {
        savedCustomProfile = profile
        hasSavedCustomProfile = true
        activeAppearanceProfileId = AppearanceProfileId.CUSTOM.id
        val editor = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HAS_SAVED_CUSTOM_PROFILE, true)
            .putString(KEY_ACTIVE_PROFILE_ID, AppearanceProfileId.CUSTOM.id)
            .putString(KEY_CP_THEME_MODE, profile.themeModeName)
            .putBoolean(KEY_CP_PURE_BLACK, profile.pureBlackEnabled)
            .putBoolean(KEY_CP_MATERIAL_LOOK, profile.materialLookEnabled)
            .putBoolean(KEY_CP_LIQUID_GLASS, profile.liquidGlassEnabled)
            .putString(KEY_CP_FONT_FAMILY, profile.fontFamilyId)
            .putFloat(KEY_CP_FONT_SCALE, profile.fontScale)
            .putString(KEY_CP_FONT_VISIBILITY, profile.fontVisibilityId)
            .putInt(KEY_CP_TEXT_COLOR, profile.customTextColorArgb)
            .putString(KEY_CP_CORNER_PRESET, profile.cornerPresetId)
            .putBoolean(KEY_CP_STANDARD_SHAPES, profile.standardMaterialShapes)
            .putString(KEY_CP_MOTION_STYLE, profile.motionStyleId)
            .putFloat(KEY_CP_ANIMATION_SPEED, profile.animationSpeed)
            .putBoolean(KEY_CP_ANIMATIONS_ENABLED, profile.animationsEnabled)
        if (profile.selectedPaletteId != null) {
            editor.putString(KEY_CP_PALETTE_ID, profile.selectedPaletteId)
        } else {
            editor.remove(KEY_CP_PALETTE_ID)
        }
        if (profile.customCornerDp != null) {
            editor.putFloat(KEY_CP_CUSTOM_CORNER_DP, profile.customCornerDp)
        } else {
            editor.remove(KEY_CP_CUSTOM_CORNER_DP)
        }
        editor.apply()
    }

    @Suppress("DEPRECATION")
    private fun resolveDisplay(activity: Activity): Display? {
        val fromActivity = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                activity.display
            } else {
                activity.windowManager?.defaultDisplay
            }
        } catch (_: Exception) {
            null
        }
        if (fromActivity != null) return fromActivity
        return try {
            val dm = activity.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            dm?.getDisplay(Display.DEFAULT_DISPLAY)
        } catch (_: Exception) {
            null
        }
    }

    fun applyRefreshRate(activity: Activity) {
        try {
            val window = activity.window ?: return
            val display = resolveDisplay(activity) ?: return
            val currentMode = display.mode ?: return
            val allModes = display.supportedModes?.toList().orEmpty()
            val candidateModes = allModes.filter {
                it.physicalWidth == currentMode.physicalWidth &&
                    it.physicalHeight == currentMode.physicalHeight
            }.ifEmpty { allModes.ifEmpty { listOf(currentMode) } }

            val maxRate = candidateModes.maxOfOrNull { it.refreshRate } ?: currentMode.refreshRate
            maxSupportedRefreshRateHz = maxRate.coerceAtLeast(60f)

            val lp = window.attributes
            when (refreshRateMode) {
                RefreshRateMode.AUTO -> {
                    lp.preferredDisplayModeId = 0
                    lp.preferredRefreshRate = 0f
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                        window.frameRateBoostOnTouchEnabled = true
                    }
                }
                RefreshRateMode.HZ_60 -> {
                    val targetMode = candidateModes.minByOrNull { abs(it.refreshRate - 60f) } ?: currentMode
                    lp.preferredDisplayModeId = targetMode.modeId
                    lp.preferredRefreshRate = 60f
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                        window.frameRateBoostOnTouchEnabled = false
                    }
                }
                RefreshRateMode.HZ_90 -> {
                    val targetMode = candidateModes.minByOrNull { abs(it.refreshRate - 90f) }
                        ?: candidateModes.filter { it.refreshRate <= 95f }.maxByOrNull { it.refreshRate }
                        ?: currentMode
                    lp.preferredDisplayModeId = targetMode.modeId
                    lp.preferredRefreshRate = 90f
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                        window.frameRateBoostOnTouchEnabled = true
                    }
                }
                RefreshRateMode.HZ_120 -> {
                    val targetMode = candidateModes.filter { it.refreshRate >= 115f }.maxByOrNull { it.refreshRate }
                        ?: candidateModes.maxByOrNull { it.refreshRate }
                        ?: currentMode
                    lp.preferredDisplayModeId = targetMode.modeId
                    lp.preferredRefreshRate = 120f
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                        window.frameRateBoostOnTouchEnabled = true
                    }
                }
            }

            window.attributes = lp
            // Read live hardware mode rate so OS-level caps (e.g., Samsung Power Saving / 60Hz Standard) show accurately.
            val liveRate = resolveDisplay(activity)?.mode?.refreshRate ?: currentMode.refreshRate
            if (liveRate > 0f) {
                activeRefreshRateHz = liveRate
            }
            // Trigger an immediate VSync frame so SurfaceFlinger applies the new mode on the next frame
            // instead of waiting for user touch/scroll.
            window.decorView.postInvalidateOnAnimation()
        } catch (_: Exception) {
            // Safely ignore on devices that restrict display mode switching.
        }
    }

    /**
     * Registers a live [DisplayManager.DisplayListener] to sync [activeRefreshRateHz] with the
     * actual hardware display mode (e.g., if system Power Saving mode caps the rate at 60Hz).
     * Changes arriving within [REFRESH_RATE_SETTLE_GRACE_MS] after a manual toggle are deferred
     * until after the grace window so in-flight LTPO mode switches never flash back to the old rate.
     *
     * Returns an unregister callback suitable for Compose `DisposableEffect.onDispose`.
     */
    fun registerRefreshRateListener(activity: Activity): () -> Unit {
        val dm = try {
            activity.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        } catch (_: Exception) {
            null
        } ?: return {}

        val targetDisplayId = resolveDisplay(activity)?.displayId ?: Display.DEFAULT_DISPLAY
        val mainHandler = Handler(Looper.getMainLooper())
        var unregistered = false

        fun syncHardwareRate() {
            if (unregistered) return
            try {
                val refreshed = resolveDisplay(activity)?.mode?.refreshRate
                if (refreshed != null && refreshed > 0f) {
                    activeRefreshRateHz = refreshed
                }
            } catch (_: Exception) {
                // Safely ignore if display or activity is no longer available.
            }
        }

        val deferredSync = Runnable {
            val elapsed = SystemClock.elapsedRealtime() - lastManualRefreshToggleAtMs
            if (elapsed >= REFRESH_RATE_SETTLE_GRACE_MS) {
                syncHardwareRate()
            }
        }

        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) = Unit
            override fun onDisplayRemoved(displayId: Int) = Unit
            override fun onDisplayChanged(displayId: Int) {
                if (displayId != targetDisplayId && displayId != Display.DEFAULT_DISPLAY) return
                val elapsed = SystemClock.elapsedRealtime() - lastManualRefreshToggleAtMs
                mainHandler.removeCallbacks(deferredSync)
                if (elapsed >= REFRESH_RATE_SETTLE_GRACE_MS) {
                    syncHardwareRate()
                } else {
                    mainHandler.postDelayed(deferredSync, REFRESH_RATE_SETTLE_GRACE_MS - elapsed)
                }
            }
        }

        return try {
            dm.registerDisplayListener(listener, mainHandler)
            if (SystemClock.elapsedRealtime() - lastManualRefreshToggleAtMs >= REFRESH_RATE_SETTLE_GRACE_MS) {
                syncHardwareRate()
            }
            {
                unregistered = true
                try {
                    mainHandler.removeCallbacksAndMessages(null)
                    dm.unregisterDisplayListener(listener)
                } catch (_: Exception) {
                    // Safely ignore if already unregistered.
                }
            }
        } catch (_: Exception) {
            {}
        }
    }
}
