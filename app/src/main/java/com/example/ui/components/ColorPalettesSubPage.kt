package com.example.ui.components

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RestartAlt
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.AppPalette
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.PredefinedThemePalettes
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.math.abs

private val WHEEL_ITEM_HEIGHT = 72.dp
private val WHEEL_HEIGHT = 360.dp
private val WHEEL_VERTICAL_PADDING = (WHEEL_HEIGHT - WHEEL_ITEM_HEIGHT) / 2f

internal fun AppPalette.displayTitle(): String =
    name.substringAfter(". ").ifBlank { name }

private data class PaletteWheelOption(
    val id: String?,
    val title: String,
    val subtitle: String,
    val palette: AppPalette?
)

/**
 * Compact 4-quadrant (or 2-half / Material You dynamic) color wheel swatch.
 */
@Composable
internal fun PaletteWheelMiniSwatch(
    palette: AppPalette?,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val dynamicPrimary = MaterialTheme.colorScheme.primary
    val dynamicSecondary = MaterialTheme.colorScheme.secondary
    val dynamicTertiary = MaterialTheme.colorScheme.tertiary
    val dynamicSurface = MaterialTheme.colorScheme.primaryContainer
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.dp, borderColor, CircleShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (palette == null) {
                drawArc(color = dynamicPrimary, startAngle = 180f, sweepAngle = 90f, useCenter = true, size = this.size)
                drawArc(color = dynamicSecondary, startAngle = 270f, sweepAngle = 90f, useCenter = true, size = this.size)
                drawArc(color = dynamicTertiary, startAngle = 0f, sweepAngle = 90f, useCenter = true, size = this.size)
                drawArc(color = dynamicSurface, startAngle = 90f, sweepAngle = 90f, useCenter = true, size = this.size)
            } else if (palette.isTwoColor) {
                drawArc(color = palette.primary, startAngle = 90f, sweepAngle = 180f, useCenter = true, size = this.size)
                drawArc(color = palette.secondary, startAngle = 270f, sweepAngle = 180f, useCenter = true, size = this.size)
            } else {
                drawArc(color = palette.primary, startAngle = 180f, sweepAngle = 90f, useCenter = true, size = this.size)
                drawArc(color = palette.secondary, startAngle = 270f, sweepAngle = 90f, useCenter = true, size = this.size)
                drawArc(color = palette.tertiary, startAngle = 0f, sweepAngle = 90f, useCenter = true, size = this.size)
                drawArc(color = palette.neutral, startAngle = 90f, sweepAngle = 90f, useCenter = true, size = this.size)
            }
        }
    }
}

/**
 * Dedicated Color Palettes Studio sub-page with:
 * - Zero custom wallpaper (solid matte background)
 * - Floating pill header with back arrow
 * - Animated radial live swatch preview card + quick "Use Phone Theme" chip
 * - Vertical snap-scrolling drum of 9 palettes (Phone Dynamic + 8 curated palettes)
 * - Fixed-center Real Liquid Glass optical refraction lens sampling a sibling backdrop
 */
@Composable
fun ColorPalettesSubPage(
    selectedPaletteId: String?,
    onSelectPaletteId: (String?) -> Unit,
    isDark: Boolean,
    isAmoled: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val customHaptics = rememberHaptics()
    val coroutineScope = rememberCoroutineScope()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val flatBgColor = settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val cardFill = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val primaryTextColor = if (isDark || isAmoled) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isDark || isAmoled) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val subtleBorder = BorderStroke(
        width = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.36f else 0.30f)
    )

    val wheelOptions = remember {
        buildList {
            add(
                PaletteWheelOption(
                    id = null,
                    title = "Phone Dynamic",
                    subtitle = "Android 12+ wallpaper-matched theme",
                    palette = null
                )
            )
            PredefinedThemePalettes.forEach { palette ->
                val toneSummary = if (palette.isTwoColor) {
                    "${palette.primaryName} & ${palette.secondaryName}"
                } else {
                    "${palette.primaryName} · ${palette.tertiaryName}"
                }
                add(
                    PaletteWheelOption(
                        id = palette.id,
                        title = palette.displayTitle(),
                        subtitle = toneSummary,
                        palette = palette
                    )
                )
            }
        }
    }

    val initialIndex = remember(selectedPaletteId) {
        if (selectedPaletteId == null) 0
        else wheelOptions.indexOfFirst { it.id.equals(selectedPaletteId, ignoreCase = true) }.coerceAtLeast(0)
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    var centeredIndex by remember { mutableIntStateOf(initialIndex) }

    // Keep track of whichever item sits closest to the vertical center lens.
    LaunchedEffect(listState) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val visible = layout.visibleItemsInfo
            if (visible.isEmpty()) {
                centeredIndex
            } else {
                val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                visible.minByOrNull { item ->
                    abs((item.offset + item.size / 2f) - viewportCenter)
                }?.index ?: centeredIndex
            }
        }
            .distinctUntilChanged()
            .collect { newCenter ->
                if (newCenter != centeredIndex) {
                    centeredIndex = newCenter
                    customHaptics.play(Haptic.Tick)
                }
            }
    }

    val currentSelectedId by rememberUpdatedState(selectedPaletteId)
    val currentOnSelect by rememberUpdatedState(onSelectPaletteId)

    // Commit the centered palette once scrolling settles so live theme updates feel smooth and intentional.
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { !it }
            .collect {
                val settled = wheelOptions.getOrNull(centeredIndex) ?: return@collect
                if (settled.id != currentSelectedId) {
                    currentOnSelect(settled.id)
                }
            }
    }

    val activeOption = wheelOptions.getOrNull(centeredIndex) ?: wheelOptions.first()
    val dynPrimary = MaterialTheme.colorScheme.primary
    val dynSecondary = MaterialTheme.colorScheme.secondary
    val dynTertiary = MaterialTheme.colorScheme.tertiary
    val dynSurface = MaterialTheme.colorScheme.surfaceContainerHigh

    val previewPrimary by animateColorAsState(
        targetValue = activeOption.palette?.getPrimary(isDark = isDark, isAmoled = isAmoled) ?: dynPrimary,
        animationSpec = tween(260),
        label = "PalettePreviewPrimary"
    )
    val previewSecondary by animateColorAsState(
        targetValue = activeOption.palette?.getSecondary(isDark = isDark, isAmoled = isAmoled) ?: dynSecondary,
        animationSpec = tween(260),
        label = "PalettePreviewSecondary"
    )
    val previewTertiary by animateColorAsState(
        targetValue = activeOption.palette?.getTertiary(isDark = isDark, isAmoled = isAmoled) ?: dynTertiary,
        animationSpec = tween(260),
        label = "PalettePreviewTertiary"
    )
    val previewSurface by animateColorAsState(
        targetValue = activeOption.palette?.neutral ?: dynSurface,
        animationSpec = tween(260),
        label = "PalettePreviewSurface"
    )

    val headerHazeState = remember { HazeState() }
    val headerBackdrop = rememberLayerBackdrop()
    val headerShape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(flatBgColor)
            .testTag("color_palettes_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberScrollUnderHeaderTopPadding() + 10.dp,
                        bottom = navBarBottom + 20.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Live Swatch Preview Card with Animated Radial Glow
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cardFill,
                    border = subtleBorder,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("palette_live_preview_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        previewPrimary.copy(alpha = if (isDark || isAmoled) 0.24f else 0.16f),
                                        previewSecondary.copy(alpha = if (isDark || isAmoled) 0.10f else 0.08f),
                                        Color.Transparent
                                    ),
                                    center = Offset(120f, 80f),
                                    radius = 520f
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    PaletteWheelMiniSwatch(
                                        palette = activeOption.palette,
                                        size = 46.dp
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = activeOption.title,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = primaryTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = activeOption.subtitle,
                                            fontSize = 12.sp,
                                            color = secondaryTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (centeredIndex != 0 || selectedPaletteId != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(previewPrimary.copy(alpha = if (isDark || isAmoled) 0.22f else 0.14f))
                                            .border(
                                                0.75.dp,
                                                previewPrimary.copy(alpha = 0.45f),
                                                RoundedCornerShape(percent = 50)
                                            )
                                            .clickable {
                                                customHaptics.play(Haptic.Select)
                                                onSelectPaletteId(null)
                                                coroutineScope.launch {
                                                    listState.animateScrollToItem(0)
                                                }
                                            }
                                            .padding(horizontal = 10.dp, vertical = 7.dp)
                                            .testTag("use_phone_theme_chip")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = "Reset to phone theme",
                                            tint = previewPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Use Phone Theme",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = previewPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // 4 Live Tonal Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TonalSwatchPill(label = "Primary", color = previewPrimary, isDark = isDark || isAmoled, modifier = Modifier.weight(1f))
                                TonalSwatchPill(label = "Secondary", color = previewSecondary, isDark = isDark || isAmoled, modifier = Modifier.weight(1f))
                                TonalSwatchPill(label = "Tertiary", color = previewTertiary, isDark = isDark || isAmoled, modifier = Modifier.weight(1f))
                                TonalSwatchPill(label = "Surface", color = previewSurface, isDark = isDark || isAmoled, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Helper caption
                Text(
                    text = "SLIDE UP OR DOWN TO PREVIEW PALETTES",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = secondaryTextColor
                )

                // 2. Vertical Slide-Up / Slide-Down Real Liquid Glass Palette Roller
                val density = LocalDensity.current
                val wheelListBackdrop = rememberVendoredLayerBackdrop()
                val lensShape = remember { RoundedCornerShape(28.dp) }
                val config = LocalLiquidGlassConfig.current
                val glassActive = LiquidGlassPreference.enabled &&
                    isGlassSupported() &&
                    LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS)
                val scrollPulse by animateFloatAsState(
                    targetValue = if (listState.isScrollInProgress) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f),
                    label = "PaletteLensPulse"
                )
                val lensScaleX = lerp(1.0f, 1.022f, scrollPulse)
                val lensScaleY = lerp(1.0f, 1.055f, scrollPulse)

                val itemHeightPx = with(density) { WHEEL_ITEM_HEIGHT.toPx() }
                val rawBlurPx = with(density) { (if (listState.isScrollInProgress) 0.5.dp else 1.5.dp).toPx() }
                val clampedBlurPx = mochyClampedBlurPx(rawBlurPx)
                val blurScale = mochyBackdropScale(clampedBlurPx)
                val effectiveBlurPx = clampedBlurPx * blurScale

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WHEEL_HEIGHT)
                        .testTag("palette_wheel_container"),
                    contentAlignment = Alignment.Center
                ) {
                    // Scrolling vertical drum recorded into sibling wheelListBackdrop (never cyclic).
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .vendoredLayerBackdrop(wheelListBackdrop)
                            .background(flatBgColor)
                    ) {
                        LazyColumn(
                            state = listState,
                            flingBehavior = flingBehavior,
                            contentPadding = PaddingValues(vertical = WHEEL_VERTICAL_PADDING),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("palette_wheel_list")
                        ) {
                            itemsIndexed(
                                items = wheelOptions,
                                key = { _, opt -> opt.id ?: "phone_dynamic" }
                            ) { index, option ->
                                val isCentered by remember(index) {
                                    derivedStateOf { centeredIndex == index }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(WHEEL_ITEM_HEIGHT)
                                        .padding(horizontal = 24.dp)
                                        .graphicsLayer {
                                            val layout = listState.layoutInfo
                                            val info = layout.visibleItemsInfo.firstOrNull { it.index == index }
                                            if (info != null && itemHeightPx > 0f) {
                                                val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                                                val itemCenter = info.offset + info.size / 2f
                                                val deltaSteps = (itemCenter - viewportCenter) / itemHeightPx
                                                val absSteps = abs(deltaSteps).coerceIn(0f, 2f)
                                                val t = absSteps / 2f
                                                val s = lerp(1.0f, 0.88f, t)
                                                scaleX = s
                                                scaleY = s
                                                alpha = lerp(1.0f, 0.45f, t)
                                                rotationX = (-deltaSteps * 8f).coerceIn(-16f, 16f)
                                                cameraDistance = 12f * density.density
                                            }
                                        }
                                        .clip(RoundedCornerShape(22.dp))
                                        .clickable {
                                            customHaptics.play(Haptic.Select)
                                            coroutineScope.launch {
                                                listState.animateScrollToItem(index)
                                            }
                                        }
                                        .testTag("palette_wheel_item_${option.id ?: "phone_dynamic"}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    PaletteWheelMiniSwatch(
                                        palette = option.palette,
                                        size = 40.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (option.palette == null) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = if (isCentered) dynPrimary else secondaryTextColor,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                            Text(
                                                text = option.title,
                                                fontSize = if (isCentered) 16.5.sp else 15.sp,
                                                fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isCentered) primaryTextColor else secondaryTextColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = option.subtitle,
                                            fontSize = 11.5.sp,
                                            color = secondaryTextColor.copy(alpha = if (isCentered) 0.90f else 0.70f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // 3 small tonal accent dots
                                    val dotColors = if (option.palette == null) {
                                        listOf(dynPrimary, dynSecondary, dynTertiary)
                                    } else {
                                        listOf(
                                            option.palette.getPrimary(isDark, isAmoled),
                                            option.palette.getSecondary(isDark, isAmoled),
                                            option.palette.getTertiary(isDark, isAmoled)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        dotColors.forEach { dotColor ->
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(dotColor)
                                            )
                                        }
                                    }

                                    if (isCentered) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = previewPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Soft top & bottom fade scrims into matte page background
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(flatBgColor, Color.Transparent)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, flatBgColor)
                                    )
                                )
                        )
                    }

                    // Fixed-center Real Liquid Glass optical refraction lens capsule (sibling overlay — zero cycles).
                    val lensTint = if (isDark || isAmoled) {
                        Color.White.copy(alpha = if (glassActive) 0.06f else 0.09f)
                    } else {
                        Color.White.copy(alpha = if (glassActive) 0.14f else 0.28f)
                    }
                    val lensBorderColor = previewPrimary.copy(alpha = if (isDark || isAmoled) 0.55f else 0.45f)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .height(WHEEL_ITEM_HEIGHT)
                            .graphicsLayer {
                                scaleX = lensScaleX
                                scaleY = lensScaleY
                            }
                            .then(
                                if (glassActive) {
                                    Modifier.drawVendoredBackdrop(
                                        backdrop = wheelListBackdrop,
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
                                        onDrawSurface = {
                                            drawRect(color = lensTint, size = size)
                                        },
                                        backdropScale = blurScale
                                    )
                                } else {
                                    Modifier
                                        .clip(lensShape)
                                        .background(lensTint, lensShape)
                                        .drawWithContent {
                                            drawContent()
                                        }
                                }
                            )
                            .border(
                                width = if (glassActive) 1.dp else 1.5.dp,
                                color = if (glassActive) {
                                    Color.White.copy(alpha = if (isDark || isAmoled) 0.26f else 0.65f)
                                } else {
                                    lensBorderColor
                                },
                                shape = lensShape
                            )
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "Centered palette applies live across the entire app",
                    fontSize = 12.sp,
                    color = secondaryTextColor
                )
            }
        }

        // Floating pill header ("Color Palettes") with back arrow
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .height(56.dp)
                .then(
                    when {
                        LiquidGlassPreference.enabled &&
                            isGlassSupported() &&
                            LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) ->
                            Modifier.liquidGlassNav(shape = headerShape, backdrop = headerBackdrop)
                        MaterialLookPreference.enabled -> Modifier.material3SoftBlurSurface(
                            backdrop = headerBackdrop,
                            shape = headerShape,
                            blurRadius = 16.dp,
                            darkAlpha = 0.78f,
                            lightAlpha = 0.78f
                        )
                        else -> Modifier
                            .clip(headerShape)
                            .background(
                                color = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = headerShape
                            )
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), headerShape)
                    }
                )
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp)
                    .testTag("color_palettes_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = primaryTextColor
                )
            }
            Text(
                text = "Color Palettes",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = primaryTextColor,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
private fun TonalSwatchPill(
    label: String,
    color: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = if (isDark) 0.22f else 0.14f))
            .border(0.75.dp, color.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(color)
                .border(0.5.dp, Color.White.copy(alpha = 0.45f), CircleShape)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDark) Color.White.copy(alpha = 0.90f) else Color(0xFF1F2937),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
