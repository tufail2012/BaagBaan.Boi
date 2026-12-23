package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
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
import com.example.ui.components.security.SettingsInsetDivider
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
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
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
    val clickSoundEnabled = DisplayPreferences.tactileClickSoundEnabled

    val paintBackdrop: ContentDrawScope.() -> Unit = remember(flatBgColor) {
        {
            drawRect(flatBgColor)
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
            .background(flatBgColor)
            .testTag("haptics_sound_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Sibling non-cyclic flat backdrop for glass toggles & segmented drag pill.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(controlsBackdrop)
                    .background(flatBgColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(scrollState)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberScrollUnderHeaderTopPadding() + 10.dp,
                        bottom = navBarBottom + 28.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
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
                        icon = Icons.Default.VolumeUp,
                        tileColor = Color(0xFF007AFF),
                        title = "Tactile UI Click Sound",
                        subtitle = "Ultra-soft micro-tick when dragging glass pills & switching",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = clickSoundEnabled,
                                onCheckedChange = { enabled ->
                                    DisplayPreferences.setTactileClickSoundEnabled(context, enabled)
                                    if (enabled) customHaptics.playClickPreview()
                                },
                                modifier = Modifier.testTag("tactile_click_sound_switch"),
                                description = "Tactile UI Click Sound",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = {
                            val next = !clickSoundEnabled
                            DisplayPreferences.setTactileClickSoundEnabled(context, next)
                            if (next) customHaptics.playClickPreview()
                        },
                        enableClickHaptic = false
                    )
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

        val isScrolled by remember { derivedStateOf { scrollState.value > 0 } }
        TopHeaderScrollScrim(
            isScrolling = isScrolled,
            scrollOffset = 0f,
            scrollOffsetProvider = null,
            hazeState = headerHazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Floating pill header ("Haptics & Sound")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .align(Alignment.TopCenter)
                .clip(headerShape)
                .then(
                    when {
                        LiquidGlassPreference.enabled &&
                            isGlassSupported() &&
                            LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) -> {
                            Modifier
                                .liquidGlassNav(
                                    shape = headerShape,
                                    backdrop = headerBackdrop,
                                    area = LiquidGlassArea.NAV_AND_HEADER
                                )
                                .glassEdge(headerShape, LiquidGlassArea.NAV_AND_HEADER)
                        }
                        MaterialLookPreference.enabled -> {
                            Modifier.material3SoftBlurSurface(
                                backdrop = headerBackdrop,
                                shape = headerShape
                            )
                        }
                        else -> {
                            Modifier
                                .background(
                                    color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = headerShape
                                )
                                .border(
                                    width = 0.75.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                    shape = headerShape
                                )
                        }
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("haptics_sound_back_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF9500).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFFFFB340) else Color(0xFFD97706),
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 14.dp)
                ) {
                    Text(
                        text = "Haptics & Sound",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Strength, click audio & per-area feel",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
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
