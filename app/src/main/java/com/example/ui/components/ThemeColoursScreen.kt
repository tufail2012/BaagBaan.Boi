package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.AppFontFamilyOption
import com.example.ui.theme.AppIconOption
import com.example.ui.theme.FontVisibilityLevel
import kotlin.math.abs
import kotlin.math.roundToInt
import com.example.ui.AppThemeMode
import com.example.ui.components.security.SettingsInsetDivider
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.SettingsInsetRow
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.theme.AppPalette
import com.example.ui.theme.CustomBackgroundPreference
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.IconPresetSettings
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.PredefinedThemePalettes
import com.example.ui.theme.presetIconColor
import com.example.ui.theme.resolveAppPalette
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun ThemeColoursDialog(
    themeMode: AppThemeMode,
    selectedColorHex: String,
    selectedPaletteId: String? = null,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectColorHex: (String) -> Unit,
    onSelectPaletteId: (String?) -> Unit = {},
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLiquidGlassSettings by rememberSaveable { mutableStateOf(false) }
    var showDefaultTabPicker by remember { mutableStateOf(false) }
    val modalContext = LocalContext.current

    val isDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val isAmoled = themeMode == AppThemeMode.AMOLED

    val materialPrimary = MaterialTheme.colorScheme.primary
    val activePalette = remember(selectedPaletteId, selectedColorHex) {
        resolveAppPalette(selectedPaletteId, selectedColorHex)
    }
    val isMaterialLook = MaterialLookPreference.enabled
    val currentAccentColor = remember(
        activePalette,
        materialPrimary,
        isMaterialLook,
        selectedPaletteId,
        isDark,
        isAmoled
    ) {
        if (isMaterialLook && selectedPaletteId == null) {
            materialPrimary
        } else {
            activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
        }
    }

    if (showLiquidGlassSettings) {
        LiquidGlassSettingsScreen(
            isDark = isDark,
            accentColor = currentAccentColor,
            onBack = { showLiquidGlassSettings = false },
            modifier = modifier,
        )
        return
    }

    BackHandler(onBack = onDismissRequest)

    val themeScrollState = rememberScrollState()
    val themeHazeState = remember { HazeState() }
    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(flatBgColor) {
        {
            drawRect(flatBgColor)
            drawContent()
        }
    }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val cardBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val headerShape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(flatBgColor)
            .testTag("theme_colours_screen")
    ) {
        // Single parent capturing flat background + scrolling content for floating header & scrim.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = themeHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Separate flat background sibling captured for cards (never reads headerBackdrop).
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(cardBackdrop)
                    .background(flatBgColor)
            )

            ThemeColoursContent(
                themeMode = themeMode,
                selectedColorHex = selectedColorHex,
                selectedPaletteId = selectedPaletteId,
                onSelectThemeMode = onSelectThemeMode,
                onSelectColorHex = onSelectColorHex,
                onSelectPaletteId = onSelectPaletteId,
                onClose = onDismissRequest,
                isDark = isDark,
                isAmoled = isAmoled,
                themeModeState = themeMode,
                currentAccentColor = currentAccentColor,
                backdrop = cardBackdrop,
                hazeState = null,
                scrollState = themeScrollState,
                onOpenLiquidGlassSettings = { showLiquidGlassSettings = true },
                onOpenDefaultTabPicker = { showDefaultTabPicker = true },
                modifier = Modifier.fillMaxSize()
            )
        }

        TopHeaderScrollScrim(
            isScrolling = themeScrollState.value > 0,
            scrollOffset = themeScrollState.value.toFloat(),
            hazeState = themeHazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Floating pill header ("Appearance")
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
                            com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
                                com.example.ui.theme.LiquidGlassArea.NAV_AND_HEADER
                            ) -> {
                            Modifier
                                .liquidGlassNav(
                                    shape = headerShape,
                                    backdrop = headerBackdrop,
                                    area = com.example.ui.theme.LiquidGlassArea.NAV_AND_HEADER
                                )
                                .glassEdge(headerShape, com.example.ui.theme.LiquidGlassArea.NAV_AND_HEADER)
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
                    onClick = onDismissRequest,
                    modifier = Modifier.testTag("theme_colours_back_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isDark) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            iconTileColor(
                                Icons.Default.Palette,
                                currentAccentColor.copy(alpha = if (isDark) 0.25f else 0.14f),
                                isDark
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = currentAccentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = if (isDark) Color.White else MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Display, palettes & wallpaper studio",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = if (isDark) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.testTag("theme_colours_close_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = if (isDark) Color.White.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.65f)
                    )
                }
            }
        }

        // In-window 3-mode modal overlay for Default Open Tab
        BackHandler(enabled = showDefaultTabPicker) {
            showDefaultTabPicker = false
        }

        AnimatedVisibility(
            visible = showDefaultTabPicker,
            enter = fadeIn(animationSpec = tween(180)),
            exit = fadeOut(animationSpec = tween(140)),
            modifier = Modifier.fillMaxSize()
        ) {
            val modalShape = RoundedCornerShape(28.dp)
            val glassSupported = isGlassSupported()
            val modalSurfaceModifier = when {
                LiquidGlassPreference.enabled &&
                    com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
                        com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
                    ) -> {
                    Modifier
                        .clip(modalShape)
                        .liquidGlassNav(
                            shape = modalShape,
                            backdrop = headerBackdrop,
                            isMenu = true,
                            area = com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
                        )
                        .background(
                            color = if (isDark) {
                                Color(0xFF0E1016).copy(alpha = if (glassSupported) 0.72f else 0.94f)
                            } else {
                                Color.White.copy(alpha = if (glassSupported) 0.78f else 0.95f)
                            },
                            shape = modalShape
                        )
                        .glassEdge(modalShape, com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS)
                }
                MaterialLookPreference.enabled -> {
                    Modifier
                        .clip(modalShape)
                        .material3SoftBlurSurface(
                            backdrop = headerBackdrop,
                            shape = modalShape,
                            blurRadius = 24.dp,
                            darkAlpha = 0.78f,
                            lightAlpha = 0.86f
                        )
                }
                else -> {
                    Modifier
                        .shadow(elevation = 16.dp, shape = modalShape, clip = false)
                        .clip(modalShape)
                        .background(
                            color = if (isAmoled) Color(0xFF16161A) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = modalShape
                        )
                        .border(
                            width = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.45f else 0.65f),
                            shape = modalShape
                        )
                }
            }

            val scrimInteraction = remember { MutableInteractionSource() }
            val cardInteraction = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (isDark) 0.56f else 0.36f))
                    .clickable(
                        interactionSource = scrimInteraction,
                        indication = null,
                        onClick = { showDefaultTabPicker = false }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .widthIn(min = 280.dp, max = 420.dp)
                        .fillMaxWidth()
                        .then(modalSurfaceModifier)
                        .clickable(
                            interactionSource = cardInteraction,
                            indication = null,
                            onClick = {}
                        )
                        .testTag("default_open_tab_modal")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Text(
                            text = "Default Open Tab",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Choose which screen opens when the app launches",
                            fontSize = 13.sp,
                            color = if (isDark) Color(0xFFB4BED0) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            DisplayPreferences.DEFAULT_OPEN_TABS.forEach { tab ->
                                val isSelected = tab == DisplayPreferences.defaultOpenTab
                                val rowShape = RoundedCornerShape(14.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clip(rowShape)
                                        .background(
                                            color = if (isSelected) {
                                                currentAccentColor.copy(alpha = if (isDark) 0.24f else 0.12f)
                                            } else {
                                                Color.Transparent
                                            },
                                            shape = rowShape
                                        )
                                        .then(
                                            if (isSelected) {
                                                Modifier.border(
                                                    width = 1.dp,
                                                    color = currentAccentColor.copy(alpha = if (isDark) 0.55f else 0.35f),
                                                    shape = rowShape
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable {
                                            DisplayPreferences.setDefaultOpenTab(modalContext, tab)
                                            showDefaultTabPicker = false
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                        .testTag("default_open_tab_option_${tab.lowercase().replace(' ', '_')}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = tab,
                                        fontSize = 15.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) {
                                            if (isDark) Color.White else currentAccentColor
                                        } else {
                                            if (isDark) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = if (isDark) Color.White else currentAccentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { showDefaultTabPicker = false },
                                modifier = Modifier.testTag("default_open_tab_close_button")
                            ) {
                                Text(
                                    text = "Close",
                                    fontWeight = FontWeight.SemiBold,
                                    color = currentAccentColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeColoursContent(
    themeMode: AppThemeMode,
    selectedColorHex: String,
    selectedPaletteId: String? = null,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectColorHex: (String) -> Unit,
    onSelectPaletteId: (String?) -> Unit = {},
    onClose: () -> Unit,
    isDark: Boolean = false,
    isAmoled: Boolean = false,
    themeModeState: AppThemeMode = AppThemeMode.SYSTEM,
    currentAccentColor: Color = MaterialTheme.colorScheme.primary,
    backdrop: Backdrop? = null,
    hazeState: HazeState? = null,
    scrollState: androidx.compose.foundation.ScrollState = rememberScrollState(),
    onOpenLiquidGlassSettings: () -> Unit = {},
    onOpenDefaultTabPicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val haptic = LocalHapticFeedback.current
    val customHaptics = rememberHaptics()
    val isLiquidGlass = LiquidGlassPreference.enabled
    val isMaterialLook = MaterialLookPreference.enabled
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Custom wallpaper state
    val wallpaperEnabled = CustomBackgroundPreference.enabled
    val wallpaperBlurDp = CustomBackgroundPreference.blurDp
    val wallpaperDimAlpha = CustomBackgroundPreference.dimAlpha
    val hasLightBg = CustomBackgroundPreference.hasLight(context)
    val hasDarkBg = CustomBackgroundPreference.hasDark(context)
    val hasActiveWallpaper = if (isDark) hasDarkBg else hasLightBg
    val activeWallpaperFile = if (isDark) {
        CustomBackgroundPreference.darkFile(context)
    } else {
        CustomBackgroundPreference.lightFile(context)
    }
    val activeWallpaperVersion = if (isDark) {
        CustomBackgroundPreference.darkVersion
    } else {
        CustomBackgroundPreference.lightVersion
    }
    var activeWallpaperBitmap by remember(activeWallpaperFile.absolutePath, activeWallpaperVersion, hasActiveWallpaper) {
        mutableStateOf<ImageBitmap?>(null)
    }
    LaunchedEffect(activeWallpaperFile.absolutePath, activeWallpaperVersion, hasActiveWallpaper) {
        activeWallpaperBitmap = if (hasActiveWallpaper) {
            withContext(Dispatchers.IO) {
                decodePreviewBitmap(activeWallpaperFile.absolutePath, maxDim = 900)?.asImageBitmap()
            }
        } else {
            null
        }
    }


    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            val saved = if (isDark) {
                CustomBackgroundPreference.setDarkImage(context, it)
            } else {
                CustomBackgroundPreference.setLightImage(context, it)
            }
            if (saved) {
                CustomBackgroundPreference.setEnabled(context, true)
            } else {
                Toast.makeText(
                    context,
                    "Couldn't load that photo. Please try another image.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val groupContainerColor = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val subtleBorder = BorderStroke(
        width = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = if (isAmoled) 0.34f else 0.28f
        )
    )
    val secondaryTextColor = if (isDark) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val primaryTextColor = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = rememberScrollUnderHeaderTopPadding() + 8.dp,
                bottom = navBarBottomPadding + 28.dp
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ============================================================
        // 1. QUICK 1-TAP STYLE PRESETS STRIP
        // ============================================================
        QuickStylePresetsStrip(
            themeMode = themeMode,
            isLiquidGlass = isLiquidGlass,
            isMaterialLook = isMaterialLook,
            isDark = isDark,
            accentColor = currentAccentColor,
            containerColor = groupContainerColor,
            border = subtleBorder,
            onApplyPreset = { preset ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelectThemeMode(preset.mode)
                when (preset.style) {
                    PresetVisualStyle.LIQUID_GLASS -> LiquidGlassPreference.setEnabled(context, true)
                    PresetVisualStyle.MATERIAL_SOFT_BLUR -> {
                        MaterialLookPreference.setEnabled(context, true)
                        onSelectPaletteId(null)
                    }
                    PresetVisualStyle.PURE_FLAT -> {
                        MaterialLookPreference.setEnabled(context, false)
                        LiquidGlassPreference.setEnabled(context, false)
                    }
                }
            }
        )

        // ============================================================
        // 2. VISUAL STYLE GROUP
        // ============================================================
        SettingsInsetGroup(
            title = "Visual Style",
            isAmoled = isAmoled,
            isDark = isDark
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VisualStyleTile(
                    title = "Material 3",
                    subtitle = "Soft blur & dynamic colour",
                    icon = Icons.Default.Layers,
                    isSelected = isMaterialLook,
                    accentColor = currentAccentColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val next = !isMaterialLook
                        MaterialLookPreference.setEnabled(context, next)
                        if (next) {
                            onSelectPaletteId(null)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("theme_material_look_switch")
                )

                VisualStyleTile(
                    title = "Liquid Glass",
                    subtitle = "Refractive glass & specular rim",
                    icon = Icons.Default.BlurOn,
                    isSelected = isLiquidGlass,
                    accentColor = currentAccentColor,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        LiquidGlassPreference.setEnabled(context, !isLiquidGlass)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("liquid_glass_switch")
                )
            }

            SettingsInsetDivider()

            SettingsInsetRow(
                icon = Icons.Default.Tune,
                tileColor = Color(0xFF007AFF),
                title = "Liquid Glass Settings",
                trailingValue = if (isLiquidGlass) "Active" else "Off",
                onClick = onOpenLiquidGlassSettings,
                testTag = "liquid_glass_settings_row"
            )
        }

        // ============================================================
        // 2B. LIQUID GLASS AREA CONTROL (Visible when Liquid Glass is ON)
        // ============================================================
        AnimatedVisibility(
            visible = isLiquidGlass,
            enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(180)),
            exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(140))
        ) {
            val scopePrefs = com.example.ui.theme.LiquidGlassScopePreferences
            val isAllOnPreset = scopePrefs.navAndHeaderEnabled &&
                scopePrefs.recordsCardsEnabled &&
                scopePrefs.dashboardAndToolsEnabled &&
                scopePrefs.menusAndDialogsEnabled &&
                scopePrefs.controlsAndSlidersEnabled &&
                scopePrefs.newEntryFormsEnabled
            val isNavOnlyPreset = scopePrefs.navAndHeaderEnabled &&
                !scopePrefs.recordsCardsEnabled &&
                !scopePrefs.dashboardAndToolsEnabled &&
                !scopePrefs.menusAndDialogsEnabled &&
                !scopePrefs.controlsAndSlidersEnabled &&
                !scopePrefs.newEntryFormsEnabled
            val isBalancedPreset = scopePrefs.navAndHeaderEnabled &&
                scopePrefs.recordsCardsEnabled &&
                scopePrefs.dashboardAndToolsEnabled &&
                scopePrefs.menusAndDialogsEnabled &&
                scopePrefs.controlsAndSlidersEnabled &&
                !scopePrefs.newEntryFormsEnabled

            SettingsInsetGroup(
                title = "Liquid Glass Control",
                isAmoled = isAmoled,
                isDark = isDark
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(
                        Triple("All On", isAllOnPreset, "lg_scope_preset_all"),
                        Triple("Nav Only", isNavOnlyPreset, "lg_scope_preset_nav"),
                        Triple("Balanced", isBalancedPreset, "lg_scope_preset_balanced")
                    )
                    presets.forEach { (label, active, tag) ->
                        val chipShape = RoundedCornerShape(percent = 50)
                        val chipBg by animateColorAsState(
                            targetValue = if (active) {
                                currentAccentColor.copy(alpha = if (isDark) 0.24f else 0.14f)
                            } else if (isAmoled) {
                                Color(0xFF1C1C21)
                            } else if (isDark) {
                                Color.White.copy(alpha = 0.06f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                            },
                            animationSpec = tween(160),
                            label = "ScopePresetBg"
                        )
                        val chipBorder = if (active) {
                            currentAccentColor.copy(alpha = if (isDark) 0.65f else 0.55f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.50f)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(38.dp)
                                .clip(chipShape)
                                .background(chipBg, chipShape)
                                .border(width = if (active) 1.dp else 0.75.dp, color = chipBorder, shape = chipShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    when (tag) {
                                        "lg_scope_preset_all" -> scopePrefs.enableAll(context)
                                        "lg_scope_preset_nav" -> scopePrefs.enableNavOnly(context)
                                        else -> scopePrefs.resetDefaults(context)
                                    }
                                }
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (active) currentAccentColor else primaryTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                SettingsInsetDivider()

                SettingsInsetRow(
                    icon = Icons.Default.ViewAgenda,
                    tileColor = Color(0xFF0A84FF),
                    title = "Header & Bottom Bar",
                    subtitle = "Top pill headers, tabs & bottom nav",
                    trailingContent = {
                        GlassRefractToggle(
                            checked = scopePrefs.navAndHeaderEnabled,
                            onCheckedChange = { scopePrefs.setNavAndHeaderEnabled(context, it) },
                            description = "Header & Bottom Bar Liquid Glass",
                            activeColor = currentAccentColor,
                            backdrop = backdrop,
                            modifier = Modifier.testTag("lg_scope_toggle_nav_header")
                        )
                    },
                    onClick = { scopePrefs.setNavAndHeaderEnabled(context, !scopePrefs.navAndHeaderEnabled) }
                )

                SettingsInsetDivider()

                SettingsInsetRow(
                    icon = Icons.Default.Layers,
                    tileColor = Color(0xFF5E5CE6),
                    title = "Records & Details",
                    subtitle = "Booking cards, filters & detail screens",
                    trailingContent = {
                        GlassRefractToggle(
                            checked = scopePrefs.recordsCardsEnabled,
                            onCheckedChange = { scopePrefs.setRecordsCardsEnabled(context, it) },
                            description = "Records & Details Liquid Glass",
                            activeColor = currentAccentColor,
                            backdrop = backdrop,
                            modifier = Modifier.testTag("lg_scope_toggle_records")
                        )
                    },
                    onClick = { scopePrefs.setRecordsCardsEnabled(context, !scopePrefs.recordsCardsEnabled) }
                )

                SettingsInsetDivider()

                SettingsInsetRow(
                    icon = Icons.Default.Dashboard,
                    tileColor = Color(0xFF30D158),
                    title = "Dashboard & Tools",
                    subtitle = "Dashboard, Attendance, Contacts & Inventory",
                    trailingContent = {
                        GlassRefractToggle(
                            checked = scopePrefs.dashboardAndToolsEnabled,
                            onCheckedChange = { scopePrefs.setDashboardAndToolsEnabled(context, it) },
                            description = "Dashboard & Tools Liquid Glass",
                            activeColor = currentAccentColor,
                            backdrop = backdrop,
                            modifier = Modifier.testTag("lg_scope_toggle_dashboard")
                        )
                    },
                    onClick = { scopePrefs.setDashboardAndToolsEnabled(context, !scopePrefs.dashboardAndToolsEnabled) }
                )

                SettingsInsetDivider()

                SettingsInsetRow(
                    icon = Icons.Default.Widgets,
                    tileColor = Color(0xFFFF9F0A),
                    title = "Popups & Menus",
                    subtitle = "Dropdowns, dialogs & receipt previews",
                    trailingContent = {
                        GlassRefractToggle(
                            checked = scopePrefs.menusAndDialogsEnabled,
                            onCheckedChange = { scopePrefs.setMenusAndDialogsEnabled(context, it) },
                            description = "Popups & Menus Liquid Glass",
                            activeColor = currentAccentColor,
                            backdrop = backdrop,
                            modifier = Modifier.testTag("lg_scope_toggle_menus")
                        )
                    },
                    onClick = { scopePrefs.setMenusAndDialogsEnabled(context, !scopePrefs.menusAndDialogsEnabled) }
                )

                SettingsInsetDivider()

                SettingsInsetRow(
                    icon = Icons.Default.ToggleOn,
                    tileColor = Color(0xFFBF5AF2),
                    title = "Switches & Sliders",
                    subtitle = "Refractive glass thumbs on toggles & sliders",
                    trailingContent = {
                        GlassRefractToggle(
                            checked = scopePrefs.controlsAndSlidersEnabled,
                            onCheckedChange = { scopePrefs.setControlsAndSlidersEnabled(context, it) },
                            description = "Switches & Sliders Liquid Glass",
                            activeColor = currentAccentColor,
                            backdrop = backdrop,
                            modifier = Modifier.testTag("lg_scope_toggle_controls")
                        )
                    },
                    onClick = { scopePrefs.setControlsAndSlidersEnabled(context, !scopePrefs.controlsAndSlidersEnabled) }
                )

                SettingsInsetDivider()

                SettingsInsetRow(
                    icon = Icons.Default.EditNote,
                    tileColor = Color(0xFFFF375F),
                    title = "New Entry Forms",
                    subtitle = "Apply glass cards to New Entry across 6 tabs",
                    trailingContent = {
                        GlassRefractToggle(
                            checked = scopePrefs.newEntryFormsEnabled,
                            onCheckedChange = { scopePrefs.setNewEntryFormsEnabled(context, it) },
                            description = "New Entry Forms Liquid Glass",
                            activeColor = currentAccentColor,
                            backdrop = backdrop,
                            modifier = Modifier.testTag("lg_scope_toggle_new_entry")
                        )
                    },
                    onClick = { scopePrefs.setNewEntryFormsEnabled(context, !scopePrefs.newEntryFormsEnabled) }
                )
            }
        }

        // ============================================================
        // 3. THEME MODE GROUP
        // ============================================================
        SettingsInsetGroup(
            title = "Theme Mode",
            isAmoled = isAmoled,
            isDark = isDark
        ) {
            val modes = remember {
                listOf(
                    ThemeModeOption(AppThemeMode.SYSTEM, "System", Icons.Default.PhoneAndroid),
                    ThemeModeOption(AppThemeMode.LIGHT, "Light", Icons.Default.LightMode),
                    ThemeModeOption(AppThemeMode.DARK, "Dark", Icons.Default.NightsStay),
                    ThemeModeOption(AppThemeMode.AMOLED, "AMOLED", Icons.Default.Contrast)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                modes.forEach { option ->
                    LargeThemeCard(
                        option = option,
                        isSelected = themeMode == option.mode,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectThemeMode(option.mode)
                        },
                        currentAccentColor = currentAccentColor,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ============================================================
        // 4. COLOR PALETTES GROUP (8 Curated Multi-Color Palettes)
        // ============================================================
        SettingsInsetGroup(
            title = "Color Palettes",
            isAmoled = isAmoled,
            isDark = isDark
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                if (isMaterialLook && selectedPaletteId == null) {
                    Text(
                        text = "Using phone dynamic theme · toggle any palette to override",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = secondaryTextColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .testTag("dynamic_theme_active_label")
                    )
                }
                PredefinedThemePalettes.chunked(2).forEach { rowPalettes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowPalettes.forEach { palette ->
                            val isSelected = selectedPaletteId.equals(palette.id, ignoreCase = true)
                            PaletteCard(
                                palette = palette,
                                isSelected = isSelected,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                backdrop = backdrop,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (isSelected) {
                                        if (isMaterialLook) {
                                            onSelectPaletteId(null)
                                        }
                                    } else {
                                        onSelectPaletteId(palette.id)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowPalettes.size < 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // ============================================================
        // 5. WALLPAPER STUDIO GROUP
        // ============================================================
        SettingsInsetGroup(
            title = "Wallpaper Studio",
            isAmoled = isAmoled,
            isDark = isDark
        ) {
            SettingsInsetRow(
                icon = Icons.Default.Wallpaper,
                tileColor = Color(0xFFAF52DE),
                title = "Enable Custom Wallpaper",
                subtitle = if (isDark) "Applies to Dark & AMOLED screens" else "Applies to Light mode screens",
                trailingContent = {
                    GlassRefractToggle(
                        checked = wallpaperEnabled,
                        onCheckedChange = { CustomBackgroundPreference.setEnabled(context, it) },
                        modifier = Modifier.testTag("custom_bg_enabled_switch"),
                        description = "Enable Custom Wallpaper",
                        activeColor = currentAccentColor,
                        backdrop = backdrop
                    )
                },
                onClick = { CustomBackgroundPreference.setEnabled(context, !wallpaperEnabled) }
            )

            SettingsInsetDivider()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Wallpaper Preview Frame (with live blur & dim)
                val previewFrameShape = RoundedCornerShape(18.dp)
                val dashColor = MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = if (isAmoled) 0.5f else 0.7f
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(124.dp)
                        .clip(previewFrameShape)
                        .background(
                            if (isAmoled) Color(0xFF1A1A1F)
                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.4f else 0.65f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = activeWallpaperBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Active custom wallpaper preview",
                            contentScale = ContentScale.Crop,
                            alpha = if (wallpaperEnabled) 1f else 0.35f,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (wallpaperEnabled && wallpaperBlurDp > 0.5f) {
                                        Modifier.blur(
                                            radius = wallpaperBlurDp.dp,
                                            edgeTreatment = BlurredEdgeTreatment.Rectangle
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                        if (wallpaperEnabled && wallpaperDimAlpha > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = wallpaperDimAlpha))
                            )
                        }
                    } else {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRoundRect(
                                color = dashColor,
                                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                                style = Stroke(
                                    width = 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                )
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = secondaryTextColor.copy(alpha = 0.75f),
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Using default ambient scene",
                                fontSize = 12.sp,
                                color = secondaryTextColor
                            )
                        }
                    }

                    Surface(
                        color = if (bmp != null) Color.Black.copy(alpha = 0.58f)
                        else if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        val badgeLabel = when {
                            bmp == null -> "No wallpaper set"
                            !wallpaperEnabled -> "Hidden"
                            else -> "Applied to app screens"
                        }
                        Text(
                            text = badgeLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (bmp != null) Color.White else secondaryTextColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Choose Photo / Remove pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val chooseTag = if (isDark) "custom_bg_dark_choose" else "custom_bg_light_choose"
                    val removeTag = if (isDark) "custom_bg_dark_remove" else "custom_bg_light_remove"
                    val btnOnColor = if (currentAccentColor.luminance() > 0.5f) Color.Black else Color.White

                    Surface(
                        onClick = {
                            wallpaperPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        color = currentAccentColor,
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag(chooseTag)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = btnOnColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Choose Photo",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = btnOnColor,
                                maxLines = 1
                            )
                        }
                    }

                    val errorColor = MaterialTheme.colorScheme.error
                    Surface(
                        onClick = {
                            if (hasActiveWallpaper) {
                                if (isDark) CustomBackgroundPreference.clearDark(context)
                                else CustomBackgroundPreference.clearLight(context)
                            }
                        },
                        enabled = hasActiveWallpaper,
                        color = if (hasActiveWallpaper) {
                            errorColor.copy(alpha = if (isDark) 0.18f else 0.1f)
                        } else {
                            if (isAmoled) Color(0xFF1A1A1F)
                            else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
                        },
                        shape = RoundedCornerShape(percent = 50),
                        border = BorderStroke(
                            width = 0.75.dp,
                            color = if (hasActiveWallpaper) {
                                errorColor.copy(alpha = if (isDark) 0.4f else 0.25f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag(removeTag)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = if (hasActiveWallpaper) errorColor else secondaryTextColor.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Remove",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (hasActiveWallpaper) errorColor else secondaryTextColor.copy(alpha = 0.45f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            SettingsInsetDivider(startPadding = 16.dp)

            // Wallpaper Blur Slider (0f..24f dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Wallpaper Blur",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor
                    )
                    Text(
                        text = "${wallpaperBlurDp.roundToInt()} dp",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = currentAccentColor
                    )
                }
                GlassSlider(
                    value = wallpaperBlurDp,
                    onValueChange = { CustomBackgroundPreference.setBlurDp(context, it) },
                    valueRange = 0f..24f,
                    enabled = wallpaperEnabled,
                    activeColor = currentAccentColor,
                    backdrop = backdrop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallpaper_blur_slider")
                )
            }

            SettingsInsetDivider(startPadding = 16.dp)

            // Wallpaper Dim Slider (0f..0.75f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Wallpaper Dim",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor
                    )
                    Text(
                        text = "${(wallpaperDimAlpha * 100f).roundToInt()}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = currentAccentColor
                    )
                }
                GlassSlider(
                    value = wallpaperDimAlpha,
                    onValueChange = { CustomBackgroundPreference.setDimAlpha(context, it) },
                    valueRange = 0f..0.75f,
                    enabled = wallpaperEnabled,
                    activeColor = currentAccentColor,
                    backdrop = backdrop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallpaper_dim_slider")
                )
            }
        }

        // ============================================================
        // 5B. APP ICON GROUP (4 Adaptive Launcher Icons)
        // ============================================================
        SettingsInsetGroup(
            title = "App Icon",
            isAmoled = isAmoled,
            isDark = isDark
        ) {
            val activeIconId = DisplayPreferences.selectedAppIconId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppIconOption.entries.forEach { option ->
                    val isSelected = activeIconId == option.id
                    val bgRes = when (option) {
                        AppIconOption.CLASSIC -> null
                        AppIconOption.MIDNIGHT -> R.drawable.ic_launcher_midnight_bg
                        AppIconOption.ROYAL_GOLD -> R.drawable.ic_launcher_royal_gold_bg
                        AppIconOption.MINIMAL_MONO -> R.drawable.ic_launcher_minimal_mono_bg
                    }
                    val fgRes = when (option) {
                        AppIconOption.CLASSIC -> R.drawable.ic_launcher_foreground
                        AppIconOption.MIDNIGHT -> R.drawable.ic_launcher_midnight_fg
                        AppIconOption.ROYAL_GOLD -> R.drawable.ic_launcher_royal_gold_fg
                        AppIconOption.MINIMAL_MONO -> R.drawable.ic_launcher_minimal_mono_fg
                    }
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            currentAccentColor
                        } else if (isDark || isAmoled) {
                            Color.White.copy(alpha = 0.14f)
                        } else {
                            Color.Black.copy(alpha = 0.08f)
                        },
                        animationSpec = tween(160),
                        label = "AppIconBorder_${option.id}"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                if (option.id != activeIconId) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val changed = DisplayPreferences.setAppIcon(context, option.id)
                                    if (changed) {
                                        Toast.makeText(
                                            context,
                                            "App icon updated — launcher may take a moment to refresh",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                            .padding(vertical = 4.dp)
                            .testTag("app_icon_tile_${option.id}")
                    ) {
                        Box(
                            modifier = Modifier.size(62.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val iconShape = RoundedCornerShape(16.dp)
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .shadow(
                                        elevation = if (isSelected) 6.dp else 2.dp,
                                        shape = iconShape,
                                        clip = false
                                    )
                                    .clip(iconShape)
                                    .background(
                                        color = if (option == AppIconOption.CLASSIC) Color(0xFFFAFAFA) else Color.Transparent,
                                        shape = iconShape
                                    )
                                    .border(
                                        width = if (isSelected) 2.2.dp else 0.9.dp,
                                        color = borderColor,
                                        shape = iconShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (bgRes != null) {
                                    Image(
                                        painter = painterResource(id = bgRes),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Image(
                                    painter = painterResource(id = fgRes),
                                    contentDescription = "${option.label} app icon",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(currentAccentColor, CircleShape)
                                        .border(1.5.dp, if (isAmoled) Color.Black else Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = if (currentAccentColor.luminance() > 0.55f) Color.Black else Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = option.label,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) currentAccentColor else secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // ============================================================
        // 5C. TYPOGRAPHY & READABILITY GROUP
        // ============================================================
        SettingsInsetGroup(
            title = "Typography & Readability",
            isAmoled = isAmoled,
            isDark = isDark
        ) {
            val activeFont = DisplayPreferences.selectedFontFamily
            val activeFontScale = DisplayPreferences.fontScaleMultiplier
            val activeVisibility = DisplayPreferences.fontVisibilityLevel

            // 1. Live Text Sample Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isAmoled) Color(0xFF1A1A1F)
                        else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.45f else 0.65f)
                    )
                    .border(
                        width = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.50f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("typography_live_sample_box")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "BaagBaan Boi · LP-150 · ₹1,81,500",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Preview of active font, size & outdoor visibility",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            SettingsInsetDivider()

            // 2. Font Family 4-column selector row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Font Style",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = primaryTextColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppFontFamilyOption.entries.forEach { option ->
                        val isSelected = activeFont == option
                        val tileShape = RoundedCornerShape(14.dp)
                        val tileBg by animateColorAsState(
                            targetValue = if (isSelected) {
                                currentAccentColor.copy(alpha = if (isDark) 0.22f else 0.13f)
                            } else if (isAmoled) {
                                Color(0xFF1C1C21)
                            } else if (isDark) {
                                Color.White.copy(alpha = 0.05f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
                            },
                            animationSpec = tween(160),
                            label = "FontTileBg_${option.id}"
                        )
                        val tileBorder = if (isSelected) {
                            currentAccentColor
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.30f else 0.45f)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(tileShape)
                                .background(tileBg, tileShape)
                                .border(width = if (isSelected) 1.5.dp else 0.75.dp, color = tileBorder, shape = tileShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    DisplayPreferences.setFontFamily(context, option)
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .testTag("font_family_tile_${option.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Aa",
                                fontFamily = option.toFontFamily(),
                                fontSize = 19.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) currentAccentColor else primaryTextColor,
                                maxLines = 1
                            )
                            Text(
                                text = option.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) currentAccentColor else secondaryTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            SettingsInsetDivider()

            // 3. Font Size Slider (0.85f..1.25f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Font Size",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (abs(activeFontScale - 1.0f) > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(currentAccentColor.copy(alpha = if (isDark) 0.18f else 0.12f))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        DisplayPreferences.setFontScaleMultiplier(context, 1.0f)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("font_size_reset_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Reset",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = currentAccentColor
                                )
                            }
                        }
                        Text(
                            text = "${(activeFontScale * 100f).roundToInt()}%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = currentAccentColor,
                            modifier = Modifier.testTag("font_size_percentage_label")
                        )
                    }
                }
                GlassSlider(
                    value = activeFontScale,
                    onValueChange = { DisplayPreferences.setFontScaleMultiplier(context, it) },
                    valueRange = DisplayPreferences.MIN_FONT_SCALE..DisplayPreferences.MAX_FONT_SCALE,
                    activeColor = currentAccentColor,
                    backdrop = backdrop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("font_size_slider")
                )
            }

            SettingsInsetDivider()

            // 4. Font Visibility 3-option segmented pill row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Font Visibility",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor
                    )
                    Text(
                        text = when (activeVisibility) {
                            FontVisibilityLevel.NORMAL -> "Standard contrast"
                            FontVisibilityLevel.CRISP -> "Sharper weight & contrast"
                            FontVisibilityLevel.HIGH_CONTRAST -> "Max sunlight contrast"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = secondaryTextColor
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FontVisibilityLevel.entries.forEach { level ->
                        val isSelected = activeVisibility == level
                        val pillShape = RoundedCornerShape(percent = 50)
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) {
                                currentAccentColor.copy(alpha = if (isDark) 0.24f else 0.14f)
                            } else if (isAmoled) {
                                Color(0xFF1C1C21)
                            } else if (isDark) {
                                Color.White.copy(alpha = 0.06f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                            },
                            animationSpec = tween(160),
                            label = "VisibilityPillBg_${level.id}"
                        )
                        val pillBorder = if (isSelected) {
                            currentAccentColor.copy(alpha = if (isDark) 0.72f else 0.62f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.32f else 0.48f)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(38.dp)
                                .clip(pillShape)
                                .background(pillBg, pillShape)
                                .border(
                                    width = if (isSelected) 1.25.dp else 0.75.dp,
                                    color = pillBorder,
                                    shape = pillShape
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    DisplayPreferences.setFontVisibilityLevel(context, level)
                                }
                                .testTag("font_visibility_pill_${level.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = level.label,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) currentAccentColor else primaryTextColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // ============================================================
        // 6. DISPLAY & IDENTITY GROUP
        // ============================================================
        SettingsInsetGroup(
            title = "Display & Identity",
            isAmoled = isAmoled,
            isDark = isDark
        ) {
            SettingsInsetRow(
                icon = Icons.Default.Home,
                tileColor = Color(0xFF0A84FF),
                title = "Default Open Tab",
                trailingValue = DisplayPreferences.defaultOpenTab,
                onClick = { onOpenDefaultTabPicker() },
                testTag = "default_open_tab_row"
            )

            SettingsInsetDivider()

            val maxHzLabel = if (DisplayPreferences.maxSupportedRefreshRateHz > 60f) {
                DisplayPreferences.maxSupportedRefreshRateHz.roundToInt()
            } else {
                120
            }
            val activeHzLabel = DisplayPreferences.activeRefreshRateHz.roundToInt()
            SettingsInsetRow(
                icon = Icons.Default.Speed,
                tileColor = Color(0xFF34C759),
                title = "High Refresh Rate (${maxHzLabel}Hz)",
                subtitle = if (DisplayPreferences.highRefreshRateEnabled) {
                    "Active: ${activeHzLabel}Hz · Forcing smoothest mode"
                } else {
                    "Active: ${activeHzLabel}Hz · Standard 60Hz / battery saver"
                },
                trailingContent = {
                    GlassRefractToggle(
                        checked = DisplayPreferences.highRefreshRateEnabled,
                        onCheckedChange = { enabled ->
                            DisplayPreferences.setHighRefreshRateEnabled(context, enabled, activity)
                        },
                        modifier = Modifier.testTag("high_refresh_rate_switch"),
                        description = "High Refresh Rate",
                        activeColor = currentAccentColor,
                        backdrop = backdrop
                    )
                },
                onClick = {
                    DisplayPreferences.setHighRefreshRateEnabled(
                        context,
                        !DisplayPreferences.highRefreshRateEnabled,
                        activity
                    )
                }
            )

            SettingsInsetDivider()

            SettingsInsetRow(
                icon = Icons.Default.Vibration,
                tileColor = Color(0xFFFF9500),
                title = "Haptic Feedback",
                subtitle = "Touch vibration on taps, switches & scrolling",
                trailingContent = {
                    GlassRefractToggle(
                        checked = DisplayPreferences.hapticsEnabled,
                        onCheckedChange = { enabled ->
                            DisplayPreferences.setHapticsEnabled(context, enabled)
                            if (enabled) {
                                customHaptics.play(Haptic.ToggleOn)
                            }
                        },
                        modifier = Modifier.testTag("haptic_feedback_switch"),
                        description = "Haptic Feedback",
                        activeColor = currentAccentColor,
                        backdrop = backdrop
                    )
                },
                onClick = {
                    val next = !DisplayPreferences.hapticsEnabled
                    DisplayPreferences.setHapticsEnabled(context, next)
                    if (next) {
                        customHaptics.play(Haptic.ToggleOn)
                    }
                }
            )

            SettingsInsetDivider()

            SettingsInsetRow(
                icon = Icons.Default.Palette,
                tileColor = Color(0xFFAF52DE),
                title = "Default Icon Colours",
                subtitle = if (IconPresetSettings.enabled) "Colorful per-icon tints active" else "Unified palette accent tint",
                trailingContent = {
                    GlassRefractToggle(
                        checked = IconPresetSettings.enabled,
                        onCheckedChange = { IconPresetSettings.setEnabled(context, it) },
                        modifier = Modifier.testTag("icon_preset_switch"),
                        description = "Default Icon Colours",
                        activeColor = currentAccentColor,
                        backdrop = backdrop
                    )
                },
                onClick = { IconPresetSettings.setEnabled(context, !IconPresetSettings.enabled) }
            )

            // Live 5-icon preview strip
            val previewItems = remember {
                listOf(
                    "Dashboard" to Icons.Default.Dashboard,
                    "Inventory" to Icons.Default.Inventory2,
                    "Contacts" to Icons.Default.Contacts,
                    "Attendance" to Icons.Default.EventAvailable,
                    "Reminders" to Icons.Default.NotificationsActive
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                previewItems.forEach { (label, icon) ->
                    val targetTint = if (IconPresetSettings.enabled) {
                        presetIconColor(icon, isDark)
                    } else {
                        currentAccentColor
                    }
                    val animatedTint by animateColorAsState(
                        targetValue = targetTint,
                        animationSpec = tween(220),
                        label = "IconStripTint_$label"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(animatedTint.copy(alpha = if (isDark) 0.18f else 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = animatedTint,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}


// ============================================================
// 1-TAP QUICK STYLE PRESETS STRIP
// ============================================================
private enum class PresetVisualStyle {
    LIQUID_GLASS,
    MATERIAL_SOFT_BLUR,
    PURE_FLAT
}

private data class QuickStylePreset(
    val id: String,
    val label: String,
    val mode: AppThemeMode,
    val style: PresetVisualStyle
)

@Composable
private fun QuickStylePresetsStrip(
    themeMode: AppThemeMode,
    isLiquidGlass: Boolean,
    isMaterialLook: Boolean,
    isDark: Boolean,
    accentColor: Color,
    containerColor: Color,
    border: BorderStroke,
    onApplyPreset: (QuickStylePreset) -> Unit
) {
    val presets = remember {
        listOf(
            QuickStylePreset("amoled_glass", "AMOLED Glass", AppThemeMode.AMOLED, PresetVisualStyle.LIQUID_GLASS),
            QuickStylePreset("soft_blur_dark", "Soft Blur Dark", AppThemeMode.DARK, PresetVisualStyle.MATERIAL_SOFT_BLUR),
            QuickStylePreset("crystal_light", "Crystal Light", AppThemeMode.LIGHT, PresetVisualStyle.LIQUID_GLASS),
            QuickStylePreset("pure_flat", "Pure Flat", AppThemeMode.SYSTEM, PresetVisualStyle.PURE_FLAT)
        )
    }

    val currentStyle = when {
        isLiquidGlass -> PresetVisualStyle.LIQUID_GLASS
        isMaterialLook -> PresetVisualStyle.MATERIAL_SOFT_BLUR
        else -> PresetVisualStyle.PURE_FLAT
    }

    val pillShape = RoundedCornerShape(percent = 50)

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(presets, key = { it.id }) { preset ->
            val isActive = themeMode == preset.mode && currentStyle == preset.style
            val bg by animateColorAsState(
                targetValue = if (isActive) {
                    accentColor.copy(alpha = if (isDark) 0.22f else 0.12f)
                } else {
                    containerColor
                },
                animationSpec = tween(160),
                label = "PresetBg_${preset.id}"
            )
            val fg by animateColorAsState(
                targetValue = if (isActive) {
                    if (isDark) Color.White else accentColor
                } else {
                    if (isDark) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(160),
                label = "PresetFg_${preset.id}"
            )
            val activeBorder = BorderStroke(1.25.dp, accentColor)

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(38.dp)
                    .clip(pillShape)
                    .background(bg, pillShape)
                    .border(if (isActive) activeBorder else border, pillShape)
                    .clickable { onApplyPreset(preset) }
                    .padding(horizontal = 14.dp)
                    .testTag("style_preset_${preset.id}"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isActive) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Active preset",
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = preset.label,
                        fontSize = 12.5.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// ============================================================
// VISUAL STYLE TILE (Material 3 vs Liquid Glass)
// ============================================================
@Composable
private fun VisualStyleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "VisualStyleScale"
    )
    val tileShape = RoundedCornerShape(20.dp)
    val bg by animateColorAsState(
        targetValue = when {
            isSelected -> accentColor.copy(alpha = if (isDark) 0.20f else 0.11f)
            isAmoled -> Color(0xFF1C1C21)
            isDark -> Color.White.copy(alpha = 0.06f)
            else -> Color(0xFFF2F2F7)
        },
        animationSpec = tween(160),
        label = "VisualStyleBg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> accentColor
            isAmoled -> Color.White.copy(alpha = 0.10f)
            isDark -> Color.White.copy(alpha = 0.12f)
            else -> Color.Black.copy(alpha = 0.06f)
        },
        animationSpec = tween(160),
        label = "VisualStyleBorder"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(tileShape)
            .background(bg, tileShape)
            .border(
                width = if (isSelected) 1.75.dp else 0.75.dp,
                color = borderColor,
                shape = tileShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(14.dp)
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(accentColor)
                    .align(Alignment.TopEnd),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = if (accentColor.luminance() > 0.5f) Color.Black else Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) accentColor.copy(alpha = if (isDark) 0.28f else 0.16f)
                        else if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) accentColor else if (isDark) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    color = if (isDark) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}

// ============================================================
// CURATED PALETTE CARD (Refreshed 2-Column Grid Tile)
// ============================================================
@Composable
private fun PaletteCard(
    palette: AppPalette,
    isSelected: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "PaletteCardScale"
    )
    val tileShape = RoundedCornerShape(20.dp)
    val activeAccent = palette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    val toggleActiveColor = if (palette.isTwoColor && (isDark || isAmoled)) {
        Color(0xFF52525B)
    } else if (palette.isTwoColor) {
        Color(0xFF18181B)
    } else {
        palette.primary
    }
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            activeAccent
        } else if (isAmoled) {
            Color.White.copy(alpha = 0.10f)
        } else if (isDark) {
            Color.White.copy(alpha = 0.12f)
        } else {
            Color.Black.copy(alpha = 0.06f)
        },
        animationSpec = tween(160),
        label = "PaletteBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) {
            activeAccent.copy(alpha = if (isDark) 0.16f else 0.09f)
        } else if (isAmoled) {
            Color(0xFF1C1C21)
        } else if (isDark) {
            Color.White.copy(alpha = 0.05f)
        } else {
            Color(0xFFF2F2F7)
        },
        animationSpec = tween(160),
        label = "PaletteBg"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(tileShape)
            .background(bgColor, tileShape)
            .border(
                width = if (isSelected) 1.75.dp else 0.75.dp,
                color = borderColor,
                shape = tileShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("palette_card_${palette.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CircularPalettePreview(
                palette = palette,
                isSelected = isSelected,
                isDark = isDark,
                ringColor = activeAccent,
                modifier = Modifier.size(42.dp)
            )

            GlassRefractToggle(
                checked = isSelected,
                onCheckedChange = { checked ->
                    if (checked != isSelected) onClick()
                },
                activeColor = toggleActiveColor,
                backdrop = backdrop,
                description = palette.name,
                modifier = Modifier.testTag("palette_toggle_${palette.id}")
            )
        }
    }
}

@Composable
private fun CircularPalettePreview(
    palette: AppPalette,
    isSelected: Boolean,
    isDark: Boolean,
    ringColor: Color = palette.primary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .then(
                if (isSelected) {
                    Modifier
                        .border(
                            width = 2.dp,
                            color = ringColor,
                            shape = CircleShape
                        )
                        .padding(3.dp)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .border(
                    width = 1.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.14f),
                    shape = CircleShape
                )
        ) {
            if (palette.isTwoColor) {
                drawArc(
                    color = palette.primary,
                    startAngle = 90f,
                    sweepAngle = 180f,
                    useCenter = true,
                    size = size
                )
                drawArc(
                    color = palette.secondary,
                    startAngle = 270f,
                    sweepAngle = 180f,
                    useCenter = true,
                    size = size
                )
            } else {
                drawArc(
                    color = palette.primary,
                    startAngle = 180f,
                    sweepAngle = 90f,
                    useCenter = true,
                    size = size
                )
                drawArc(
                    color = palette.secondary,
                    startAngle = 270f,
                    sweepAngle = 90f,
                    useCenter = true,
                    size = size
                )
                drawArc(
                    color = palette.tertiary,
                    startAngle = 0f,
                    sweepAngle = 90f,
                    useCenter = true,
                    size = size
                )
                drawArc(
                    color = palette.neutral,
                    startAngle = 90f,
                    sweepAngle = 90f,
                    useCenter = true,
                    size = size
                )
            }
        }
    }
}

// ============================================================
// THEME MODE TILE
// ============================================================
private data class ThemeModeOption(
    val mode: AppThemeMode,
    val title: String,
    val icon: ImageVector
)

@Composable
private fun LargeThemeCard(
    option: ThemeModeOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    currentAccentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val activeContainerColor by animateColorAsState(
        targetValue = if (isSelected) {
            currentAccentColor.copy(alpha = if (isDark) 0.22f else 0.12f)
        } else if (isAmoled) {
            Color(0xFF1C1C21)
        } else if (isDark) {
            Color.White.copy(alpha = 0.05f)
        } else {
            Color(0xFFF2F2F7)
        },
        animationSpec = tween(160),
        label = "ThemeModeBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            currentAccentColor
        } else if (isDark) {
            Color.White.copy(alpha = 0.12f)
        } else {
            Color.Black.copy(alpha = 0.06f)
        },
        animationSpec = tween(160),
        label = "ThemeModeBorder"
    )

    Box(
        modifier = modifier
            .height(74.dp)
            .clip(shape)
            .background(activeContainerColor, shape)
            .border(
                width = if (isSelected) 1.75.dp else 0.75.dp,
                color = borderColor,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp)
            .testTag("theme_mode_${option.mode.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ThemedIcon(
                imageVector = option.icon,
                contentDescription = option.title,
                tint = if (isSelected) {
                    currentAccentColor
                } else {
                    if (isDark) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = option.title,
                fontSize = 11.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isSelected) {
                    if (isDark) Color.White else currentAccentColor
                } else {
                    if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        if (isSelected) {
            ThemedIcon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Selected",
                tint = currentAccentColor,
                modifier = Modifier
                    .size(14.dp)
                    .align(Alignment.TopEnd)
            )
        }
    }
}

private fun decodePreviewBitmap(path: String, maxDim: Int): android.graphics.Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            var halfW = bounds.outWidth / 2
            var halfH = bounds.outHeight / 2
            while (halfW / sample >= maxDim && halfH / sample >= maxDim) {
                sample *= 2
            }
        }
        BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
    } catch (_: Exception) {
        null
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
