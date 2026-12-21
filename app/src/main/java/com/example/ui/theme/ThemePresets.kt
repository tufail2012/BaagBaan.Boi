package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.snapshots.Snapshot
import com.example.ui.AppThemeMode

/**
 * Full appearance configuration pack matching the Phase 3 [AppearanceExport] (schemaVersion 1)
 * key names and the default values defined in [DisplayPreferences].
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

data class ThemePreset(
    val id: String,
    val displayName: String,
    val description: String,
    val previewBackgroundHex: Long,
    val previewCardHex: Long,
    val pack: AppearancePack
)

/**
 * Six built-in appearance presets. Every preset forces Material 3 OFF so custom accent colors
 * always take effect (Phase 2 rule).
 */
object ThemePresets {

    private const val THEME_PREFS_NAME = "AgriCropThemePrefs"
    private const val KEY_THEME_MODE = "agri_theme_mode"
    private const val KEY_PURE_BLACK = "agri_pure_black_enabled"
    private const val KEY_ACCENT_HEX = "agri_accent_color_hex"
    private const val KEY_SELECTED_PALETTE_ID = "agri_selected_palette_id"

    val MONOCHROME_DOT = ThemePreset(
        id = "monochrome_dot",
        displayName = "Monochrome Dot",
        description = "Black, white and one red. Dot-matrix style indicator. Sharp corners, flat cards.",
        previewBackgroundHex = 0xFF000000L,
        previewCardHex = 0xFF141418L,
        pack = AppearancePack(
            themeMode = AppThemeMode.DARK,
            pureBlackEnabled = true,
            selectedColorHex = "#D71921",
            selectedPaletteId = null,
            materialLookEnabled = false,
            liquidGlassEnabled = false,
            customAccentArgb = 0xFFD71921.toInt(),
            cornerRoundnessPreset = CornerRoundnessPreset.CRISP,
            motionStyle = MotionStyle.SNAPPY,
            animationSpeed = 1.0f,
            navShowLabels = false,
            navIndicatorStyle = NavIndicatorStyle.DOT,
            cardShadowLevel = CardShadowLevel.FLAT,
            cardBorderEnabled = false,
            sectionAccentEnabled = false,
            activeAppearanceProfileId = "monochrome_dot"
        )
    )

    val CLEAN_GROUPED = ThemePreset(
        id = "clean_grouped",
        displayName = "Clean Grouped",
        description = "Light grey background, white cards, system blue. Soft corners.",
        previewBackgroundHex = 0xFFF2F2F7L,
        previewCardHex = 0xFFFFFFFFL,
        pack = AppearancePack(
            themeMode = AppThemeMode.LIGHT,
            pureBlackEnabled = false,
            selectedColorHex = "#007AFF",
            selectedPaletteId = null,
            materialLookEnabled = false,
            liquidGlassEnabled = false,
            customAccentArgb = 0xFF007AFF.toInt(),
            cornerRoundnessPreset = CornerRoundnessPreset.SOFT,
            motionStyle = MotionStyle.GENTLE,
            animationSpeed = 1.0f,
            navShowLabels = true,
            navIndicatorStyle = NavIndicatorStyle.PILL,
            cardShadowLevel = CardShadowLevel.SOFT,
            cardBorderEnabled = false,
            sectionAccentEnabled = false,
            activeAppearanceProfileId = "clean_grouped"
        )
    )

    val CLEAN_GROUPED_DARK = ThemePreset(
        id = "clean_grouped_dark",
        displayName = "Clean Grouped Dark",
        description = "Pure black background, dark grey cards, system blue.",
        previewBackgroundHex = 0xFF000000L,
        previewCardHex = 0xFF1C1C1EL,
        pack = AppearancePack(
            themeMode = AppThemeMode.DARK,
            pureBlackEnabled = true,
            selectedColorHex = "#0A84FF",
            selectedPaletteId = null,
            materialLookEnabled = false,
            liquidGlassEnabled = false,
            customAccentArgb = 0xFF0A84FF.toInt(),
            cornerRoundnessPreset = CornerRoundnessPreset.SOFT,
            motionStyle = MotionStyle.GENTLE,
            animationSpeed = 1.0f,
            navShowLabels = true,
            navIndicatorStyle = NavIndicatorStyle.PILL,
            cardShadowLevel = CardShadowLevel.FLAT,
            cardBorderEnabled = true,
            sectionAccentEnabled = false,
            activeAppearanceProfileId = "clean_grouped_dark"
        )
    )

    val MATERIAL_CLASSIC = ThemePreset(
        id = "material_classic",
        displayName = "Material Classic",
        description = "Baseline purple, expressive shapes and motion.",
        previewBackgroundHex = 0xFFFEF7FFL,
        previewCardHex = 0xFFFFFFFFL,
        pack = AppearancePack(
            themeMode = AppThemeMode.LIGHT,
            pureBlackEnabled = false,
            selectedColorHex = "#6750A4",
            selectedPaletteId = null,
            materialLookEnabled = false,
            liquidGlassEnabled = false,
            customAccentArgb = 0xFF6750A4.toInt(),
            cornerRoundnessPreset = CornerRoundnessPreset.EXPRESSIVE,
            motionStyle = MotionStyle.EXPRESSIVE,
            animationSpeed = 1.0f,
            navShowLabels = true,
            navIndicatorStyle = NavIndicatorStyle.PILL,
            cardShadowLevel = CardShadowLevel.SOFT,
            cardBorderEnabled = true,
            sectionAccentEnabled = true,
            activeAppearanceProfileId = "material_classic"
        )
    )

    val BAAGBAAN_GREEN = ThemePreset(
        id = "baagbaan_green",
        displayName = "Baagbaan Green",
        description = "Deep green on ivory. Baagbaan Boi brand colours.",
        previewBackgroundHex = 0xFFF7F4EBL,
        previewCardHex = 0xFFFFFFFFL,
        pack = AppearancePack(
            themeMode = AppThemeMode.LIGHT,
            pureBlackEnabled = false,
            selectedColorHex = "#1F4D3A",
            selectedPaletteId = null,
            materialLookEnabled = false,
            liquidGlassEnabled = false,
            customAccentArgb = 0xFF1F4D3A.toInt(),
            cornerRoundnessPreset = CornerRoundnessPreset.SOFT,
            motionStyle = MotionStyle.GENTLE,
            animationSpeed = 1.0f,
            navShowLabels = true,
            navIndicatorStyle = NavIndicatorStyle.PILL,
            cardShadowLevel = CardShadowLevel.SOFT,
            cardBorderEnabled = true,
            sectionAccentEnabled = false,
            activeAppearanceProfileId = "baagbaan_green"
        )
    )

    val CHINAR_AUTUMN = ThemePreset(
        id = "chinar_autumn",
        displayName = "Chinar Autumn",
        description = "Chinar leaf red on the dark theme. Warm autumn feel.",
        previewBackgroundHex = 0xFF161312L,
        previewCardHex = 0xFF231D1BL,
        pack = AppearancePack(
            themeMode = AppThemeMode.DARK,
            pureBlackEnabled = false,
            selectedColorHex = "#B23A2B",
            selectedPaletteId = null,
            materialLookEnabled = false,
            liquidGlassEnabled = false,
            customAccentArgb = 0xFFB23A2B.toInt(),
            cornerRoundnessPreset = CornerRoundnessPreset.EXPRESSIVE,
            motionStyle = MotionStyle.GENTLE,
            animationSpeed = 1.0f,
            navShowLabels = false,
            navIndicatorStyle = NavIndicatorStyle.PILL,
            cardShadowLevel = CardShadowLevel.SOFT,
            cardBorderEnabled = true,
            sectionAccentEnabled = false,
            activeAppearanceProfileId = "chinar_autumn"
        )
    )

    val all: List<ThemePreset> = listOf(
        MONOCHROME_DOT,
        CLEAN_GROUPED,
        CLEAN_GROUPED_DARK,
        MATERIAL_CLASSIC,
        BAAGBAAN_GREEN,
        CHINAR_AUTUMN
    )

    fun fromId(id: String?): ThemePreset? =
        if (id == null) null else all.firstOrNull { it.id == id }

    /**
     * Applies every setting from [pack] atomically inside a Compose mutable snapshot so the UI
     * never observes a half-applied intermediate state. Always keeps Material 3 OFF for presets.
     *
     * Pass [onSelectThemeMode], [onSetPureBlackEnabled], and [onSelectPaletteId] when called from
     * UI so ViewModel state flows update in the same frame; when omitted, values are written
     * directly to the theme SharedPreferences store.
     */
    fun applyPack(
        context: Context,
        pack: AppearancePack,
        onSelectThemeMode: ((AppThemeMode) -> Unit)? = null,
        onSetPureBlackEnabled: ((Boolean) -> Unit)? = null,
        onSelectPaletteId: ((String?) -> Unit)? = null
    ) {
        val effectiveMaterialLook = false
        val effectiveLiquidGlass = pack.liquidGlassEnabled && !effectiveMaterialLook

        Snapshot.withMutableSnapshot {
            if (onSelectThemeMode != null && onSetPureBlackEnabled != null && onSelectPaletteId != null) {
                onSelectThemeMode(pack.themeMode)
                onSetPureBlackEnabled(pack.pureBlackEnabled)
                onSelectPaletteId(pack.selectedPaletteId)
            } else {
                val themePrefs = context.applicationContext
                    .getSharedPreferences(THEME_PREFS_NAME, Context.MODE_PRIVATE)
                val editor = themePrefs.edit()
                    .putString(KEY_THEME_MODE, pack.themeMode.name)
                    .putBoolean(KEY_PURE_BLACK, pack.pureBlackEnabled)
                    .putString(KEY_ACCENT_HEX, pack.selectedColorHex)
                if (pack.selectedPaletteId != null) {
                    editor.putString(KEY_SELECTED_PALETTE_ID, pack.selectedPaletteId)
                } else {
                    editor.remove(KEY_SELECTED_PALETTE_ID)
                }
                editor.apply()
            }

            MaterialLookPreference.setEnabled(context, effectiveMaterialLook)
            LiquidGlassPreference.setEnabled(context, effectiveLiquidGlass)
            DisplayPreferences.applyAppearancePackValues(context, pack)
        }
    }
}
