package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.snapshots.Snapshot
import com.example.ui.AppThemeMode

/**
 * Full appearance configuration pack matching the Phase 3 [AppearanceExport] (schemaVersion 1)
 * key names and the default values defined in [DisplayPreferences].
 * Kept intact so [DisplayPreferences.applyAppearancePackValues] stays compatible.
 */
data class AppearancePack(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val pureBlackEnabled: Boolean = false,
    val selectedColorHex: String = "#E53935",
    val selectedPaletteId: String? = null,
    val materialLookEnabled: Boolean = true,
    val liquidGlassEnabled: Boolean = false,
    val cornerRoundnessPreset: CornerRoundnessPreset = CornerRoundnessPreset.EXPRESSIVE,
    val customCornerDp: Float? = null,
    val standardMaterialShapes: Boolean = false,
    val fontFamily: AppFontFamilyOption = AppFontFamilyOption.MODERN,
    val fontScaleMultiplier: Float = 1.0f,
    val fontVisibilityLevel: FontVisibilityLevel = FontVisibilityLevel.NORMAL,
    val customTextColorArgb: Int = 0,
    val motionStyle: MotionStyle = MotionStyle.EXPRESSIVE,
    val tabTransitionStyle: TabTransitionStyle = TabTransitionStyle.DEPTH_GLIDE,
    val animationSpeed: Float = 1.0f,
    val animationsEnabled: Boolean = true,
    // Phase 1
    val pageAnimationsEnabled: Boolean = true,
    val popupAnimationsEnabled: Boolean = true,
    val dialogAnimationsEnabled: Boolean = true,
    val keystrokePulseEnabled: Boolean = true,
    // Phase 2
    val customAccentArgb: Int = 0,
    val navShowLabels: Boolean = true,
    val navIndicatorStyle: NavIndicatorStyle = NavIndicatorStyle.PILL,
    val cardShadowLevel: CardShadowLevel = CardShadowLevel.SOFT,
    val cardBorderEnabled: Boolean = true,
    val densityLevel: UiDensity = UiDensity.COMFORTABLE,
    val inputFieldStyle: InputFieldStyleOption = InputFieldStyleOption.AUTO,
    val sectionAccentEnabled: Boolean = true,
    // Phase 3
    val numberGrouping: NumberGrouping = NumberGrouping.INDIAN,
    val dateDisplayFormat: DateDisplayFormat = DateDisplayFormat.DD_MM_YYYY,
    val dialogScrimAlpha: Float = DisplayPreferences.DEFAULT_DIALOG_SCRIM_ALPHA,
    val activeAppearanceProfileId: String? = null
)

/**
 * Light or Dark colour set belonging to an [AppLook].
 */
data class LookColors(
    val accentArgb: Int,
    val backgroundArgb: Int,
    val surfaceArgb: Int,
    val onSurfaceArgb: Int,
    val secondaryTextArgb: Int,
    val outlineArgb: Int
)

/**
 * Complete visual look defining typography, shapes, motion, cards, navigation, density,
 * input style, section accents, and paired [light] / [dark] colour sets.
 * Every look forces Material 3 OFF and Liquid Glass OFF when applied.
 */
data class AppLook(
    val id: String,
    val name: String,
    val description: String,
    val fontFamily: AppFontFamilyOption,
    val cornerPreset: CornerRoundnessPreset,
    val motionStyle: MotionStyle,
    val tabTransitionStyle: TabTransitionStyle,
    val cardShadowLevel: CardShadowLevel,
    val cardBorderEnabled: Boolean,
    val navShowLabels: Boolean,
    val navIndicatorStyle: NavIndicatorStyle,
    val densityLevel: UiDensity,
    val inputFieldStyle: InputFieldStyleOption,
    val sectionAccentEnabled: Boolean,
    val light: LookColors,
    val dark: LookColors
)

/**
 * Six built-in full-style looks replacing the Round 1 presets.
 * Each look carries both a Light and a Dark colour set so the effective theme mode
 * chooses which colour set is active at runtime.
 */
object ThemePresets {

    private const val THEME_PREFS_NAME = "AgriCropThemePrefs"
    private const val KEY_THEME_MODE = "agri_theme_mode"
    private const val KEY_PURE_BLACK = "agri_pure_black_enabled"
    private const val KEY_ACCENT_HEX = "agri_accent_color_hex"
    private const val KEY_SELECTED_PALETTE_ID = "agri_selected_palette_id"

    val MONOCHROME_DOT = AppLook(
        id = "monochrome_dot",
        name = "Monochrome Dot",
        description = "Black, white and one red. Dot-matrix titles and numbers. Sharp corners, hairline borders, no shadows.",
        fontFamily = AppFontFamilyOption.DOT_MATRIX,
        cornerPreset = CornerRoundnessPreset.CRISP,
        motionStyle = MotionStyle.SNAPPY,
        tabTransitionStyle = TabTransitionStyle.CLEAN_SLIDE,
        cardShadowLevel = CardShadowLevel.FLAT,
        cardBorderEnabled = true,
        navShowLabels = true,
        navIndicatorStyle = NavIndicatorStyle.DOT,
        densityLevel = UiDensity.COMFORTABLE,
        inputFieldStyle = InputFieldStyleOption.OUTLINED,
        sectionAccentEnabled = false,
        light = LookColors(
            accentArgb = 0xFFD71921.toInt(),
            backgroundArgb = 0xFFF4F4F4.toInt(),
            surfaceArgb = 0xFFFFFFFF.toInt(),
            onSurfaceArgb = 0xFF000000.toInt(),
            secondaryTextArgb = 0xFF6B6B70.toInt(),
            outlineArgb = 0xFFD0D0D0.toInt()
        ),
        dark = LookColors(
            accentArgb = 0xFFD71921.toInt(),
            backgroundArgb = 0xFF000000.toInt(),
            surfaceArgb = 0xFF0D0D0D.toInt(),
            onSurfaceArgb = 0xFFFFFFFF.toInt(),
            secondaryTextArgb = 0xFF8A8A8E.toInt(),
            outlineArgb = 0xFF2A2A2A.toInt()
        )
    )

    val GROUPED = AppLook(
        id = "grouped",
        name = "Grouped",
        description = "Grey grouped background, white cards, system blue. Soft rounded corners like an iOS list.",
        fontFamily = AppFontFamilyOption.MODERN,
        cornerPreset = CornerRoundnessPreset.SOFT,
        motionStyle = MotionStyle.GENTLE,
        tabTransitionStyle = TabTransitionStyle.DEPTH_GLIDE,
        cardShadowLevel = CardShadowLevel.SOFT,
        cardBorderEnabled = false,
        navShowLabels = true,
        navIndicatorStyle = NavIndicatorStyle.PILL,
        densityLevel = UiDensity.COMFORTABLE,
        inputFieldStyle = InputFieldStyleOption.OUTLINED,
        sectionAccentEnabled = false,
        light = LookColors(
            accentArgb = 0xFF007AFF.toInt(),
            backgroundArgb = 0xFFF2F2F7.toInt(),
            surfaceArgb = 0xFFFFFFFF.toInt(),
            onSurfaceArgb = 0xFF000000.toInt(),
            secondaryTextArgb = 0xFF8E8E93.toInt(),
            outlineArgb = 0xFFE5E5EA.toInt()
        ),
        dark = LookColors(
            accentArgb = 0xFF0A84FF.toInt(),
            backgroundArgb = 0xFF000000.toInt(),
            surfaceArgb = 0xFF1C1C1E.toInt(),
            onSurfaceArgb = 0xFFFFFFFF.toInt(),
            secondaryTextArgb = 0xFF8E8E93.toInt(),
            outlineArgb = 0xFF38383A.toInt()
        )
    )

    val MATERIAL_EXPRESSIVE = AppLook(
        id = "material_expressive",
        name = "Material Expressive",
        description = "Tonal surfaces, large rounded shapes, expressive motion. Material 3 colours.",
        fontFamily = AppFontFamilyOption.MODERN,
        cornerPreset = CornerRoundnessPreset.EXPRESSIVE,
        motionStyle = MotionStyle.EXPRESSIVE,
        tabTransitionStyle = TabTransitionStyle.DEPTH_GLIDE,
        cardShadowLevel = CardShadowLevel.SOFT,
        cardBorderEnabled = false,
        navShowLabels = true,
        navIndicatorStyle = NavIndicatorStyle.PILL,
        densityLevel = UiDensity.COMFORTABLE,
        inputFieldStyle = InputFieldStyleOption.FILLED,
        sectionAccentEnabled = true,
        light = LookColors(
            accentArgb = 0xFF6750A4.toInt(),
            backgroundArgb = 0xFFFEF7FF.toInt(),
            surfaceArgb = 0xFFF3EDF7.toInt(),
            onSurfaceArgb = 0xFF1D1B20.toInt(),
            secondaryTextArgb = 0xFF49454F.toInt(),
            outlineArgb = 0xFF79747E.toInt()
        ),
        dark = LookColors(
            accentArgb = 0xFFD0BCFF.toInt(),
            backgroundArgb = 0xFF141218.toInt(),
            surfaceArgb = 0xFF211F26.toInt(),
            onSurfaceArgb = 0xFFE6E0E9.toInt(),
            secondaryTextArgb = 0xFFCAC4D0.toInt(),
            outlineArgb = 0xFF938F99.toInt()
        )
    )

    val FIELD_LEDGER = AppLook(
        id = "field_ledger",
        name = "Field Ledger",
        description = "Paper-like background, serif headings, hairline rules. Like a printed farm register.",
        fontFamily = AppFontFamilyOption.PLAYFAIR_EDITORIAL,
        cornerPreset = CornerRoundnessPreset.CRISP,
        motionStyle = MotionStyle.GENTLE,
        tabTransitionStyle = TabTransitionStyle.CLEAN_SLIDE,
        cardShadowLevel = CardShadowLevel.FLAT,
        cardBorderEnabled = true,
        navShowLabels = true,
        navIndicatorStyle = NavIndicatorStyle.DOT,
        densityLevel = UiDensity.COMPACT,
        inputFieldStyle = InputFieldStyleOption.UNDERLINED,
        sectionAccentEnabled = false,
        light = LookColors(
            accentArgb = 0xFF8A6D1E.toInt(),
            backgroundArgb = 0xFFF6F1E4.toInt(),
            surfaceArgb = 0xFFFBF8EF.toInt(),
            onSurfaceArgb = 0xFF1E1B16.toInt(),
            secondaryTextArgb = 0xFF6E6657.toInt(),
            outlineArgb = 0xFFCFC5B0.toInt()
        ),
        dark = LookColors(
            accentArgb = 0xFFD4AF5A.toInt(),
            backgroundArgb = 0xFF14110D.toInt(),
            surfaceArgb = 0xFF1D1914.toInt(),
            onSurfaceArgb = 0xFFEFE7D6.toInt(),
            secondaryTextArgb = 0xFFA69C88.toInt(),
            outlineArgb = 0xFF3A3429.toInt()
        )
    )

    val BAAGBAAN_GREEN = AppLook(
        id = "baagbaan_green",
        name = "Baagbaan Green",
        description = "Deep green and ivory, Baagbaan Boi brand colours. Organic serif headings.",
        fontFamily = AppFontFamilyOption.ORGANIC_FRAUNCES,
        cornerPreset = CornerRoundnessPreset.SOFT,
        motionStyle = MotionStyle.GENTLE,
        tabTransitionStyle = TabTransitionStyle.ZOOM_FADE,
        cardShadowLevel = CardShadowLevel.SOFT,
        cardBorderEnabled = true,
        navShowLabels = true,
        navIndicatorStyle = NavIndicatorStyle.PILL,
        densityLevel = UiDensity.COMFORTABLE,
        inputFieldStyle = InputFieldStyleOption.OUTLINED,
        sectionAccentEnabled = false,
        light = LookColors(
            accentArgb = 0xFF1F4D3A.toInt(),
            backgroundArgb = 0xFFF7F3E8.toInt(),
            surfaceArgb = 0xFFFFFDF6.toInt(),
            onSurfaceArgb = 0xFF163326.toInt(),
            secondaryTextArgb = 0xFF4F6B5C.toInt(),
            outlineArgb = 0xFFD6D0BC.toInt()
        ),
        dark = LookColors(
            accentArgb = 0xFFC9A227.toInt(),
            backgroundArgb = 0xFF0F2119.toInt(),
            surfaceArgb = 0xFF173126.toInt(),
            onSurfaceArgb = 0xFFF3EEDC.toInt(),
            secondaryTextArgb = 0xFFA9BBAE.toInt(),
            outlineArgb = 0xFF2C4A3C.toInt()
        )
    )

    val CHINAR_AUTUMN = AppLook(
        id = "chinar_autumn",
        name = "Chinar Autumn",
        description = "Chinar leaf red on warm cream, amber on dark brown. Autumn in Kashmir.",
        fontFamily = AppFontFamilyOption.GEOMETRIC_GROTESK,
        cornerPreset = CornerRoundnessPreset.EXPRESSIVE,
        motionStyle = MotionStyle.EXPRESSIVE,
        tabTransitionStyle = TabTransitionStyle.ZOOM_FADE,
        cardShadowLevel = CardShadowLevel.SOFT,
        cardBorderEnabled = true,
        navShowLabels = false,
        navIndicatorStyle = NavIndicatorStyle.PILL,
        densityLevel = UiDensity.COMFORTABLE,
        inputFieldStyle = InputFieldStyleOption.FILLED,
        sectionAccentEnabled = false,
        light = LookColors(
            accentArgb = 0xFFB23A2B.toInt(),
            backgroundArgb = 0xFFFBF3E6.toInt(),
            surfaceArgb = 0xFFFFFAF1.toInt(),
            onSurfaceArgb = 0xFF3A1F14.toInt(),
            secondaryTextArgb = 0xFF7A5A48.toInt(),
            outlineArgb = 0xFFE3CDB4.toInt()
        ),
        dark = LookColors(
            accentArgb = 0xFFE0A040.toInt(),
            backgroundArgb = 0xFF1B1310.toInt(),
            surfaceArgb = 0xFF2A1D17.toInt(),
            onSurfaceArgb = 0xFFF6E7D8.toInt(),
            secondaryTextArgb = 0xFFC2A08B.toInt(),
            outlineArgb = 0xFF4A3428.toInt()
        )
    )

    val all: List<AppLook> = listOf(
        MONOCHROME_DOT,
        GROUPED,
        MATERIAL_EXPRESSIVE,
        FIELD_LEDGER,
        BAAGBAAN_GREEN,
        CHINAR_AUTUMN
    )

    fun fromId(id: String?): AppLook? =
        if (id == null) null else all.firstOrNull { it.id == id }

    /**
     * Applies every setting defined by [look] in [mode] (LIGHT or DARK) atomically inside a
     * Compose mutable snapshot so the UI updates once with no half-applied intermediate state.
     * Forces Material 3 OFF, Liquid Glass OFF, customAccentArgb = 0, and sets activeLookId = look.id.
     */
    fun applyLook(
        context: Context,
        look: AppLook,
        mode: AppThemeMode,
        onSelectThemeMode: ((AppThemeMode) -> Unit)? = null,
        onSetPureBlackEnabled: ((Boolean) -> Unit)? = null,
        onSelectPaletteId: ((String?) -> Unit)? = null
    ) {
        val effectiveMode = if (mode == AppThemeMode.DARK) AppThemeMode.DARK else AppThemeMode.LIGHT
        val activeColors = if (effectiveMode == AppThemeMode.DARK) look.dark else look.light
        val accentHex = String.format("#%06X", 0xFFFFFF and activeColors.accentArgb)

        Snapshot.withMutableSnapshot {
            if (onSelectThemeMode != null && onSetPureBlackEnabled != null && onSelectPaletteId != null) {
                onSelectThemeMode(effectiveMode)
                onSetPureBlackEnabled(false)
                onSelectPaletteId(null)
            } else {
                val themePrefs = context.applicationContext
                    .getSharedPreferences(THEME_PREFS_NAME, Context.MODE_PRIVATE)
                themePrefs.edit()
                    .putString(KEY_THEME_MODE, effectiveMode.name)
                    .putBoolean(KEY_PURE_BLACK, false)
                    .putString(KEY_ACCENT_HEX, accentHex)
                    .remove(KEY_SELECTED_PALETTE_ID)
                    .apply()
            }

            MaterialLookPreference.setEnabled(context, false)
            LiquidGlassPreference.setEnabled(context, false)
            DisplayPreferences.setFontFamily(context, look.fontFamily)
            DisplayPreferences.setCornerRoundnessPreset(context, look.cornerPreset)
            DisplayPreferences.setMotionStyle(context, look.motionStyle)
            DisplayPreferences.setTabTransitionStyle(context, look.tabTransitionStyle)
            DisplayPreferences.setCardShadowLevel(context, look.cardShadowLevel)
            DisplayPreferences.setCardBorderEnabled(context, look.cardBorderEnabled)
            DisplayPreferences.setNavShowLabels(context, look.navShowLabels)
            DisplayPreferences.setNavIndicatorStyle(context, look.navIndicatorStyle)
            DisplayPreferences.setDensityLevel(context, look.densityLevel)
            DisplayPreferences.setInputFieldStyle(context, look.inputFieldStyle)
            DisplayPreferences.setSectionAccentEnabled(context, look.sectionAccentEnabled)
            DisplayPreferences.setCustomAccentArgb(context, 0)
            DisplayPreferences.setActiveAppearanceProfileId(context, null)
            DisplayPreferences.setActiveLookId(context, look.id)
        }
    }
}
