package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RoundedCorner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.SettingsInsetRow
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.CornerRoundnessPreset
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Dedicated Corner Roundness Studio sub-page matching ColorPalettesSubPage / TypographySubPage:
 * - Zero custom wallpaper (solid matte background)
 * - Floating pill header with back arrow + subtitle
 * - Live animated geometry preview card (outer card, mini booking card, button & input pill)
 * - Real Nav-Bar Liquid Glass 3-segment drag pill (Expressive | Soft | Crisp)
 * - 3 side-by-side visual silhouette preset tiles synced live with the drag pill
 * - Custom Fine-Tune Corner Radius GlassSlider (8dp..32dp) with local draft state
 * - Standard Material shapes toggle backed by sibling non-cyclic backdrop
 */
@Composable
fun CornerRoundnessSubPage(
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
    val haptic = LocalHapticFeedback.current
    val customHaptics = rememberHaptics()
    val scrollState = rememberScrollState()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val cardFill = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val primaryTextColor = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val subtleBorder = BorderStroke(
        width = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.36f else 0.30f)
    )

    val activePreset = DisplayPreferences.cornerRoundnessPreset
    val committedCustomDp = DisplayPreferences.customCornerDp
    val standardShapesEnabled = DisplayPreferences.standardMaterialShapes
    val committedCardDp = DisplayPreferences.effectiveCardCornerDp()

    // Local draft state for buttery 120Hz slider dragging (commits on release).
    var isDraggingSlider by remember { mutableStateOf(false) }
    var draftCornerDp by remember { mutableFloatStateOf(committedCardDp) }
    LaunchedEffect(committedCardDp) {
        if (!isDraggingSlider) {
            draftCornerDp = committedCardDp
        }
    }

    val morphDpSpec = remember {
        spring<Dp>(
            dampingRatio = IosMotion.MorphSpring.dampingRatio,
            stiffness = IosMotion.MorphSpring.stiffness
        )
    }
    val previewCardRadius by animateDpAsState(
        targetValue = draftCornerDp.coerceIn(DisplayPreferences.MIN_CORNER_DP, DisplayPreferences.MAX_CORNER_DP).dp,
        animationSpec = morphDpSpec,
        label = "PreviewCardCornerDp"
    )
    val previewMediumRadius by animateDpAsState(
        targetValue = if (standardShapesEnabled && !isDraggingSlider) 10.dp else (draftCornerDp * 0.72f).coerceIn(6f, 24f).dp,
        animationSpec = morphDpSpec,
        label = "PreviewMediumCornerDp"
    )
    val previewSmallRadius by animateDpAsState(
        targetValue = if (standardShapesEnabled && !isDraggingSlider) 8.dp else (draftCornerDp * 0.50f).coerceIn(4f, 18f).dp,
        animationSpec = morphDpSpec,
        label = "PreviewSmallCornerDp"
    )
    val animatedGlowAccent by animateColorAsState(
        targetValue = currentAccentColor,
        animationSpec = tween(240),
        label = "CornerPreviewGlow"
    )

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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(flatBgColor)
            .testTag("corner_roundness_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Sibling flat backdrop for segmented drag pill, slider & toggle (never cyclic).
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
                // 1. Live Animated Geometry Preview Card
                val onAccent = if (animatedGlowAccent.luminance() > 0.55f) Color.Black else Color.White
                val previewModeLabel = when {
                    standardShapesEnabled && !isDraggingSlider -> "Standard · 12dp"
                    committedCustomDp != null || isDraggingSlider -> "Custom · ${draftCornerDp.roundToInt()}dp"
                    else -> "${activePreset.label} · ${activePreset.cardDp.roundToInt()}dp"
                }

                Surface(
                    shape = RoundedCornerShape(previewCardRadius),
                    color = cardFill,
                    border = subtleBorder,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("corner_live_preview_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        animatedGlowAccent.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f),
                                        animatedGlowAccent.copy(alpha = if (isDark || isAmoled) 0.06f else 0.04f),
                                        Color.Transparent
                                    ),
                                    center = Offset(140f, 80f),
                                    radius = 540f
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LIVE GEOMETRY",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.9.sp,
                                    color = animatedGlowAccent
                                )
                                Text(
                                    text = previewModeLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = secondaryTextColor
                                )
                            }

                            // Mini booking card silhouette
                            Surface(
                                shape = RoundedCornerShape(previewMediumRadius),
                                color = if (isDark || isAmoled) {
                                    Color.White.copy(alpha = 0.06f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(
                                    width = 0.75.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Gala Red · LP-204",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = primaryTextColor
                                        )
                                        Text(
                                            text = "250 saplings · Confirmed",
                                            fontSize = 11.5.sp,
                                            color = secondaryTextColor
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(previewSmallRadius))
                                            .background(animatedGlowAccent.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f))
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "₹42,500",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = animatedGlowAccent
                                        )
                                    }
                                }
                            }

                            // Mini input pill + action button row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(previewSmallRadius))
                                        .background(
                                            if (isDark || isAmoled) Color.White.copy(alpha = 0.07f)
                                            else Color(0xFFF3F4F6)
                                        )
                                        .border(
                                            width = 0.75.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(previewSmallRadius)
                                        )
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = secondaryTextColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Search grower...",
                                        fontSize = 12.sp,
                                        color = secondaryTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(previewSmallRadius))
                                        .background(animatedGlowAccent)
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Save",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = onAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Corner Style — 3-Segment Real Nav-Bar Liquid Glass Drag Pill + Silhouette Strip
                SettingsInsetGroup(
                    title = "Corner Style",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val presetSegments = remember {
                            listOf(
                                Triple(CornerRoundnessPreset.EXPRESSIVE, "Expressive", "corner_preset_pill_expressive"),
                                Triple(CornerRoundnessPreset.SOFT, "Soft", "corner_preset_pill_soft"),
                                Triple(CornerRoundnessPreset.CRISP, "Crisp", "corner_preset_pill_crisp")
                            )
                        }
                        val selectedPresetIndex = presetSegments
                            .indexOfFirst { it.first == activePreset }
                            .coerceAtLeast(0)

                        SegmentedLiquidGlassPill(
                            segments = presetSegments,
                            selectedIndex = selectedPresetIndex,
                            onSelect = { preset ->
                                DisplayPreferences.setCornerRoundnessPreset(context, preset)
                                draftCornerDp = preset.cardDp
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "corner_roundness_glass_pill"
                        )

                        // Visual Shape Preset Strip (3 interactive rounded rectangle silhouettes)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CornerRoundnessPreset.entries.forEach { preset ->
                                val isSelected = !standardShapesEnabled &&
                                    committedCustomDp == null &&
                                    activePreset == preset
                                val tileBg by animateColorAsState(
                                    targetValue = if (isSelected) {
                                        currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.11f)
                                    } else {
                                        if (isDark || isAmoled) Color.White.copy(alpha = 0.05f) else Color(0xFFF5F5F8)
                                    },
                                    animationSpec = tween(180),
                                    label = "PresetTileBg_${preset.id}"
                                )
                                val tileBorder by animateColorAsState(
                                    targetValue = if (isSelected) {
                                        currentAccentColor.copy(alpha = 0.72f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    },
                                    animationSpec = tween(180),
                                    label = "PresetTileBorder_${preset.id}"
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(tileBg, RoundedCornerShape(16.dp))
                                        .border(
                                            width = if (isSelected) 1.25.dp else 0.75.dp,
                                            color = tileBorder,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            customHaptics.play(Haptic.Select)
                                            DisplayPreferences.setCornerRoundnessPreset(context, preset)
                                            draftCornerDp = preset.cardDp
                                        }
                                        .padding(vertical = 12.dp, horizontal = 8.dp)
                                        .testTag("corner_preset_tile_${preset.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(currentAccentColor, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Active preset",
                                                tint = if (currentAccentColor.luminance() > 0.55f) Color.Black else Color.White,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Actual rounded rectangle silhouette reflecting preset card radius
                                        val silhouetteShape = RoundedCornerShape((preset.cardDp * 0.62f).dp)
                                        Box(
                                            modifier = Modifier
                                                .size(width = 48.dp, height = 34.dp)
                                                .clip(silhouetteShape)
                                                .background(
                                                    if (isSelected) currentAccentColor.copy(alpha = 0.25f)
                                                    else MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                                                        alpha = if (isDark || isAmoled) 0.45f else 0.8f
                                                    )
                                                )
                                                .border(
                                                    width = 1.5.dp,
                                                    color = if (isSelected) currentAccentColor else secondaryTextColor.copy(alpha = 0.6f),
                                                    shape = silhouetteShape
                                                )
                                        )
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = preset.label,
                                                fontSize = 12.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) primaryTextColor else secondaryTextColor,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "${preset.cardDp.roundToInt()}dp",
                                                fontSize = 10.5.sp,
                                                color = secondaryTextColor.copy(alpha = 0.8f),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Custom Fine-Tune Corner Radius GlassSlider (8dp..32dp)
                SettingsInsetGroup(
                    title = "Fine-Tune Radius",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Card Corner Radius",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = primaryTextColor
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (committedCustomDp != null && abs(draftCornerDp - activePreset.cardDp) > 0.5f) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f))
                                            .clickable {
                                                isDraggingSlider = false
                                                draftCornerDp = activePreset.cardDp
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                DisplayPreferences.setCustomCornerDp(context, null)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                            .testTag("corner_radius_reset_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = "Reset corner radius",
                                            tint = currentAccentColor,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Reset",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = currentAccentColor
                                        )
                                    }
                                }
                                Text(
                                    text = "${draftCornerDp.roundToInt()}dp",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = currentAccentColor,
                                    modifier = Modifier.testTag("corner_radius_value_label")
                                )
                            }
                        }

                        GlassSlider(
                            value = draftCornerDp,
                            onValueChange = { newVal ->
                                isDraggingSlider = true
                                draftCornerDp = newVal.coerceIn(
                                    DisplayPreferences.MIN_CORNER_DP,
                                    DisplayPreferences.MAX_CORNER_DP
                                )
                            },
                            onValueChangeFinished = {
                                isDraggingSlider = false
                                val snapped = draftCornerDp.roundToInt().toFloat().coerceIn(
                                    DisplayPreferences.MIN_CORNER_DP,
                                    DisplayPreferences.MAX_CORNER_DP
                                )
                                draftCornerDp = snapped
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setCustomCornerDp(context, snapped)
                            },
                            valueRange = DisplayPreferences.MIN_CORNER_DP..DisplayPreferences.MAX_CORNER_DP,
                            activeColor = currentAccentColor,
                            backdrop = controlsBackdrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("corner_radius_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("8dp", fontSize = 11.sp, color = secondaryTextColor)
                            Text("20dp", fontSize = 11.sp, color = secondaryTextColor)
                            Text("32dp", fontSize = 11.sp, color = secondaryTextColor)
                        }
                    }
                }

                // 4. Standard Material Shapes Toggle
                SettingsInsetGroup(
                    title = "Shape System",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    SettingsInsetRow(
                        icon = Icons.Default.RoundedCorner,
                        tileColor = Color(0xFFFF9500),
                        title = "Standard Material shapes",
                        subtitle = "Plain rounded corners in place of BaagBaan Boi's expressive shapes",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = standardShapesEnabled,
                                onCheckedChange = { enabled ->
                                    DisplayPreferences.setStandardMaterialShapes(context, enabled)
                                    draftCornerDp = if (enabled) 12f else (committedCustomDp ?: activePreset.cardDp)
                                },
                                modifier = Modifier.testTag("standard_material_shapes_switch"),
                                description = "Standard Material shapes",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = {
                            val next = !standardShapesEnabled
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            DisplayPreferences.setStandardMaterialShapes(context, next)
                            draftCornerDp = if (next) 12f else (committedCustomDp ?: activePreset.cardDp)
                        },
                        testTag = "standard_material_shapes_row"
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

        // Floating pill header ("Corner Roundness")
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
                    modifier = Modifier.testTag("corner_roundness_back_button")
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
                        .background(currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.RoundedCorner,
                        contentDescription = null,
                        tint = currentAccentColor,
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
                        text = "Corner Roundness",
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
                        text = "Expressive, Soft & Crisp geometry",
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
