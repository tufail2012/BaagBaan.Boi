package com.example.ui.components

import android.content.Context
import com.example.ui.AppThemeMode
import com.example.ui.theme.AppFontFamilyOption
import com.example.ui.theme.CardShadowLevel
import com.example.ui.theme.CornerRoundnessPreset
import com.example.ui.theme.DateDisplayFormat
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.FontVisibilityLevel
import com.example.ui.theme.HeaderStyle
import com.example.ui.theme.InputFieldStyleOption
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassSettings
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.MotionStyle
import com.example.ui.theme.NavBarStyle
import com.example.ui.theme.NavIndicatorStyle
import com.example.ui.theme.NumberGrouping
import com.example.ui.theme.ReceiptTemplateStyle
import com.example.ui.theme.TabTransitionStyle
import com.example.ui.theme.UiDensity
import org.json.JSONObject

/**
 * Central JSON serializer/deserializer for exporting and importing all appearance preferences
 * (Phase 1, Phase 2, and Phase 3). Intentionally excludes wallpaper image data and URIs.
 */
object AppearanceExport {
    const val SCHEMA_VERSION = 1

    // Centralized JSON keys so they are easy to find and evolve.
    const val KEY_SCHEMA_VERSION = "schemaVersion"
    const val KEY_THEME_MODE = "themeMode"
    const val KEY_PURE_BLACK_ENABLED = "pureBlackEnabled"
    const val KEY_SELECTED_COLOR_HEX = "selectedColorHex"
    const val KEY_SELECTED_PALETTE_ID = "selectedPaletteId"
    const val KEY_MATERIAL_LOOK_ENABLED = "materialLookEnabled"
    const val KEY_LIQUID_GLASS_ENABLED = "liquidGlassEnabled"
    const val KEY_CORNER_ROUNDNESS_PRESET = "cornerRoundnessPreset"
    const val KEY_CUSTOM_CORNER_DP = "customCornerDp"
    const val KEY_STANDARD_MATERIAL_SHAPES = "standardMaterialShapes"
    const val KEY_FONT_FAMILY = "fontFamily"
    const val KEY_FONT_SCALE_MULTIPLIER = "fontScaleMultiplier"
    const val KEY_FONT_VISIBILITY_LEVEL = "fontVisibilityLevel"
    const val KEY_CUSTOM_TEXT_COLOR_ARGB = "customTextColorArgb"
    const val KEY_MOTION_STYLE = "motionStyle"
    const val KEY_TAB_TRANSITION_STYLE = "tabTransitionStyle"
    const val KEY_ANIMATION_SPEED = "animationSpeed"
    const val KEY_ANIMATIONS_ENABLED = "animationsEnabled"
    // Phase 1
    const val KEY_PAGE_ANIMATIONS_ENABLED = "pageAnimationsEnabled"
    const val KEY_POPUP_ANIMATIONS_ENABLED = "popupAnimationsEnabled"
    const val KEY_DIALOG_ANIMATIONS_ENABLED = "dialogAnimationsEnabled"
    const val KEY_KEYSTROKE_PULSE_ENABLED = "keystrokePulseEnabled"
    const val KEY_FIELD_LIQUID_CUTOUT = "fieldLiquidCutoutEnabled"
    const val KEY_BORDER_BEAM = "borderBeamEnabled"
    const val KEY_KRAFT_EFFECTS = "kraftEffectsEnabled"
    const val KEY_RUBBER_TEXT = "rubberTextEnabled"
    const val KEY_SHARED_ELEMENT_CARD_MORPH = "sharedElementCardMorphEnabled"
    const val KEY_PAYMENT_BAR_ANIMATION = "paymentBarAnimationEnabled"
    const val KEY_SCROLL_CARD_ANIMATION = "scrollCardAnimationEnabled"
    const val KEY_COMPLETION_BURST_ANIMATION = "completionBurstAnimationEnabled"
    const val KEY_SQUISHY_CARD_OVERSCROLL = "squishyCardOverscrollEnabled"
    const val KEY_PROGRESSIVE_EDGE_BLUR = "progressiveEdgeBlurEnabled"
    const val KEY_GLASS_TEXT_MAGNIFIER = LiquidGlassSettings.KEY_GLASS_TEXT_MAGNIFIER
    const val KEY_IOS27_DARK_EDGES_ENABLED = LiquidGlassSettings.KEY_IOS27_DARK_EDGES_ENABLED
    const val KEY_OPTICAL_FOLD_ENGINE_ENABLED = LiquidGlassSettings.KEY_OPTICAL_FOLD_ENGINE_ENABLED
    // Phase 2
    const val KEY_CUSTOM_ACCENT_ARGB = "customAccentArgb"
    const val KEY_NAV_SHOW_LABELS = "navShowLabels"
    const val KEY_NAV_INDICATOR_STYLE = "navIndicatorStyle"
    const val KEY_HEADER_STYLE = "headerStyle"
    const val KEY_NAV_BAR_STYLE = "navBarStyle"
    const val KEY_CARD_SHADOW_LEVEL = "cardShadowLevel"
    const val KEY_CARD_BORDER_ENABLED = "cardBorderEnabled"
    const val KEY_DENSITY_LEVEL = "densityLevel"
    const val KEY_INPUT_FIELD_STYLE = "inputFieldStyle"
    const val KEY_SECTION_ACCENT_ENABLED = "sectionAccentEnabled"
    // Phase 3
    const val KEY_NUMBER_GROUPING = "numberGrouping"
    const val KEY_DATE_DISPLAY_FORMAT = "dateDisplayFormat"
    const val KEY_DIALOG_SCRIM_ALPHA = "dialogScrimAlpha"
    const val KEY_ACTIVE_PROFILE_ID = "activeAppearanceProfileId"
    const val KEY_RECEIPT_TEMPLATE_STYLE = "receiptTemplateStyle"

    data class ParsedLook(
        val themeMode: AppThemeMode,
        val pureBlackEnabled: Boolean,
        val selectedColorHex: String,
        val selectedPaletteId: String?,
        val materialLookEnabled: Boolean,
        val liquidGlassEnabled: Boolean,
        val cornerRoundnessPreset: CornerRoundnessPreset,
        val customCornerDp: Float?,
        val standardMaterialShapes: Boolean,
        val fontFamily: AppFontFamilyOption,
        val fontScaleMultiplier: Float,
        val fontVisibilityLevel: FontVisibilityLevel,
        val customTextColorArgb: Int,
        val motionStyle: MotionStyle,
        val tabTransitionStyle: TabTransitionStyle,
        val animationSpeed: Float,
        val animationsEnabled: Boolean,
        val pageAnimationsEnabled: Boolean,
        val popupAnimationsEnabled: Boolean,
        val dialogAnimationsEnabled: Boolean,
        val keystrokePulseEnabled: Boolean,
        val customAccentArgb: Int,
        val navShowLabels: Boolean,
        val navIndicatorStyle: NavIndicatorStyle,
        val cardShadowLevel: CardShadowLevel,
        val cardBorderEnabled: Boolean,
        val densityLevel: UiDensity,
        val inputFieldStyle: InputFieldStyleOption,
        val sectionAccentEnabled: Boolean,
        val numberGrouping: NumberGrouping,
        val dateDisplayFormat: DateDisplayFormat,
        val dialogScrimAlpha: Float,
        val activeAppearanceProfileId: String?,
        val receiptTemplateStyle: ReceiptTemplateStyle,
        val headerStyle: HeaderStyle = HeaderStyle.SPLIT_ISLAND,
        val navBarStyle: NavBarStyle = NavBarStyle.CLASSIC_PILL,
        val fieldLiquidCutoutEnabled: Boolean = true,
        val borderBeamEnabled: Boolean = true,
        val kraftEffectsEnabled: Boolean = true,
        val rubberTextEnabled: Boolean = true,
        val sharedElementCardMorphEnabled: Boolean = true,
        val paymentBarAnimationEnabled: Boolean = true,
        val scrollCardAnimationEnabled: Boolean = true,
        val completionBurstAnimationEnabled: Boolean = true,
        val squishyCardOverscrollEnabled: Boolean = true,
        val progressiveEdgeBlurEnabled: Boolean = true,
        val glassTextMagnifierEnabled: Boolean = true,
        val ios27DarkEdgesEnabled: Boolean = true,
        val opticalFoldEngineEnabled: Boolean = true
    )

    sealed class ParseResult {
        data class Success(val look: ParsedLook) : ParseResult()
        data class Error(val message: String) : ParseResult()
    }

    /**
     * Serializes the active appearance preferences into a pretty-printed JSON string.
     * Wallpaper image bytes/URIs are intentionally omitted.
     */
    fun exportJson(
        themeMode: AppThemeMode,
        pureBlackEnabled: Boolean,
        selectedColorHex: String,
        selectedPaletteId: String?
    ): String {
        val json = JSONObject()
        json.put(KEY_SCHEMA_VERSION, SCHEMA_VERSION)
        json.put(KEY_THEME_MODE, themeMode.name)
        json.put(KEY_PURE_BLACK_ENABLED, pureBlackEnabled)
        json.put(KEY_SELECTED_COLOR_HEX, selectedColorHex)
        json.put(KEY_SELECTED_PALETTE_ID, selectedPaletteId ?: JSONObject.NULL)
        json.put(KEY_MATERIAL_LOOK_ENABLED, MaterialLookPreference.enabled)
        json.put(KEY_LIQUID_GLASS_ENABLED, LiquidGlassPreference.enabled)
        json.put(KEY_CORNER_ROUNDNESS_PRESET, DisplayPreferences.cornerRoundnessPreset.id)
        json.put(KEY_CUSTOM_CORNER_DP, DisplayPreferences.customCornerDp?.toDouble() ?: JSONObject.NULL)
        json.put(KEY_STANDARD_MATERIAL_SHAPES, DisplayPreferences.standardMaterialShapes)
        json.put(KEY_FONT_FAMILY, DisplayPreferences.selectedFontFamily.id)
        json.put(KEY_FONT_SCALE_MULTIPLIER, DisplayPreferences.fontScaleMultiplier.toDouble())
        json.put(KEY_FONT_VISIBILITY_LEVEL, DisplayPreferences.fontVisibilityLevel.id)
        json.put(KEY_CUSTOM_TEXT_COLOR_ARGB, DisplayPreferences.customTextColorArgb)
        json.put(KEY_MOTION_STYLE, DisplayPreferences.motionStyle.id)
        json.put(KEY_TAB_TRANSITION_STYLE, DisplayPreferences.tabTransitionStyle.id)
        json.put(KEY_ANIMATION_SPEED, DisplayPreferences.animationSpeed.toDouble())
        json.put(KEY_ANIMATIONS_ENABLED, DisplayPreferences.animationsEnabled)
        // Phase 1
        json.put(KEY_PAGE_ANIMATIONS_ENABLED, DisplayPreferences.pageAnimationsEnabled)
        json.put(KEY_POPUP_ANIMATIONS_ENABLED, DisplayPreferences.popupAnimationsEnabled)
        json.put(KEY_DIALOG_ANIMATIONS_ENABLED, DisplayPreferences.dialogAnimationsEnabled)
        json.put(KEY_KEYSTROKE_PULSE_ENABLED, DisplayPreferences.keystrokePulseEnabled)
        // Phase 2
        json.put(KEY_CUSTOM_ACCENT_ARGB, DisplayPreferences.customAccentArgb)
        json.put(KEY_NAV_SHOW_LABELS, DisplayPreferences.navShowLabels)
        json.put(KEY_NAV_INDICATOR_STYLE, DisplayPreferences.navIndicatorStyle.id)
        json.put(KEY_CARD_SHADOW_LEVEL, DisplayPreferences.cardShadowLevel.id)
        json.put(KEY_CARD_BORDER_ENABLED, DisplayPreferences.cardBorderEnabled)
        json.put(KEY_DENSITY_LEVEL, DisplayPreferences.densityLevel.id)
        json.put(KEY_INPUT_FIELD_STYLE, DisplayPreferences.inputFieldStyle.id)
        json.put(KEY_SECTION_ACCENT_ENABLED, DisplayPreferences.sectionAccentEnabled)
        // Phase 3
        json.put(KEY_NUMBER_GROUPING, DisplayPreferences.numberGrouping.id)
        json.put(KEY_DATE_DISPLAY_FORMAT, DisplayPreferences.dateDisplayFormat.id)
        json.put(KEY_DIALOG_SCRIM_ALPHA, DisplayPreferences.dialogScrimAlpha.toDouble())
        json.put(KEY_ACTIVE_PROFILE_ID, DisplayPreferences.activeAppearanceProfileId ?: JSONObject.NULL)
        json.put(KEY_RECEIPT_TEMPLATE_STYLE, DisplayPreferences.receiptTemplateStyle.id)
        json.put(KEY_HEADER_STYLE, DisplayPreferences.headerStyle.id)
        json.put(KEY_NAV_BAR_STYLE, DisplayPreferences.navBarStyle.id)
        json.put(KEY_FIELD_LIQUID_CUTOUT, DisplayPreferences.fieldLiquidCutoutEnabled)
        json.put(KEY_BORDER_BEAM, DisplayPreferences.borderBeamEnabled)
        json.put(KEY_KRAFT_EFFECTS, DisplayPreferences.kraftEffectsEnabled)
        json.put(KEY_RUBBER_TEXT, DisplayPreferences.rubberTextEnabled)
        json.put(KEY_SHARED_ELEMENT_CARD_MORPH, DisplayPreferences.sharedElementCardMorphEnabled)
        json.put(KEY_PAYMENT_BAR_ANIMATION, DisplayPreferences.paymentBarAnimationEnabled)
        json.put(KEY_SCROLL_CARD_ANIMATION, DisplayPreferences.scrollCardAnimationEnabled)
        json.put(KEY_COMPLETION_BURST_ANIMATION, DisplayPreferences.completionBurstAnimationEnabled)
        json.put(KEY_SQUISHY_CARD_OVERSCROLL, DisplayPreferences.squishyCardOverscrollEnabled)
        json.put(KEY_PROGRESSIVE_EDGE_BLUR, DisplayPreferences.progressiveEdgeBlurEnabled)
        json.put(KEY_GLASS_TEXT_MAGNIFIER, LiquidGlassSettings.glassTextMagnifierEnabled)
        json.put(KEY_IOS27_DARK_EDGES_ENABLED, LiquidGlassSettings.ios27DarkEdgesEnabled)
        json.put(KEY_OPTICAL_FOLD_ENGINE_ENABLED, LiquidGlassSettings.opticalFoldEngineEnabled)
        return json.toString(2)
    }

    /**
     * Parses and validates an imported appearance JSON string using org.json.
     * Checks schemaVersion first, ignores unknown keys, and fills missing keys with defaults.
     */
    fun parseAndValidate(rawJson: String): ParseResult {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return ParseResult.Error("Paste appearance JSON before importing.")
        }

        val json = try {
            JSONObject(trimmed)
        } catch (_: Exception) {
            return ParseResult.Error("Invalid JSON format. Nothing was changed.")
        }

        if (!json.has(KEY_SCHEMA_VERSION) || json.isNull(KEY_SCHEMA_VERSION)) {
            return ParseResult.Error("Missing schemaVersion. Nothing was changed.")
        }
        val version = try {
            json.getInt(KEY_SCHEMA_VERSION)
        } catch (_: Exception) {
            return ParseResult.Error("Invalid schemaVersion value. Nothing was changed.")
        }
        if (version != SCHEMA_VERSION) {
            return ParseResult.Error("Unsupported schemaVersion ($version). Expected $SCHEMA_VERSION.")
        }

        val themeModeName = optNonBlankString(json, KEY_THEME_MODE)
        val themeMode = AppThemeMode.entries.firstOrNull { it.name == themeModeName } ?: AppThemeMode.SYSTEM
        val selectedPaletteId = if (json.has(KEY_SELECTED_PALETTE_ID) && !json.isNull(KEY_SELECTED_PALETTE_ID)) {
            json.optString(KEY_SELECTED_PALETTE_ID, "").takeIf { it.isNotBlank() }
        } else {
            null
        }
        val customCornerDp = if (json.has(KEY_CUSTOM_CORNER_DP) && !json.isNull(KEY_CUSTOM_CORNER_DP)) {
            json.optDouble(KEY_CUSTOM_CORNER_DP, Double.NaN)
                .takeIf { !it.isNaN() && !it.isInfinite() }
                ?.toFloat()
                ?.coerceIn(DisplayPreferences.MIN_CORNER_DP, DisplayPreferences.MAX_CORNER_DP)
        } else {
            null
        }
        val activeProfileId = if (json.has(KEY_ACTIVE_PROFILE_ID) && !json.isNull(KEY_ACTIVE_PROFILE_ID)) {
            json.optString(KEY_ACTIVE_PROFILE_ID, "").takeIf { it.isNotBlank() }
        } else {
            null
        }

        val materialEnabled = json.optBoolean(KEY_MATERIAL_LOOK_ENABLED, true)
        val liquidGlassEnabled = json.optBoolean(KEY_LIQUID_GLASS_ENABLED, false) && !materialEnabled

        val parsed = ParsedLook(
            themeMode = themeMode,
            pureBlackEnabled = json.optBoolean(KEY_PURE_BLACK_ENABLED, false),
            selectedColorHex = optNonBlankString(json, KEY_SELECTED_COLOR_HEX) ?: "#E53935",
            selectedPaletteId = selectedPaletteId,
            materialLookEnabled = materialEnabled,
            liquidGlassEnabled = liquidGlassEnabled,
            cornerRoundnessPreset = CornerRoundnessPreset.fromId(optNonBlankString(json, KEY_CORNER_ROUNDNESS_PRESET)),
            customCornerDp = customCornerDp,
            standardMaterialShapes = json.optBoolean(KEY_STANDARD_MATERIAL_SHAPES, false),
            fontFamily = AppFontFamilyOption.fromId(optNonBlankString(json, KEY_FONT_FAMILY)),
            fontScaleMultiplier = optFloat(json, KEY_FONT_SCALE_MULTIPLIER, 1.0f)
                .coerceIn(DisplayPreferences.MIN_FONT_SCALE, DisplayPreferences.MAX_FONT_SCALE),
            fontVisibilityLevel = FontVisibilityLevel.fromId(optNonBlankString(json, KEY_FONT_VISIBILITY_LEVEL)),
            customTextColorArgb = json.optInt(KEY_CUSTOM_TEXT_COLOR_ARGB, 0),
            motionStyle = MotionStyle.fromId(optNonBlankString(json, KEY_MOTION_STYLE)),
            tabTransitionStyle = TabTransitionStyle.fromId(optNonBlankString(json, KEY_TAB_TRANSITION_STYLE)),
            animationSpeed = optFloat(json, KEY_ANIMATION_SPEED, 1.0f)
                .coerceIn(DisplayPreferences.MIN_ANIMATION_SPEED, DisplayPreferences.MAX_ANIMATION_SPEED),
            animationsEnabled = json.optBoolean(KEY_ANIMATIONS_ENABLED, true),
            pageAnimationsEnabled = json.optBoolean(KEY_PAGE_ANIMATIONS_ENABLED, true),
            popupAnimationsEnabled = json.optBoolean(KEY_POPUP_ANIMATIONS_ENABLED, true),
            dialogAnimationsEnabled = json.optBoolean(KEY_DIALOG_ANIMATIONS_ENABLED, true),
            keystrokePulseEnabled = json.optBoolean(KEY_KEYSTROKE_PULSE_ENABLED, true),
            customAccentArgb = json.optInt(KEY_CUSTOM_ACCENT_ARGB, 0),
            navShowLabels = json.optBoolean(KEY_NAV_SHOW_LABELS, true),
            navIndicatorStyle = NavIndicatorStyle.fromId(optNonBlankString(json, KEY_NAV_INDICATOR_STYLE)),
            cardShadowLevel = CardShadowLevel.fromId(optNonBlankString(json, KEY_CARD_SHADOW_LEVEL)),
            cardBorderEnabled = json.optBoolean(KEY_CARD_BORDER_ENABLED, true),
            densityLevel = UiDensity.fromId(optNonBlankString(json, KEY_DENSITY_LEVEL)),
            inputFieldStyle = InputFieldStyleOption.fromId(optNonBlankString(json, KEY_INPUT_FIELD_STYLE)),
            sectionAccentEnabled = json.optBoolean(KEY_SECTION_ACCENT_ENABLED, true),
            numberGrouping = NumberGrouping.fromId(optNonBlankString(json, KEY_NUMBER_GROUPING)),
            dateDisplayFormat = DateDisplayFormat.fromId(optNonBlankString(json, KEY_DATE_DISPLAY_FORMAT)),
            dialogScrimAlpha = optFloat(json, KEY_DIALOG_SCRIM_ALPHA, DisplayPreferences.DEFAULT_DIALOG_SCRIM_ALPHA)
                .coerceIn(DisplayPreferences.MIN_DIALOG_SCRIM_ALPHA, DisplayPreferences.MAX_DIALOG_SCRIM_ALPHA),
            activeAppearanceProfileId = activeProfileId,
            receiptTemplateStyle = ReceiptTemplateStyle.fromId(optNonBlankString(json, KEY_RECEIPT_TEMPLATE_STYLE)),
            headerStyle = HeaderStyle.fromId(optNonBlankString(json, KEY_HEADER_STYLE)),
            navBarStyle = NavBarStyle.fromId(optNonBlankString(json, KEY_NAV_BAR_STYLE)),
            fieldLiquidCutoutEnabled = json.optBoolean(KEY_FIELD_LIQUID_CUTOUT, true),
            borderBeamEnabled = json.optBoolean(KEY_BORDER_BEAM, true),
            kraftEffectsEnabled = json.optBoolean(KEY_KRAFT_EFFECTS, true),
            rubberTextEnabled = json.optBoolean(KEY_RUBBER_TEXT, true),
            sharedElementCardMorphEnabled = json.optBoolean(KEY_SHARED_ELEMENT_CARD_MORPH, true),
            paymentBarAnimationEnabled = json.optBoolean(KEY_PAYMENT_BAR_ANIMATION, true),
            scrollCardAnimationEnabled = json.optBoolean(KEY_SCROLL_CARD_ANIMATION, true),
            completionBurstAnimationEnabled = json.optBoolean(KEY_COMPLETION_BURST_ANIMATION, true),
            squishyCardOverscrollEnabled = json.optBoolean(KEY_SQUISHY_CARD_OVERSCROLL, true),
            progressiveEdgeBlurEnabled = json.optBoolean(KEY_PROGRESSIVE_EDGE_BLUR, true),
            glassTextMagnifierEnabled = json.optBoolean(KEY_GLASS_TEXT_MAGNIFIER, true),
            ios27DarkEdgesEnabled = json.optBoolean(KEY_IOS27_DARK_EDGES_ENABLED, true),
            opticalFoldEngineEnabled = json.optBoolean(KEY_OPTICAL_FOLD_ENGINE_ENABLED, true)
        )
        return ParseResult.Success(parsed)
    }

    fun applyImportedLook(
        context: Context,
        look: ParsedLook,
        onSelectThemeMode: (AppThemeMode) -> Unit,
        onSetPureBlackEnabled: (Boolean) -> Unit,
        onSelectColorHex: (String) -> Unit,
        onSelectPaletteId: (String?) -> Unit
    ) {
        onSelectThemeMode(look.themeMode)
        onSetPureBlackEnabled(look.pureBlackEnabled)
        onSelectColorHex(look.selectedColorHex)
        onSelectPaletteId(look.selectedPaletteId)
        MaterialLookPreference.setEnabled(context, look.materialLookEnabled)
        LiquidGlassPreference.setEnabled(context, look.liquidGlassEnabled)

        DisplayPreferences.setCornerRoundnessPreset(context, look.cornerRoundnessPreset)
        if (look.customCornerDp != null) {
            DisplayPreferences.setCustomCornerDp(context, look.customCornerDp)
        }
        DisplayPreferences.setStandardMaterialShapes(context, look.standardMaterialShapes)
        DisplayPreferences.setFontFamily(context, look.fontFamily)
        DisplayPreferences.setFontScaleMultiplier(context, look.fontScaleMultiplier)
        DisplayPreferences.setFontVisibilityLevel(context, look.fontVisibilityLevel)
        DisplayPreferences.setCustomTextColor(context, look.customTextColorArgb)
        DisplayPreferences.setMotionStyle(context, look.motionStyle)
        DisplayPreferences.setTabTransitionStyle(context, look.tabTransitionStyle)
        DisplayPreferences.setAnimationSpeed(context, look.animationSpeed)
        DisplayPreferences.setAnimationsEnabled(context, look.animationsEnabled)
        // Phase 1
        DisplayPreferences.setPageAnimationsEnabled(context, look.pageAnimationsEnabled)
        DisplayPreferences.setPopupAnimationsEnabled(context, look.popupAnimationsEnabled)
        DisplayPreferences.setDialogAnimationsEnabled(context, look.dialogAnimationsEnabled)
        DisplayPreferences.setKeystrokePulseEnabled(context, look.keystrokePulseEnabled)
        // Phase 2
        DisplayPreferences.setCustomAccentArgb(context, look.customAccentArgb)
        DisplayPreferences.setNavShowLabels(context, look.navShowLabels)
        DisplayPreferences.setNavIndicatorStyle(context, look.navIndicatorStyle)
        DisplayPreferences.setCardShadowLevel(context, look.cardShadowLevel)
        DisplayPreferences.setCardBorderEnabled(context, look.cardBorderEnabled)
        DisplayPreferences.setDensityLevel(context, look.densityLevel)
        DisplayPreferences.setInputFieldStyle(context, look.inputFieldStyle)
        DisplayPreferences.setSectionAccentEnabled(context, look.sectionAccentEnabled)
        // Phase 3
        DisplayPreferences.setNumberGrouping(context, look.numberGrouping)
        DisplayPreferences.setDateDisplayFormat(context, look.dateDisplayFormat)
        DisplayPreferences.setDialogScrimAlpha(context, look.dialogScrimAlpha)
        DisplayPreferences.setActiveAppearanceProfileId(context, look.activeAppearanceProfileId)
        DisplayPreferences.setReceiptTemplateStyle(context, look.receiptTemplateStyle)
        DisplayPreferences.setHeaderStyle(context, look.headerStyle)
        DisplayPreferences.setNavBarStyle(context, look.navBarStyle)
        DisplayPreferences.setFieldLiquidCutoutEnabled(context, look.fieldLiquidCutoutEnabled)
        DisplayPreferences.setBorderBeamEnabled(context, look.borderBeamEnabled)
        DisplayPreferences.setKraftEffectsEnabled(context, look.kraftEffectsEnabled)
        DisplayPreferences.setRubberTextEnabled(context, look.rubberTextEnabled)
        DisplayPreferences.setSharedElementCardMorphEnabled(context, look.sharedElementCardMorphEnabled)
        DisplayPreferences.setPaymentBarAnimationEnabled(context, look.paymentBarAnimationEnabled)
        DisplayPreferences.setScrollCardAnimationEnabled(context, look.scrollCardAnimationEnabled)
        DisplayPreferences.setCompletionBurstAnimationEnabled(context, look.completionBurstAnimationEnabled)
        DisplayPreferences.setSquishyCardOverscrollEnabled(context, look.squishyCardOverscrollEnabled)
        DisplayPreferences.setProgressiveEdgeBlurEnabled(context, look.progressiveEdgeBlurEnabled)
        LiquidGlassSettings.setGlassTextMagnifierEnabled(context, look.glassTextMagnifierEnabled)
        LiquidGlassSettings.setIos27DarkEdgesEnabled(context, look.ios27DarkEdgesEnabled)
        LiquidGlassSettings.setOpticalFoldEngineEnabled(context, look.opticalFoldEngineEnabled)
    }

    private fun optNonBlankString(json: JSONObject, key: String): String? {
        if (!json.has(key) || json.isNull(key)) return null
        return json.optString(key, "").takeIf { it.isNotBlank() }
    }

    private fun optFloat(json: JSONObject, key: String, fallback: Float): Float {
        if (!json.has(key) || json.isNull(key)) return fallback
        val v = json.optDouble(key, Double.NaN)
        return if (!v.isNaN() && !v.isInfinite()) v.toFloat() else fallback
    }
}
