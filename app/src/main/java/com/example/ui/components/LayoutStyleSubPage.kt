package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppThemeMode
import com.example.ui.components.security.SettingsInsetDivider
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.security.LocalSettingsGlassBackdrop
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.SettingsInsetRow
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.theme.CardShadowLevel
import com.example.ui.theme.DateDisplayFormat
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HeaderStyle
import com.example.ui.theme.InputFieldStyleOption
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.NavBarStyle
import com.example.ui.theme.NavIndicatorStyle
import com.example.ui.theme.NumberGrouping
import com.example.ui.theme.UiDensity
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.util.Calendar
import kotlin.math.roundToInt

/**
 * Dedicated Layout & Components sub-page matching MotionFeelSubPage:
 * - Zero custom wallpaper (solid matte background)
 * - Floating pill header with back arrow + subtitle
 * - Sections in order: Navigation Bar, Cards, Density, Input Fields, Section Colours, Formats, Dialogs, Backup
 */
@Composable
fun LayoutStyleSubPage(
    isDark: Boolean,
    isAmoled: Boolean,
    currentAccentColor: Color,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    pureBlackEnabled: Boolean = false,
    selectedColorHex: String = "#E53935",
    selectedPaletteId: String? = null,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
    onSetPureBlackEnabled: (Boolean) -> Unit = {},
    onSelectColorHex: (String) -> Unit = {},
    onSelectPaletteId: (String?) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val secondaryTextColor = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant

    val navShowLabels = DisplayPreferences.navShowLabels
    val navIndicatorStyle = DisplayPreferences.navIndicatorStyle
    val navBarStyle = DisplayPreferences.navBarStyle
    val headerStyle = DisplayPreferences.headerStyle
    val cardShadowLevel = DisplayPreferences.cardShadowLevel
    val cardBorderEnabled = DisplayPreferences.cardBorderEnabled
    val densityLevel = DisplayPreferences.densityLevel
    val inputFieldStyle = DisplayPreferences.inputFieldStyle
    val sectionAccentEnabled = DisplayPreferences.sectionAccentEnabled
    val numberGrouping = DisplayPreferences.numberGrouping
    val dateDisplayFormat = DisplayPreferences.dateDisplayFormat
    val dialogScrimAlpha = DisplayPreferences.dialogScrimAlpha

    var draftScrimAlpha by remember { mutableFloatStateOf(dialogScrimAlpha) }
    var isDraggingScrim by remember { mutableStateOf(false) }
    LaunchedEffect(dialogScrimAlpha) {
        if (!isDraggingScrim) {
            draftScrimAlpha = dialogScrimAlpha
        }
    }

    var showExportDialog by remember { mutableStateOf(false) }
    var exportJsonText by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonInput by remember { mutableStateOf("") }
    var importErrorMessage by remember { mutableStateOf<String?>(null) }
    var pendingImportLook by remember { mutableStateOf<AppearanceExport.ParsedLook?>(null) }

    val sampleDateMillis = remember {
        Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 15, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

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
    val vendoredControlsBackdrop = controlsBackdrop
    val headerShape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .testTag("layout_style_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Non-cyclic background layer for segmented pills & toggles.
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter)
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
                    title = "Layout & Components",
                    subtitle = "Nav bar, cards, density, formats & backup",
                    isCollapsed = isLargeTitleCollapsed
                )

                // 0. Top Header
                SettingsInsetGroup(
                    title = "Top Header",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Header style",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        val headerSegments = remember {
                            listOf(
                                Triple(HeaderStyle.SPLIT_ISLAND, "Split Island", "header_style_split_island"),
                                Triple(HeaderStyle.FLOATING_PILL, "Floating Pill", "header_style_floating_pill")
                            )
                        }
                        SegmentedLiquidGlassPill(
                            segments = headerSegments,
                            selectedIndex = headerSegments.indexOfFirst { it.first == headerStyle }.coerceAtLeast(0),
                            onSelect = { style ->
                                DisplayPreferences.setHeaderStyle(context, style)
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "header_style_pill"
                        )
                        Text(
                            text = when (headerStyle) {
                                HeaderStyle.SPLIT_ISLAND -> "Open bold title with a compact floating glass action island"
                                HeaderStyle.FLOATING_PILL -> "Classic full-width floating capsule wrapping title and actions"
                            },
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )
                    }
                }

                // 1. Navigation Bar
                SettingsInsetGroup(
                    title = "Navigation Bar",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Navigation bar style",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        val navBarSegments = remember {
                            listOf(
                                Triple(NavBarStyle.CLASSIC_PILL, "Classic Pill", "nav_bar_style_classic_pill"),
                                Triple(NavBarStyle.EXPRESSIVE_EXPAND, "Expressive", "nav_bar_style_expressive_expand"),
                                Triple(NavBarStyle.LIQUID_MORPH, "Liquid Morph", "nav_bar_style_liquid_morph"),
                                Triple(NavBarStyle.MENISCUS, "Droplet", "nav_bar_style_meniscus"),
                                Triple(NavBarStyle.PRISM_GLASS, "Prism Glass", "nav_bar_style_prism_glass")
                            )
                        }
                        SegmentedLiquidGlassPill(
                            segments = navBarSegments,
                            selectedIndex = navBarSegments.indexOfFirst { it.first == navBarStyle }.coerceAtLeast(0),
                            onSelect = { style ->
                                DisplayPreferences.setNavBarStyle(context, style)
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "nav_bar_style_pill"
                        )
                        Text(
                            text = when (navBarStyle) {
                                NavBarStyle.CLASSIC_PILL -> "Floating glass capsule with full tab labels and lens pill"
                                NavBarStyle.EXPRESSIVE_EXPAND -> "Active tab expands with label while inactive tabs stay compact"
                                NavBarStyle.LIQUID_MORPH -> "120Hz split-spring liquid droplet stretch with bouncy icons"
                                NavBarStyle.MENISCUS -> "Liquid drop pinch-off AGSL shader with 500 Hz spring physics"
                                NavBarStyle.PRISM_GLASS -> "Floating optical glass tab bar with a refractive lens highlight"
                            },
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )
                    }

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.ViewAgenda,
                        tileColor = Color(0xFF0A84FF),
                        title = "Show tab labels",
                        subtitle = if (navShowLabels) {
                            "Labels visible under bottom nav icons"
                        } else {
                            "Icon-only bottom navigation bar"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = navShowLabels,
                                onCheckedChange = { enabled ->
                                    DisplayPreferences.setNavShowLabels(context, enabled)
                                },
                                modifier = Modifier.testTag("nav_show_labels_switch"),
                                description = "Show tab labels",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            DisplayPreferences.setNavShowLabels(context, !navShowLabels)
                        },
                        testTag = "nav_show_labels_row"
                    )

                    SettingsInsetDivider()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Indicator style",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        val indicatorSegments = remember {
                            listOf(
                                Triple(NavIndicatorStyle.PILL, "Pill", "nav_indicator_pill"),
                                Triple(NavIndicatorStyle.DOT, "Dot", "nav_indicator_dot"),
                                Triple(NavIndicatorStyle.NONE, "None", "nav_indicator_none")
                            )
                        }
                        SegmentedLiquidGlassPill(
                            segments = indicatorSegments,
                            selectedIndex = indicatorSegments.indexOfFirst { it.first == navIndicatorStyle }.coerceAtLeast(0),
                            onSelect = { style ->
                                DisplayPreferences.setNavIndicatorStyle(context, style)
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "nav_indicator_style_pill"
                        )
                        Text(
                            text = when (navIndicatorStyle) {
                                NavIndicatorStyle.PILL -> "Full pill capsule highlights the active tab"
                                NavIndicatorStyle.DOT -> "Compact accent dot marks the active tab"
                                NavIndicatorStyle.NONE -> "Accent icon tint only with no indicator shape"
                            },
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )
                    }
                }

                // 2. Cards
                SettingsInsetGroup(
                    title = "Cards",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Card shadow",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        val shadowSegments = remember {
                            listOf(
                                Triple(CardShadowLevel.FLAT, "Flat", "card_shadow_flat"),
                                Triple(CardShadowLevel.SOFT, "Soft", "card_shadow_soft"),
                                Triple(CardShadowLevel.STRONG, "Strong", "card_shadow_strong")
                            )
                        }
                        SegmentedLiquidGlassPill(
                            segments = shadowSegments,
                            selectedIndex = shadowSegments.indexOfFirst { it.first == cardShadowLevel }.coerceAtLeast(0),
                            onSelect = { level ->
                                DisplayPreferences.setCardShadowLevel(context, level)
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "card_shadow_level_pill"
                        )
                        Text(
                            text = when (cardShadowLevel) {
                                CardShadowLevel.FLAT -> "Zero elevation across shared card helpers"
                                CardShadowLevel.SOFT -> "Balanced default shadow depth"
                                CardShadowLevel.STRONG -> "Pronounced elevation for stronger contrast"
                            },
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )
                    }

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Layers,
                        tileColor = Color(0xFF5856D6),
                        title = "Card border",
                        subtitle = if (cardBorderEnabled) {
                            "Subtle outline around shared card surfaces"
                        } else {
                            "Border strokes removed from shared card helpers"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = cardBorderEnabled,
                                onCheckedChange = { enabled ->
                                    DisplayPreferences.setCardBorderEnabled(context, enabled)
                                },
                                modifier = Modifier.testTag("card_border_switch"),
                                description = "Card border",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            DisplayPreferences.setCardBorderEnabled(context, !cardBorderEnabled)
                        },
                        testTag = "card_border_row"
                    )
                }

                // 3. Density
                SettingsInsetGroup(
                    title = "Density",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Row & card density",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        val densitySegments = remember {
                            listOf(
                                Triple(UiDensity.COMPACT, "Compact", "density_compact"),
                                Triple(UiDensity.COMFORTABLE, "Comfortable", "density_comfortable")
                            )
                        }
                        SegmentedLiquidGlassPill(
                            segments = densitySegments,
                            selectedIndex = densitySegments.indexOfFirst { it.first == densityLevel }.coerceAtLeast(0),
                            onSelect = { density ->
                                DisplayPreferences.setDensityLevel(context, density)
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "density_level_pill"
                        )
                        Text(
                            text = when (densityLevel) {
                                UiDensity.COMPACT -> "Tighter spacing (0.8x) for shared rows and headers"
                                UiDensity.COMFORTABLE -> "Standard breathing room (1.0x)"
                            },
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )
                    }
                }

                // 4. Input Fields
                SettingsInsetGroup(
                    title = "Input Fields",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.EditNote,
                                contentDescription = null,
                                tint = currentAccentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Field style",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        val fieldSegments = remember {
                            listOf(
                                Triple(InputFieldStyleOption.AUTO, "Auto", "input_style_auto"),
                                Triple(InputFieldStyleOption.OUTLINED, "Outlined", "input_style_outlined"),
                                Triple(InputFieldStyleOption.FILLED, "Filled", "input_style_filled"),
                                Triple(InputFieldStyleOption.UNDERLINED, "Line", "input_style_underlined")
                            )
                        }
                        SegmentedLiquidGlassPill(
                            segments = fieldSegments,
                            selectedIndex = fieldSegments.indexOfFirst { it.first == inputFieldStyle }.coerceAtLeast(0),
                            onSelect = { style ->
                                DisplayPreferences.setInputFieldStyle(context, style)
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "input_field_style_pill"
                        )
                        Text(
                            text = when (inputFieldStyle) {
                                InputFieldStyleOption.AUTO -> "Default elevated AppOutlinedTextField look"
                                InputFieldStyleOption.OUTLINED -> "Transparent container with crisp full outline"
                                InputFieldStyleOption.FILLED -> "Subtle filled container with bottom indicator"
                                InputFieldStyleOption.UNDERLINED -> "Minimal bottom underline with no box border"
                            },
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )
                    }
                }

                // 5. Section Colours
                SettingsInsetGroup(
                    title = "Section Colours",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    SettingsInsetRow(
                        icon = Icons.Default.Palette,
                        tileColor = Color(0xFFFF9500),
                        title = "Per-section accent",
                        subtitle = if (sectionAccentEnabled) {
                            "Enabled (sections currently share your primary accent)"
                        } else {
                            "Disabled — uses primary theme accent uniformly"
                        },
                        trailingContent = {
                            GlassRefractToggle(
                                checked = sectionAccentEnabled,
                                onCheckedChange = { enabled ->
                                    DisplayPreferences.setSectionAccentEnabled(context, enabled)
                                },
                                modifier = Modifier.testTag("section_accent_switch"),
                                description = "Per-section accent",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            DisplayPreferences.setSectionAccentEnabled(context, !sectionAccentEnabled)
                        },
                        testTag = "section_accent_row"
                    )
                }

                // 6. Formats
                SettingsInsetGroup(
                    title = "Formats",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Number grouping",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        val groupingSegments = remember {
                            listOf(
                                Triple(NumberGrouping.INDIAN, "Indian", "number_grouping_indian"),
                                Triple(NumberGrouping.INTERNATIONAL, "International", "number_grouping_international")
                            )
                        }
                        SegmentedLiquidGlassPill(
                            segments = groupingSegments,
                            selectedIndex = groupingSegments.indexOfFirst { it.first == numberGrouping }.coerceAtLeast(0),
                            onSelect = { grouping ->
                                DisplayPreferences.setNumberGrouping(context, grouping)
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "number_grouping_pill"
                        )
                        val sampleSmall = AppFormatter.formatSampleNumber(numberGrouping, 181500L)
                        val sampleLarge = AppFormatter.formatSampleNumber(numberGrouping, 1818000L)
                        Text(
                            text = "Example: $sampleSmall  •  $sampleLarge",
                            fontSize = 12.sp,
                            color = secondaryTextColor,
                            modifier = Modifier.testTag("number_grouping_example")
                        )
                    }

                    SettingsInsetDivider()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Date format",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        val dateFormatSegments = remember {
                            listOf(
                                Triple(DateDisplayFormat.DD_MM_YYYY, "DD/MM/YYYY", "date_format_dd_mm_yyyy"),
                                Triple(DateDisplayFormat.DD_MMM_YYYY, "DD MMM YYYY", "date_format_dd_mmm_yyyy"),
                                Triple(DateDisplayFormat.MM_DD_YYYY, "MM/DD/YYYY", "date_format_mm_dd_yyyy")
                            )
                        }
                        SegmentedLiquidGlassPill(
                            segments = dateFormatSegments,
                            selectedIndex = dateFormatSegments.indexOfFirst { it.first == dateDisplayFormat }.coerceAtLeast(0),
                            onSelect = { fmt ->
                                DisplayPreferences.setDateDisplayFormat(context, fmt)
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "date_format_pill"
                        )
                        val sampleDate = AppFormatter.formatSampleDate(dateDisplayFormat, sampleDateMillis)
                        Text(
                            text = "Example: $sampleDate",
                            fontSize = 12.sp,
                            color = secondaryTextColor,
                            modifier = Modifier.testTag("date_format_example")
                        )
                    }
                }

                // 7. Dialogs
                SettingsInsetGroup(
                    title = "Dialogs",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dialog & sheet dim",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${(draftScrimAlpha * 100f).roundToInt()}%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = currentAccentColor,
                                modifier = Modifier.testTag("dialog_scrim_alpha_label")
                            )
                        }
                        GlassSlider(
                            value = draftScrimAlpha,
                            onValueChange = { newVal ->
                                isDraggingScrim = true
                                draftScrimAlpha = newVal.coerceIn(
                                    DisplayPreferences.MIN_DIALOG_SCRIM_ALPHA,
                                    DisplayPreferences.MAX_DIALOG_SCRIM_ALPHA
                                )
                            },
                            onValueChangeFinished = {
                                isDraggingScrim = false
                                val snapped = snapDialogScrimAlpha(draftScrimAlpha)
                                draftScrimAlpha = snapped
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setDialogScrimAlpha(context, snapped)
                            },
                            valueRange = DisplayPreferences.MIN_DIALOG_SCRIM_ALPHA..DisplayPreferences.MAX_DIALOG_SCRIM_ALPHA,
                            activeColor = currentAccentColor,
                            backdrop = controlsBackdrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dialog_scrim_alpha_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("20%", fontSize = 11.sp, color = secondaryTextColor)
                            Text("60% (default)", fontSize = 11.sp, color = secondaryTextColor)
                            Text("80%", fontSize = 11.sp, color = secondaryTextColor)
                        }
                        Text(
                            text = "Applies to app dialogs using MorphDialog. Does not affect wallpaper dim.",
                            fontSize = 12.sp,
                            color = secondaryTextColor
                        )
                    }
                }

                // 8. Backup
                SettingsInsetGroup(
                    title = "Backup",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    SettingsInsetRow(
                        icon = Icons.Default.Upload,
                        tileColor = Color(0xFF34C759),
                        title = "Export look",
                        subtitle = "Copy or share all appearance settings as JSON",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            exportJsonText = AppearanceExport.exportJson(
                                themeMode = themeMode,
                                pureBlackEnabled = pureBlackEnabled,
                                selectedColorHex = selectedColorHex,
                                selectedPaletteId = selectedPaletteId
                            )
                            showExportDialog = true
                        },
                        testTag = "export_look_row"
                    )

                    SettingsInsetDivider()

                    SettingsInsetRow(
                        icon = Icons.Default.Download,
                        tileColor = Color(0xFF0A84FF),
                        title = "Import look",
                        subtitle = "Paste exported JSON to apply a saved look",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            importJsonInput = ""
                            importErrorMessage = null
                            showImportDialog = true
                        },
                        testTag = "import_look_row"
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
            }
        }

        val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)
        IosCompactFloatingTopBar(
            title = "Layout & Components",
            isCollapsed = isLargeTitleCollapsed,
            onBack = onBack,
            hazeState = headerHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "layout_style_back_button",
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }

    if (showExportDialog) {
        MorphAlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(text = "Export look") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Wallpaper image and URI are excluded.",
                        fontSize = 12.sp,
                        color = secondaryTextColor
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isDark || isAmoled) Color.Black.copy(alpha = 0.35f)
                                else Color.Black.copy(alpha = 0.05f)
                            )
                            .border(
                                width = 0.75.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Text(
                            text = exportJsonText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.testTag("export_look_json_text")
                        )
                    }
                }
            },
            dismissButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = { requestClose { showExportDialog = false } },
                        modifier = Modifier.testTag("export_look_close_button")
                    ) {
                        Text(text = "Close")
                    }
                    TextButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("BaagBaan Boi Look", exportJsonText))
                            Toast.makeText(context, "Copied look JSON", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("export_look_copy_button")
                    ) {
                        Text(text = "Copy")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "BaagBaan Boi Appearance Look")
                            putExtra(Intent.EXTRA_TEXT, exportJsonText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share look JSON"))
                    },
                    modifier = Modifier.testTag("export_look_share_button")
                ) {
                    Text(text = "Share")
                }
            }
        )
    }

    if (showImportDialog) {
        MorphAlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(text = "Import look") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Paste exported appearance JSON below. Unknown keys are ignored and missing keys use defaults.",
                        fontSize = 12.sp,
                        color = secondaryTextColor
                    )
                    OutlinedTextField(
                        value = importJsonInput,
                        onValueChange = {
                            importJsonInput = it
                            if (importErrorMessage != null) importErrorMessage = null
                        },
                        placeholder = { Text(text = "{ \"schemaVersion\": 1, ... }") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        minLines = 5,
                        maxLines = 8,
                        isError = importErrorMessage != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_look_json_input")
                    )
                    importErrorMessage?.let { errorText ->
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.testTag("import_look_error_text")
                        )
                    }
                }
            },
            dismissButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                TextButton(
                    onClick = { requestClose { showImportDialog = false } },
                    modifier = Modifier.testTag("import_look_cancel_button")
                ) {
                    Text(text = "Cancel")
                }
            },
            confirmButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                TextButton(
                    onClick = {
                        when (val result = AppearanceExport.parseAndValidate(importJsonInput)) {
                            is AppearanceExport.ParseResult.Error -> {
                                importErrorMessage = result.message
                            }
                            is AppearanceExport.ParseResult.Success -> {
                                importErrorMessage = null
                                requestClose {
                                    showImportDialog = false
                                    pendingImportLook = result.look
                                }
                            }
                        }
                    },
                    modifier = Modifier.testTag("import_look_validate_button")
                ) {
                    Text(text = "Import")
                }
            }
        )
    }

    val lookToApply = pendingImportLook
    if (lookToApply != null) {
        MorphAlertDialog(
            onDismissRequest = { pendingImportLook = null },
            title = { Text(text = "Replace current look?") },
            text = {
                Text(text = "This replaces your current appearance settings with the imported look. Your wallpaper stays unchanged.")
            },
            dismissButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                TextButton(
                    onClick = { requestClose { pendingImportLook = null } },
                    modifier = Modifier.testTag("import_confirm_cancel_button")
                ) {
                    Text(text = "Cancel")
                }
            },
            confirmButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                TextButton(
                    onClick = {
                        requestClose {
                            AppearanceExport.applyImportedLook(
                                context = context,
                                look = lookToApply,
                                onSelectThemeMode = onSelectThemeMode,
                                onSetPureBlackEnabled = onSetPureBlackEnabled,
                                onSelectColorHex = onSelectColorHex,
                                onSelectPaletteId = onSelectPaletteId
                            )
                            pendingImportLook = null
                            Toast.makeText(context, "Look applied", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("import_confirm_apply_button")
                ) {
                    Text(text = "Apply")
                }
            }
        )
    }
}

private fun snapDialogScrimAlpha(raw: Float): Float {
    val step = DisplayPreferences.DIALOG_SCRIM_STEP
    val steps = ((raw - DisplayPreferences.MIN_DIALOG_SCRIM_ALPHA) / step).roundToInt()
    return (DisplayPreferences.MIN_DIALOG_SCRIM_ALPHA + steps * step).coerceIn(
        DisplayPreferences.MIN_DIALOG_SCRIM_ALPHA,
        DisplayPreferences.MAX_DIALOG_SCRIM_ALPHA
    )
}
