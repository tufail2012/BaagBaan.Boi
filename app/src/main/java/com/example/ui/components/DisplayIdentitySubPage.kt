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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Wallpaper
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
import com.example.ui.components.backdrop.drawBackdrop as drawVendoredBackdrop
import com.example.ui.components.backdrop.effects.blur as vendoredBlur
import com.example.ui.components.backdrop.effects.lens as vendoredLens
import com.example.ui.components.backdrop.highlight.Highlight as VendoredHighlight
import com.example.ui.components.backdrop.highlight.HighlightStyle as VendoredHighlightStyle
import com.example.ui.components.backdrop.shadow.Shadow as VendoredShadow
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
import com.example.ui.theme.IconPresetSettings
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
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
}

private fun AppIconOption.studioSubtitle(): String = when (this) {
    AppIconOption.CLASSIC -> "Warm white signature apple emblem"
    AppIconOption.MIDNIGHT -> "Obsidian slate with emerald glow"
    AppIconOption.ROYAL_GOLD -> "Deep forest crest with gold foil"
    AppIconOption.MINIMAL_MONO -> "Pure high-contrast monochrome"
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
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val activity = remember(context) { context.findOwnerActivity() }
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

    val paintBackdrop: ContentDrawScope.() -> Unit = remember(flatBgColor) {
        {
            drawRect(flatBgColor)
            drawContent()
        }
    }
    val headerHazeState = remember { HazeState() }
    val headerBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val controlsBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val headerShape = RoundedCornerShape(percent = 50)
    val config = LocalLiquidGlassConfig.current
    val glassCardActive = LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(flatBgColor)
            .testTag("display_identity_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Sibling flat backdrop for toggles & sliders (never cyclic).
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
                // 1. App Launcher Icon — Horizontal Snap-Scrolling Real Liquid Glass Slide Picker
                SettingsInsetGroup(
                    title = "App Launcher Icon",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    val iconWheelBackdrop = rememberVendoredLayerBackdrop()
                    val iconLensShape = remember { RoundedCornerShape(24.dp) }
                    val iconScrollPulse by animateFloatAsState(
                        targetValue = if (iconListState.isScrollInProgress) 1f else 0f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f),
                        label = "IconLensPulse"
                    )
                    val iconItemSizePx = with(density) { ICON_WHEEL_ITEM_SIZE.toPx() }
                    val iconRawBlurPx = with(density) { (if (iconListState.isScrollInProgress) 0.5.dp else 1.5.dp).toPx() }
                    val iconClampedBlurPx = mochyClampedBlurPx(iconRawBlurPx)
                    val iconBlurScale = mochyBackdropScale(iconClampedBlurPx)
                    val iconEffectiveBlurPx = iconClampedBlurPx * iconBlurScale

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

                            // Sibling horizontal icon roller captured into iconWheelBackdrop.
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .vendoredLayerBackdrop(iconWheelBackdrop)
                                    .background(cardFill)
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
                                        }
                                        val fgRes = when (option) {
                                            AppIconOption.CLASSIC -> R.drawable.ic_launcher_foreground
                                            AppIconOption.MIDNIGHT -> R.drawable.ic_launcher_midnight_fg
                                            AppIconOption.ROYAL_GOLD -> R.drawable.ic_launcher_royal_gold_fg
                                            AppIconOption.MINIMAL_MONO -> R.drawable.ic_launcher_minimal_mono_fg
                                        }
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
                                            val iconShape = RoundedCornerShape(20.dp)
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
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
                                                    contentDescription = "${option.studioTitle()} app icon",
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier.fillMaxSize()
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
                            }

                            // Fixed-center Real Liquid Glass optical lens frame (sibling overlay — zero cycles).
                            val lensTint = if (isDark || isAmoled) {
                                Color.White.copy(alpha = if (glassCardActive) 0.04f else 0.06f)
                            } else {
                                Color.White.copy(alpha = if (glassCardActive) 0.10f else 0.18f)
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 96.dp, height = 96.dp)
                                    .graphicsLayer {
                                        val s = lerp(1.0f, 1.06f, iconScrollPulse)
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .then(
                                        if (glassCardActive) {
                                            Modifier.drawVendoredBackdrop(
                                                backdrop = iconWheelBackdrop,
                                                shape = { iconLensShape },
                                                effects = {
                                                    if (iconEffectiveBlurPx > 0.5f) {
                                                        vendoredBlur(
                                                            radius = iconEffectiveBlurPx,
                                                            edgeTreatment = TileMode.Clamp
                                                        )
                                                    }
                                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                        vendoredLens(
                                                            refractionHeight = 14.dp.toPx() * (0.8f + 0.4f * iconScrollPulse),
                                                            refractionAmount = 16.dp.toPx() * (0.75f + 0.45f * iconScrollPulse),
                                                            depthEffect = true,
                                                            chromaticAberration = config.chromaticAberration
                                                        )
                                                    }
                                                },
                                                highlight = {
                                                    VendoredHighlight(
                                                        alpha = if (isDark || isAmoled) 0.72f else 0.92f,
                                                        style = VendoredHighlightStyle.Default(color = Color.White)
                                                    )
                                                },
                                                shadow = {
                                                    VendoredShadow(
                                                        radius = 12.dp,
                                                        color = Color.Black.copy(alpha = if (isDark || isAmoled) 0.36f else 0.14f)
                                                    )
                                                },
                                                onDrawSurface = { drawRect(color = lensTint, size = size) },
                                                backdropScale = iconBlurScale
                                            )
                                        } else {
                                            Modifier
                                                .clip(iconLensShape)
                                                .background(lensTint, iconLensShape)
                                        }
                                    )
                                    .border(
                                        width = if (glassCardActive) 1.dp else 1.75.dp,
                                        color = if (glassCardActive) {
                                            Color.White.copy(alpha = if (isDark || isAmoled) 0.28f else 0.68f)
                                        } else {
                                            currentAccentColor.copy(alpha = 0.65f)
                                        },
                                        shape = iconLensShape
                                    )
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
                    val tabLensShape = remember { RoundedCornerShape(20.dp) }
                    val tabScrollPulse by animateFloatAsState(
                        targetValue = if (tabListState.isScrollInProgress) 1f else 0f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f),
                        label = "TabLensPulse"
                    )
                    val tabItemHeightPx = with(density) { TAB_WHEEL_ITEM_HEIGHT.toPx() }
                    val tabRawBlurPx = with(density) { (if (tabListState.isScrollInProgress) 0.5.dp else 1.5.dp).toPx() }
                    val tabClampedBlurPx = mochyClampedBlurPx(tabRawBlurPx)
                    val tabBlurScale = mochyBackdropScale(tabClampedBlurPx)
                    val tabEffectiveBlurPx = tabClampedBlurPx * tabBlurScale

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(TAB_WHEEL_HEIGHT)
                            .testTag("default_open_tab_wheel_container"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .vendoredLayerBackdrop(tabWheelBackdrop)
                                .background(cardFill)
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
                                            .clip(RoundedCornerShape(16.dp))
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
                        }

                        // Fixed-center Real Liquid Glass optical lens capsule (sibling overlay).
                        val tabLensTint = if (isDark || isAmoled) {
                            Color.White.copy(alpha = if (glassCardActive) 0.06f else 0.08f)
                        } else {
                            Color.White.copy(alpha = if (glassCardActive) 0.14f else 0.28f)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .height(TAB_WHEEL_ITEM_HEIGHT)
                                .graphicsLayer {
                                    scaleX = lerp(1.0f, 1.02f, tabScrollPulse)
                                    scaleY = lerp(1.0f, 1.05f, tabScrollPulse)
                                }
                                .then(
                                    if (glassCardActive) {
                                        Modifier.drawVendoredBackdrop(
                                            backdrop = tabWheelBackdrop,
                                            shape = { tabLensShape },
                                            effects = {
                                                if (tabEffectiveBlurPx > 0.5f) {
                                                    vendoredBlur(
                                                        radius = tabEffectiveBlurPx,
                                                        edgeTreatment = TileMode.Clamp
                                                    )
                                                }
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    vendoredLens(
                                                        refractionHeight = 12.dp.toPx() * (0.85f + 0.35f * tabScrollPulse),
                                                        refractionAmount = 16.dp.toPx() * (0.8f + 0.4f * tabScrollPulse),
                                                        depthEffect = true,
                                                        chromaticAberration = config.chromaticAberration
                                                    )
                                                }
                                            },
                                            highlight = {
                                                VendoredHighlight(
                                                    alpha = if (isDark || isAmoled) 0.65f else 0.90f,
                                                    style = VendoredHighlightStyle.Default(color = Color.White)
                                                )
                                            },
                                            shadow = {
                                                VendoredShadow(
                                                    radius = 10.dp,
                                                    color = Color.Black.copy(alpha = if (isDark || isAmoled) 0.32f else 0.12f)
                                                )
                                            },
                                            onDrawSurface = { drawRect(color = tabLensTint, size = size) },
                                            backdropScale = tabBlurScale
                                        )
                                    } else {
                                        Modifier
                                            .clip(tabLensShape)
                                            .background(tabLensTint, tabLensShape)
                                    }
                                )
                                .border(
                                    width = if (glassCardActive) 1.dp else 1.5.dp,
                                    color = if (glassCardActive) {
                                        Color.White.copy(alpha = if (isDark || isAmoled) 0.26f else 0.65f)
                                    } else {
                                        currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.55f else 0.45f)
                                    },
                                    shape = tabLensShape
                                )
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

                    SettingsInsetRow(
                        icon = Icons.Default.Vibration,
                        tileColor = Color(0xFFFF9500),
                        title = "Haptic Feedback",
                        subtitle = "Touch vibration on taps, switches & drags",
                        trailingContent = {
                            GlassRefractToggle(
                                checked = DisplayPreferences.hapticsEnabled,
                                onCheckedChange = { enabled ->
                                    DisplayPreferences.setHapticsEnabled(context, enabled)
                                    if (enabled) customHaptics.play(Haptic.ToggleOn)
                                },
                                modifier = Modifier.testTag("haptic_feedback_switch"),
                                description = "Haptic Feedback",
                                activeColor = currentAccentColor,
                                backdrop = controlsBackdrop
                            )
                        },
                        onClick = {
                            val next = !DisplayPreferences.hapticsEnabled
                            DisplayPreferences.setHapticsEnabled(context, next)
                            if (next) customHaptics.play(Haptic.ToggleOn)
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
                                    else -> "Applied to Records & tools"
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
            }
        }

        TopHeaderScrollScrim(
            isScrolling = scrollState.value > 0,
            scrollOffset = scrollState.value.toFloat(),
            hazeState = headerHazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Floating pill header ("Display & Identity")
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
                    modifier = Modifier.testTag("display_identity_back_button")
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
                        imageVector = Icons.Default.DisplaySettings,
                        contentDescription = null,
                        tint = currentAccentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp, end = 14.dp)
                ) {
                    Text(
                        text = "Display & Identity",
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
                        text = "App icon, start tab, refresh rate & wallpaper",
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
