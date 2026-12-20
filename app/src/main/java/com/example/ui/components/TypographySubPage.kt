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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TextFields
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.ui.components.backdrop.backdrops.layerBackdrop as vendoredLayerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop as rememberVendoredLayerBackdrop
import com.example.ui.components.backdrop.drawBackdrop as drawVendoredBackdrop
import com.example.ui.components.backdrop.effects.blur as vendoredBlur
import com.example.ui.components.backdrop.effects.lens as vendoredLens
import com.example.ui.components.backdrop.highlight.Highlight as VendoredHighlight
import com.example.ui.components.backdrop.highlight.HighlightStyle as VendoredHighlightStyle
import com.example.ui.components.backdrop.shadow.Shadow as VendoredShadow
import com.example.ui.components.security.SettingsInsetGroup
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.AppFontFamilyOption
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.FontVisibilityLevel
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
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
                    customHaptics.play(Haptic.Tick)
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
            .testTag("typography_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Sibling flat backdrop for sliders & segmented pill (never cyclic).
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
                val previewTitleColor = when {
                    activeVisibility == FontVisibilityLevel.HIGH_CONTRAST && (isDark || isAmoled) -> Color.White
                    activeVisibility == FontVisibilityLevel.HIGH_CONTRAST -> Color.Black
                    else -> primaryTextColor
                }
                val previewBodyColor = when {
                    activeVisibility == FontVisibilityLevel.HIGH_CONTRAST && (isDark || isAmoled) -> Color(0xFFE2E8F0)
                    activeVisibility == FontVisibilityLevel.HIGH_CONTRAST -> Color(0xFF1F2937)
                    else -> secondaryTextColor
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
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

                // 2. Font Style — Vertical Snap-Scrolling Real Liquid Glass Wheel
                Text(
                    text = "FONT STYLE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                val density = LocalDensity.current
                val fontWheelBackdrop = rememberVendoredLayerBackdrop()
                val lensShape = remember { RoundedCornerShape(24.dp) }
                val config = LocalLiquidGlassConfig.current
                val glassActive = LiquidGlassPreference.enabled &&
                    isGlassSupported() &&
                    LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS)
                val scrollPulse by animateFloatAsState(
                    targetValue = if (fontListState.isScrollInProgress) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f),
                    label = "FontLensPulse"
                )
                val lensScaleX = lerp(1.0f, 1.022f, scrollPulse)
                val lensScaleY = lerp(1.0f, 1.055f, scrollPulse)
                val itemHeightPx = with(density) { FONT_WHEEL_ITEM_HEIGHT.toPx() }
                val rawBlurPx = with(density) { (if (fontListState.isScrollInProgress) 0.5.dp else 1.5.dp).toPx() }
                val clampedBlurPx = mochyClampedBlurPx(rawBlurPx)
                val blurScale = mochyBackdropScale(clampedBlurPx)
                val effectiveBlurPx = clampedBlurPx * blurScale

                Surface(
                    shape = RoundedCornerShape(24.dp),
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
                            .testTag("font_wheel_container"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Scrolling drum recorded into sibling fontWheelBackdrop (never cyclic).
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .vendoredLayerBackdrop(fontWheelBackdrop)
                                .background(cardFill)
                        ) {
                            LazyColumn(
                                state = fontListState,
                                flingBehavior = fontFlingBehavior,
                                contentPadding = PaddingValues(vertical = FONT_WHEEL_VERTICAL_PADDING),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("font_wheel_list")
                            ) {
                                itemsIndexed(
                                    items = fontOptions,
                                    key = { _, opt -> opt.id }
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
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                customHaptics.play(Haptic.Select)
                                                coroutineScope.launch {
                                                    fontListState.animateScrollToItem(index)
                                                }
                                            }
                                            .testTag("font_family_tile_${option.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(13.dp))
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

                            // Soft top & bottom fade scrims into card surface
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .align(Alignment.TopCenter)
                                    .background(
                                        Brush.verticalGradient(colors = listOf(cardFill, Color.Transparent))
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(colors = listOf(Color.Transparent, cardFill))
                                    )
                            )
                        }

                        // Fixed-center Real Liquid Glass optical refraction lens capsule (sibling overlay).
                        val lensTint = if (isDark || isAmoled) {
                            Color.White.copy(alpha = if (glassActive) 0.06f else 0.08f)
                        } else {
                            Color.White.copy(alpha = if (glassActive) 0.14f else 0.28f)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp)
                                .height(FONT_WHEEL_ITEM_HEIGHT)
                                .graphicsLayer {
                                    scaleX = lensScaleX
                                    scaleY = lensScaleY
                                }
                                .then(
                                    if (glassActive) {
                                        Modifier.drawVendoredBackdrop(
                                            backdrop = fontWheelBackdrop,
                                            shape = { lensShape },
                                            effects = {
                                                if (effectiveBlurPx > 0.5f) {
                                                    vendoredBlur(
                                                        radius = effectiveBlurPx,
                                                        edgeTreatment = TileMode.Clamp
                                                    )
                                                }
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    vendoredLens(
                                                        refractionHeight = 14.dp.toPx() * (0.85f + 0.35f * scrollPulse),
                                                        refractionAmount = 18.dp.toPx() * (0.8f + 0.4f * scrollPulse),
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
                                                    radius = 12.dp,
                                                    color = Color.Black.copy(alpha = if (isDark || isAmoled) 0.34f else 0.14f)
                                                )
                                            },
                                            onDrawSurface = { drawRect(color = lensTint, size = size) },
                                            backdropScale = blurScale
                                        )
                                    } else {
                                        Modifier
                                            .clip(lensShape)
                                            .background(lensTint, lensShape)
                                    }
                                )
                                .border(
                                    width = if (glassActive) 1.dp else 1.5.dp,
                                    color = if (glassActive) {
                                        Color.White.copy(alpha = if (isDark || isAmoled) 0.26f else 0.65f)
                                    } else {
                                        currentAccentColor.copy(alpha = if (isDark || isAmoled) 0.55f else 0.45f)
                                    },
                                    shape = lensShape
                                )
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

                Spacer(modifier = Modifier.height(6.dp))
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

        // Floating pill header ("Typography & Readability")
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
                    modifier = Modifier.testTag("typography_back_button")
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
                        imageVector = Icons.Default.TextFields,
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
                        text = "Typography & Readability",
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
                        text = "Font style, scale & outdoor visibility",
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
