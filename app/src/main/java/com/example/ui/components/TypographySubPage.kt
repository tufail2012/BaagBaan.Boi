package com.example.ui.components

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import android.graphics.Color as AndroidColor
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.security.LocalSettingsGlassBackdrop
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appDialogShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.AppFontFamilyOption
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.FontVisibilityLevel
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val FONT_WHEEL_ITEM_HEIGHT = 64.dp
private val FONT_WHEEL_HEIGHT = 200.dp
private val FONT_WHEEL_VERTICAL_PADDING = (FONT_WHEEL_HEIGHT - FONT_WHEEL_ITEM_HEIGHT) / 2f

private fun AppFontFamilyOption.styleDescription(): String = when (this) {
    AppFontFamilyOption.MODERN -> "Clean geometric sans-serif"
    AppFontFamilyOption.EDITORIAL -> "Classic book-inspired serif"
    AppFontFamilyOption.SOFT_ROUND -> "Warm medium-weight clarity"
    AppFontFamilyOption.LEDGER_MONO -> "Tabular precision for figures"
    AppFontFamilyOption.PLAYFAIR_EDITORIAL -> "High-contrast magazine serif"
    AppFontFamilyOption.GEOMETRIC_GROTESK -> "Crisp geometric & tabular ₹"
    AppFontFamilyOption.ORGANIC_FRAUNCES -> "Warm botanical soft-serif"
    AppFontFamilyOption.DOT_MATRIX -> "Dot-matrix display titles"
}

/**
 * Dedicated Typography & Readability Studio sub-page matching ColorPalettesSubPage:
 * - Zero custom wallpaper (solid matte background)
 * - Floating pill header with back arrow + subtitle
 * - Animated radial live typography preview card
 * - Vertical snap-scrolling Real Liquid Glass font roller (Modern, Serif, Rounded, Mono)
 * - Smooth Font Size GlassSlider with local draft state (commits on release)
 * - Real Nav-Bar Liquid Glass 3-segment drag pill for Font Visibility (Normal | Crisp | Max)
 */
@Composable
fun TypographySubPage(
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
    val coroutineScope = rememberCoroutineScope()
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

    val activeFont = DisplayPreferences.selectedFontFamily
    val committedFontScale = DisplayPreferences.fontScaleMultiplier
    val activeVisibility = DisplayPreferences.fontVisibilityLevel

    // Local draft state so dragging the Font Size slider never mutates root LocalDensity mid-drag.
    var isDraggingFontScale by remember { mutableStateOf(false) }
    var draftFontScale by remember { mutableFloatStateOf(committedFontScale) }
    LaunchedEffect(committedFontScale) {
        if (!isDraggingFontScale) {
            draftFontScale = committedFontScale
        }
    }
    val previewScaleRatio = if (committedFontScale > 0f) {
        (draftFontScale / committedFontScale).coerceIn(0.65f, 1.5f)
    } else {
        1f
    }

    // Font roller state
    val fontOptions = remember { AppFontFamilyOption.entries.toList() }
    val initialFontIndex = remember { fontOptions.indexOf(activeFont).coerceAtLeast(0) }
    val fontListState = rememberLazyListState(initialFirstVisibleItemIndex = initialFontIndex)
    val fontFlingBehavior = rememberSnapFlingBehavior(lazyListState = fontListState)
    var centeredFontIndex by remember { mutableIntStateOf(initialFontIndex) }
    var isFontWheelUnlocked by remember { mutableStateOf(false) }

    LaunchedEffect(fontListState) {
        snapshotFlow {
            val layout = fontListState.layoutInfo
            val visible = layout.visibleItemsInfo
            if (visible.isEmpty()) {
                centeredFontIndex
            } else {
                val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                visible.minByOrNull { item ->
                    abs((item.offset + item.size / 2f) - viewportCenter)
                }?.index ?: centeredFontIndex
            }
        }
            .distinctUntilChanged()
            .collect { newCenter ->
                if (newCenter != centeredFontIndex) {
                    centeredFontIndex = newCenter
                    customHaptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                }
            }
    }

    val currentActiveFont by rememberUpdatedState(activeFont)
    LaunchedEffect(fontListState) {
        snapshotFlow { fontListState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { !it }
            .collect {
                val settled = fontOptions.getOrNull(centeredFontIndex) ?: return@collect
                if (settled != currentActiveFont) {
                    DisplayPreferences.setFontFamily(context, settled)
                }
            }
    }

    val previewFont = fontOptions.getOrNull(centeredFontIndex) ?: activeFont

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
            .testTag("typography_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Non-cyclic background layer for sliders & segmented pill.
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
                    title = "Typography",
                    subtitle = "Font style, scale & outdoor visibility",
                    isCollapsed = isLargeTitleCollapsed
                )

                // 1. Live Typography Preview Card with Animated Radial Accent Glow
                val animatedGlowAccent by animateColorAsState(
                    targetValue = currentAccentColor,
                    animationSpec = tween(240),
                    label = "TypographyPreviewGlow"
                )
                val previewTitleWeight = when (activeVisibility) {
                    FontVisibilityLevel.NORMAL -> FontWeight.SemiBold
                    FontVisibilityLevel.CRISP -> FontWeight.Bold
                    FontVisibilityLevel.HIGH_CONTRAST -> FontWeight.ExtraBold
                }
                val previewBodyWeight = when (activeVisibility) {
                    FontVisibilityLevel.NORMAL -> FontWeight.Normal
                    FontVisibilityLevel.CRISP -> FontWeight.Medium
                    FontVisibilityLevel.HIGH_CONTRAST -> FontWeight.SemiBold
                }
                val customTextArgb = DisplayPreferences.customTextColorArgb
                val previewTitleColor = when {
                    customTextArgb != 0 -> Color(customTextArgb)
                    activeVisibility == FontVisibilityLevel.HIGH_CONTRAST && (isDark || isAmoled) -> Color.White
                    activeVisibility == FontVisibilityLevel.HIGH_CONTRAST -> Color.Black
                    else -> primaryTextColor
                }
                val previewBodyColor = when {
                    customTextArgb != 0 -> Color(customTextArgb).copy(alpha = 0.72f)
                    activeVisibility == FontVisibilityLevel.HIGH_CONTRAST && (isDark || isAmoled) -> Color(0xFFE2E8F0)
                    activeVisibility == FontVisibilityLevel.HIGH_CONTRAST -> Color(0xFF1F2937)
                    else -> secondaryTextColor
                }

                Surface(
                    shape = appCardShape(),
                    color = cardFill,
                    border = subtleBorder,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("typography_live_sample_box")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        animatedGlowAccent.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f),
                                        animatedGlowAccent.copy(alpha = if (isDark || isAmoled) 0.06f else 0.04f),
                                        Color.Transparent
                                    ),
                                    center = Offset(140f, 80f),
                                    radius = 540f
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LIVE PREVIEW",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.9.sp,
                                    color = animatedGlowAccent
                                )
                                Text(
                                    text = "${previewFont.label} · ${(draftFontScale * 100f).roundToInt()}% · ${activeVisibility.label}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = secondaryTextColor
                                )
                            }

                            val sampleTitleStyle = MaterialTheme.typography.titleMedium
                            val sampleBodyStyle = MaterialTheme.typography.bodyMedium
                            Text(
                                text = "BaagBaan Boi · LP-150 · ₹1,81,500",
                                fontFamily = previewFont.toFontFamily(),
                                fontWeight = previewTitleWeight,
                                style = sampleTitleStyle.copy(
                                    fontSize = (sampleTitleStyle.fontSize * previewScaleRatio),
                                    lineHeight = (sampleTitleStyle.lineHeight * previewScaleRatio)
                                ),
                                color = previewTitleColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Preview of active font, size & outdoor visibility",
                                fontFamily = previewFont.toFontFamily(),
                                fontWeight = previewBodyWeight,
                                style = sampleBodyStyle.copy(
                                    fontSize = (sampleBodyStyle.fontSize * previewScaleRatio),
                                    lineHeight = (sampleBodyStyle.lineHeight * previewScaleRatio)
                                ),
                                color = previewBodyColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 2. Font Style — Long-Press-to-Drag Locked Vertical Real Liquid Glass Wheel
                val fontHeaderColor = MaterialTheme.colorScheme.onSurfaceVariant
                val fontCaptionColor by animateColorAsState(
                    targetValue = if (isFontWheelUnlocked) currentAccentColor else fontHeaderColor.copy(alpha = 0.78f),
                    animationSpec = tween(durationMillis = 160),
                    label = "font_wheel_lock_caption_color"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FONT STYLE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = fontHeaderColor
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.testTag("font_style_lock_caption")
                    ) {
                        if (!isFontWheelUnlocked) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = fontCaptionColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = if (isFontWheelUnlocked) "Drag to select..." else "Hold & drag to change",
                            fontSize = 11.5.sp,
                            fontWeight = if (isFontWheelUnlocked) FontWeight.SemiBold else FontWeight.Medium,
                            color = fontCaptionColor
                        )
                    }
                }

                val density = LocalDensity.current
                val fontWheelBackdrop = rememberLayerBackdrop()
                val lensShape = remember { RoundedCornerShape(28.dp) }
                val glassActive = LiquidGlassPreference.enabled &&
                    isGlassSupported() &&
                    LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS)
                val fontLensProgress = rememberWheelLensProgress(
                    isMoving = isFontWheelUnlocked || fontListState.isScrollInProgress
                )
                val itemHeightPx = with(density) { FONT_WHEEL_ITEM_HEIGHT.toPx() }
                val unlockedFontRimAlpha by animateFloatAsState(
                    targetValue = if (isFontWheelUnlocked) 1f else 0f,
                    animationSpec = tween(durationMillis = 180),
                    label = "font_wheel_unlocked_rim"
                )

                fun snapAndCommitFontWheel() {
                    isFontWheelUnlocked = false
                    val layout = fontListState.layoutInfo
                    val visible = layout.visibleItemsInfo
                    val nearestIndex = if (visible.isEmpty()) {
                        centeredFontIndex
                    } else {
                        val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                        visible.minByOrNull { item ->
                            abs((item.offset + item.size / 2f) - viewportCenter)
                        }?.index ?: centeredFontIndex
                    }.coerceIn(0, (fontOptions.size - 1).coerceAtLeast(0))
                    centeredFontIndex = nearestIndex
                    coroutineScope.launch {
                        fontListState.animateScrollToItem(nearestIndex)
                    }
                    customHaptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                    fontOptions.getOrNull(nearestIndex)?.let { selectedFont ->
                        DisplayPreferences.setFontFamily(context, selectedFont)
                    }
                }

                Surface(
                    shape = appCardShape(),
                    color = cardFill,
                    border = subtleBorder,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(FONT_WHEEL_HEIGHT)
                            .pointerInput(fontOptions) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        isFontWheelUnlocked = true
                                        customHaptics.play(Haptic.ToggleOn, HapticArea.CARDS_AND_GESTURES)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        coroutineScope.launch {
                                            fontListState.scrollBy(-dragAmount.y)
                                        }
                                    },
                                    onDragEnd = { snapAndCommitFontWheel() },
                                    onDragCancel = { snapAndCommitFontWheel() }
                                )
                            }
                            .testTag("font_wheel_container"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Layer A — Resting / Settled capsule drawn BEHIND scrolling list (100% razor-sharp at rest).
                        WheelRestingCapsule(
                            shape = lensShape,
                            lensProgress = fontLensProgress,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            accentRimColor = currentAccentColor,
                            glassActive = glassActive,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .height(FONT_WHEEL_ITEM_HEIGHT)
                                .then(
                                    if (unlockedFontRimAlpha > 0.01f) {
                                        Modifier
                                            .shadow(
                                                elevation = (10f * unlockedFontRimAlpha).dp,
                                                shape = lensShape,
                                                clip = false,
                                                ambientColor = currentAccentColor.copy(alpha = 0.35f * unlockedFontRimAlpha),
                                                spotColor = currentAccentColor.copy(alpha = 0.45f * unlockedFontRimAlpha)
                                            )
                                            .border(
                                                width = 1.75.dp,
                                                color = currentAccentColor.copy(alpha = unlockedFontRimAlpha),
                                                shape = lensShape
                                            )
                                    } else {
                                        Modifier
                                    }
                                )
                        )

                        // Scrolling drum recorded transparently into sibling fontWheelBackdrop (never cyclic).
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .layerBackdrop(fontWheelBackdrop)
                        ) {
                            LazyColumn(
                                state = fontListState,
                                flingBehavior = fontFlingBehavior,
                                userScrollEnabled = false,
                                contentPadding = PaddingValues(vertical = FONT_WHEEL_VERTICAL_PADDING),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("font_wheel_list")
                            ) {
                                itemsIndexed(
                                    items = fontOptions,
                                    key = { _, opt -> opt.id },
                                    contentType = { _, _ -> "font_wheel_option" }
                                ) { index, option ->
                                    val isCentered by remember(index) {
                                        derivedStateOf { centeredFontIndex == index }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(FONT_WHEEL_ITEM_HEIGHT)
                                            .padding(horizontal = 22.dp)
                                            .graphicsLayer {
                                                val layout = fontListState.layoutInfo
                                                val info = layout.visibleItemsInfo.firstOrNull { it.index == index }
                                                if (info != null && itemHeightPx > 0f) {
                                                    val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                                                    val itemCenter = info.offset + info.size / 2f
                                                    val deltaSteps = (itemCenter - viewportCenter) / itemHeightPx
                                                    val absSteps = abs(deltaSteps).coerceIn(0f, 1.8f)
                                                    val t = absSteps / 1.8f
                                                    val s = lerp(1.0f, 0.87f, t)
                                                    scaleX = s
                                                    scaleY = s
                                                    alpha = lerp(1.0f, 0.42f, t)
                                                    rotationX = (-deltaSteps * 9f).coerceIn(-16f, 16f)
                                                    cameraDistance = 12f * density.density
                                                }
                                            }
                                            .clip(appMediumShape())
                                            .testTag("font_family_tile_${option.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(appSmallShape())
                                                .background(
                                                    if (isCentered) currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.24f else 0.14f)
                                                    else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.35f else 0.7f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Aa",
                                                fontFamily = option.toFontFamily(),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCentered) currentAccentColor else primaryTextColor
                                            )
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(1.dp)
                                        ) {
                                            Text(
                                                text = option.label,
                                                fontFamily = option.toFontFamily(),
                                                fontSize = if (isCentered) 16.5.sp else 15.sp,
                                                fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isCentered) primaryTextColor else secondaryTextColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = option.styleDescription(),
                                                fontSize = 11.5.sp,
                                                color = secondaryTextColor.copy(alpha = if (isCentered) 0.90f else 0.70f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        if (isCentered) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected font",
                                                tint = currentAccentColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Soft top & bottom fade scrims into card surface
                        val fontTopFadeScrim = remember(cardFill) {
                            Brush.verticalGradient(colors = listOf(cardFill, Color.Transparent))
                        }
                        val fontBottomFadeScrim = remember(cardFill) {
                            Brush.verticalGradient(colors = listOf(Color.Transparent, cardFill))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .align(Alignment.TopCenter)
                                .background(fontTopFadeScrim)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .align(Alignment.BottomCenter)
                                .background(fontBottomFadeScrim)
                        )

                        // Layer B — Active Optical Liquid Glass lens (pure refraction, zero blur, only while moving).
                        WheelActiveOpticalLens(
                            wheelListBackdrop = fontWheelBackdrop,
                            backdropBaseColor = cardFill,
                            shape = lensShape,
                            lensProgress = fontLensProgress,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            glassActive = glassActive,
                            refractionHeightDp = 14.dp,
                            refractionAmountDp = 22.dp,
                            accentBorderColor = currentAccentColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .height(FONT_WHEEL_ITEM_HEIGHT)
                        )
                    }
                }

                // 3. Font Size Card (Local draft state prevents mid-drag density cancels)
                SettingsInsetGroup(
                    title = "Font Size",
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
                                text = "Text Scale",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = primaryTextColor
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (abs(draftFontScale - 1.0f) > 0.01f) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f))
                                            .clickable {
                                                isDraggingFontScale = false
                                                draftFontScale = 1.0f
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                DisplayPreferences.setFontScaleMultiplier(context, 1.0f)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                            .testTag("font_size_reset_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = "Reset font size",
                                            tint = currentAccentColor,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Reset 100%",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = currentAccentColor
                                        )
                                    }
                                }
                                Text(
                                    text = "${(draftFontScale * 100f).roundToInt()}%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = currentAccentColor,
                                    modifier = Modifier.testTag("font_size_percentage_label")
                                )
                            }
                        }

                        GlassSlider(
                            value = draftFontScale,
                            onValueChange = { newVal ->
                                isDraggingFontScale = true
                                draftFontScale = newVal.coerceIn(
                                    DisplayPreferences.MIN_FONT_SCALE,
                                    DisplayPreferences.MAX_FONT_SCALE
                                )
                            },
                            onValueChangeFinished = {
                                isDraggingFontScale = false
                                val snapped = ((draftFontScale * 20f).roundToInt() / 20f).coerceIn(
                                    DisplayPreferences.MIN_FONT_SCALE,
                                    DisplayPreferences.MAX_FONT_SCALE
                                )
                                draftFontScale = snapped
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                DisplayPreferences.setFontScaleMultiplier(context, snapped)
                            },
                            valueRange = DisplayPreferences.MIN_FONT_SCALE..DisplayPreferences.MAX_FONT_SCALE,
                            activeColor = currentAccentColor,
                            backdrop = controlsBackdrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("font_size_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("85%", fontSize = 11.sp, color = secondaryTextColor)
                            Text("100%", fontSize = 11.sp, color = secondaryTextColor)
                            Text("125%", fontSize = 11.sp, color = secondaryTextColor)
                        }
                    }
                }

                // 4. Font Visibility — Real Nav-Bar Liquid Glass 3-Segment Drag Pill (Normal | Crisp | Max)
                SettingsInsetGroup(
                    title = "Font Visibility",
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
                                text = "Contrast & Weight",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = primaryTextColor
                            )
                            Text(
                                text = when (activeVisibility) {
                                    FontVisibilityLevel.NORMAL -> "Standard contrast"
                                    FontVisibilityLevel.CRISP -> "Sharper weight"
                                    FontVisibilityLevel.HIGH_CONTRAST -> "Max sunlight contrast"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = secondaryTextColor
                            )
                        }

                        val visibilitySegments = remember {
                            listOf(
                                Triple(FontVisibilityLevel.NORMAL, "Normal", "font_visibility_normal"),
                                Triple(FontVisibilityLevel.CRISP, "Crisp", "font_visibility_crisp"),
                                Triple(FontVisibilityLevel.HIGH_CONTRAST, "Max", "font_visibility_high_contrast")
                            )
                        }
                        val selectedVisibilityIndex = visibilitySegments.indexOfFirst { it.first == activeVisibility }
                            .coerceAtLeast(0)

                        SegmentedLiquidGlassPill(
                            segments = visibilitySegments,
                            selectedIndex = selectedVisibilityIndex,
                            onSelect = { level ->
                                DisplayPreferences.setFontVisibilityLevel(context, level)
                            },
                            isDark = isDark,
                            isAmoled = isAmoled,
                            pageBackdrop = vendoredControlsBackdrop,
                            containerTestTag = "font_visibility_glass_pill"
                        )
                    }
                }

                // 5. Global Custom Text Color
                val activeTextColorArgb = DisplayPreferences.customTextColorArgb
                var showCustomTextColorDialog by remember { mutableStateOf(false) }
                val activeSwatchLabel = remember(activeTextColorArgb) {
                    if (activeTextColorArgb == 0) {
                        "Auto (Theme)"
                    } else {
                        TEXT_COLOR_PRESETS.firstOrNull { it.argb == activeTextColorArgb }?.label
                            ?: String.format("#%06X", activeTextColorArgb and 0xFFFFFF)
                    }
                }
                val hasLowContrast = remember(activeTextColorArgb, cardFill) {
                    activeTextColorArgb != 0 && textContrastRatio(Color(activeTextColorArgb), cardFill) < 3.0f
                }

                SettingsInsetGroup(
                    title = "Text Color",
                    isAmoled = isAmoled,
                    isDark = isDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (activeTextColorArgb == 0) primaryTextColor
                                            else Color(activeTextColorArgb)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                            shape = CircleShape
                                        )
                                )
                                Column {
                                    Text(
                                        text = "Global Text Color",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = primaryTextColor
                                    )
                                    Text(
                                        text = activeSwatchLabel,
                                        fontSize = 11.5.sp,
                                        color = secondaryTextColor
                                    )
                                }
                            }

                            if (activeTextColorArgb != 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(percent = 50))
                                        .background(currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f))
                                        .clickable {
                                            customHaptics.play(Haptic.Select)
                                            DisplayPreferences.resetCustomTextColor(context)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("text_color_auto_reset")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RestartAlt,
                                        contentDescription = "Reset text color to Auto",
                                        tint = currentAccentColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Auto",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = currentAccentColor
                                    )
                                }
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("text_color_swatches_row")
                        ) {
                            // Auto (Theme) swatch
                            item(key = "auto") {
                                val isSelected = activeTextColorArgb == 0
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(appInputShape())
                                        .clickable {
                                            customHaptics.play(Haptic.Select)
                                            DisplayPreferences.resetCustomTextColor(context)
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .testTag("text_color_swatch_auto")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = if (isDark || isAmoled) {
                                                        listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8))
                                                    } else {
                                                        listOf(Color(0xFF0F172A), Color(0xFF64748B))
                                                    }
                                                )
                                            )
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) currentAccentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Auto selected",
                                                tint = if (isDark || isAmoled) Color.Black else Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "A",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark || isAmoled) Color.Black else Color.White
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Auto",
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) currentAccentColor else secondaryTextColor
                                    )
                                }
                            }

                            items(
                                items = TEXT_COLOR_PRESETS,
                                key = { it.id },
                                contentType = { "text_color_preset" }
                            ) { preset ->
                                val isSelected = activeTextColorArgb == preset.argb
                                val swatchColor = Color(preset.argb)
                                val checkTint = if (swatchColor.luminance() > 0.5f) Color.Black else Color.White
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(appInputShape())
                                        .clickable {
                                            customHaptics.play(Haptic.Select)
                                            DisplayPreferences.setCustomTextColor(context, preset.argb)
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .testTag("text_color_swatch_${preset.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) currentAccentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "${preset.label} selected",
                                                tint = checkTint,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = preset.shortLabel,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) currentAccentColor else secondaryTextColor,
                                        maxLines = 1
                                    )
                                }
                            }

                            // Custom HSV/HEX wheel trigger
                            item(key = "custom") {
                                val isCustomColor = activeTextColorArgb != 0 &&
                                    TEXT_COLOR_PRESETS.none { it.argb == activeTextColorArgb }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(appInputShape())
                                        .clickable {
                                            customHaptics.play(Haptic.Select)
                                            showCustomTextColorDialog = true
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .testTag("text_color_custom_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.sweepGradient(
                                                    colors = listOf(
                                                        Color(0xFFFF453A),
                                                        Color(0xFFFFD60A),
                                                        Color(0xFF32D74B),
                                                        Color(0xFF64D2FF),
                                                        Color(0xFF0A84FF),
                                                        Color(0xFFBF5AF2),
                                                        Color(0xFFFF453A)
                                                    )
                                                )
                                            )
                                            .border(
                                                width = if (isCustomColor) 2.5.dp else 1.dp,
                                                color = if (isCustomColor) currentAccentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isCustomColor) Color(activeTextColorArgb) else cardFill
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isCustomColor) Icons.Default.Check else Icons.Default.Colorize,
                                                contentDescription = "Custom text color",
                                                tint = if (isCustomColor) {
                                                    if (Color(activeTextColorArgb).luminance() > 0.5f) Color.Black else Color.White
                                                } else {
                                                    primaryTextColor
                                                },
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Custom",
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isCustomColor) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isCustomColor) currentAccentColor else secondaryTextColor
                                    )
                                }
                            }
                        }

                        if (hasLowContrast) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(appSmallShape())
                                    .background(Color(0xFFF59E0B).copy(alpha = if (isDark || isAmoled) 0.16f else 0.12f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = if (isDark || isAmoled) Color(0xFFFBBF24) else Color(0xFFD97706),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Low contrast on current theme",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isDark || isAmoled) Color(0xFFFDE68A) else Color(0xFF92400E),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Auto",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = currentAccentColor,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(appSmallShape())
                                        .clickable {
                                            customHaptics.play(Haptic.Select)
                                            DisplayPreferences.resetCustomTextColor(context)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (showCustomTextColorDialog) {
                    CustomTextColorPickerDialog(
                        initialArgb = if (activeTextColorArgb != 0) activeTextColorArgb else primaryTextColor.toArgb(),
                        surfaceColor = cardFill,
                        primaryTextColor = primaryTextColor,
                        secondaryTextColor = secondaryTextColor,
                        accentColor = currentAccentColor,
                        onDismiss = { showCustomTextColorDialog = false },
                        onApply = { pickedArgb ->
                            DisplayPreferences.setCustomTextColor(context, pickedArgb)
                            showCustomTextColorDialog = false
                        }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
            }
        }

        val isLargeTitleCollapsed by rememberIsLargeTitleCollapsed(scrollState)
        IosCompactFloatingTopBar(
            title = "Typography",
            isCollapsed = isLargeTitleCollapsed,
            onBack = onBack,
            hazeState = headerHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "typography_back_button",
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

private data class TextColorPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val argb: Int
)

private val TEXT_COLOR_PRESETS = listOf(
    TextColorPreset("pure_white", "Pure White", "White", 0xFFFFFFFF.toInt()),
    TextColorPreset("soft_ivory", "Soft Ivory", "Ivory", 0xFFF8F4E8.toInt()),
    TextColorPreset("warm_gold", "Warm Gold", "Gold", 0xFFF5C451.toInt()),
    TextColorPreset("emerald_mint", "Emerald Mint", "Mint", 0xFF34D399.toInt()),
    TextColorPreset("sky_ice", "Sky Ice", "Sky", 0xFF60A5FA.toInt()),
    TextColorPreset("blossom_rose", "Blossom Rose", "Rose", 0xFFFB7185.toInt()),
    TextColorPreset("crisp_charcoal", "Crisp Charcoal", "Charcoal", 0xFF1E293B.toInt()),
    TextColorPreset("deep_ink", "Deep Ink", "Ink", 0xFF09090B.toInt())
)

private fun textContrastRatio(foreground: Color, background: Color): Float {
    val l1 = foreground.luminance()
    val l2 = background.luminance()
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05f) / (darker + 0.05f)
}

@Composable
private fun CustomTextColorPickerDialog(
    initialArgb: Int,
    surfaceColor: Color,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    accentColor: Color,
    onDismiss: () -> Unit,
    onApply: (Int) -> Unit
) {
    val initialHsv = remember(initialArgb) {
        FloatArray(3).also { AndroidColor.colorToHSV(initialArgb, it) }
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
    var brightness by remember { mutableFloatStateOf(initialHsv[2]) }
    val selectedArgb = remember(hue, saturation, brightness) {
        AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness))
    }
    val selectedColor = Color(selectedArgb)
    var hexInput by remember {
        mutableStateOf(String.format("#%06X", selectedArgb and 0xFFFFFF))
    }
    LaunchedEffect(selectedArgb) {
        val formatted = String.format("#%06X", selectedArgb and 0xFFFFFF)
        if (!hexInput.equals(formatted, ignoreCase = true) && hexInput.length == 7) {
            hexInput = formatted
        }
    }

    val lowContrast = textContrastRatio(selectedColor, surfaceColor) < 3.0f

    MorphDialog(onDismissRequest = onDismiss) {
        val dialogShape = appDialogShape()
        val isGlassMode = isMorphDialogGlassActive()
        Surface(
            shape = dialogShape,
            color = if (isGlassMode) Color.Transparent else surfaceColor,
            border = if (isGlassMode) null else BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            tonalElevation = 0.dp,
            shadowElevation = if (isGlassMode) 0.dp else 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .morphDialogGlassSurface(
                    shape = dialogShape,
                    solidFallbackColor = surfaceColor
                )
                .testTag("custom_text_color_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Custom Text Color",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryTextColor
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(selectedColor)
                            .border(
                                width = 1.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                shape = CircleShape
                            )
                    )
                }

                // Live preview strip inside dialog
                Surface(
                    shape = appInputShape(),
                    color = surfaceColor,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "BaagBaan Boi · ₹1,81,500",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = selectedColor
                        )
                        Text(
                            text = if (lowContrast) "Low contrast on current theme" else "Clear contrast preview",
                            fontSize = 11.5.sp,
                            color = selectedColor.copy(alpha = 0.72f)
                        )
                    }
                }

                // Hue Slider with rainbow track
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hue", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = secondaryTextColor)
                        Text("${hue.roundToInt()}°", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primaryTextColor)
                    }
                    Box(contentAlignment = Alignment.Center) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(percent = 50))
                        ) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFFF0000),
                                        Color(0xFFFFFF00),
                                        Color(0xFF00FF00),
                                        Color(0xFF00FFFF),
                                        Color(0xFF0000FF),
                                        Color(0xFFFF00FF),
                                        Color(0xFFFF0000)
                                    )
                                )
                            )
                        }
                        Slider(
                            value = hue,
                            onValueChange = {
                                hue = it
                                val next = AndroidColor.HSVToColor(floatArrayOf(it, saturation, brightness))
                                hexInput = String.format("#%06X", next and 0xFFFFFF)
                            },
                            valueRange = 0f..360f,
                            colors = SliderDefaults.colors(
                                thumbColor = selectedColor,
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent
                            )
                        )
                    }
                }

                // Saturation Slider
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Saturation", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = secondaryTextColor)
                        Text("${(saturation * 100f).roundToInt()}%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primaryTextColor)
                    }
                    Slider(
                        value = saturation,
                        onValueChange = {
                            saturation = it
                            val next = AndroidColor.HSVToColor(floatArrayOf(hue, it, brightness))
                            hexInput = String.format("#%06X", next and 0xFFFFFF)
                        },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = selectedColor,
                            activeTrackColor = accentColor
                        )
                    )
                }

                // Brightness Slider
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Brightness", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = secondaryTextColor)
                        Text("${(brightness * 100f).roundToInt()}%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primaryTextColor)
                    }
                    Slider(
                        value = brightness,
                        onValueChange = {
                            brightness = it
                            val next = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, it))
                            hexInput = String.format("#%06X", next and 0xFFFFFF)
                        },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = selectedColor,
                            activeTrackColor = accentColor
                        )
                    )
                }

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val cleaned = raw.uppercase().filter { it in "0123456789ABCDEF#" }.take(7)
                        val normalized = if (cleaned.startsWith("#")) cleaned else "#$cleaned"
                        hexInput = normalized.take(7)
                        if (hexInput.length == 7) {
                            runCatching { AndroidColor.parseColor(hexInput) }.getOrNull()?.let { parsed ->
                                val hsv = FloatArray(3)
                                AndroidColor.colorToHSV(parsed, hsv)
                                hue = hsv[0]
                                saturation = hsv[1]
                                brightness = hsv[2]
                            }
                        }
                    },
                    label = { Text("HEX Color") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_text_color_hex_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { onApply(selectedArgb) },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        modifier = Modifier.testTag("custom_text_color_apply_button")
                    ) {
                        Text(
                            text = "Apply",
                            color = if (accentColor.luminance() > 0.5f) Color.Black else Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
