package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurCircular
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FilterTiltShift
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.settingsLiquidGlassSurface
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LiquidGlassSettings
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import kotlin.math.roundToInt

private enum class ValueDialogType {
    VIBRANCY,
    BLUR_RADIUS,
    MENU_BACKDROP_QUALITY,
    LENS_HEIGHT,
    LENS_AMOUNT,
    SURFACE_OPACITY,
    SELECTION_PILL_OPACITY,
    HIGHLIGHT_OPACITY,
}

private enum class ColorDialogType {
    SURFACE_TINT,
    SELECTION_PILL,
    HIGHLIGHT,
    TEXT_AND_ICON,
}

private fun GlassStyle.displayLabel(): String = when (this) {
    GlassStyle.LIQUID -> "Liquid Glass"
    GlassStyle.BLUR -> "Blur only"
    GlassStyle.TRANSPARENT -> "Transparent"
}

/**
 * Full-screen Liquid Glass settings screen with Main page and Advanced page,
 * matching the Convx layout, sections, order, rows, dialogs, colours, and sizes.
 */
@Composable
fun LiquidGlassSettingsScreen(
    isDark: Boolean,
    accentColor: Color,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAdvancedPage by rememberSaveable { mutableStateOf(false) }
    var activeValueDialog by remember { mutableStateOf<ValueDialogType?>(null) }
    var activeColorDialog by remember { mutableStateOf<ColorDialogType?>(null) }
    var showStyleDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (showAdvancedPage) {
            showAdvancedPage = false
        } else {
            onBack()
        }
    }

    val context = LocalContext.current
    val isAmoled = isAppInAmoledMode()
    val wpActive = isWallpaperActiveFor(WallpaperScreen.APPEARANCE, isDark = isDark, isAmoled = isAmoled)
    val screenBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val paintBg = if (wpActive) Color.Transparent else screenBg
    val cardFill = wallpaperLegibleCardColor(
        screen = WallpaperScreen.APPEARANCE,
        solidFallback = when {
            isAmoled -> MaterialTheme.colorScheme.surfaceContainer
            isDark -> MaterialTheme.colorScheme.surfaceContainerLow
            else -> MaterialTheme.colorScheme.surfaceContainerLowest
        },
        isDark = isDark,
        isAmoled = isAmoled
    )
    val labelColor = MaterialTheme.colorScheme.onSurface
    val secondaryLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val separatorColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.55f else 0.65f)

    val liveConfig = LiquidGlassSettings.resolveConfig(isDark)

    val headerHazeState = remember { HazeState() }
    val scrollState = rememberScrollState()
    val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)
    val largeTitleTopPadding = rememberIosLargeTitleContentTopPadding()
    val pageTitle = if (showAdvancedPage) "Advanced Glass" else "Liquid Glass"

    androidx.compose.runtime.CompositionLocalProvider(
        com.example.ui.components.LocalAppGlassHazeState provides (if (com.example.ui.theme.isRealGlassActive()) headerHazeState else null)
    ) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBg)
            .testTag(if (showAdvancedPage) "liquid_glass_advanced_screen" else "liquid_glass_main_screen"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(paintBg),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBg)
                    .then(
                        if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                            Modifier.hazeSource(state = headerHazeState, zIndex = 0f)
                        } else {
                            Modifier
                        }
                    ),
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = accentColor,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.APPEARANCE
                    )
                }
            }
            CompositionLocalProvider(
                LocalWallpaperScreen provides WallpaperScreen.APPEARANCE
            ) {
            DisablePlatformOverscroll {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .then(
                        if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                            Modifier.hazeSource(state = headerHazeState, zIndex = 1f)
                        } else {
                            Modifier
                        }
                    )
                    .iosElasticOverscroll()
                    .verticalScroll(scrollState)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(top = largeTitleTopPadding, start = 16.dp, end = 16.dp),
            ) {
                IosLargeTitleBlock(
                    title = pageTitle,
                    isCollapsed = isLargeTitleCollapsed,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 1. Preview card (LiquidGlassPreview), 190dp tall
                LiquidGlassPreview(
                    isDark = isDark,
                    config = liveConfig,
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (!showAdvancedPage) {
                    val haptics = rememberHaptics()
                    val useGlassEngineToggles = isGlassSupported() && LiquidGlassScopePreferences.controlsAndSlidersEnabled
                    SettingsGroupCard(cardFill = cardFill, isDark = isDark, isAmoled = isAmoled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Liquid Glass",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = labelColor,
                                modifier = Modifier.weight(1f),
                            )
                            val chipShape = RoundedCornerShape(percent = 50)
                            val chipBg = accentColor.copy(alpha = if (isDark) 0.18f else 0.12f)
                            val chipBorder = accentColor.copy(alpha = if (isDark) 0.55f else 0.42f)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(chipShape)
                                    .background(chipBg, chipShape)
                                    .border(0.75.dp, chipBorder, chipShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) {
                                        haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                        LiquidGlassSettings.resetAll(isDark = isDark, context = context)
                                        Toast.makeText(context, "Liquid Glass reset to defaults", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("btn_apply_kyant0_defaults"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Reset to Defaults",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accentColor,
                                    maxLines = 1,
                                )
                            }
                        }
                        SettingsRowDivider(separatorColor = separatorColor)
                        SettingsRow(
                            icon = Icons.Default.ZoomIn,
                            title = "Glass Text Magnifier",
                            subtitle = "Liquid glass loupe while dragging text cursor",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = {
                                val next = !liveConfig.glassTextMagnifierEnabled
                                haptics.play(Haptic.Select, HapticArea.TYPING_AND_INPUTS)
                                LiquidGlassSettings.setGlassTextMagnifierEnabled(context, next)
                            },
                            testTag = "row_glass_text_magnifier",
                            trailing = {
                                if (useGlassEngineToggles) {
                                    GlassRefractToggle(
                                        checked = liveConfig.glassTextMagnifierEnabled,
                                        onCheckedChange = {
                                            haptics.play(Haptic.Select, HapticArea.TYPING_AND_INPUTS)
                                            LiquidGlassSettings.setGlassTextMagnifierEnabled(context, it)
                                        },
                                        description = "Glass Text Magnifier",
                                        activeColor = accentColor,
                                        modifier = Modifier.testTag("toggle_glass_text_magnifier"),
                                    )
                                } else {
                                    IosSwitch(
                                        checked = liveConfig.glassTextMagnifierEnabled,
                                        isDark = isDark,
                                        onCheckedChange = {
                                            haptics.play(Haptic.Select, HapticArea.TYPING_AND_INPUTS)
                                            LiquidGlassSettings.setGlassTextMagnifierEnabled(context, it)
                                        },
                                    )
                                }
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)
                        SettingsRow(
                            icon = Icons.Default.Contrast,
                            title = "Dark Glass Edges",
                            subtitle = "Subtle dark rim contrast on light backgrounds",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = {
                                val next = !liveConfig.ios27DarkEdgesEnabled
                                haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                LiquidGlassSettings.setIos27DarkEdgesEnabled(context, next)
                            },
                            testTag = "row_ios27_dark_edges",
                            trailing = {
                                if (useGlassEngineToggles) {
                                    GlassRefractToggle(
                                        checked = liveConfig.ios27DarkEdgesEnabled,
                                        onCheckedChange = {
                                            haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                            LiquidGlassSettings.setIos27DarkEdgesEnabled(context, it)
                                        },
                                        description = "Dark Glass Edges",
                                        activeColor = accentColor,
                                        modifier = Modifier.testTag("toggle_ios27_dark_edges"),
                                    )
                                } else {
                                    IosSwitch(
                                        checked = liveConfig.ios27DarkEdgesEnabled,
                                        isDark = isDark,
                                        onCheckedChange = {
                                            haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                            LiquidGlassSettings.setIos27DarkEdgesEnabled(context, it)
                                        },
                                    )
                                }
                            },
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 2. Blur strength row (always visible and live for both engines)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Blur strength",
                        style = MaterialTheme.typography.titleMedium,
                        color = labelColor,
                    )
                    Text(
                        text = "${LiquidGlassSettings.blurRadius.coerceIn(0f, 24f).roundToInt()} dp",
                        style = MaterialTheme.typography.titleMedium,
                        color = secondaryLabelColor,
                        modifier = Modifier.testTag("liquid_glass_blur_strength_value"),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                GlassSlider(
                    value = LiquidGlassSettings.blurRadius.coerceIn(0f, 24f),
                    onValueChange = { newVal ->
                        LiquidGlassSettings.setBlurRadius(context, newVal)
                    },
                    valueRange = 0f..24f,
                    activeColor = accentColor,
                    inactiveColor = separatorColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("liquid_glass_blur_strength_slider"),
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2b. Master Glass Clarity control (Frosted <-> Balanced <-> Crystal Clear)
                val currentClarity = LiquidGlassSettings.glassClarity
                val clarityLabel = when {
                    currentClarity < -0.25f -> "Frosted"
                    currentClarity > 0.25f -> "Crystal Clear"
                    else -> "Balanced"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Glass Clarity",
                        style = MaterialTheme.typography.titleMedium,
                        color = labelColor,
                    )
                    Text(
                        text = clarityLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = secondaryLabelColor,
                        modifier = Modifier.testTag("liquid_glass_clarity_value"),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                GlassSlider(
                    value = currentClarity,
                    onValueChange = { newVal ->
                        LiquidGlassSettings.setGlassClarity(context, newVal)
                    },
                    valueRange = -1f..1f,
                    activeColor = accentColor,
                    inactiveColor = separatorColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("liquid_glass_clarity_slider"),
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Frosted",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryLabelColor,
                    )
                    Text(
                        text = "Balanced",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryLabelColor,
                    )
                    Text(
                        text = "Crystal Clear",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryLabelColor,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!showAdvancedPage) {
                    val haptic = LocalHapticFeedback.current
                    val scopePrefs = LiquidGlassScopePreferences
                    val useGlassToggles = isGlassSupported() && scopePrefs.controlsAndSlidersEnabled
                    val isAllOnPreset = scopePrefs.navAndHeaderEnabled &&
                        scopePrefs.recordsCardsEnabled &&
                        scopePrefs.dashboardAndToolsEnabled &&
                        scopePrefs.menusAndDialogsEnabled &&
                        scopePrefs.notificationCenterEnabled &&
                        scopePrefs.controlsAndSlidersEnabled &&
                        scopePrefs.newEntryFormsEnabled
                    val isNavOnlyPreset = scopePrefs.navAndHeaderEnabled &&
                        !scopePrefs.recordsCardsEnabled &&
                        !scopePrefs.dashboardAndToolsEnabled &&
                        !scopePrefs.menusAndDialogsEnabled &&
                        !scopePrefs.notificationCenterEnabled &&
                        !scopePrefs.controlsAndSlidersEnabled &&
                        !scopePrefs.newEntryFormsEnabled
                    val isBalancedPreset = scopePrefs.navAndHeaderEnabled &&
                        scopePrefs.recordsCardsEnabled &&
                        scopePrefs.dashboardAndToolsEnabled &&
                        scopePrefs.menusAndDialogsEnabled &&
                        scopePrefs.notificationCenterEnabled &&
                        scopePrefs.controlsAndSlidersEnabled &&
                        !scopePrefs.newEntryFormsEnabled

                    // 3. On the main page: "More controls" row
                    SettingsGroupTitle(
                        title = "More controls",
                        secondaryLabelColor = secondaryLabelColor,
                    )
                    SettingsGroupCard(cardFill = cardFill, isDark = isDark, isAmoled = isAmoled) {
                        SettingsRow(
                            icon = Icons.Default.Tune,
                            title = "Advanced glass settings",
                            subtitle = "Style, color, refraction and highlights",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = { showAdvancedPage = true },
                            testTag = "row_advanced_glass_settings",
                            trailing = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    ThemedIcon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = secondaryLabelColor,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            },
                        )
                    }

                    // 3b. Dedicated per-area Blur Controller
                    val blurAreas = remember {
                        listOf(
                            LiquidGlassArea.NAV_AND_HEADER to "Navigation & Header",
                            LiquidGlassArea.RECORDS_AND_CARDS to "Farmer Screen & Records",
                            LiquidGlassArea.MENUS_AND_DIALOGS to "Pop-up & Drop-down Menus",
                            LiquidGlassArea.NOTIFICATION_CENTER to "Notification Center",
                            LiquidGlassArea.DASHBOARD_AND_TOOLS to "Dashboard & Tools",
                            LiquidGlassArea.NEW_ENTRY_FORMS to "New Entry Forms",
                            LiquidGlassArea.CONTROLS_AND_SLIDERS to "Switches & Sliders",
                        )
                    }
                    val blurHaptics = rememberHaptics()
                    val hasCustomAreaBlur = blurAreas.any { (area, _) ->
                        scopePrefs.getAreaBlurOverrideDp(area) >= 0f
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, top = 16.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Blur Controller",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = secondaryLabelColor,
                        )
                        val resetShape = RoundedCornerShape(percent = 50)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(resetShape)
                                .background(
                                    color = if (hasCustomAreaBlur) {
                                        accentColor.copy(alpha = if (isDark) 0.20f else 0.12f)
                                    } else {
                                        Color.Transparent
                                    },
                                    shape = resetShape
                                )
                                .border(
                                    width = 0.75.dp,
                                    color = if (hasCustomAreaBlur) {
                                        accentColor.copy(alpha = if (isDark) 0.55f else 0.45f)
                                    } else {
                                        separatorColor.copy(alpha = 0.55f)
                                    },
                                    shape = resetShape
                                )
                                .clickable(enabled = hasCustomAreaBlur) {
                                    blurHaptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                    scopePrefs.resetAllAreaBlurs(context)
                                }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .testTag("blur_controller_reset_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Reset",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (hasCustomAreaBlur) accentColor else secondaryLabelColor,
                                maxLines = 1,
                            )
                        }
                    }
                    SettingsGroupCard(cardFill = cardFill, isDark = isDark, isAmoled = isAmoled) {
                        blurAreas.forEachIndexed { index, (area, areaLabel) ->
                            val overrideDp = scopePrefs.getAreaBlurOverrideDp(area)
                            val isAuto = overrideDp < 0f
                            val sliderValue = if (isAuto) {
                                LiquidGlassSettings.blurRadius.coerceIn(0f, 24f)
                            } else {
                                overrideDp.coerceIn(0f, 24f)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = areaLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = labelColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val badgeShape = RoundedCornerShape(percent = 50)
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(badgeShape)
                                            .background(
                                                color = if (isAuto) {
                                                    separatorColor.copy(alpha = 0.25f)
                                                } else {
                                                    accentColor.copy(alpha = if (isDark) 0.22f else 0.14f)
                                                },
                                                shape = badgeShape
                                            )
                                            .clickable(enabled = !isAuto) {
                                                blurHaptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                                scopePrefs.setAreaBlurOverrideDp(
                                                    context,
                                                    area,
                                                    LiquidGlassScopePreferences.AUTO_BLUR_DP
                                                )
                                            }
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                            .testTag("blur_controller_badge_${area.name.lowercase()}"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = if (isAuto) "Auto" else "${overrideDp.roundToInt()} dp",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isAuto) secondaryLabelColor else accentColor,
                                            maxLines = 1,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                GlassSlider(
                                    value = sliderValue,
                                    onValueChange = { newVal ->
                                        scopePrefs.setAreaBlurOverrideDp(context, area, newVal)
                                    },
                                    valueRange = 0f..24f,
                                    activeColor = accentColor,
                                    inactiveColor = separatorColor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("blur_controller_slider_${area.name.lowercase()}"),
                                )
                            }
                            if (index < blurAreas.lastIndex) {
                                SettingsRowDivider(separatorColor = separatorColor)
                            }
                        }
                    }

                    // 4. Dedicated "Liquid Glass Control" section (quick presets + 6 BaagBaan Boi areas)
                    SettingsGroupTitle(
                        title = "Liquid Glass Control",
                        secondaryLabelColor = secondaryLabelColor,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val presets = listOf(
                            Triple("All On", isAllOnPreset, "lg_scope_preset_all"),
                            Triple("Nav Only", isNavOnlyPreset, "lg_scope_preset_nav"),
                            Triple("Balanced", isBalancedPreset, "lg_scope_preset_balanced"),
                        )
                        presets.forEach { (label, active, tag) ->
                            val chipShape = RoundedCornerShape(percent = 50)
                            val chipBg by animateColorAsState(
                                targetValue = if (active) {
                                    accentColor.copy(alpha = if (isDark) 0.24f else 0.14f)
                                } else {
                                    cardFill
                                },
                                animationSpec = tween(160),
                                label = "ScopePresetBg",
                            )
                            val chipBorder = if (active) {
                                accentColor.copy(alpha = if (isDark) 0.70f else 0.60f)
                            } else {
                                separatorColor.copy(alpha = 0.65f)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(38.dp)
                                    .clip(chipShape)
                                    .background(chipBg, chipShape)
                                    .border(
                                        width = if (active) 1.dp else 0.75.dp,
                                        color = chipBorder,
                                        shape = chipShape,
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        when (tag) {
                                            "lg_scope_preset_all" -> scopePrefs.enableAll(context)
                                            "lg_scope_preset_nav" -> scopePrefs.enableNavOnly(context)
                                            else -> scopePrefs.resetDefaults(context)
                                        }
                                    }
                                    .testTag(tag),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (active) accentColor else labelColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    SettingsGroupCard(cardFill = cardFill, isDark = isDark, isAmoled = isAmoled) {
                        val renderScopeToggle: @Composable (Boolean, (Boolean) -> Unit, String, String) -> Unit =
                            { checked, onChange, description, tag ->
                                if (useGlassToggles) {
                                    GlassRefractToggle(
                                        checked = checked,
                                        onCheckedChange = onChange,
                                        description = description,
                                        activeColor = accentColor,
                                        modifier = Modifier.testTag(tag),
                                    )
                                } else {
                                    IosSwitch(
                                        checked = checked,
                                        isDark = isDark,
                                        onCheckedChange = onChange,
                                    )
                                }
                            }

                        SettingsRow(
                            icon = Icons.Default.ViewAgenda,
                            title = "Header & Bottom Bar",
                            subtitle = "Floating top headers, bottom navigation bar, and New Entry / Records pill switcher.",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = {
                                scopePrefs.setNavAndHeaderEnabled(context, !scopePrefs.navAndHeaderEnabled)
                            },
                            testTag = "row_lg_scope_nav_header",
                            trailing = {
                                renderScopeToggle(
                                    scopePrefs.navAndHeaderEnabled,
                                    { scopePrefs.setNavAndHeaderEnabled(context, it) },
                                    "Header & Bottom Bar Liquid Glass",
                                    "lg_scope_toggle_nav_header",
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        SettingsRow(
                            icon = Icons.Default.Layers,
                            title = "Records & Details",
                            subtitle = "Booking cards, summary cards, search/filter bars, and detail overlays.",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = {
                                scopePrefs.setRecordsCardsEnabled(context, !scopePrefs.recordsCardsEnabled)
                            },
                            testTag = "row_lg_scope_records",
                            trailing = {
                                renderScopeToggle(
                                    scopePrefs.recordsCardsEnabled,
                                    { scopePrefs.setRecordsCardsEnabled(context, it) },
                                    "Records & Details Liquid Glass",
                                    "lg_scope_toggle_records",
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        SettingsRow(
                            icon = Icons.Default.Dashboard,
                            title = "Dashboard & Tools",
                            subtitle = "Dashboard analytics cards, reminders, inventory, and contacts.",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = {
                                scopePrefs.setDashboardAndToolsEnabled(context, !scopePrefs.dashboardAndToolsEnabled)
                            },
                            testTag = "row_lg_scope_dashboard",
                            trailing = {
                                renderScopeToggle(
                                    scopePrefs.dashboardAndToolsEnabled,
                                    { scopePrefs.setDashboardAndToolsEnabled(context, it) },
                                    "Dashboard & Tools Liquid Glass",
                                    "lg_scope_toggle_dashboard",
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        SettingsRow(
                            icon = Icons.Default.Widgets,
                            title = "Popups & Menus",
                            subtitle = "Dropdown menus, profile menu, and in-window dialogs.",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = {
                                scopePrefs.setMenusAndDialogsEnabled(context, !scopePrefs.menusAndDialogsEnabled)
                            },
                            testTag = "row_lg_scope_menus",
                            trailing = {
                                renderScopeToggle(
                                    scopePrefs.menusAndDialogsEnabled,
                                    { scopePrefs.setMenusAndDialogsEnabled(context, it) },
                                    "Popups & Menus Liquid Glass",
                                    "lg_scope_toggle_menus",
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        SettingsRow(
                            icon = Icons.Default.Notifications,
                            title = "Notification Center",
                            subtitle = "Notification sheet and alert cards.",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = {
                                scopePrefs.setNotificationCenterEnabled(context, !scopePrefs.notificationCenterEnabled)
                            },
                            testTag = "row_lg_scope_notification_center",
                            trailing = {
                                renderScopeToggle(
                                    scopePrefs.notificationCenterEnabled,
                                    { scopePrefs.setNotificationCenterEnabled(context, it) },
                                    "Notification Center Liquid Glass",
                                    "lg_scope_toggle_notification_center",
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        SettingsRow(
                            icon = Icons.Default.ToggleOn,
                            title = "Switches & Sliders",
                            subtitle = "Refractive glass toggles and sliders across settings.",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = {
                                scopePrefs.setControlsAndSlidersEnabled(context, !scopePrefs.controlsAndSlidersEnabled)
                            },
                            testTag = "row_lg_scope_controls",
                            trailing = {
                                renderScopeToggle(
                                    scopePrefs.controlsAndSlidersEnabled,
                                    { scopePrefs.setControlsAndSlidersEnabled(context, it) },
                                    "Switches & Sliders Liquid Glass",
                                    "lg_scope_toggle_controls",
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        SettingsRow(
                            icon = Icons.Default.EditNote,
                            title = "New Entry Forms",
                            subtitle = "Optional glass styling on New Entry form cards and inputs (keeps Matte Studio solid when OFF).",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = {
                                scopePrefs.setNewEntryFormsEnabled(context, !scopePrefs.newEntryFormsEnabled)
                            },
                            testTag = "row_lg_scope_new_entry",
                            trailing = {
                                renderScopeToggle(
                                    scopePrefs.newEntryFormsEnabled,
                                    { scopePrefs.setNewEntryFormsEnabled(context, it) },
                                    "New Entry Forms Liquid Glass",
                                    "lg_scope_toggle_new_entry",
                                )
                            },
                        )
                    }
                } else {
                    // 3. On the advanced page: text "Advanced glass controls" (titleMedium,
                    // secondary label, 4dp start, 12dp bottom), then the three groups below.
                    val manualControlsEnabled = true
                    Text(
                        text = "Advanced glass controls",
                        style = MaterialTheme.typography.titleMedium,
                        color = secondaryLabelColor,
                        modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
                    )

                    // Group 1: "Effects"
                    SettingsGroupTitle(
                        title = "Effects",
                        secondaryLabelColor = secondaryLabelColor,
                    )
                    SettingsGroupCard(cardFill = cardFill, isDark = isDark, isAmoled = isAmoled) {
                        // a. Vibrancy
                        SettingsRow(
                            icon = Icons.Default.WbSunny,
                            title = "Vibrancy",
                            subtitle = "Color saturation of content behind the glass",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = { activeValueDialog = ValueDialogType.VIBRANCY },
                            testTag = "row_vibrancy",
                            trailing = {
                                TrailingValueText(
                                    text = "${(LiquidGlassSettings.vibrancy * 100f).roundToInt()}%",
                                    secondaryLabelColor = secondaryLabelColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // b. Blur radius
                        SettingsRow(
                            icon = Icons.Default.BlurOn,
                            title = "Blur radius",
                            subtitle = "Gaussian blur strength in density-independent pixels",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = { activeValueDialog = ValueDialogType.BLUR_RADIUS },
                            testTag = "row_blur_radius",
                            trailing = {
                                TrailingValueText(
                                    text = "${LiquidGlassSettings.blurRadius.roundToInt()} dp",
                                    secondaryLabelColor = secondaryLabelColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // c. Menu backdrop quality
                        SettingsRow(
                            icon = Icons.Default.HighQuality,
                            title = "Menu backdrop quality",
                            subtitle = "Capture resolution for popup menu glass",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = { activeValueDialog = ValueDialogType.MENU_BACKDROP_QUALITY },
                            testTag = "row_menu_backdrop_quality",
                            trailing = {
                                TrailingValueText(
                                    text = "${(LiquidGlassSettings.menuBackdropResolution * 100f).roundToInt()}%",
                                    secondaryLabelColor = secondaryLabelColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // d. Lens height
                        SettingsRow(
                            icon = Icons.Default.FilterTiltShift,
                            title = "Lens height",
                            subtitle = "Refraction depth of the glass curvature",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = { activeValueDialog = ValueDialogType.LENS_HEIGHT },
                            testTag = "row_lens_height",
                            trailing = {
                                TrailingValueText(
                                    text = "${(LiquidGlassSettings.lensHeight * 100f).roundToInt()}%",
                                    secondaryLabelColor = secondaryLabelColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // e. Lens amount
                        SettingsRow(
                            icon = Icons.Default.CenterFocusStrong,
                            title = "Lens amount",
                            subtitle = "Strength of light bending at glass edges",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = { activeValueDialog = ValueDialogType.LENS_AMOUNT },
                            testTag = "row_lens_amount",
                            trailing = {
                                TrailingValueText(
                                    text = "${(LiquidGlassSettings.lensAmount * 100f).roundToInt()}%",
                                    secondaryLabelColor = secondaryLabelColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // f. Chromatic aberration
                        SettingsRow(
                            icon = Icons.Default.BlurCircular,
                            title = "Chromatic aberration",
                            subtitle = "RGB color fringing on refracted edges",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = {
                                LiquidGlassSettings.setChromaticAberration(
                                    context,
                                    !LiquidGlassSettings.chromaticAberration
                                )
                            },
                            testTag = "row_chromatic_aberration",
                            trailing = {
                                IosSwitch(
                                    checked = LiquidGlassSettings.chromaticAberration,
                                    isDark = isDark,
                                    onCheckedChange = if (manualControlsEnabled) {
                                        { newValue ->
                                            LiquidGlassSettings.setChromaticAberration(context, newValue)
                                        }
                                    } else {
                                        null
                                    },
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // g. Depth effect
                        SettingsRow(
                            icon = Icons.Default.ViewInAr,
                            title = "Depth effect",
                            subtitle = "3D parallax depth inside the lens",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = {
                                LiquidGlassSettings.setDepthEffect(
                                    context,
                                    !LiquidGlassSettings.depthEffect
                                )
                            },
                            testTag = "row_depth_effect",
                            trailing = {
                                IosSwitch(
                                    checked = LiquidGlassSettings.depthEffect,
                                    isDark = isDark,
                                    onCheckedChange = if (manualControlsEnabled) {
                                        { newValue ->
                                            LiquidGlassSettings.setDepthEffect(context, newValue)
                                        }
                                    } else {
                                        null
                                    },
                                )
                            },
                        )
                    }

                    // Group 2: "Appearance"
                    SettingsGroupTitle(
                        title = "Appearance",
                        secondaryLabelColor = secondaryLabelColor,
                    )
                    SettingsGroupCard(cardFill = cardFill, isDark = isDark, isAmoled = isAmoled) {
                        // h. Surface tint
                        SettingsRow(
                            icon = Icons.Default.FormatColorFill,
                            title = "Surface tint",
                            subtitle = "Base color of the glass material",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = { activeColorDialog = ColorDialogType.SURFACE_TINT },
                            testTag = "row_surface_tint",
                            trailing = {
                                ColorSwatchCircle(
                                    color = liveConfig.surfaceTintColor,
                                    separatorColor = separatorColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // i. Surface opacity
                        SettingsRow(
                            icon = Icons.Default.Opacity,
                            title = "Surface opacity",
                            subtitle = "How opaque the glass tint appears",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = { activeValueDialog = ValueDialogType.SURFACE_OPACITY },
                            testTag = "row_surface_opacity",
                            trailing = {
                                TrailingValueText(
                                    text = "${(liveConfig.surfaceOpacity * 100f).roundToInt()}%",
                                    secondaryLabelColor = secondaryLabelColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // j. Glass style
                        SettingsRow(
                            icon = Icons.Default.Style,
                            title = "Glass style",
                            subtitle = "Liquid Glass, plain blur, or transparent",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = { showStyleDialog = true },
                            testTag = "row_glass_style",
                            trailing = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TrailingValueText(
                                        text = LiquidGlassSettings.glassStyle.displayLabel(),
                                        secondaryLabelColor = secondaryLabelColor,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    ThemedIcon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = secondaryLabelColor,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // k. Selection pill color
                        SettingsRow(
                            icon = Icons.Default.Palette,
                            title = "Selection pill color",
                            subtitle = "Active tab indicator color",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = { activeColorDialog = ColorDialogType.SELECTION_PILL },
                            testTag = "row_selection_pill_color",
                            trailing = {
                                ColorSwatchCircle(
                                    color = liveConfig.selectionPillColor,
                                    separatorColor = separatorColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // l. Selection pill opacity
                        SettingsRow(
                            icon = Icons.Default.Layers,
                            title = "Selection pill opacity",
                            subtitle = "How opaque the active tab pill appears",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = { activeValueDialog = ValueDialogType.SELECTION_PILL_OPACITY },
                            testTag = "row_selection_pill_opacity",
                            trailing = {
                                TrailingValueText(
                                    text = "${(liveConfig.selectionPillOpacity * 100f).roundToInt()}%",
                                    secondaryLabelColor = secondaryLabelColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // m. Highlight color
                        SettingsRow(
                            icon = Icons.Default.AutoAwesome,
                            title = "Highlight color",
                            subtitle = "Edge specular highlight color",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = { activeColorDialog = ColorDialogType.HIGHLIGHT },
                            testTag = "row_highlight_color",
                            trailing = {
                                ColorSwatchCircle(
                                    color = liveConfig.highlightColor,
                                    separatorColor = separatorColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // n. Highlight opacity
                        SettingsRow(
                            icon = Icons.Default.ColorLens,
                            title = "Highlight opacity",
                            subtitle = "Brightness of the edge highlight",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            enabled = manualControlsEnabled,
                            onClick = { activeValueDialog = ValueDialogType.HIGHLIGHT_OPACITY },
                            testTag = "row_highlight_opacity",
                            trailing = {
                                TrailingValueText(
                                    text = "${(liveConfig.highlightOpacity * 100f).roundToInt()}%",
                                    secondaryLabelColor = secondaryLabelColor,
                                )
                            },
                        )
                        SettingsRowDivider(separatorColor = separatorColor)

                        // o. Adaptive contrast
                        SettingsRow(
                            icon = Icons.Default.Contrast,
                            title = "Adaptive contrast",
                            subtitle = "Auto-switch text between black and white based on background",
                            accentColor = accentColor,
                            labelColor = labelColor,
                            secondaryLabelColor = secondaryLabelColor,
                            isDark = isDark,
                            onClick = {
                                LiquidGlassSettings.setAdaptiveContrast(
                                    context,
                                    !LiquidGlassSettings.adaptiveContrast
                                )
                            },
                            testTag = "row_adaptive_contrast",
                            trailing = {
                                IosSwitch(
                                    checked = LiquidGlassSettings.adaptiveContrast,
                                    isDark = isDark,
                                    onCheckedChange = { newValue ->
                                        LiquidGlassSettings.setAdaptiveContrast(context, newValue)
                                    },
                                )
                            },
                        )

                        // p. Text & icon color — Only shown when adaptiveContrast is false
                        if (!LiquidGlassSettings.adaptiveContrast) {
                            SettingsRowDivider(separatorColor = separatorColor)
                            SettingsRow(
                                icon = Icons.Default.FormatColorText,
                                title = "Text & icon color",
                                subtitle = "Color of labels and icons on glass (when adaptive is off)",
                                accentColor = accentColor,
                                labelColor = labelColor,
                                secondaryLabelColor = secondaryLabelColor,
                                isDark = isDark,
                                onClick = { activeColorDialog = ColorDialogType.TEXT_AND_ICON },
                                testTag = "row_text_and_icon_color",
                                trailing = {
                                    ColorSwatchCircle(
                                        color = liveConfig.glassTextColor,
                                        separatorColor = separatorColor,
                                    )
                                },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
            }
            }
        }

        // Lineless iOS 27 compact floating top bar with seamless progressive blur
        IosCompactFloatingTopBar(
            title = pageTitle,
            isCollapsed = isLargeTitleCollapsed,
            onBack = {
                if (showAdvancedPage) {
                    showAdvancedPage = false
                } else {
                    onBack()
                }
            },
            hazeState = headerHazeState,
            isDark = isDark,
            isAmoled = isDark,
            backButtonTestTag = "liquid_glass_back_button",
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }

    // 1. Value dialog (for rows a, b, c, d, e, i, l, n)
    val valueDialog = activeValueDialog
    if (valueDialog != null) {
        when (valueDialog) {
            ValueDialogType.VIBRANCY -> {
                GlassValueDialog(
                    title = "Vibrancy",
                    subtitle = "Color saturation of content behind the glass",
                    initialDisplayValue = (LiquidGlassSettings.vibrancy * 100f).roundToInt().toFloat(),
                    defaultDisplayValue = (LiquidGlassSettings.DEFAULT_VIBRANCY * 100f).roundToInt().toFloat(),
                    valueRange = 0f..200f,
                    step = 1f,
                    unitSuffix = "%",
                    cardFill = cardFill,
                    labelColor = labelColor,
                    secondaryLabelColor = secondaryLabelColor,
                    separatorColor = separatorColor,
                    accentColor = accentColor,
                    onDismiss = { activeValueDialog = null },
                    onSave = { displayVal ->
                        LiquidGlassSettings.setVibrancy(context, displayVal / 100f)
                    },
                )
            }

            ValueDialogType.BLUR_RADIUS -> {
                GlassValueDialog(
                    title = "Blur radius",
                    subtitle = "Gaussian blur strength in density-independent pixels",
                    initialDisplayValue = LiquidGlassSettings.blurRadius.coerceIn(0f, 24f).roundToInt().toFloat(),
                    defaultDisplayValue = LiquidGlassSettings.DEFAULT_BLUR_RADIUS.roundToInt().toFloat(),
                    valueRange = 0f..24f,
                    step = 1f,
                    unitSuffix = " dp",
                    cardFill = cardFill,
                    labelColor = labelColor,
                    secondaryLabelColor = secondaryLabelColor,
                    separatorColor = separatorColor,
                    accentColor = accentColor,
                    onDismiss = { activeValueDialog = null },
                    onSave = { displayVal ->
                        LiquidGlassSettings.setBlurRadius(context, displayVal)
                    },
                )
            }

            ValueDialogType.MENU_BACKDROP_QUALITY -> {
                GlassValueDialog(
                    title = "Menu backdrop quality",
                    subtitle = "Capture resolution for popup menu glass",
                    initialDisplayValue = (LiquidGlassSettings.menuBackdropResolution * 100f).roundToInt().toFloat(),
                    defaultDisplayValue = (LiquidGlassSettings.DEFAULT_MENU_BACKDROP_RESOLUTION * 100f).roundToInt().toFloat(),
                    valueRange = 30f..100f,
                    step = 5f,
                    unitSuffix = "%",
                    cardFill = cardFill,
                    labelColor = labelColor,
                    secondaryLabelColor = secondaryLabelColor,
                    separatorColor = separatorColor,
                    accentColor = accentColor,
                    onDismiss = { activeValueDialog = null },
                    onSave = { displayVal ->
                        LiquidGlassSettings.setMenuBackdropResolution(context, displayVal / 100f)
                    },
                )
            }

            ValueDialogType.LENS_HEIGHT -> {
                GlassValueDialog(
                    title = "Lens height",
                    subtitle = "Refraction depth of the glass curvature",
                    initialDisplayValue = (LiquidGlassSettings.lensHeight * 100f).roundToInt().toFloat(),
                    defaultDisplayValue = (LiquidGlassSettings.DEFAULT_LENS_HEIGHT * 100f).roundToInt().toFloat(),
                    valueRange = 0f..200f,
                    step = 1f,
                    unitSuffix = "%",
                    cardFill = cardFill,
                    labelColor = labelColor,
                    secondaryLabelColor = secondaryLabelColor,
                    separatorColor = separatorColor,
                    accentColor = accentColor,
                    onDismiss = { activeValueDialog = null },
                    onSave = { displayVal ->
                        LiquidGlassSettings.setLensHeight(context, displayVal / 100f)
                    },
                )
            }

            ValueDialogType.LENS_AMOUNT -> {
                GlassValueDialog(
                    title = "Lens amount",
                    subtitle = "Strength of light bending at glass edges",
                    initialDisplayValue = (LiquidGlassSettings.lensAmount * 100f).roundToInt().toFloat(),
                    defaultDisplayValue = (LiquidGlassSettings.DEFAULT_LENS_AMOUNT * 100f).roundToInt().toFloat(),
                    valueRange = 0f..200f,
                    step = 1f,
                    unitSuffix = "%",
                    cardFill = cardFill,
                    labelColor = labelColor,
                    secondaryLabelColor = secondaryLabelColor,
                    separatorColor = separatorColor,
                    accentColor = accentColor,
                    onDismiss = { activeValueDialog = null },
                    onSave = { displayVal ->
                        LiquidGlassSettings.setLensAmount(context, displayVal / 100f)
                    },
                )
            }

            ValueDialogType.SURFACE_OPACITY -> {
                GlassValueDialog(
                    title = "Surface opacity",
                    subtitle = "How opaque the glass tint appears",
                    initialDisplayValue = (liveConfig.surfaceOpacity * 100f).roundToInt().toFloat(),
                    defaultDisplayValue = (LiquidGlassSettings.defaultSurfaceOpacity(isDark) * 100f).roundToInt().toFloat(),
                    valueRange = 0f..100f,
                    step = 1f,
                    unitSuffix = "%",
                    cardFill = cardFill,
                    labelColor = labelColor,
                    secondaryLabelColor = secondaryLabelColor,
                    separatorColor = separatorColor,
                    accentColor = accentColor,
                    onDismiss = { activeValueDialog = null },
                    onSave = { displayVal ->
                        LiquidGlassSettings.setSurfaceOpacity(context, displayVal / 100f)
                    },
                )
            }

            ValueDialogType.SELECTION_PILL_OPACITY -> {
                GlassValueDialog(
                    title = "Selection pill opacity",
                    subtitle = "How opaque the active tab pill appears",
                    initialDisplayValue = (liveConfig.selectionPillOpacity * 100f).roundToInt().toFloat(),
                    defaultDisplayValue = (LiquidGlassSettings.defaultSelectionPillOpacity(isDark) * 100f).roundToInt().toFloat(),
                    valueRange = 0f..100f,
                    step = 1f,
                    unitSuffix = "%",
                    cardFill = cardFill,
                    labelColor = labelColor,
                    secondaryLabelColor = secondaryLabelColor,
                    separatorColor = separatorColor,
                    accentColor = accentColor,
                    onDismiss = { activeValueDialog = null },
                    onSave = { displayVal ->
                        LiquidGlassSettings.setSelectionPillOpacity(context, displayVal / 100f)
                    },
                )
            }

            ValueDialogType.HIGHLIGHT_OPACITY -> {
                GlassValueDialog(
                    title = "Highlight opacity",
                    subtitle = "Brightness of the edge highlight",
                    initialDisplayValue = (liveConfig.highlightOpacity * 100f).roundToInt().toFloat(),
                    defaultDisplayValue = (LiquidGlassSettings.defaultHighlightOpacity(isDark) * 100f).roundToInt().toFloat(),
                    valueRange = 0f..100f,
                    step = 1f,
                    unitSuffix = "%",
                    cardFill = cardFill,
                    labelColor = labelColor,
                    secondaryLabelColor = secondaryLabelColor,
                    separatorColor = separatorColor,
                    accentColor = accentColor,
                    onDismiss = { activeValueDialog = null },
                    onSave = { displayVal ->
                        LiquidGlassSettings.setHighlightOpacity(context, displayVal / 100f)
                    },
                )
            }
        }
    }

    // 2. Colour dialog (GlassColorPickerDialog)
    val colorDialog = activeColorDialog
    if (colorDialog != null) {
        when (colorDialog) {
            ColorDialogType.SURFACE_TINT -> {
                GlassColorPickerDialog(
                    title = "Surface tint",
                    initialColor = liveConfig.surfaceTintColor,
                    defaultColor = LiquidGlassSettings.defaultSurfaceTintColor(isDark),
                    isDark = isDark,
                    accentColor = accentColor,
                    onDismiss = { activeColorDialog = null },
                    onDone = { selectedColor, isReset ->
                        if (isReset) {
                            LiquidGlassSettings.setSurfaceTintColor(context, 0)
                        } else {
                            LiquidGlassSettings.setSurfaceTintColor(context, selectedColor.toArgb())
                        }
                    },
                )
            }

            ColorDialogType.SELECTION_PILL -> {
                GlassColorPickerDialog(
                    title = "Selection pill color",
                    initialColor = liveConfig.selectionPillColor,
                    defaultColor = LiquidGlassSettings.defaultSelectionPillColor(isDark),
                    isDark = isDark,
                    accentColor = accentColor,
                    onDismiss = { activeColorDialog = null },
                    onDone = { selectedColor, isReset ->
                        if (isReset) {
                            LiquidGlassSettings.setSelectionPillColor(context, 0)
                        } else {
                            LiquidGlassSettings.setSelectionPillColor(context, selectedColor.toArgb())
                        }
                    },
                )
            }

            ColorDialogType.HIGHLIGHT -> {
                GlassColorPickerDialog(
                    title = "Highlight color",
                    initialColor = liveConfig.highlightColor,
                    defaultColor = LiquidGlassSettings.defaultHighlightColor(isDark),
                    isDark = isDark,
                    accentColor = accentColor,
                    onDismiss = { activeColorDialog = null },
                    onDone = { selectedColor, isReset ->
                        if (isReset) {
                            LiquidGlassSettings.setHighlightColor(context, 0)
                        } else {
                            LiquidGlassSettings.setHighlightColor(context, selectedColor.toArgb())
                        }
                    },
                )
            }

            ColorDialogType.TEXT_AND_ICON -> {
                GlassColorPickerDialog(
                    title = "Text & icon color",
                    initialColor = liveConfig.glassTextColor,
                    defaultColor = LiquidGlassSettings.defaultGlassTextColor(isDark),
                    isDark = isDark,
                    accentColor = accentColor,
                    onDismiss = { activeColorDialog = null },
                    onDone = { selectedColor, isReset ->
                        if (isReset) {
                            LiquidGlassSettings.setGlassTextColor(context, 0)
                        } else {
                            LiquidGlassSettings.setGlassTextColor(context, selectedColor.toArgb())
                        }
                    },
                )
            }
        }
    }

    // 3. Glass style dialog (row j)
    if (showStyleDialog) {
        GlassStyleDialog(
            currentStyle = LiquidGlassSettings.glassStyle,
            cardFill = cardFill,
            labelColor = labelColor,
            accentColor = accentColor,
            isDark = isDark,
            onDismiss = { showStyleDialog = false },
            onSelectStyle = { style ->
                LiquidGlassSettings.setGlassStyle(context, style)
                showStyleDialog = false
            },
        )
    }
    }
}

@Composable
private fun SettingsGroupTitle(
    title: String,
    secondaryLabelColor: Color,
) {
    Text(
        text = title.uppercase(),
        fontSize = 13.sp,
        letterSpacing = 0.6.sp,
        color = secondaryLabelColor,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 6.dp),
    )
}

@Composable
private fun SettingsGroupCard(
    cardFill: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    content: @Composable () -> Unit,
) {
    val cardShape = appSmallShape()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .settingsLiquidGlassSurface(
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
            ),
    ) {
        content()
    }
}

@Composable
private fun SettingsRowDivider(
    separatorColor: Color,
) {
    HorizontalDivider(
        modifier = Modifier.padding(start = 60.dp),
        thickness = 0.5.dp,
        color = separatorColor,
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    labelColor: Color,
    secondaryLabelColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    testTag: String,
    enabled: Boolean = true,
    trailing: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressedBg = if (enabled && isPressed) {
        if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .background(pressedBg)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .alpha(if (enabled) 1f else 0.45f)
            .padding(horizontal = 16.dp, vertical = 11.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Icon tile: 30dp square, 7dp corners, accent background, 18dp white icon centred
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(iconTileColor(icon, accentColor, isDark)),
            contentAlignment = Alignment.Center,
        ) {
            val solidTileState = remember { mutableStateOf<ImageVector?>(icon) }
            CompositionLocalProvider(LocalSolidIconTileState provides solidTileState) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // 14dp gap before the text column
        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Normal,
                color = labelColor,
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                color = secondaryLabelColor,
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        trailing()
    }
}

@Composable
private fun TrailingValueText(
    text: String,
    secondaryLabelColor: Color,
) {
    Text(
        text = text,
        fontSize = 17.sp,
        fontWeight = FontWeight.Normal,
        color = secondaryLabelColor,
    )
}

@Composable
private fun ColorSwatchCircle(
    color: Color,
    separatorColor: Color,
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, separatorColor, CircleShape),
    )
}

/**
 * iOS switch (51dp x 31dp).
 * Switch ON: #34C759
 * Switch OFF: #E9E9EA (light) / #39393D (dark)
 */
@Composable
private fun IosSwitch(
    checked: Boolean,
    isDark: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
) {
    GlassRefractToggle(
        checked = checked,
        onCheckedChange = onCheckedChange,
        activeColor = Color(0xFF34C759),
        inactiveColor = if (isDark) Color(0xFF39393D) else Color(0xFFE9E9EA),
    )
}

/**
 * Value dialog (for rows a, b, c, d, e, i, l, n):
 * Rounded 28dp, card fill colour, 24dp padding.
 * Title (titleLarge), 8dp spacer, subtitle (bodyMedium secondary), 20dp spacer,
 * current value (headlineMedium semibold, centred), 12dp spacer,
 * GlassSlider, 16dp spacer.
 * Bottom row: "Reset" on the left, "Cancel" and "Done" on the right in accent.
 */
@Composable
private fun GlassValueDialog(
    title: String,
    subtitle: String,
    initialDisplayValue: Float,
    defaultDisplayValue: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    unitSuffix: String,
    cardFill: Color,
    labelColor: Color,
    secondaryLabelColor: Color,
    separatorColor: Color,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit,
) {
    fun snapToStep(raw: Float): Float {
        val clamped = raw.coerceIn(valueRange.start, valueRange.endInclusive)
        if (step <= 0f) return clamped
        val steps = ((clamped - valueRange.start) / step).roundToInt()
        return (valueRange.start + steps * step).coerceIn(valueRange.start, valueRange.endInclusive)
    }

    var currentVal by remember { mutableFloatStateOf(snapToStep(initialDisplayValue)) }

    MorphDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .width(320.dp)
                .morphDialogGlassSurface(
                    shape = appCardShape(),
                    solidFallbackColor = cardFill
                )
                .padding(24.dp)
                .testTag("glass_value_dialog"),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = labelColor,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryLabelColor,
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "${currentVal.roundToInt()}$unitSuffix",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = labelColor,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("glass_value_dialog_readout"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            GlassSlider(
                value = currentVal,
                onValueChange = { raw ->
                    currentVal = snapToStep(raw)
                },
                valueRange = valueRange,
                activeColor = accentColor,
                inactiveColor = separatorColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("glass_value_dialog_slider"),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Reset",
                    color = accentColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            currentVal = snapToStep(defaultDisplayValue)
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("glass_value_dialog_reset"),
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Cancel",
                        color = accentColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("glass_value_dialog_cancel"),
                    )

                    Text(
                        text = "Done",
                        color = accentColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onSave(currentVal)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("glass_value_dialog_done"),
                    )
                }
            }
        }
    }
}

/**
 * Glass style dialog (row j):
 * Rounded 28dp, card fill colour, 24dp padding.
 * Title "Glass style", 16dp spacer.
 * Three rows (48dp min height): "Liquid Glass", "Blur only", "Transparent".
 * Selected row is semibold with a check icon in accent on the right.
 * Tapping a row selects it and closes the dialog.
 * "Cancel" at the bottom right in accent.
 */
@Composable
private fun GlassStyleDialog(
    currentStyle: GlassStyle,
    cardFill: Color,
    labelColor: Color,
    accentColor: Color,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onSelectStyle: (GlassStyle) -> Unit,
) {
    MorphDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .width(320.dp)
                .morphDialogGlassSurface(
                    shape = appCardShape(),
                    solidFallbackColor = cardFill
                )
                .padding(24.dp)
                .testTag("glass_style_dialog"),
        ) {
            Text(
                text = "Glass style",
                style = MaterialTheme.typography.titleLarge,
                color = labelColor,
            )

            Spacer(modifier = Modifier.height(16.dp))

            GlassStyle.entries.forEach { style ->
                val isSelected = style == currentStyle
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val pressedBg = if (isPressed) {
                    if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                } else {
                    Color.Transparent
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(appSmallShape())
                        .background(pressedBg)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onSelectStyle(style) },
                        )
                        .padding(horizontal = 8.dp)
                        .testTag("glass_style_option_${style.name.lowercase()}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = style.displayLabel(),
                        fontSize = 17.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = labelColor,
                    )
                    if (isSelected) {
                        ThemedIcon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = accentColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    text = "Cancel",
                    color = accentColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("glass_style_dialog_cancel"),
                )
            }
        }
    }
}
