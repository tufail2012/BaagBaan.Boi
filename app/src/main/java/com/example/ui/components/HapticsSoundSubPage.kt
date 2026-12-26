package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.components.security.SettingsInsetDivider
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.security.LocalSettingsGlassBackdrop
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.SettingsInsetRow
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.HapticScopePreferences
import com.example.ui.theme.HapticStrength
import com.example.ui.theme.HapticStyle
import com.example.ui.theme.TouchSoundPreset
import kotlin.math.roundToInt
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

private data class HapticAreaRowSpec(
    val area: HapticArea,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tileColor: Color,
    val testTag: String
)

/**
 * Dedicated Haptics & Sound Liquid Glass Studio sub-page opened from Display & Identity:
 * - Zero custom wallpaper (solid matte canvas)
 * - Master Haptic Feedback switch
 * - Real Nav-Bar Liquid Glass 3-segment drag pill (Subtle | Crisp | Rich) with live preview buzz
 * - Optional ultra-soft Tactile UI Click Sound toggle
 * - Quick preset chips (All On | Essential | Nav Only) + 6 per-area haptic toggles
 */
@Composable
fun HapticsSoundSubPage(
    isDark: Boolean,
    isAmoled: Boolean,
    currentAccentColor: Color,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    val context = LocalContext.current
    val customHaptics = rememberHaptics()
    val scrollState = rememberScrollState()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val primaryTextColor = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant

    val hapticsEnabled = DisplayPreferences.hapticsEnabled
    val activeStrength = DisplayPreferences.hapticStrength
    val activeHapticStyle = HapticScopePreferences.hapticStyle
    val activeSoundPreset = HapticScopePreferences.touchSoundPreset
    val soundVolume = HapticScopePreferences.touchSoundVolume
    val clickSoundEnabled = activeSoundPreset != TouchSoundPreset.NONE || DisplayPreferences.tactileClickSoundEnabled

    val wpActive = isWallpaperActiveFor(WallpaperScreen.APPEARANCE, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else flatBgColor
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor) {
        {
            drawRect(paintBgColor)
            drawContent()
        }
    }
    val headerHazeState = remember { HazeState() }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val controlsBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val vendoredControlsBackdrop = remember(controlsBackdrop) { controlsBackdrop.asVendoredBackdrop() }
    val headerShape = RoundedCornerShape(percent = 50)

    val areaSpecs = remember {
        listOf(
            HapticAreaRowSpec(
                area = HapticArea.NAV_AND_PILLS,
                title = "Navigation & Glass Pills",
                subtitle = "Bottom bar, drag pills & wheel rollers",
                icon = Icons.Default.Swipe,
                tileColor = Color(0xFF007AFF),
                testTag = "haptic_area_nav_and_pills"
            ),
            HapticAreaRowSpec(
                area = HapticArea.BUTTONS_AND_ACTIONS,
                title = "Buttons & Actions",
                subtitle = "Save, edit, delete, share & header buttons",
                icon = Icons.Default.SmartButton,
                tileColor = Color(0xFF5856D6),
                testTag = "haptic_area_buttons_and_actions"
            ),
            HapticAreaRowSpec(
                area = HapticArea.SWITCHES_AND_SLIDERS,
                title = "Switches & Sliders",
                subtitle = "Refractive toggles & sliders across settings",
                icon = Icons.Default.ToggleOn,
                tileColor = Color(0xFF34C759),
                testTag = "haptic_area_switches_and_sliders"
            ),
            HapticAreaRowSpec(
                area = HapticArea.CARDS_AND_GESTURES,
                title = "Cards & Gestures",
                subtitle = "Booking cards, long-presses & bottom sheets",
                icon = Icons.Default.TouchApp,
                tileColor = Color(0xFFFF9500),
                testTag = "haptic_area_cards_and_gestures"
            ),
            HapticAreaRowSpec(
                area = HapticArea.SUCCESS_AND_ALERTS,
                title = "Success & Alerts",
                subtitle = "Save confirmations, paid status & errors",
                icon = Icons.Default.CheckCircle,
                tileColor = Color(0xFF10B981),
                testTag = "haptic_area_success_and_alerts"
            ),
            HapticAreaRowSpec(
                area = HapticArea.TYPING_AND_INPUTS,
                title = "Typing & Form Inputs",
                subtitle = "Ultra-light micro-tick while typing in forms",
                icon = Icons.Default.Keyboard,
                tileColor = Color(0xFFEC4899),
                testTag = "haptic_area_typing_and_inputs"
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .testTag("haptics_sound_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Non-cyclic background layer for glass toggles & segmented drag pill.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
                    .layerBackdrop(controlsBackdrop)
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = currentAccentColor,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.APPEARANCE
                    )
                }
            }

            val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)
            CompositionLocalProvider(
                LocalWallpaperScreen provides WallpaperScreen.APPEARANCE,
                LocalSettingsGlassBackdrop provides vendoredControlsBackdrop
            ) {
            DisablePlatformOverscroll {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter)
                    .iosElasticOverscroll()
                    .verticalScroll(scrollState)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberIosLargeTitleContentTopPadding(),
                        bottom = navBarBottom + 28.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IosLargeTitleBlock(
                    title = "Haptics & Sound",
                    subtitle = "Strength, click audio & per-area feel",
                    isCollapsed = isLargeTitleCollapsed
                )

                // 1. Master Haptics & Sound Card
                SettingsInsetGroup(
                    title = "Master Haptics & Sound",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    SettingsInsetRow(
                        icon = Icons.Default.Vibration,
                        tileColor = Color(0xFFFF9500),
                        title = "Haptic Feedback",
                        subtitle = if (hapticsEnabled) {
                            "${activeStrength.label} strength · ${HapticScopePreferences.activeCount()}/6 areas active"
                        } else {
                            "Off · Vibration disabled across app"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = hapticsEnabled,
                                onCheckedChange = { enabled ->
                                    DisplayPreferences.setHapticsEnabled(context, enabled)
                                    if (enabled) customHaptics.playStrengthPreview(Haptic.ToggleOn, activeStrength)
                                },
                                modifier = Modifier.testTag("haptics_master_switch"),
                                description = "Master Haptic Feedback",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = {
                            val next = !hapticsEnabled
                            DisplayPreferences.setHapticsEnabled(context, next)
                            if (next) customHaptics.playStrengthPreview(Haptic.ToggleOn, activeStrength)
                        },
                        enableClickHaptic = false
                    )

                    SettingsInsetDivider()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (hapticsEnabled) 1f else 0.45f)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = currentAccentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Haptic Strength",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = primaryTextColor
                                )
                            }
                            Text(
                                text = when (activeStrength) {
                                    HapticStrength.SUBTLE -> "Gentle tap"
                                    HapticStrength.CRISP -> "Balanced default"
                                    HapticStrength.RICH -> "Deep tactile"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = secondaryTextColor
                            )
                        }

                        val strengthSegments = remember {
                            listOf(
                                Triple(HapticStrength.SUBTLE, "Subtle", "haptic_strength_subtle"),
                                Triple(HapticStrength.CRISP, "Crisp", "haptic_strength_crisp"),
                                Triple(HapticStrength.RICH, "Rich", "haptic_strength_rich")
                            )
                        }
                        val selectedStrengthIndex = strengthSegments
                            .indexOfFirst { it.first == activeStrength }
                            .coerceAtLeast(0)

                        SegmentedLiquidGlassPill(
                            segments = strengthSegments,
                            selectedIndex = selectedStrengthIndex,
                            onSelect = { strength ->
                                DisplayPreferences.setHapticStrength(context, strength)
                                customHaptics.playStrengthPreview(Haptic.Select, strength)
                            },
                            onPreviewSegment = { strength ->
                                customHaptics.playStrengthPreview(Haptic.Tick, strength)
                            },
                            suppressDefaultHaptics = true,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "haptic_strength_glass_pill"
                        )
                    }

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = if (clickSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        tileColor = Color(0xFF007AFF),
                        title = "Tactile UI Click Sound",
                        subtitle = if (activeSoundPreset != TouchSoundPreset.NONE) {
                            "${activeSoundPreset.displayName} · ${(soundVolume * 100f).roundToInt()}% volume"
                        } else {
                            "Off · Silent taps"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = clickSoundEnabled,
                                onCheckedChange = { enabled ->
                                    val nextPreset = if (enabled) {
                                        if (activeSoundPreset == TouchSoundPreset.NONE) TouchSoundPreset.IOS_POP else activeSoundPreset
                                    } else {
                                        TouchSoundPreset.NONE
                                    }
                                    HapticScopePreferences.setTouchSoundPreset(context, nextPreset)
                                    if (enabled) customHaptics.playSoundPreview(nextPreset, soundVolume)
                                },
                                modifier = Modifier.testTag("tactile_click_sound_switch"),
                                description = "Tactile UI Click Sound",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = {
                            val nextEnabled = !clickSoundEnabled
                            val nextPreset = if (nextEnabled) {
                                if (activeSoundPreset == TouchSoundPreset.NONE) TouchSoundPreset.IOS_POP else activeSoundPreset
                            } else {
                                TouchSoundPreset.NONE
                            }
                            HapticScopePreferences.setTouchSoundPreset(context, nextPreset)
                            if (nextEnabled) customHaptics.playSoundPreview(nextPreset, soundVolume)
                        },
                        enableClickHaptic = false
                    )
                }

                // 2. Haptic Style Selector (4 tactile feel curves)
                SettingsInsetGroup(
                    title = "Haptic Style",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (hapticsEnabled) 1f else 0.45f)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val styles = HapticStyle.entries
                        styles.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { style ->
                                    val selected = style == activeHapticStyle
                                    HapticStyleOptionCard(
                                        style = style,
                                        selected = selected,
                                        accentColor = currentAccentColor,
                                        isDark = isDark,
                                        isAmoled = isAmoled,
                                        enabled = hapticsEnabled,
                                        onClick = {
                                            HapticScopePreferences.setHapticStyle(context, style)
                                            customHaptics.playStylePreview(Haptic.Select, style)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Touch Sound Selector (Off + 4 procedural PCM presets + Volume GlassSlider)
                SettingsInsetGroup(
                    title = "Touch Sound",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        TouchSoundPreset.entries.forEachIndexed { index, preset ->
                            if (index > 0) SettingsInsetDivider()
                            val selected = preset == activeSoundPreset
                            val (presetIcon, presetTint) = when (preset) {
                                TouchSoundPreset.NONE -> Icons.Default.VolumeOff to Color(0xFF64748B)
                                TouchSoundPreset.LIQUID_DROP -> Icons.Default.WaterDrop to Color(0xFF0EA5E9)
                                TouchSoundPreset.IOS_POP -> Icons.Default.TouchApp to Color(0xFF6366F1)
                                TouchSoundPreset.MECHANICAL_CLICK -> Icons.Default.Bolt to Color(0xFFF59E0B)
                                TouchSoundPreset.ORCHARD_WOOD -> Icons.Default.MusicNote to Color(0xFF10B981)
                            }
                            SettingsInsetRow(
                                icon = presetIcon,
                                tileColor = presetTint,
                                title = preset.displayName,
                                subtitle = preset.subtitle,
                                trailingContent = {
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(currentAccentColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            ThemedIcon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = if (currentAccentColor.luminance() > 0.5f) Color.Black else Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    HapticScopePreferences.setTouchSoundPreset(context, preset)
                                    if (preset != TouchSoundPreset.NONE) {
                                        customHaptics.playSoundPreview(preset, soundVolume)
                                    } else {
                                        customHaptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    }
                                },
                                enableClickHaptic = false,
                                testTag = "touch_sound_preset_${preset.name.lowercase()}"
                            )
                        }

                        AnimatedVisibility(
                            visible = activeSoundPreset != TouchSoundPreset.NONE,
                            enter = expandVertically(tween(180)) + fadeIn(tween(160)),
                            exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SettingsInsetDivider()
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Sound Volume",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = primaryTextColor
                                        )
                                        Text(
                                            text = "${(soundVolume * 100f).roundToInt()}%",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = currentAccentColor
                                        )
                                    }
                                    GlassSlider(
                                        value = soundVolume,
                                        onValueChange = { nextVol ->
                                            HapticScopePreferences.setTouchSoundVolume(context, nextVol)
                                        },
                                        onValueChangeFinished = {
                                            customHaptics.playSoundPreview(
                                                preset = HapticScopePreferences.touchSoundPreset,
                                                volume = HapticScopePreferences.touchSoundVolume
                                            )
                                        },
                                        valueRange = HapticScopePreferences.MIN_TOUCH_SOUND_VOLUME..HapticScopePreferences.MAX_TOUCH_SOUND_VOLUME,
                                        activeColor = currentAccentColor,
                                        backdrop = controlsBackdrop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("touch_sound_volume_slider")
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Haptic Control (Where Active) Card
                SettingsInsetGroup(
                    title = "Haptic Control (Where Active)",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (hapticsEnabled) 1f else 0.45f)
                    ) {
                        // Quick preset chips row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HapticPresetChip(
                                label = "All On",
                                selected = HapticScopePreferences.isAllOnPreset(),
                                accentColor = currentAccentColor,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                enabled = hapticsEnabled,
                                testTag = "haptic_preset_all_on",
                                onClick = {
                                    HapticScopePreferences.applyAllOn(context)
                                    customHaptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            HapticPresetChip(
                                label = "Essential",
                                selected = HapticScopePreferences.isEssentialPreset(),
                                accentColor = currentAccentColor,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                enabled = hapticsEnabled,
                                testTag = "haptic_preset_essential",
                                onClick = {
                                    HapticScopePreferences.applyEssential(context)
                                    customHaptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            HapticPresetChip(
                                label = "Nav Only",
                                selected = HapticScopePreferences.isNavOnlyPreset(),
                                accentColor = currentAccentColor,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                enabled = hapticsEnabled,
                                testTag = "haptic_preset_nav_only",
                                onClick = {
                                    HapticScopePreferences.applyNavOnly(context)
                                    customHaptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        areaSpecs.forEach { spec ->
                            SettingsInsetDivider()
                            val checked = HapticScopePreferences.isEnabled(spec.area)
                            SettingsInsetRow(
                                icon = spec.icon,
                                tileColor = spec.tileColor,
                                title = spec.title,
                                subtitle = spec.subtitle,
                                trailingContent = {
                                    GlassRefractToggle(
                                        checked = checked,
                                        enabled = hapticsEnabled,
                                        onCheckedChange = { enabled ->
                                            HapticScopePreferences.setAreaEnabled(context, spec.area, enabled)
                                        },
                                        modifier = Modifier.testTag(spec.testTag),
                                        description = spec.title,
                                        activeColor = currentAccentColor,
                                        backdrop = controlsBackdrop
                                    )
                                },
                                onClick = if (hapticsEnabled) {
                                    {
                                        val next = !checked
                                        HapticScopePreferences.setAreaEnabled(context, spec.area, next)
                                        if (next) {
                                            customHaptics.play(Haptic.ToggleOn, spec.area)
                                        }
                                    }
                                } else {
                                    null
                                },
                                enableClickHaptic = false
                            )
                        }
                    }
                }

                // Subtle note about ringer mode for sound
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = secondaryTextColor.copy(alpha = 0.72f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Tactile click audio respects Silent & Vibrate modes and never interrupts quiet environments.",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = secondaryTextColor.copy(alpha = 0.80f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
            }
            }
        }

        val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)
        IosCompactFloatingTopBar(
            title = "Haptics & Sound",
            isCollapsed = isLargeTitleCollapsed,
            onBack = onBack,
            hazeState = headerHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "haptics_sound_back_button",
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun HapticPresetChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = when {
            selected -> accentColor
            isAmoled -> Color(0xFF1E1E24)
            isDark -> Color.White.copy(alpha = 0.08f)
            else -> Color(0xFFEEEEF3)
        },
        animationSpec = tween(160),
        label = "HapticPresetBg_$testTag"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            selected -> if (accentColor.luminance() > 0.5f) Color.Black else Color.White
            isDark || isAmoled -> Color.White.copy(alpha = 0.85f)
            else -> Color(0xFF1F2937)
        },
        animationSpec = tween(160),
        label = "HapticPresetText_$testTag"
    )
    val border = if (selected) {
        null
    } else {
        BorderStroke(
            width = 0.75.dp,
            color = if (isDark || isAmoled) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.07f)
        )
    }

    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = bg,
        border = border,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(percent = 50))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HapticStyleOptionCard(
    style: HapticStyle,
    selected: Boolean,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val icon = when (style) {
        HapticStyle.TAPTIC_CRISP -> Icons.Default.TouchApp
        HapticStyle.SOFT_VELVET -> Icons.Default.Spa
        HapticStyle.MECHANICAL_THOCK -> Icons.Default.Bolt
        HapticStyle.ORGANIC_PULSE -> Icons.Default.Waves
    }
    val iconTint = when (style) {
        HapticStyle.TAPTIC_CRISP -> Color(0xFF007AFF)
        HapticStyle.SOFT_VELVET -> Color(0xFFAF52DE)
        HapticStyle.MECHANICAL_THOCK -> Color(0xFFF59E0B)
        HapticStyle.ORGANIC_PULSE -> Color(0xFF10B981)
    }
    val bgColor by animateColorAsState(
        targetValue = when {
            selected -> accentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f)
            isAmoled -> Color(0xFF1C1C22)
            isDark -> Color.White.copy(alpha = 0.06f)
            else -> Color(0xFFF4F5F8)
        },
        animationSpec = tween(160),
        label = "HapticStyleCardBg_${style.name}"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            selected -> accentColor.copy(alpha = 0.85f)
            isDark || isAmoled -> Color.White.copy(alpha = 0.12f)
            else -> Color.Black.copy(alpha = 0.08f)
        },
        animationSpec = tween(160),
        label = "HapticStyleCardBorder_${style.name}"
    )
    val primaryText = if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
    val secondaryText = if (isDark || isAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)

    Surface(
        shape = shape,
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 0.75.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("haptic_style_card_${style.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(iconTint.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) iconTint.copy(alpha = 0.95f) else iconTint,
                        modifier = Modifier.size(17.dp)
                    )
                }
                if (selected) {
                    ThemedIcon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = style.displayName,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = style.subtitle,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = secondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
