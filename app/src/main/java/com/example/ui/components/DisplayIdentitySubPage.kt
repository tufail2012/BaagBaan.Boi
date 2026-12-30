package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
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
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewCarousel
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
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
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
import com.example.ui.theme.HapticArea
import com.example.ui.theme.HeaderStyle
import com.example.ui.theme.IconPresetSettings
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.NavBarStyle
import com.example.ui.theme.RefreshRateMode
import com.example.ui.theme.WallpaperScopePreferences
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.presetIconColor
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
    AppIconOption.LIQUID_GLASS -> "Liquid Glass"
}

private fun AppIconOption.studioSubtitle(): String = when (this) {
    AppIconOption.CLASSIC -> "Warm white signature apple emblem"
    AppIconOption.MIDNIGHT -> "Obsidian slate with emerald glow"
    AppIconOption.ROYAL_GOLD -> "Deep forest crest with gold foil"
    AppIconOption.MINIMAL_MONO -> "Pure high-contrast monochrome"
    AppIconOption.KASHMIR_BLOSSOM -> "3D crimson apple & veined leaves"
    AppIconOption.EMERALD_PRISM -> "Jewel-cut emerald & gold seed core"
    AppIconOption.OBSIDIAN_GOLD -> "Brushed gold bezel & heraldic crest"
    AppIconOption.LIQUID_GLASS -> "3D frosted crystal tile & specular rim"
}

/**
 * Dedicated Display & Identity Studio sub-page matching ColorPalettesSubPage:
 * - Zero custom wallpaper (solid matte background)
 * - Floating pill header with back arrow + subtitle
 * - App Launcher Icon horizontal Real Liquid Glass snap-roller + explicit "Apply Icon" button
 * - Default Open Tab compact vertical Real Liquid Glass snap-roller (auto-saves on settle)
 * - Display & Haptics grouped card (120Hz, Haptic Feedback, Default Icon Colours + strip)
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

    // App Icon horizontal roller state (explicit Apply button avoids killing the app mid-scroll)
    val iconOptions = remember { AppIconOption.entries.toList() }
    val appliedIconId = DisplayPreferences.selectedAppIconId
    val initialIconIdx = remember { iconOptions.indexOfFirst { it.id == appliedIconId }.coerceAtLeast(0) }
    val iconListState = rememberLazyListState(initialFirstVisibleItemIndex = initialIconIdx)
    val iconFlingBehavior = rememberSnapFlingBehavior(lazyListState = iconListState)
    var centeredIconIndex by remember { mutableIntStateOf(initialIconIdx) }
    var isIconWheelUnlocked by remember { mutableStateOf(false) }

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
                    customHaptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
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
    var isTabWheelUnlocked by remember { mutableStateOf(false) }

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
    val vendoredControlsBackdrop = controlsBackdrop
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
                    subtitle = "App icon, start tab & refresh rate",
                    isCollapsed = isLargeTitleCollapsed
                )

                // 1. App Launcher Icon — Long-Press-to-Drag Locked Horizontal Liquid Glass Slide Picker
                Column(modifier = Modifier.fillMaxWidth()) {
                    val iconHeaderColor = when {
                        wpActive && (isDark || isAmoled) -> Color.White.copy(alpha = 0.86f)
                        wpActive -> Color(0xFF0F172A).copy(alpha = 0.82f)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val iconCaptionColor by animateColorAsState(
                        targetValue = if (isIconWheelUnlocked) currentAccentColor else iconHeaderColor.copy(alpha = 0.78f),
                        animationSpec = tween(durationMillis = 160),
                        label = "icon_wheel_lock_caption_color"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "App Launcher Icon",
                            fontSize = 13.sp,
                            fontWeight = if (wpActive) FontWeight.SemiBold else FontWeight.Medium,
                            color = iconHeaderColor
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.testTag("app_icon_lock_caption")
                        ) {
                            if (!isIconWheelUnlocked) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = iconCaptionColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = if (isIconWheelUnlocked) "Drag to select..." else "Hold & drag to change",
                                fontSize = 11.5.sp,
                                fontWeight = if (isIconWheelUnlocked) FontWeight.SemiBold else FontWeight.Medium,
                                color = iconCaptionColor
                            )
                        }
                    }

                    SettingsInsetGroup(
                        title = null,
                        isAmoled = isAmoled,
                        isDark = isDark
                    ) {
                        val iconWheelBackdrop = rememberLayerBackdrop()
                        val iconLensShape = remember { RoundedCornerShape(28.dp) }
                        val iconLensProgress = rememberWheelLensProgress(
                            isMoving = isIconWheelUnlocked || iconListState.isScrollInProgress
                        )
                        val iconItemSizePx = with(density) { ICON_WHEEL_ITEM_SIZE.toPx() }
                        val unlockedIconRimAlpha by animateFloatAsState(
                            targetValue = if (isIconWheelUnlocked) 1f else 0f,
                            animationSpec = tween(durationMillis = 180),
                            label = "icon_wheel_unlocked_rim"
                        )

                        fun snapIconWheel() {
                            isIconWheelUnlocked = false
                            val layout = iconListState.layoutInfo
                            val visible = layout.visibleItemsInfo
                            val nearestIndex = if (visible.isEmpty()) {
                                centeredIconIndex
                            } else {
                                val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                                visible.minByOrNull { item ->
                                    abs((item.offset + item.size / 2f) - viewportCenter)
                                }?.index ?: centeredIconIndex
                            }.coerceIn(0, (iconOptions.size - 1).coerceAtLeast(0))
                            centeredIconIndex = nearestIndex
                            coroutineScope.launch {
                                iconListState.animateScrollToItem(nearestIndex)
                            }
                            customHaptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        }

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
                                    .pointerInput(iconOptions) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = {
                                                isIconWheelUnlocked = true
                                                customHaptics.play(Haptic.ToggleOn, HapticArea.CARDS_AND_GESTURES)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                coroutineScope.launch {
                                                    iconListState.scrollBy(-dragAmount.x)
                                                }
                                            },
                                            onDragEnd = { snapIconWheel() },
                                            onDragCancel = { snapIconWheel() }
                                        )
                                    }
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
                                    modifier = Modifier
                                        .size(width = 96.dp, height = 96.dp)
                                        .then(
                                            if (unlockedIconRimAlpha > 0.01f) {
                                                Modifier
                                                    .shadow(
                                                        elevation = (10f * unlockedIconRimAlpha).dp,
                                                        shape = iconLensShape,
                                                        clip = false,
                                                        ambientColor = currentAccentColor.copy(alpha = 0.35f * unlockedIconRimAlpha),
                                                        spotColor = currentAccentColor.copy(alpha = 0.45f * unlockedIconRimAlpha)
                                                    )
                                                    .border(
                                                        width = 1.75.dp,
                                                        color = currentAccentColor.copy(alpha = unlockedIconRimAlpha),
                                                        shape = iconLensShape
                                                    )
                                            } else {
                                                Modifier
                                            }
                                        )
                                )

                                // Sibling horizontal icon roller captured transparently into iconWheelBackdrop.
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .layerBackdrop(iconWheelBackdrop)
                                ) {
                                    LazyRow(
                                        state = iconListState,
                                        flingBehavior = iconFlingBehavior,
                                        userScrollEnabled = false,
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
                                                AppIconOption.LIQUID_GLASS -> R.drawable.ic_launcher_bg_liquid_glass
                                            }
                                            val fgRes = when (option) {
                                                AppIconOption.CLASSIC -> R.drawable.ic_launcher_foreground
                                                AppIconOption.MIDNIGHT -> R.drawable.ic_launcher_midnight_fg
                                                AppIconOption.ROYAL_GOLD -> R.drawable.ic_launcher_royal_gold_fg
                                                AppIconOption.MINIMAL_MONO -> R.drawable.ic_launcher_minimal_mono_fg
                                                AppIconOption.KASHMIR_BLOSSOM -> R.drawable.ic_launcher_fg_kashmir_blossom
                                                AppIconOption.EMERALD_PRISM -> R.drawable.ic_launcher_fg_emerald_prism
                                                AppIconOption.OBSIDIAN_GOLD -> R.drawable.ic_launcher_fg_obsidian_gold
                                                AppIconOption.LIQUID_GLASS -> R.drawable.ic_launcher_fg_liquid_glass
                                            }
                                            val isFlagshipIcon = option == AppIconOption.KASHMIR_BLOSSOM ||
                                                option == AppIconOption.EMERALD_PRISM ||
                                                option == AppIconOption.OBSIDIAN_GOLD ||
                                                option == AppIconOption.LIQUID_GLASS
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
                }

                // 2. Default Open Tab — Long-Press-to-Drag Locked Vertical Liquid Glass Wheel
                Column(modifier = Modifier.fillMaxWidth()) {
                    val tabHeaderColor = when {
                        wpActive && (isDark || isAmoled) -> Color.White.copy(alpha = 0.86f)
                        wpActive -> Color(0xFF0F172A).copy(alpha = 0.82f)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val captionColor by animateColorAsState(
                        targetValue = if (isTabWheelUnlocked) currentAccentColor else tabHeaderColor.copy(alpha = 0.78f),
                        animationSpec = tween(durationMillis = 160),
                        label = "tab_wheel_lock_caption_color"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Default Open Tab",
                            fontSize = 13.sp,
                            fontWeight = if (wpActive) FontWeight.SemiBold else FontWeight.Medium,
                            color = tabHeaderColor
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.testTag("default_open_tab_lock_caption")
                        ) {
                            if (!isTabWheelUnlocked) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = captionColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = if (isTabWheelUnlocked) "Drag to select..." else "Hold & drag to change",
                                fontSize = 11.5.sp,
                                fontWeight = if (isTabWheelUnlocked) FontWeight.SemiBold else FontWeight.Medium,
                                color = captionColor
                            )
                        }
                    }

                    SettingsInsetGroup(
                        title = null,
                        isAmoled = isAmoled,
                        isDark = isDark
                    ) {
                        val tabWheelBackdrop = rememberLayerBackdrop()
                        val tabLensShape = remember { RoundedCornerShape(24.dp) }
                        val tabLensProgress = rememberWheelLensProgress(
                            isMoving = isTabWheelUnlocked || tabListState.isScrollInProgress
                        )
                        val tabItemHeightPx = with(density) { TAB_WHEEL_ITEM_HEIGHT.toPx() }
                        val unlockedRimAlpha by animateFloatAsState(
                            targetValue = if (isTabWheelUnlocked) 1f else 0f,
                            animationSpec = tween(durationMillis = 180),
                            label = "tab_wheel_unlocked_rim"
                        )

                        fun snapAndCommitTabWheel() {
                            isTabWheelUnlocked = false
                            val layout = tabListState.layoutInfo
                            val visible = layout.visibleItemsInfo
                            val nearestIndex = if (visible.isEmpty()) {
                                centeredTabIndex
                            } else {
                                val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                                visible.minByOrNull { item ->
                                    abs((item.offset + item.size / 2f) - viewportCenter)
                                }?.index ?: centeredTabIndex
                            }.coerceIn(0, (tabOptions.size - 1).coerceAtLeast(0))
                            centeredTabIndex = nearestIndex
                            coroutineScope.launch {
                                tabListState.animateScrollToItem(nearestIndex)
                            }
                            customHaptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                            tabOptions.getOrNull(nearestIndex)?.let { selectedTab ->
                                DisplayPreferences.setDefaultOpenTab(context, selectedTab)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(TAB_WHEEL_HEIGHT)
                                .pointerInput(tabOptions) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            isTabWheelUnlocked = true
                                            customHaptics.play(Haptic.ToggleOn, HapticArea.CARDS_AND_GESTURES)
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            coroutineScope.launch {
                                                tabListState.scrollBy(-dragAmount.y)
                                            }
                                        },
                                        onDragEnd = { snapAndCommitTabWheel() },
                                        onDragCancel = { snapAndCommitTabWheel() }
                                    )
                                }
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
                                    .then(
                                        if (unlockedRimAlpha > 0.01f) {
                                            Modifier
                                                .shadow(
                                                    elevation = (10f * unlockedRimAlpha).dp,
                                                    shape = tabLensShape,
                                                    clip = false,
                                                    ambientColor = currentAccentColor.copy(alpha = 0.35f * unlockedRimAlpha),
                                                    spotColor = currentAccentColor.copy(alpha = 0.45f * unlockedRimAlpha)
                                                )
                                                .border(
                                                    width = 1.75.dp,
                                                    color = currentAccentColor.copy(alpha = unlockedRimAlpha),
                                                    shape = tabLensShape
                                                )
                                        } else {
                                            Modifier
                                        }
                                    )
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .layerBackdrop(tabWheelBackdrop)
                            ) {
                                LazyColumn(
                                    state = tabListState,
                                    flingBehavior = tabFlingBehavior,
                                    userScrollEnabled = false,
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
                }

                // 3. Display & Haptics Grouped Card
                SettingsInsetGroup(
                    title = "Display & Haptics",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    val selectedRefreshMode = DisplayPreferences.refreshRateMode
                    val activeHzLabel = DisplayPreferences.activeRefreshRateHz.roundToInt()
                    val isCappedAt60 = (selectedRefreshMode == RefreshRateMode.HZ_120 ||
                        selectedRefreshMode == RefreshRateMode.HZ_90) &&
                        DisplayPreferences.activeRefreshRateHz <= 62f

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("refresh_rate_card"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF34C759)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Refresh Rate",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = primaryTextColor
                                )
                                Text(
                                    text = "Active: ${activeHzLabel}Hz • Mode: ${selectedRefreshMode.label}",
                                    fontSize = 12.5.sp,
                                    color = secondaryTextColor
                                )
                            }
                        }

                        AgriSegmentedControl(
                            options = remember { RefreshRateMode.entries.map { it.label } },
                            selectedIndex = RefreshRateMode.entries.indexOf(selectedRefreshMode).coerceAtLeast(0),
                            onOptionSelected = { idx ->
                                val mode = RefreshRateMode.entries[idx]
                                DisplayPreferences.setRefreshRateMode(context, mode, activity)
                            },
                            hazeState = headerHazeState,
                            accentColor = currentAccentColor,
                            backdrop = controlsBackdrop,
                            optionTestTags = remember { RefreshRateMode.entries.map { "refresh_rate_option_${it.id}" } },
                            barHeight = 46.dp,
                            fontSize = 13.sp,
                            softWrap = false,
                            modifier = Modifier.testTag("refresh_rate_segmented_control")
                        )

                        if (isCappedAt60) {
                            val warningTint = if (isDark || isAmoled) Color(0xFFFFB74D) else Color(0xFFB45309)
                            val warningBg = warningTint.copy(alpha = if (isDark || isAmoled) 0.14f else 0.10f)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(warningBg)
                                    .border(0.75.dp, warningTint.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Phone display is capped at 60Hz (check Motion Smoothness / Power Saving)",
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    color = warningTint,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    onClick = {
                                        customHaptics.play(Haptic.Tap, HapticArea.NAV_AND_PILLS)
                                        try {
                                            context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Could not open Display Settings", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = warningTint.copy(alpha = if (isDark || isAmoled) 0.24f else 0.18f),
                                    border = BorderStroke(0.75.dp, warningTint.copy(alpha = 0.50f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("open_display_settings_chip")
                                ) {
                                    Text(
                                        text = "Display Settings",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = warningTint,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    SettingsInsetDivider()

                    val headerStyle = DisplayPreferences.headerStyle
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("display_identity_header_style_card"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0A84FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ViewAgenda,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Header Style",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = primaryTextColor
                                )
                                Text(
                                    text = headerStyle.label,
                                    fontSize = 12.5.sp,
                                    color = secondaryTextColor
                                )
                            }
                        }

                        val headerSegments = remember {
                            listOf(
                                Triple(HeaderStyle.SPLIT_ISLAND, "Split Island", "display_identity_header_style_split_island"),
                                Triple(HeaderStyle.FLOATING_PILL, "Floating Pill", "display_identity_header_style_floating_pill")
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
                            containerTestTag = "display_identity_header_style_pill"
                        )

                        Text(
                            text = when (headerStyle) {
                                HeaderStyle.SPLIT_ISLAND -> "Open bold title with a compact floating glass action island"
                                HeaderStyle.FLOATING_PILL -> "Classic full-width floating capsule wrapping title and actions"
                            },
                            fontSize = 12.sp,
                            color = secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    SettingsInsetDivider()

                    val navBarStyle = DisplayPreferences.navBarStyle
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF5E5CE6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ViewCarousel,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Navigation Bar Style",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = primaryTextColor
                                )
                                Text(
                                    text = navBarStyle.label,
                                    fontSize = 12.5.sp,
                                    color = secondaryTextColor
                                )
                            }
                        }

                        val navBarSegments = remember {
                            listOf(
                                Triple(NavBarStyle.CLASSIC_PILL, "Classic Pill", "display_identity_nav_bar_style_classic_pill"),
                                Triple(NavBarStyle.EXPRESSIVE_EXPAND, "Expressive", "display_identity_nav_bar_style_expressive_expand"),
                                Triple(NavBarStyle.LIQUID_MORPH, "Liquid Morph", "display_identity_nav_bar_style_liquid_morph"),
                                Triple(NavBarStyle.MENISCUS, "Droplet", "nav_bar_style_meniscus"),
                                Triple(NavBarStyle.PRISM_GLASS, "Prism Glass", "display_identity_nav_bar_style_prism_glass")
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
                            containerTestTag = "display_identity_nav_bar_style_pill"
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
                            color = secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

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

private tailrec fun Context.findOwnerActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findOwnerActivity()
    else -> null
}
