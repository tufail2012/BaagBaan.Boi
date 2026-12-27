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
import androidx.compose.animation.AnimatedContent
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
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosSwipeBack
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DisplaySettings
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
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RoundedCorner
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TextFields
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
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.util.rememberScrollHapticFeedback
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.AppFontFamilyOption
import com.example.ui.theme.AppIconOption
import com.example.ui.theme.AppearanceProfileId
import com.example.ui.theme.CardShadowLevel
import com.example.ui.theme.CornerRoundnessPreset
import com.example.ui.theme.DateDisplayFormat
import com.example.ui.theme.FontVisibilityLevel
import com.example.ui.theme.InputFieldStyleOption
import com.example.ui.theme.MotionStyle
import com.example.ui.theme.NavIndicatorStyle
import com.example.ui.theme.NumberGrouping
import com.example.ui.theme.TabTransitionStyle
import com.example.ui.theme.UiDensity
import kotlin.math.abs
import kotlin.math.roundToInt
import com.example.ui.AppThemeMode
import com.example.ui.components.security.LocalSettingsGlassBackdrop
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.settingsLiquidGlassSurface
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
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.PredefinedThemePalettes
import com.example.ui.theme.presetIconColor
import com.example.ui.theme.resolveAppPalette
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import android.os.Build
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.geometry.Size
import com.example.ui.components.backdrop.backdrops.layerBackdrop as vendoredLayerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberCanvasBackdrop as rememberVendoredCanvasBackdrop
import com.example.ui.components.backdrop.backdrops.rememberCombinedBackdrop as rememberVendoredCombinedBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop as rememberVendoredLayerBackdrop
import com.example.ui.components.backdrop.drawBackdrop as drawVendoredBackdrop
import com.example.ui.components.backdrop.effects.blur as vendoredBlur
import com.example.ui.components.backdrop.effects.lens as vendoredLens
import com.example.ui.components.backdrop.highlight.Highlight as VendoredHighlight
import com.example.ui.components.backdrop.highlight.HighlightStyle as VendoredHighlightStyle
import com.example.ui.components.backdrop.shadow.Shadow as VendoredShadow
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.animation.IosMotion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class AppearanceSubPage {
    MAIN,
    LIQUID_GLASS,
    COLOR_PALETTES,
    TYPOGRAPHY,
    DISPLAY_IDENTITY,
    WALLPAPER,
    CORNER_ROUNDNESS,
    MOTION_FEEL,
    LAYOUT_STYLE,
    PROFILES,
    HAPTICS_SOUND,
    RECEIPT_STYLE,
    SCREEN_EFFECTS
}

@Composable
fun ThemeColoursDialog(
    themeMode: AppThemeMode,
    pureBlackEnabled: Boolean = false,
    selectedColorHex: String,
    selectedPaletteId: String? = null,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSetPureBlackEnabled: (Boolean) -> Unit = {},
    onSelectColorHex: (String) -> Unit,
    onSelectPaletteId: (String?) -> Unit = {},
    onDismissRequest: () -> Unit,
    onOpenSetupWizard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeSubPage by rememberSaveable { mutableStateOf(AppearanceSubPage.MAIN) }
    val modalContext = LocalContext.current
    val isReducedMotion = remember(modalContext) { IosMotion.isReducedMotion(modalContext) }

    BackHandler(enabled = activeSubPage != AppearanceSubPage.MAIN) {
        activeSubPage = if (activeSubPage == AppearanceSubPage.HAPTICS_SOUND) {
            AppearanceSubPage.DISPLAY_IDENTITY
        } else {
            AppearanceSubPage.MAIN
        }
    }

    val isDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val isAmoled = (themeMode == AppThemeMode.AMOLED) || (isDark && pureBlackEnabled)

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    val materialPrimary = MaterialTheme.colorScheme.primary
    val customAccentArgb = DisplayPreferences.customAccentArgb
    val activePalette = remember(selectedPaletteId, selectedColorHex, customAccentArgb) {
        resolveAppPalette(selectedPaletteId, selectedColorHex)
    }
    val isMaterialLook = MaterialLookPreference.enabled
    val currentAccentColor = remember(
        activePalette,
        materialPrimary,
        isMaterialLook,
        selectedPaletteId,
        customAccentArgb,
        isDark,
        isAmoled
    ) {
        if (isMaterialLook && selectedPaletteId == null) {
            materialPrimary
        } else {
            activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
        }
    }

    val themeScrollState = rememberScrollState()
    themeScrollState.rememberScrollHapticFeedback()

    AnimatedContent(
        targetState = activeSubPage,
        transitionSpec = {
            val isForward = (targetState != AppearanceSubPage.MAIN && initialState == AppearanceSubPage.MAIN) ||
                (targetState == AppearanceSubPage.HAPTICS_SOUND && initialState == AppearanceSubPage.DISPLAY_IDENTITY)
            if (isForward) {
                IosMotion.forwardTransition(isReducedMotion)
            } else {
                IosMotion.backTransition(isReducedMotion)
            }
        },
        label = "AppearanceSubPageTransition"
    ) { page ->
        val subPageBack: (() -> Unit)? = when (page) {
            AppearanceSubPage.MAIN -> null
            AppearanceSubPage.HAPTICS_SOUND -> { { activeSubPage = AppearanceSubPage.DISPLAY_IDENTITY } }
            else -> { { activeSubPage = AppearanceSubPage.MAIN } }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .iosSwipeBack(enabled = subPageBack != null, onBack = { subPageBack?.invoke() })
        ) {
            CompositionLocalProvider(LocalWallpaperScreen provides WallpaperScreen.APPEARANCE) {
            DisablePlatformOverscroll {
                when (page) {
            AppearanceSubPage.LIQUID_GLASS -> {
                LiquidGlassSettingsScreen(
                    isDark = isDark,
                    accentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.COLOR_PALETTES -> {
                ColorPalettesSubPage(
                    selectedPaletteId = selectedPaletteId,
                    onSelectPaletteId = onSelectPaletteId,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.TYPOGRAPHY -> {
                TypographySubPage(
                    isDark = isDark,
                    isAmoled = isAmoled,
                    currentAccentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.DISPLAY_IDENTITY -> {
                DisplayIdentitySubPage(
                    isDark = isDark,
                    isAmoled = isAmoled,
                    currentAccentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    onOpenHapticsSound = { activeSubPage = AppearanceSubPage.HAPTICS_SOUND },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.WALLPAPER -> {
                WallpaperStudioSubPage(
                    isDark = isDark,
                    isAmoled = isAmoled,
                    currentAccentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.HAPTICS_SOUND -> {
                HapticsSoundSubPage(
                    isDark = isDark,
                    isAmoled = isAmoled,
                    currentAccentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.DISPLAY_IDENTITY },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.CORNER_ROUNDNESS -> {
                CornerRoundnessSubPage(
                    isDark = isDark,
                    isAmoled = isAmoled,
                    currentAccentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.MOTION_FEEL -> {
                MotionFeelSubPage(
                    isDark = isDark,
                    isAmoled = isAmoled,
                    currentAccentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.LAYOUT_STYLE -> {
                LayoutStyleSubPage(
                    isDark = isDark,
                    isAmoled = isAmoled,
                    currentAccentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    modifier = modifier,
                    themeMode = themeMode,
                    pureBlackEnabled = pureBlackEnabled,
                    selectedColorHex = selectedColorHex,
                    selectedPaletteId = selectedPaletteId,
                    onSelectThemeMode = onSelectThemeMode,
                    onSetPureBlackEnabled = onSetPureBlackEnabled,
                    onSelectColorHex = onSelectColorHex,
                    onSelectPaletteId = onSelectPaletteId,
                )
            }
            AppearanceSubPage.PROFILES -> {
                AppearanceProfilesSubPage(
                    themeMode = themeMode,
                    pureBlackEnabled = pureBlackEnabled,
                    selectedPaletteId = selectedPaletteId,
                    onSelectThemeMode = onSelectThemeMode,
                    onSetPureBlackEnabled = onSetPureBlackEnabled,
                    onSelectPaletteId = onSelectPaletteId,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    currentAccentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.RECEIPT_STYLE -> {
                DigitalReceiptStyleSubPage(
                    isDark = isDark,
                    isAmoled = isAmoled,
                    currentAccentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.SCREEN_EFFECTS -> {
                ScreenEffectsSubPage(
                    isDark = isDark,
                    isAmoled = isAmoled,
                    currentAccentColor = currentAccentColor,
                    onBack = { activeSubPage = AppearanceSubPage.MAIN },
                    modifier = modifier,
                )
            }
            AppearanceSubPage.MAIN -> {
                BackHandler(onBack = onDismissRequest)

                val wpActive = isWallpaperActiveFor(WallpaperScreen.APPEARANCE, isDark = isDark, isAmoled = isAmoled)
                val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(themeScrollState)
                val themeHazeState = remember { HazeState() }
                val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
                val paintBgColor = if (wpActive) Color.Transparent else flatBgColor
                val paintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor) {
                    {
                        drawRect(paintBgColor)
                        drawContent()
                    }
                }
                val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
                val cardBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .testTag("theme_colours_screen")
    ) {
        // Single parent capturing background + scrolling content for floating header & scrim.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = themeHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Non-cyclic background sibling captured for cards (never reads headerBackdrop).
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
                    .layerBackdrop(cardBackdrop)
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

            val vendoredCardBackdrop = remember(cardBackdrop) { cardBackdrop.asVendoredBackdrop() }
            CompositionLocalProvider(
                LocalSettingsGlassBackdrop provides vendoredCardBackdrop
            ) {
                ThemeColoursContent(
                    themeMode = themeMode,
                    pureBlackEnabled = pureBlackEnabled,
                    selectedColorHex = selectedColorHex,
                    selectedPaletteId = selectedPaletteId,
                    onSelectThemeMode = onSelectThemeMode,
                    onSetPureBlackEnabled = onSetPureBlackEnabled,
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
                    onOpenLiquidGlassSettings = { activeSubPage = AppearanceSubPage.LIQUID_GLASS },
                    onOpenColorPalettes = { activeSubPage = AppearanceSubPage.COLOR_PALETTES },
                    onOpenTypography = { activeSubPage = AppearanceSubPage.TYPOGRAPHY },
                    onOpenDisplayIdentity = { activeSubPage = AppearanceSubPage.DISPLAY_IDENTITY },
                    onOpenWallpaper = { activeSubPage = AppearanceSubPage.WALLPAPER },
                    onOpenCornerRoundness = { activeSubPage = AppearanceSubPage.CORNER_ROUNDNESS },
                    onOpenMotionFeel = { activeSubPage = AppearanceSubPage.MOTION_FEEL },
                    onOpenLayoutStyle = { activeSubPage = AppearanceSubPage.LAYOUT_STYLE },
                    onOpenProfiles = { activeSubPage = AppearanceSubPage.PROFILES },
                    onOpenReceiptStyle = { activeSubPage = AppearanceSubPage.RECEIPT_STYLE },
                    onOpenScreenEffects = { activeSubPage = AppearanceSubPage.SCREEN_EFFECTS },
                    onOpenSetupWizard = onOpenSetupWizard,
                    isLargeTitleCollapsed = isLargeTitleCollapsed,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // iOS 27 Compact Floating Top Bar with progressive blur scrim
        IosCompactFloatingTopBar(
            title = "Appearance",
            isCollapsed = isLargeTitleCollapsed,
            onBack = onDismissRequest,
            hazeState = themeHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "theme_colours_back_button",
            titleTestTag = "theme_colours_title",
            modifier = Modifier.align(Alignment.TopCenter)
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
    pureBlackEnabled: Boolean = false,
    selectedColorHex: String,
    selectedPaletteId: String? = null,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSetPureBlackEnabled: (Boolean) -> Unit = {},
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
    onOpenColorPalettes: () -> Unit = {},
    onOpenTypography: () -> Unit = {},
    onOpenDisplayIdentity: () -> Unit = {},
    onOpenWallpaper: () -> Unit = {},
    onOpenCornerRoundness: () -> Unit = {},
    onOpenMotionFeel: () -> Unit = {},
    onOpenLayoutStyle: () -> Unit = {},
    onOpenProfiles: () -> Unit = {},
    onOpenReceiptStyle: () -> Unit = {},
    onOpenScreenEffects: () -> Unit = {},
    onOpenSetupWizard: () -> Unit = {},
    isLargeTitleCollapsed: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isLiquidGlass = LiquidGlassPreference.enabled
    val isMaterialLook = MaterialLookPreference.enabled
    var showResetDialog by remember { mutableStateOf(false) }
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val groupContainerColor = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val subtleBorder = BorderStroke(
        width = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = if (isAmoled) 0.34f else 0.28f
        )
    )
    val secondaryTextColor = if (isDark) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val primaryTextColor = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface

    DisablePlatformOverscroll {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .iosElasticOverscroll()
            .verticalScroll(scrollState)
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = rememberIosLargeTitleContentTopPadding(),
                bottom = navBarBottomPadding + 28.dp
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val vendoredPageBackdrop = remember(backdrop) { backdrop?.asVendoredBackdrop() }

        IosLargeTitleBlock(
            title = "Appearance",
            subtitle = "Display, palettes & wallpaper studio",
            isCollapsed = isLargeTitleCollapsed,
            titleTestTag = "appearance_large_title"
        )

        // ============================================================
        // 1. THEME GROUP (Real Liquid Glass Pill + Pure black)
        // ============================================================
        ThemeModeGlassGroup(
            themeMode = themeMode,
            pureBlackEnabled = pureBlackEnabled,
            onSelectThemeMode = { mode ->
                onSelectThemeMode(mode)
            },
            onSetPureBlackEnabled = { enabled ->
                onSetPureBlackEnabled(enabled)
            },
            currentAccentColor = currentAccentColor,
            containerColor = groupContainerColor,
            border = subtleBorder,
            isDark = isDark,
            isAmoled = isAmoled,
            backdrop = backdrop,
            pageBackdrop = vendoredPageBackdrop,
            primaryTextColor = primaryTextColor,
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
                    subtitle = "Material 3 Expressive · Tonal surfaces, shape morphing & spring motion",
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
                        val next = !isLiquidGlass
                        LiquidGlassPreference.setEnabled(context, next)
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
                trailingValue = "",
                onClick = onOpenLiquidGlassSettings,
                testTag = "liquid_glass_settings_row"
            )
        }

        // ============================================================
        // 3. STUDIO CUSTOMIZATION GROUP (Dedicated Sub-Page Tabs)
        // ============================================================
        val activePaletteObj = remember(selectedPaletteId) {
            if (selectedPaletteId == null) null
            else PredefinedThemePalettes.firstOrNull { it.id.equals(selectedPaletteId, ignoreCase = true) }
        }
        val paletteSubtitle = when {
            activePaletteObj != null -> activePaletteObj.displayTitle()
            isMaterialLook -> "Phone Dynamic Theme"
            else -> resolveAppPalette(null, selectedColorHex).displayTitle()
        }
        val typographySubtitle = "${DisplayPreferences.selectedFontFamily.label} · " +
            "${(DisplayPreferences.fontScaleMultiplier * 100f).roundToInt()}% · " +
            DisplayPreferences.fontVisibilityLevel.label
        val displayHz = if (DisplayPreferences.highRefreshRateEnabled) {
            val hz = if (DisplayPreferences.maxSupportedRefreshRateHz > 60f) {
                DisplayPreferences.maxSupportedRefreshRateHz.roundToInt()
            } else {
                120
            }
            "${hz}Hz"
        } else {
            "60Hz"
        }
        val displaySubtitle = "${DisplayPreferences.defaultOpenTab} · $displayHz"

        SettingsInsetGroup(
            title = "Studio Customization",
            isAmoled = isAmoled,
            isDark = isDark
        ) {
            // Row 1: Color Palettes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenColorPalettes)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("color_palettes_tab_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PaletteWheelMiniSwatch(
                    palette = activePaletteObj,
                    size = 38.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Color Palettes",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = paletteSubtitle,
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Color Palettes",
                    tint = secondaryTextColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SettingsInsetDivider()

            // Row 2: Typography & Readability
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenTypography)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("typography_tab_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(appSmallShape())
                        .background(Color(0xFF5856D6).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TextFields,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFF9E9BFF) else Color(0xFF5856D6),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Typography & Readability",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = typographySubtitle,
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Typography & Readability",
                    tint = secondaryTextColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SettingsInsetDivider()

            // Row 3: Display & Identity
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDisplayIdentity)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("display_identity_tab_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(appSmallShape())
                        .background(Color(0xFF34C759).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DisplaySettings,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFF5BE57D) else Color(0xFF28A745),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Display & Identity",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = displaySubtitle,
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Display & Identity",
                    tint = secondaryTextColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SettingsInsetDivider()

            // Row 3b: Wallpaper Studio (dedicated sub-page)
            val wallpaperOn = CustomBackgroundPreference.enabled &&
                (CustomBackgroundPreference.hasLight(context) || CustomBackgroundPreference.hasDark(context))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenWallpaper)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("wallpaper_studio_tab_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(appSmallShape())
                        .background(Color(0xFFAF52DE).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Wallpaper,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFFD08BFF) else Color(0xFF9333EA),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Wallpaper",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Custom photos, crop, blur & per-page control",
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = if (wallpaperOn) {
                        currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark || isAmoled) 0.24f else 0.28f)
                    }
                ) {
                    Text(
                        text = if (wallpaperOn) "On" else "Off",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (wallpaperOn) currentAccentColor else secondaryTextColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Wallpaper Studio",
                    tint = secondaryTextColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SettingsInsetDivider()

            // Row 4: Corner Roundness
            val cornerSubtitle = when {
                DisplayPreferences.standardMaterialShapes -> "Standard · 12dp"
                DisplayPreferences.customCornerDp != null -> "Custom · ${DisplayPreferences.effectiveCardCornerDp().roundToInt()}dp"
                else -> "${DisplayPreferences.cornerRoundnessPreset.label} · ${DisplayPreferences.cornerRoundnessPreset.cardDp.roundToInt()}dp"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenCornerRoundness)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("corner_roundness_tab_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(appSmallShape())
                        .background(Color(0xFFFF9500).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RoundedCorner,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFFFFB340) else Color(0xFFD97706),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Corner Roundness",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = cornerSubtitle,
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Corner Roundness",
                    tint = secondaryTextColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SettingsInsetDivider()

            // Row 5: Motion & Feel
            val motionSpeedStr = remember(DisplayPreferences.animationSpeed) {
                val rounded = (DisplayPreferences.animationSpeed * 100f).roundToInt()
                when {
                    rounded % 100 == 0 -> "${rounded / 100}.0x"
                    rounded % 10 == 0 -> "${rounded / 100}.${(rounded % 100) / 10}x"
                    else -> String.format("%.2fx", DisplayPreferences.animationSpeed)
                }
            }
            val motionSubtitle = if (!DisplayPreferences.animationsEnabled) {
                "Off"
            } else {
                "${DisplayPreferences.motionStyle.label} · $motionSpeedStr"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenMotionFeel)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("motion_feel_tab_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(appSmallShape())
                        .background(Color(0xFF007AFF).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Animation,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFF60A5FA) else Color(0xFF007AFF),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Motion & Feel",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = motionSubtitle,
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Motion & Feel",
                    tint = secondaryTextColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SettingsInsetDivider()

            // Row 6: Layout & Components
            val layoutStyleSubtitle = "${DisplayPreferences.headerStyle.label} · " +
                "${DisplayPreferences.navIndicatorStyle.label} · " +
                "${DisplayPreferences.cardShadowLevel.label} · " +
                DisplayPreferences.densityLevel.label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenLayoutStyle)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("layout_style_tab_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(appSmallShape())
                        .background(Color(0xFF06B6D4).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Widgets,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFF22D3EE) else Color(0xFF0891B2),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Layout & Components",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = layoutStyleSubtitle,
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Layout & Components",
                    tint = secondaryTextColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SettingsInsetDivider()

            // Row 7: Appearance Profiles
            val profilesSubtitle = AppearanceProfileId.fromId(DisplayPreferences.activeAppearanceProfileId)?.label ?: "Custom"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenProfiles)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("appearance_profiles_tab_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(appSmallShape())
                        .background(Color(0xFFEC4899).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Style,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFFF472B6) else Color(0xFFDB2777),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Appearance Profiles",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = profilesSubtitle,
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Appearance Profiles",
                    tint = secondaryTextColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SettingsInsetDivider()

            // Row 8: Digital Receipt Style
            val receiptStyleLabel = DisplayPreferences.receiptTemplateStyle.label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenReceiptStyle)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("digital_receipt_style_tab_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(appSmallShape())
                        .background(Color(0xFF059669).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFF34D399) else Color(0xFF059669),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Digital Receipt Style",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Live preview · 4 templates",
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = receiptStyleLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Digital Receipt Style",
                    tint = secondaryTextColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SettingsInsetDivider()

            // Row 9: Live Ambient Screen Effects
            val ambientEffect = DisplayPreferences.ambientScreenEffect
            val ambientIntensity = DisplayPreferences.ambientEffectIntensity
            val ambientLabel = if (ambientEffect == AmbientScreenEffect.NONE) {
                "Off"
            } else {
                ambientIntensity.displayName
            }
            val ambientSubtitle = if (ambientEffect == AmbientScreenEffect.NONE) {
                "Snow, rain, chinar leaves, blossoms & fireflies"
            } else {
                "Live: ${ambientEffect.displayName}"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenScreenEffects)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("screen_effects_tab_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(appSmallShape())
                        .background(Color(0xFF0EA5E9).copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = if (isDark || isAmoled) Color(0xFF38BDF8) else Color(0xFF0284C7),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Screen Effects",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = ambientSubtitle,
                        fontSize = 12.5.sp,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = ambientLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (ambientEffect != AmbientScreenEffect.NONE) currentAccentColor else secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Screen Effects",
                    tint = secondaryTextColor.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }

            SettingsInsetDivider()

            // Row 10: Replay Setup Wizard
            SettingsInsetRow(
                icon = Icons.Default.AutoAwesome,
                tileColor = currentAccentColor,
                title = "Run Setup Wizard",
                subtitle = "Theme, haptics, touch sound & permissions",
                trailingValue = "",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenSetupWizard()
                },
                testTag = "run_setup_wizard_row"
            )
        }

        // ============================================================
        // 4. RESET ALL APPEARANCE
        // ============================================================
        SettingsInsetGroup(
            title = "Reset",
            isAmoled = isAmoled,
            isDark = isDark
        ) {
            SettingsInsetRow(
                icon = Icons.Default.RestartAlt,
                tileColor = Color(0xFFFF3B30),
                title = "Reset all appearance",
                subtitle = "Restore default theme, layout & animations",
                isDestructive = true,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showResetDialog = true
                },
                testTag = "reset_all_appearance_row"
            )
        }
    }
    }

    if (showResetDialog) {
        MorphAlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(text = "Reset all appearance?")
            },
            text = {
                Text(text = "This restores theme, palette, visual style, corners, typography, motion, profile, and all animation toggles to their default values.")
            },
            dismissButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                TextButton(
                    onClick = { requestClose { showResetDialog = false } },
                    modifier = Modifier.testTag("reset_appearance_cancel_button")
                ) {
                    Text(text = "Cancel")
                }
            },
            confirmButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                TextButton(
                    onClick = {
                        requestClose {
                            onSelectThemeMode(AppThemeMode.SYSTEM)
                            onSetPureBlackEnabled(false)
                            onSelectColorHex("#E53935")
                            onSelectPaletteId(null)
                            MaterialLookPreference.setEnabled(context, true)
                            LiquidGlassPreference.setEnabled(context, false)
                            DisplayPreferences.setCornerRoundnessPreset(context, CornerRoundnessPreset.EXPRESSIVE)
                            DisplayPreferences.setFontFamily(context, AppFontFamilyOption.MODERN)
                            DisplayPreferences.setFontScaleMultiplier(context, 1.0f)
                            DisplayPreferences.setFontVisibilityLevel(context, FontVisibilityLevel.NORMAL)
                            DisplayPreferences.resetCustomTextColor(context)
                            DisplayPreferences.setMotionStyle(context, MotionStyle.EXPRESSIVE)
                            DisplayPreferences.setTabTransitionStyle(context, TabTransitionStyle.DEPTH_GLIDE)
                            DisplayPreferences.setAnimationSpeed(context, 1.0f)
                            DisplayPreferences.setAnimationsEnabled(context, true)
                            DisplayPreferences.setActiveAppearanceProfileId(context, null)
                            DisplayPreferences.setActiveLookId(context, null)
                            DisplayPreferences.setPageAnimationsEnabled(context, true)
                            DisplayPreferences.setPopupAnimationsEnabled(context, true)
                            DisplayPreferences.setDialogAnimationsEnabled(context, true)
                            DisplayPreferences.setKeystrokePulseEnabled(context, true)
                            DisplayPreferences.setCustomAccentArgb(context, 0)
                            DisplayPreferences.setNavShowLabels(context, true)
                            DisplayPreferences.setNavIndicatorStyle(context, NavIndicatorStyle.PILL)
                            DisplayPreferences.setCardShadowLevel(context, CardShadowLevel.SOFT)
                            DisplayPreferences.setCardBorderEnabled(context, true)
                            DisplayPreferences.setDensityLevel(context, UiDensity.COMFORTABLE)
                            DisplayPreferences.setInputFieldStyle(context, InputFieldStyleOption.AUTO)
                            DisplayPreferences.setSectionAccentEnabled(context, true)
                            DisplayPreferences.setNumberGrouping(context, NumberGrouping.INDIAN)
                            DisplayPreferences.setDateDisplayFormat(context, DateDisplayFormat.DD_MM_YYYY)
                            DisplayPreferences.setDialogScrimAlpha(context, DisplayPreferences.DEFAULT_DIALOG_SCRIM_ALPHA)
                            DisplayPreferences.setAmbientScreenEffect(context, AmbientScreenEffect.NONE)
                            DisplayPreferences.setAmbientEffectIntensity(context, AmbientEffectIntensity.BALANCED)
                            showResetDialog = false
                            Toast.makeText(context, "Appearance reset to defaults", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("reset_appearance_confirm_button")
                ) {
                    Text(
                        text = "Reset",
                        color = Color(0xFFFF3B30)
                    )
                }
            }
        )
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
    val tileShape = appMediumShape()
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
    val tileShape = appMediumShape()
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
// THEME GROUP: REAL NAV-BAR LIQUID GLASS PILL + PURE BLACK TOGGLE
// ============================================================
@Composable
private fun ThemeModeGlassGroup(
    themeMode: AppThemeMode,
    pureBlackEnabled: Boolean,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSetPureBlackEnabled: (Boolean) -> Unit,
    currentAccentColor: Color,
    containerColor: Color,
    border: BorderStroke,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop?,
    pageBackdrop: com.example.ui.components.backdrop.Backdrop?,
    primaryTextColor: Color,
) {
    val cardShape = appCardShape()
    val titleColor = MaterialTheme.colorScheme.onSurfaceVariant
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "THEME",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            color = titleColor,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .settingsLiquidGlassSurface(
                    shape = cardShape,
                    isDark = isDark,
                    isAmoled = isAmoled
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top row: Palette icon + "Theme" title + draggable 3-segment Liquid Glass pill
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(appSmallShape())
                                .background(currentAccentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "Theme",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = primaryTextColor
                        )
                    }

                    ThemeSegmentedGlassPill(
                        themeMode = themeMode,
                        onSelectThemeMode = onSelectThemeMode,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        pageBackdrop = pageBackdrop
                    )
                }

                SettingsInsetDivider()

                // Second row: Pure black (AMOLED) toggle
                SettingsInsetRow(
                    icon = Icons.Default.Contrast,
                    tileColor = if (isDark || isAmoled) Color(0xFF3A3A3C) else Color(0xFF1C1C1E),
                    title = "Pure black",
                    subtitle = "Black backgrounds with neutral gray cards in dark theme",
                    trailingContent = {
                        GlassRefractToggle(
                            checked = pureBlackEnabled,
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSetPureBlackEnabled(enabled)
                            },
                            description = "Pure black dark theme",
                            activeColor = currentAccentColor,
                            backdrop = backdrop,
                            modifier = Modifier.testTag("pure_black_toggle")
                        )
                    },
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSetPureBlackEnabled(!pureBlackEnabled)
                    },
                    testTag = "pure_black_row"
                )
            }
        }
    }
}

@Composable
private fun ThemeSegmentedGlassPill(
    themeMode: AppThemeMode,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    isDark: Boolean,
    isAmoled: Boolean,
    pageBackdrop: com.example.ui.components.backdrop.Backdrop?,
) {
    val segments = remember {
        listOf(
            Triple(AppThemeMode.SYSTEM, "System", "theme_mode_system"),
            Triple(AppThemeMode.LIGHT, "Light", "theme_mode_light"),
            Triple(AppThemeMode.DARK, "Dark", "theme_mode_dark")
        )
    }
    val selectedIndex = when (themeMode) {
        AppThemeMode.SYSTEM -> 0
        AppThemeMode.LIGHT -> 1
        AppThemeMode.DARK, AppThemeMode.AMOLED -> 2
    }

    SegmentedLiquidGlassPill(
        segments = segments,
        selectedIndex = selectedIndex,
        onSelect = onSelectThemeMode,
        isDark = isDark,
        isAmoled = isAmoled,
        pageBackdrop = pageBackdrop,
        containerTestTag = "theme_mode_glass_pill"
    )
}

/**
 * Shared real nav-bar Liquid Glass optical-lens segmented drag pill
 * (identical architecture to AgriBottomNav.kt: sibling barGlass + tabRow exports).
 */
@Composable
internal fun <T> SegmentedLiquidGlassPill(
    segments: List<Triple<T, String, String>>,
    selectedIndex: Int,
    onSelect: (T) -> Unit,
    isDark: Boolean,
    isAmoled: Boolean,
    pageBackdrop: com.example.ui.components.backdrop.Backdrop?,
    containerTestTag: String,
    modifier: Modifier = Modifier,
    onPreviewSegment: ((T) -> Unit)? = null,
    suppressDefaultHaptics: Boolean = false
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val customHaptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val config = LocalLiquidGlassConfig.current

    val glassActive = LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) &&
        pageBackdrop != null

    val motion = remember { GlassPillMotion(scope, selectedIndex) }
    motion.reduceMotion = reduceMotion
    val barGlass = rememberVendoredLayerBackdrop()
    val tabRow = rememberVendoredLayerBackdrop()

    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var lastHapticSegment by remember { mutableIntStateOf(selectedIndex) }
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnPreviewSegment by rememberUpdatedState(onPreviewSegment)

    val n = segments.size
    val padDp = 4.dp
    val padPx = with(density) { padDp.toPx() }
    val segWidthPx = if (rowSize.width > 0) rowSize.width.toFloat() / n else 0f
    motion.stepDp = if (density.density > 0f) segWidthPx / density.density else 0f

    val rowHeightPx = rowSize.height.toFloat()
    val restSize = Size(segWidthPx, rowHeightPx)
    val liftedHeightPx = rowHeightPx + padPx * 2f + with(density) { PILL_GROW_HEIGHT.toPx() }
    val liftedSize = if (rowHeightPx > 0f) {
        Size(liftedHeightPx * segWidthPx / rowHeightPx, liftedHeightPx)
    } else {
        restSize
    }
    val pillCenterInRow: (Float) -> Offset = { pos ->
        val x = pos * segWidthPx + segWidthPx / 2f
        Offset(if (isRtl) rowSize.width - x else x, rowHeightPx / 2f)
    }
    val showPill = segWidthPx > 0f

    LaunchedEffect(selectedIndex) {
        if (!motion.isFlat && motion.index == selectedIndex) return@LaunchedEffect
        motion.animateTo(selectedIndex)
        lastHapticSegment = selectedIndex
    }

    val capsuleShape = remember { RoundedCornerShape(percent = 50) }
    val trackColor = when {
        isAmoled -> Color(0xFF1A1A1E)
        isDark -> Color.White.copy(alpha = 0.08f)
        else -> Color(0xFFE9E9EE)
    }
    val trackBorderColor = if (isDark || isAmoled) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color.Black.copy(alpha = 0.06f)
    }
    val flatThumbColor = when {
        isAmoled -> Color(0xFF34343A)
        isDark -> Color(0xFF38383E)
        else -> Color.White
    }
    val indicatorColor = if (glassActive) {
        config.selectionPillColor.copy(alpha = config.selectionPillOpacity)
    } else {
        flatThumbColor
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag(containerTestTag)
    ) {
        CompositionLocalProvider(LocalNavGlassExport provides barGlass) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(capsuleShape)
                    .then(
                        if (glassActive && pageBackdrop != null) {
                            Modifier.navLiquidGlass(shape = capsuleShape, backdrop = pageBackdrop)
                        } else {
                            Modifier
                                .background(trackColor, capsuleShape)
                                .border(0.75.dp, trackBorderColor, capsuleShape)
                        }
                    )
                    .padding(padDp)
            ) {
                if (showPill && (!glassActive || motion.isFlat)) {
                    FlatSelectionPill(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .matchParentSize()
                            .pillPlacement(
                                center = { pillCenterInRow(motion.position) },
                                size = { motion.liveSize(restSize, liftedSize) },
                            ),
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { rowSize = it }
                        .then(if (glassActive) Modifier.vendoredLayerBackdrop(tabRow) else Modifier)
                        .pointerInput(n, segWidthPx, currentSelectedIndex, isRtl) {
                            if (n <= 1 || segWidthPx <= 0f) return@pointerInput
                            detectScrollSafePillDrag(
                                count = n,
                                segWidthPx = segWidthPx,
                                selectedIndexProvider = { currentSelectedIndex },
                                isRtl = isRtl,
                                onDragStart = {
                                    motion.startDrag()
                                    if (!suppressDefaultHaptics) {
                                        customHaptics.play(Haptic.Tick, com.example.ui.theme.HapticArea.NAV_AND_PILLS)
                                    }
                                },
                                onDragCancel = {
                                    motion.release(currentSelectedIndex)
                                },
                                onDragEnd = { totalDrag ->
                                    val ratio = totalDrag / segWidthPx
                                    val shift = when {
                                        ratio > 0.35f -> maxOf(1, ratio.roundToInt())
                                        ratio < -0.35f -> minOf(-1, ratio.roundToInt())
                                        else -> 0
                                    }
                                    val newIndex = (currentSelectedIndex + shift).coerceIn(0, n - 1)
                                    motion.release(newIndex)
                                    if (newIndex != currentSelectedIndex) {
                                        currentOnSelect(segments[newIndex].first)
                                    }
                                },
                                onDragUpdate = { totalDrag ->
                                    val dragOffset = when {
                                        totalDrag > 0 && currentSelectedIndex == n - 1 -> totalDrag * 0.25f
                                        totalDrag < 0 && currentSelectedIndex == 0 -> totalDrag * 0.25f
                                        else -> totalDrag
                                    }
                                    val pos = currentSelectedIndex + dragOffset / segWidthPx
                                    motion.dragTo(pos)
                                    val approx = pos.coerceIn(0f, (n - 1).toFloat()).roundToInt()
                                    if (approx != lastHapticSegment) {
                                        if (currentOnPreviewSegment != null) {
                                            currentOnPreviewSegment?.invoke(segments[approx].first)
                                        } else if (!suppressDefaultHaptics) {
                                            customHaptics.play(Haptic.Tick, com.example.ui.theme.HapticArea.NAV_AND_PILLS)
                                        }
                                        lastHapticSegment = approx
                                    }
                                }
                            )
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val visLevel = com.example.ui.theme.LocalFontVisibilityLevel.current
                    val activeAccentText = adaptiveGlassPillAccent(
                        accent = MaterialTheme.colorScheme.primary,
                        isDarkOrAmoled = isDark || isAmoled
                    )
                    val inactiveSegText = if (isDark || isAmoled) {
                        Color.White.copy(alpha = com.example.ui.theme.boostMutedAlpha(0.72f, visLevel))
                    } else {
                        Color(0xFF0F172A).copy(alpha = com.example.ui.theme.boostMutedAlpha(0.68f, visLevel))
                    }
                    segments.forEachIndexed { index, (value, label, tag) ->
                        val isSelected = index == selectedIndex
                        val textColor by animateColorAsState(
                            targetValue = if (isSelected) activeAccentText else inactiveSegText,
                            animationSpec = tween(150),
                            label = "SegGlassText_$tag"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (index != currentSelectedIndex) {
                                        if (!suppressDefaultHaptics) {
                                            customHaptics.play(Haptic.Select, com.example.ui.theme.HapticArea.NAV_AND_PILLS)
                                        }
                                        lastHapticSegment = index
                                        currentOnSelect(value)
                                    }
                                }
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = com.example.ui.theme.boostTextWeight(
                                    if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    visLevel
                                ),
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (glassActive && pageBackdrop != null && showPill && !motion.isFlat) {
            GlassSelectionPill(
                motion = motion,
                fillColor = indicatorColor,
                page = pageBackdrop,
                barGlass = barGlass,
                tabRow = tabRow,
                modifier = Modifier
                    .matchParentSize()
                    .pillPlacement(
                        center = { pillCenterInRow(motion.position) + Offset(padPx, padPx) },
                        size = { motion.liveSize(restSize, liftedSize) },
                    ),
            )
        }
    }
}

/**
 * Shared spring-animated Smart-Scroll presence value (0f settled -> 1f actively sliding)
 * for all Appearance Studio optical wheel/roller pickers.
 */
@Composable
internal fun rememberWheelLensProgress(isMoving: Boolean): Float {
    val progress by animateFloatAsState(
        targetValue = if (isMoving) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 360f),
        label = "wheelLensPresence"
    )
    return progress
}

/**
 * Layer A — Resting / Settled capsule drawn BEHIND the scrolling list so active text,
 * swatches, font badges, and icons remain 100% pixel-sharp at rest.
 */
@Composable
internal fun WheelRestingCapsule(
    shape: Shape,
    lensProgress: Float,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    accentRimColor: Color? = null,
    glassActive: Boolean = true
) {
    val darkSurface = isDark || isAmoled
    val fill = if (darkSurface) {
        Color(0xFF1F1F24)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val rimColor = when {
        !glassActive && accentRimColor != null -> accentRimColor.copy(alpha = if (darkSurface) 0.55f else 0.45f)
        else -> Color.White.copy(alpha = if (darkSurface) 0.20f else 0.90f)
    }
    val shadowColor = Color.Black.copy(alpha = if (darkSurface) 0.28f else 0.08f)
    val capsuleAlpha = (1f - lensProgress * 0.65f).coerceIn(0.35f, 1f)

    Box(
        modifier = modifier
            .graphicsLayer {
                alpha = capsuleAlpha
            }
            .shadow(
                elevation = 8.dp,
                shape = shape,
                clip = false,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(fill, shape)
            .border(
                width = if (glassActive) 0.85.dp else 1.25.dp,
                color = rimColor,
                shape = shape
            )
    )
}

/**
 * Layer B — Active Optical Liquid Glass lens drawn OVER the scrolling list ONLY while
 * [lensProgress] > 0.01f. Uses pure optical lens refraction (zero Gaussian blur) over
 * a combined solid + scrolling-list backdrop so items bend cleanly while sliding and
 * settle into 100% razor-sharp text when idle.
 */
@Composable
internal fun WheelActiveOpticalLens(
    wheelListBackdrop: com.example.ui.components.backdrop.Backdrop,
    backdropBaseColor: Color,
    shape: Shape,
    lensProgress: Float,
    isDark: Boolean,
    isAmoled: Boolean,
    glassActive: Boolean,
    modifier: Modifier = Modifier,
    refractionHeightDp: Dp = 14.dp,
    refractionAmountDp: Dp = 22.dp,
    accentBorderColor: Color? = null
) {
    if (lensProgress <= 0.01f) return

    val darkSurface = isDark || isAmoled
    val config = LocalLiquidGlassConfig.current
    val baseFillBackdrop = rememberVendoredCanvasBackdrop(
        onDraw = remember(backdropBaseColor) {
            { drawRect(backdropBaseColor) }
        }
    )
    val combinedBackdrop = rememberVendoredCombinedBackdrop(baseFillBackdrop, wheelListBackdrop)
    val lensTint = Color.White.copy(alpha = 0.06f * lensProgress)
    val rimColor = if (glassActive) {
        Color.White.copy(alpha = (if (darkSurface) 0.28f else 0.72f) * lensProgress)
    } else {
        (accentBorderColor ?: Color.White).copy(alpha = 0.48f * lensProgress)
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = 1f + 0.025f * lensProgress
                scaleY = 1f + 0.035f * lensProgress
            }
            .then(
                if (glassActive) {
                    Modifier.drawVendoredBackdrop(
                        backdrop = combinedBackdrop,
                        shape = { shape },
                        effects = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                vendoredLens(
                                    refractionHeight = refractionHeightDp.toPx() * lensProgress,
                                    refractionAmount = refractionAmountDp.toPx() * lensProgress,
                                    depthEffect = true,
                                    chromaticAberration = config.chromaticAberration
                                )
                            }
                        },
                        highlight = {
                            VendoredHighlight(
                                alpha = (if (darkSurface) 0.65f else 0.90f) * lensProgress,
                                style = VendoredHighlightStyle.Default(color = Color.White)
                            )
                        },
                        shadow = {
                            VendoredShadow(
                                radius = 10.dp * lensProgress,
                                color = Color.Black.copy(alpha = (if (darkSurface) 0.30f else 0.12f) * lensProgress)
                            )
                        },
                        onDrawSurface = {
                            drawRect(color = lensTint, size = size)
                        }
                    )
                } else {
                    Modifier
                        .clip(shape)
                        .background(lensTint, shape)
                }
            )
            .border(
                width = if (glassActive) 0.85.dp else 1.25.dp,
                color = rimColor,
                shape = shape
            )
    )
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
