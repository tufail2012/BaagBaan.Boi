package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.ui.components.backdrop.backdrops.layerBackdrop as vendoredLayerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop as rememberVendoredLayerBackdrop
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.security.LocalSettingsGlassBackdrop
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.SettingsInsetDivider
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.SettingsInsetRow
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.AppIconOption
import com.example.ui.theme.CustomBackgroundPreference
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.IconPresetSettings
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScopePreferences
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.presetIconColor
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

private val ICON_WHEEL_ITEM_SIZE = 92.dp
private val TAB_WHEEL_ITEM_HEIGHT = 50.dp
private val TAB_WHEEL_HEIGHT = 180.dp
private val TAB_WHEEL_VERTICAL_PADDING = (TAB_WHEEL_HEIGHT - TAB_WHEEL_ITEM_HEIGHT) / 2f

private fun AppIconOption.studioTitle(): String = when (this) {
    AppIconOption.CLASSIC -> "Classic Orchard"
    AppIconOption.MIDNIGHT -> "Midnight Leaf"
    AppIconOption.ROYAL_GOLD -> "Royal Gold"
    AppIconOption.MINIMAL_MONO -> "Minimal Mono"
    AppIconOption.KASHMIR_BLOSSOM -> "Kashmir Blossom"
    AppIconOption.EMERALD_PRISM -> "Emerald Prism"
    AppIconOption.OBSIDIAN_GOLD -> "Obsidian Gold Crest"
}

private fun AppIconOption.studioSubtitle(): String = when (this) {
    AppIconOption.CLASSIC -> "Warm white signature apple emblem"
    AppIconOption.MIDNIGHT -> "Obsidian slate with emerald glow"
    AppIconOption.ROYAL_GOLD -> "Deep forest crest with gold foil"
    AppIconOption.MINIMAL_MONO -> "Pure high-contrast monochrome"
    AppIconOption.KASHMIR_BLOSSOM -> "3D crimson apple & veined leaves"
    AppIconOption.EMERALD_PRISM -> "Jewel-cut emerald & gold seed core"
    AppIconOption.OBSIDIAN_GOLD -> "Brushed gold bezel & heraldic crest"
}

/**
 * Dedicated Display & Identity Studio sub-page matching ColorPalettesSubPage:
 * - Zero custom wallpaper (solid matte background)
 * - Floating pill header with back arrow + subtitle
 * - App Launcher Icon horizontal Real Liquid Glass snap-roller + explicit "Apply Icon" button
 * - Default Open Tab compact vertical Real Liquid Glass snap-roller (auto-saves on settle)
 * - Display & Haptics grouped card (120Hz, Haptic Feedback, Default Icon Colours + strip)
 * - Wallpaper Studio grouped card (Enable, preview, pick/remove, Blur & Dim sliders)
 */
@Composable
fun DisplayIdentitySubPage(
    isDark: Boolean,
    isAmoled: Boolean,
    currentAccentColor: Color,
    onBack: () -> Unit,
    onOpenHapticsSound: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    val context = LocalContext.current
    val activity = remember(context) { context.findOwnerActivity() }
    DisposableEffect(activity) {
        val unregister = activity?.let { DisplayPreferences.registerRefreshRateListener(it) }
        onDispose { unregister?.invoke() }
    }
    val haptic = LocalHapticFeedback.current
    val customHaptics = rememberHaptics()
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current

    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val cardFill = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val primaryTextColor = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val subtleBorder = BorderStroke(
        width = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.36f else 0.30f)
    )

    // Wallpaper state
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
                decodeStudioWallpaperBitmap(activeWallpaperFile.absolutePath, maxDim = 900)?.asImageBitmap()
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

    // App Icon horizontal roller state (explicit Apply button avoids killing the app mid-scroll)
    val iconOptions = remember { AppIconOption.entries.toList() }
    val appliedIconId = DisplayPreferences.selectedAppIconId
    val initialIconIdx = remember { iconOptions.indexOfFirst { it.id == appliedIconId }.coerceAtLeast(0) }
    val iconListState = rememberLazyListState(initialFirstVisibleItemIndex = initialIconIdx)
    val iconFlingBehavior = rememberSnapFlingBehavior(lazyListState = iconListState)
    var centeredIconIndex by remember { mutableIntStateOf(initialIconIdx) }

    LaunchedEffect(iconListState) {
        snapshotFlow {
            val layout = iconListState.layoutInfo
            val visible = layout.visibleItemsInfo
            if (visible.isEmpty()) {
                centeredIconIndex
            } else {
                val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                visible.minByOrNull { item ->
                    abs((item.offset + item.size / 2f) - viewportCenter)
                }?.index ?: centeredIconIndex
            }
        }
            .distinctUntilChanged()
            .collect { newCenter ->
                if (newCenter != centeredIconIndex) {
                    centeredIconIndex = newCenter
                    customHaptics.play(Haptic.Tick)
                }
            }
    }
    val centeredIconOption = iconOptions.getOrNull(centeredIconIndex) ?: AppIconOption.CLASSIC
    val isCenteredIconApplied = centeredIconOption.id == appliedIconId

    // Default Open Tab vertical roller state (auto-saves on settle)
    val tabOptions = DisplayPreferences.DEFAULT_OPEN_TABS
    val committedTab = DisplayPreferences.defaultOpenTab
    val initialTabIdx = remember { tabOptions.indexOf(committedTab).coerceAtLeast(0) }
    val tabListState = rememberLazyListState(initialFirstVisibleItemIndex = initialTabIdx)
    val tabFlingBehavior = rememberSnapFlingBehavior(lazyListState = tabListState)
    var centeredTabIndex by remember { mutableIntStateOf(initialTabIdx) }

    LaunchedEffect(tabListState) {
        snapshotFlow {
            val layout = tabListState.layoutInfo
            val visible = layout.visibleItemsInfo
            if (visible.isEmpty()) {
                centeredTabIndex
            } else {
                val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                visible.minByOrNull { item ->
                    abs((item.offset + item.size / 2f) - viewportCenter)
                }?.index ?: centeredTabIndex
            }
        }
            .distinctUntilChanged()
            .collect { newCenter ->
                if (newCenter != centeredTabIndex) {
                    centeredTabIndex = newCenter
                    customHaptics.play(Haptic.Tick)
                }
            }
    }

    val currentCommittedTab by rememberUpdatedState(committedTab)
    LaunchedEffect(tabListState) {
        snapshotFlow { tabListState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { !it }
            .collect {
                val settled = tabOptions.getOrNull(centeredTabIndex) ?: return@collect
                if (settled != currentCommittedTab) {
                    DisplayPreferences.setDefaultOpenTab(context, settled)
                }
            }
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
    val vendoredControlsBackdrop = remember(controlsBackdrop) { controlsBackdrop.asVendoredBackdrop() }
    val headerShape = RoundedCornerShape(percent = 50)
    val glassCardActive = LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .testTag("display_identity_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Non-cyclic background layer for toggles & sliders (captures wallpaper or solid bg).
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
                    title = "Display & Identity",
                    subtitle = "App icon, start tab, refresh rate & wallpaper",
                    isCollapsed = isLargeTitleCollapsed
                )

                // 1. App Launcher Icon — Horizontal Snap-Scrolling Real Liquid Glass Slide Picker
                SettingsInsetGroup(
                    title = "App Launcher Icon",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    val iconWheelBackdrop = rememberVendoredLayerBackdrop()
                    val iconLensShape = remember { RoundedCornerShape(28.dp) }
                    val iconLensProgress = rememberWheelLensProgress(isMoving = iconListState.isScrollInProgress)
                    val iconItemSizePx = with(density) { ICON_WHEEL_ITEM_SIZE.toPx() }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp)
                                .testTag("app_icon_wheel_container"),
                            contentAlignment = Alignment.Center
                        ) {
                            val horizPad = ((maxWidth - ICON_WHEEL_ITEM_SIZE) / 2f).coerceAtLeast(0.dp)

                            // Layer A — Resting / Settled capsule drawn BEHIND horizontal icons (100% razor-sharp at rest).
                            WheelRestingCapsule(
                                shape = iconLensShape,
                                lensProgress = iconLensProgress,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                accentRimColor = currentAccentColor,
                                glassActive = glassCardActive,
                                modifier = Modifier.size(width = 96.dp, height = 96.dp)
                            )

                            // Sibling horizontal icon roller captured transparently into iconWheelBackdrop.
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .vendoredLayerBackdrop(iconWheelBackdrop)
                            ) {
                                LazyRow(
                                    state = iconListState,
                                    flingBehavior = iconFlingBehavior,
                                    contentPadding = PaddingValues(horizontal = horizPad),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("app_icon_wheel_list")
                                ) {
                                    itemsIndexed(
                                        items = iconOptions,
                                        key = { _, opt -> opt.id }
                                    ) { index, option ->
                                        val isCentered by remember(index) {
                                            derivedStateOf { centeredIconIndex == index }
                                        }
                                        val bgRes = when (option) {
                                            AppIconOption.CLASSIC -> null
                                            AppIconOption.MIDNIGHT -> R.drawable.ic_launcher_midnight_bg
                                            AppIconOption.ROYAL_GOLD -> R.drawable.ic_launcher_royal_gold_bg
                                            AppIconOption.MINIMAL_MONO -> R.drawable.ic_launcher_minimal_mono_bg
                                            AppIconOption.KASHMIR_BLOSSOM -> R.drawable.ic_launcher_bg_kashmir_blossom
                                            AppIconOption.EMERALD_PRISM -> R.drawable.ic_launcher_bg_emerald_prism
                                            AppIconOption.OBSIDIAN_GOLD -> R.drawable.ic_launcher_bg_obsidian_gold
                                        }
                                        val fgRes = when (option) {
                                            AppIconOption.CLASSIC -> R.drawable.ic_launcher_foreground
                                            AppIconOption.MIDNIGHT -> R.drawable.ic_launcher_midnight_fg
                                            AppIconOption.ROYAL_GOLD -> R.drawable.ic_launcher_royal_gold_fg
                                            AppIconOption.MINIMAL_MONO -> R.drawable.ic_launcher_minimal_mono_fg
                                            AppIconOption.KASHMIR_BLOSSOM -> R.drawable.ic_launcher_fg_kashmir_blossom
                                            AppIconOption.EMERALD_PRISM -> R.drawable.ic_launcher_fg_emerald_prism
                                            AppIconOption.OBSIDIAN_GOLD -> R.drawable.ic_launcher_fg_obsidian_gold
                                        }
                                        val isFlagshipIcon = option == AppIconOption.KASHMIR_BLOSSOM ||
                                            option == AppIconOption.EMERALD_PRISM ||
                                            option == AppIconOption.OBSIDIAN_GOLD
                                        Box(
                                            modifier = Modifier
                                                .size(ICON_WHEEL_ITEM_SIZE)
                                                .graphicsLayer {
                                                    val layout = iconListState.layoutInfo
                                                    val info = layout.visibleItemsInfo.firstOrNull { it.index == index }
                                                    if (info != null && iconItemSizePx > 0f) {
                                                        val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                                                        val itemCenter = info.offset + info.size / 2f
                                                        val deltaSteps = abs(itemCenter - viewportCenter) / iconItemSizePx
                                                        val t = (deltaSteps / 1.8f).coerceIn(0f, 1f)
                                                        val s = lerp(1.0f, 0.78f, t)
                                                        scaleX = s
                                                        scaleY = s
                                                        alpha = lerp(1.0f, 0.48f, t)
                                                    }
                                                }
                                                .clickable {
                                                    if (isCentered) {
                                                        if (option.id != appliedIconId) {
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
                                                    } else {
                                                        customHaptics.play(Haptic.Select)
                                                        coroutineScope.launch {
                                                            iconListState.animateScrollToItem(index)
                                                        }
                                                    }
                                                }
                                                .testTag("app_icon_tile_${option.id}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val iconShape = appMediumShape()
                                            Box(
                                                modifier = Modifier
                                                    .size(68.dp)
                                                    .shadow(
                                                        elevation = if (isCentered) 8.dp else 2.dp,
                                                        shape = iconShape,
                                                        clip = false
                                                    )
                                                    .clip(iconShape)
                                                    .background(
                                                        color = if (option == AppIconOption.CLASSIC) Color(0xFFFAFAFA) else Color.Transparent,
                                                        shape = iconShape
                                                    )
                                                    .border(
                                                        width = 0.85.dp,
                                                        color = Color.White.copy(
                                                            alpha = if (isFlagshipIcon) 0.28f else if (isDark || isAmoled) 0.16f else 0.35f
                                                        ),
                                                        shape = iconShape
                                                    )
                                            ) {
                                                if (bgRes != null) {
                                                    Image(
                                                        painter = painterResource(id = bgRes),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .graphicsLayer {
                                                                if (isFlagshipIcon) {
                                                                    scaleX = 1.25f
                                                                    scaleY = 1.25f
                                                                }
                                                            }
                                                    )
                                                }
                                                Image(
                                                    painter = painterResource(id = fgRes),
                                                    contentDescription = "${option.studioTitle()} app icon",
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .graphicsLayer {
                                                            if (isFlagshipIcon) {
                                                                scaleX = 1.38f
                                                                scaleY = 1.38f
                                                            }
                                                        }
                                                )
                                            }
                                            if (option.id == appliedIconId) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(6.dp)
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(currentAccentColor, CircleShape)
                                                        .border(1.5.dp, if (isAmoled) Color.Black else Color.White, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Active icon",
                                                        tint = if (currentAccentColor.luminance() > 0.55f) Color.Black else Color.White,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Soft left & right edge fades
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(106.dp)
                                    .align(Alignment.CenterStart)
                                    .background(Brush.horizontalGradient(listOf(cardFill, Color.Transparent)))
                            )
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(106.dp)
                                    .align(Alignment.CenterEnd)
                                    .background(Brush.horizontalGradient(listOf(Color.Transparent, cardFill)))
                            )

                            // Layer B — Active Optical Liquid Glass lens (pure refraction, zero blur, only while moving).
                            WheelActiveOpticalLens(
                                wheelListBackdrop = iconWheelBackdrop,
                                backdropBaseColor = cardFill,
                                shape = iconLensShape,
                                lensProgress = iconLensProgress,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                glassActive = glassCardActive,
                                refractionHeightDp = 14.dp,
                                refractionAmountDp = 22.dp,
                                accentBorderColor = currentAccentColor,
                                modifier = Modifier.size(width = 96.dp, height = 96.dp)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = centeredIconOption.studioTitle(),
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryTextColor
                            )
                            Text(
                                text = centeredIconOption.studioSubtitle(),
                                fontSize = 12.sp,
                                color = secondaryTextColor,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Explicit Apply button so browsing icons never unexpectedly closes the app
                        val onAccent = if (currentAccentColor.luminance() > 0.55f) Color.Black else Color.White
                        Surface(
                            onClick = {
                                if (!isCenteredIconApplied) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val changed = DisplayPreferences.setAppIcon(context, centeredIconOption.id)
                                    if (changed) {
                                        Toast.makeText(
                                            context,
                                            "App icon updated — launcher may take a moment to refresh",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            enabled = !isCenteredIconApplied,
                            shape = RoundedCornerShape(percent = 50),
                            color = if (isCenteredIconApplied) {
                                currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f)
                            } else {
                                currentAccentColor
                            },
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("apply_app_icon_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 22.dp)
                            ) {
                                if (isCenteredIconApplied) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = currentAccentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = if (isCenteredIconApplied) "Active Icon" else "Apply Icon",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isCenteredIconApplied) currentAccentColor else onAccent
                                )
                            }
                        }
                    }
                }

                // 2. Default Open Tab — Compact Vertical Slide-Up/Down Real Liquid Glass Wheel
                SettingsInsetGroup(
                    title = "Default Open Tab",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    val tabWheelBackdrop = rememberVendoredLayerBackdrop()
                    val tabLensShape = remember { RoundedCornerShape(24.dp) }
                    val tabLensProgress = rememberWheelLensProgress(isMoving = tabListState.isScrollInProgress)
                    val tabItemHeightPx = with(density) { TAB_WHEEL_ITEM_HEIGHT.toPx() }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(TAB_WHEEL_HEIGHT)
                            .testTag("default_open_tab_wheel_container"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Layer A — Resting / Settled capsule drawn BEHIND scrolling tabs (100% razor-sharp at rest).
                        WheelRestingCapsule(
                            shape = tabLensShape,
                            lensProgress = tabLensProgress,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            accentRimColor = currentAccentColor,
                            glassActive = glassCardActive,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .height(TAB_WHEEL_ITEM_HEIGHT)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .vendoredLayerBackdrop(tabWheelBackdrop)
                        ) {
                            LazyColumn(
                                state = tabListState,
                                flingBehavior = tabFlingBehavior,
                                contentPadding = PaddingValues(vertical = TAB_WHEEL_VERTICAL_PADDING),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("default_open_tab_wheel_list")
                            ) {
                                itemsIndexed(
                                    items = tabOptions,
                                    key = { _, tab -> tab }
                                ) { index, tab ->
                                    val isCentered by remember(index) {
                                        derivedStateOf { centeredTabIndex == index }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(TAB_WHEEL_ITEM_HEIGHT)
                                            .padding(horizontal = 24.dp)
                                            .graphicsLayer {
                                                val layout = tabListState.layoutInfo
                                                val info = layout.visibleItemsInfo.firstOrNull { it.index == index }
                                                if (info != null && tabItemHeightPx > 0f) {
                                                    val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                                                    val itemCenter = info.offset + info.size / 2f
                                                    val deltaSteps = (itemCenter - viewportCenter) / tabItemHeightPx
                                                    val absSteps = abs(deltaSteps).coerceIn(0f, 1.8f)
                                                    val t = absSteps / 1.8f
                                                    val s = lerp(1.0f, 0.86f, t)
                                                    scaleX = s
                                                    scaleY = s
                                                    alpha = lerp(1.0f, 0.42f, t)
                                                    rotationX = (-deltaSteps * 8f).coerceIn(-15f, 15f)
                                                    cameraDistance = 12f * density.density
                                                }
                                            }
                                            .clip(appMediumShape())
                                            .clickable {
                                                customHaptics.play(Haptic.Select)
                                                coroutineScope.launch {
                                                    tabListState.animateScrollToItem(index)
                                                }
                                            }
                                            .testTag("default_open_tab_option_${tab.lowercase().replace(' ', '_')}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = tab,
                                            fontSize = if (isCentered) 16.sp else 14.5.sp,
                                            fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isCentered) primaryTextColor else secondaryTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isCentered) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected start tab",
                                                tint = currentAccentColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .align(Alignment.TopCenter)
                                .background(Brush.verticalGradient(listOf(cardFill, Color.Transparent)))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .align(Alignment.BottomCenter)
                                .background(Brush.verticalGradient(listOf(Color.Transparent, cardFill)))
                        )

                        // Layer B — Active Optical Liquid Glass lens (pure refraction, zero blur, only while moving).
                        WheelActiveOpticalLens(
                            wheelListBackdrop = tabWheelBackdrop,
                            backdropBaseColor = cardFill,
                            shape = tabLensShape,
                            lensProgress = tabLensProgress,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            glassActive = glassCardActive,
                            refractionHeightDp = 14.dp,
                            refractionAmountDp = 22.dp,
                            accentBorderColor = currentAccentColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .height(TAB_WHEEL_ITEM_HEIGHT)
                        )
                    }
                }

                // 3. Display & Haptics Grouped Card
                SettingsInsetGroup(
                    title = "Display & Haptics",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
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
                                backdrop = controlsBackdrop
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

                    val hapticRowSubtitle = if (!DisplayPreferences.hapticsEnabled) {
                        if (DisplayPreferences.tactileClickSoundEnabled) "Off · Sound On" else "Off · Sound Off"
                    } else {
                        val soundLabel = if (DisplayPreferences.tactileClickSoundEnabled) "Sound On" else "Sound Off"
                        "${DisplayPreferences.hapticStrength.label} · $soundLabel"
                    }
                    SettingsInsetRow(
                        icon = Icons.Default.Vibration,
                        tileColor = Color(0xFFFF9500),
                        title = "Haptics & Sound",
                        subtitle = hapticRowSubtitle,
                        trailingValue = "",
                        onClick = onOpenHapticsSound,
                        testTag = "haptics_sound_tab_row"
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
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = { IconPresetSettings.setEnabled(context, !IconPresetSettings.enabled) }
                    )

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
                                        .clip(appSmallShape())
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

                // 4. Wallpaper Studio Grouped Card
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
                                backdrop = controlsBackdrop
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
                        val previewFrameShape = appMediumShape()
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
                                    else -> "${WallpaperScopePreferences.enabledCount} / ${WallpaperScreen.entries.size} pages"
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
                            backdrop = controlsBackdrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wallpaper_blur_slider")
                        )
                    }

                    SettingsInsetDivider(startPadding = 16.dp)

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
                            backdrop = controlsBackdrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wallpaper_dim_slider")
                        )
                    }
                }

                // ── Wallpaper Per-Page Control ───────────────────────────────
                val enabledPagesCount = WallpaperScopePreferences.enabledCount
                val totalPagesCount = WallpaperScreen.entries.size
                SettingsInsetGroup(
                    title = "Wallpaper Per-Page Control",
                    isAmoled = isAmoled,
                    isDark = isDark,
                    modifier = Modifier.testTag("wallpaper_per_page_group")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Show custom wallpaper on selected pages",
                                fontSize = 13.sp,
                                color = secondaryTextColor,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.22f else 0.12f),
                                shape = RoundedCornerShape(percent = 50)
                            ) {
                                Text(
                                    text = "$enabledPagesCount / $totalPagesCount active",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = currentAccentColor,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                        .testTag("wallpaper_active_count_badge")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val enableBtnTextColor = if (currentAccentColor.luminance() > 0.5f) Color.Black else Color.White
                            Surface(
                                onClick = {
                                    customHaptics.play(Haptic.Tick)
                                    WallpaperScopePreferences.setAll(context, true)
                                },
                                color = if (enabledPagesCount == totalPagesCount) {
                                    currentAccentColor.copy(alpha = 0.20f)
                                } else {
                                    currentAccentColor
                                },
                                shape = RoundedCornerShape(percent = 50),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(40.dp)
                                    .testTag("wallpaper_enable_all_button")
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Enable All",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (enabledPagesCount == totalPagesCount) currentAccentColor else enableBtnTextColor,
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    customHaptics.play(Haptic.Tick)
                                    WallpaperScopePreferences.setAll(context, false)
                                },
                                color = if (enabledPagesCount == 0) {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                                } else if (isAmoled) {
                                    Color(0xFF1F1F24)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                                },
                                shape = RoundedCornerShape(percent = 50),
                                border = BorderStroke(
                                    width = 0.75.dp,
                                    color = if (enabledPagesCount == 0) {
                                        MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(40.dp)
                                    .testTag("wallpaper_disable_all_button")
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Disable All",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (enabledPagesCount == 0) MaterialTheme.colorScheme.error else primaryTextColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    WallpaperScreen.entries.forEach { screen ->
                        SettingsInsetDivider(startPadding = 58.dp)
                        val isScreenEnabled = WallpaperScopePreferences.isEnabled(screen)
                        val (rowIcon, rowTint) = wallpaperScreenVisuals(screen)
                        SettingsInsetRow(
                            title = screen.label,
                            subtitle = screen.subtitle,
                            icon = rowIcon,
                            tileColor = rowTint,
                            trailingContent = {
                                GlassRefractToggle(
                                    checked = isScreenEnabled,
                                    onCheckedChange = { checked ->
                                        customHaptics.play(Haptic.Tick)
                                        WallpaperScopePreferences.setEnabled(context, screen, checked)
                                    },
                                    enabled = wallpaperEnabled,
                                    modifier = Modifier.testTag("wallpaper_scope_${screen.key}"),
                                    description = screen.label,
                                    activeColor = currentAccentColor,
                                    backdrop = controlsBackdrop
                                )
                            },
                            onClick = {
                                if (wallpaperEnabled) {
                                    customHaptics.play(Haptic.Tick)
                                    WallpaperScopePreferences.setEnabled(context, screen, !isScreenEnabled)
                                }
                            }
                        )
                    }
                }
            }
            }
        }

        val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)
        IosCompactFloatingTopBar(
            title = "Display & Identity",
            isCollapsed = isLargeTitleCollapsed,
            onBack = onBack,
            hazeState = headerHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "display_identity_back_button",
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

private fun wallpaperScreenVisuals(screen: WallpaperScreen): Pair<androidx.compose.ui.graphics.vector.ImageVector, Color> = when (screen) {
    WallpaperScreen.RECORDS -> Icons.Default.ReceiptLong to Color(0xFF0A84FF)
    WallpaperScreen.NEW_ENTRY -> Icons.Default.EditNote to Color(0xFF30D158)
    WallpaperScreen.VIEW_DETAILS -> Icons.Default.Description to Color(0xFF5E5CE6)
    WallpaperScreen.DASHBOARD -> Icons.Default.Dashboard to Color(0xFFFF9F0A)
    WallpaperScreen.PAYFLOW -> Icons.Default.AccountBalanceWallet to Color(0xFF00C7BE)
    WallpaperScreen.CONTACTS -> Icons.Default.Contacts to Color(0xFF32ADE6)
    WallpaperScreen.ATTENDANCE -> Icons.Default.EventAvailable to Color(0xFFBF5AF2)
    WallpaperScreen.INVENTORY -> Icons.Default.Inventory2 to Color(0xFFFF6482)
    WallpaperScreen.REMINDERS -> Icons.Default.NotificationsActive to Color(0xFFFF9500)
    WallpaperScreen.GLOBAL_SEARCH -> Icons.Default.Search to Color(0xFF64D2FF)
    WallpaperScreen.NOTIFICATIONS -> Icons.Default.NotificationsActive to Color(0xFFFF453A)
    WallpaperScreen.SETTINGS -> Icons.Default.Settings to Color(0xFF8E8E93)
    WallpaperScreen.APPEARANCE -> Icons.Default.Palette to Color(0xFFAF52DE)
    WallpaperScreen.BUSINESS_AND_TEMPLATES -> Icons.Default.Business to Color(0xFF34C759)
    WallpaperScreen.BACKUP_AND_RECYCLE_BIN -> Icons.Default.Backup to Color(0xFF5856D6)
    WallpaperScreen.APP_LOCK_AND_LOGIN -> Icons.Default.Lock to Color(0xFFFF3B30)
}

private fun decodeStudioWallpaperBitmap(path: String, maxDim: Int): android.graphics.Bitmap? {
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

private tailrec fun Context.findOwnerActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findOwnerActivity()
    else -> null
}
