package com.example.ui.components

import android.os.Build
import android.widget.Toast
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.backdrop.backdrops.layerBackdrop as vendoredLayerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop as rememberVendoredLayerBackdrop
import com.example.ui.components.security.LocalSettingsGlassBackdrop
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.settingsLiquidGlassSurface
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.AppPalette
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.EnsureLegibleStatusBarIcons
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.PredefinedThemePalettes
import com.example.ui.theme.WallpaperScreen
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.math.abs

private val WHEEL_ITEM_HEIGHT = 72.dp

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

    EnsureLegibleStatusBarIcons(
        isDark = isDark,
        isAmoled = isAmoled,
        forceSolidLightCanvas = !(isDark || isAmoled)
    )

    val context = LocalContext.current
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
                    subtitle = "Android 12+ wallpaper-matched",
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
    var isPaletteWheelUnlocked by remember { mutableStateOf(false) }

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
                    customHaptics.play(Haptic.Tick, HapticArea.CARDS_AND_GESTURES)
                }
            }
    }

    val currentSelectedId by rememberUpdatedState(selectedPaletteId)
    val currentOnSelect by rememberUpdatedState(onSelectPaletteId)
    val turnOffActiveLook = {
        if (DisplayPreferences.activeLookId != null) {
            DisplayPreferences.setActiveLookId(context, null)
            Toast.makeText(context, "Look turned off", Toast.LENGTH_SHORT).show()
        }
    }

    // Commit the centered palette once scrolling settles so live theme updates feel smooth and intentional.
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { !it }
            .collect {
                val settled = wheelOptions.getOrNull(centeredIndex) ?: return@collect
                if (settled.id != currentSelectedId) {
                    turnOffActiveLook()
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

    var showCustomAccentPicker by remember { mutableStateOf(false) }
    val customAccentArgb = DisplayPreferences.customAccentArgb
    val isMaterialDynamicActive = MaterialLookPreference.enabled && selectedPaletteId == null

    val wpActive = isWallpaperActiveFor(WallpaperScreen.APPEARANCE, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else flatBgColor
    val headerHazeState = remember { HazeState() }
    val headerBackdrop = rememberLayerBackdrop()
    val pageGlassBackdrop = rememberVendoredLayerBackdrop()
    val headerShape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .testTag("color_palettes_subpage")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = headerHazeState)
                .layerBackdrop(headerBackdrop)
        ) {
            // Strictly closed sibling background layer for optical Liquid Glass cards (never wraps content).
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
                    .vendoredLayerBackdrop(pageGlassBackdrop)
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = previewPrimary,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.APPEARANCE
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(paintBgColor))
                }
            }
            CompositionLocalProvider(
                LocalWallpaperScreen provides WallpaperScreen.APPEARANCE,
                LocalSettingsGlassBackdrop provides pageGlassBackdrop
            ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberIosLargeTitleContentTopPadding(),
                        bottom = navBarBottom + 20.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IosLargeTitleBlock(
                    title = "Color Palettes",
                    isCollapsed = false
                )

                // 0. Custom Accent Tile (opens existing GlassColorPickerDialog)
                val customSwatchColor = if (customAccentArgb != 0) Color(customAccentArgb) else previewPrimary
                val customTileShape = appCardShape()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .settingsLiquidGlassSurface(
                            shape = customTileShape,
                            isDark = isDark,
                            isAmoled = isAmoled
                        )
                        .clickable {
                            customHaptics.play(Haptic.Select)
                            showCustomAccentPicker = true
                        }
                        .testTag("custom_accent_tile")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(customSwatchColor)
                                .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (customAccentArgb == 0) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = "Custom Accent",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Custom Accent",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    isMaterialDynamicActive -> "Ignored while Material 3 Phone Dynamic is on"
                                    customAccentArgb != 0 -> String.format("#%06X", 0xFFFFFF and customAccentArgb)
                                    else -> "Tap to pick a custom primary colour"
                                },
                                fontSize = 12.sp,
                                color = secondaryTextColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (customAccentArgb != 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = if (isDark || isAmoled) 0.20f else 0.12f))
                                    .clickable {
                                        customHaptics.play(Haptic.Select)
                                        DisplayPreferences.setCustomAccentArgb(context, 0)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("custom_accent_clear_button")
                            ) {
                                Text(
                                    text = "Clear",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                // 1. Live Swatch Preview Card with Animated Radial Glow
                Surface(
                    shape = appCardShape(),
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
                                                turnOffActiveLook()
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

                // Header + Lock caption
                val paletteCaptionColor by animateColorAsState(
                    targetValue = if (isPaletteWheelUnlocked) previewPrimary else secondaryTextColor,
                    animationSpec = tween(durationMillis = 160),
                    label = "palette_wheel_lock_caption_color"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "COLOR PALETTES",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = secondaryTextColor
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.testTag("palette_wheel_lock_caption")
                    ) {
                        if (!isPaletteWheelUnlocked) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = paletteCaptionColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = if (isPaletteWheelUnlocked) "Drag to select..." else "Hold & drag to change",
                            fontSize = 11.5.sp,
                            fontWeight = if (isPaletteWheelUnlocked) FontWeight.SemiBold else FontWeight.Medium,
                            color = paletteCaptionColor
                        )
                    }
                }

                // 2. Vertical Long-Press-to-Drag Locked Liquid Glass Palette Roller
                val density = LocalDensity.current
                val wheelListBackdrop = rememberVendoredLayerBackdrop()
                val lensShape = remember { RoundedCornerShape(28.dp) }
                val glassActive = LiquidGlassPreference.enabled &&
                    isGlassSupported() &&
                    LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS)
                val lensProgress = rememberWheelLensProgress(
                    isMoving = isPaletteWheelUnlocked || listState.isScrollInProgress
                )
                val itemHeightPx = with(density) { WHEEL_ITEM_HEIGHT.toPx() }
                val unlockedPaletteRimAlpha by animateFloatAsState(
                    targetValue = if (isPaletteWheelUnlocked) 1f else 0f,
                    animationSpec = tween(durationMillis = 180),
                    label = "palette_wheel_unlocked_rim"
                )

                fun snapAndApplyPaletteWheel() {
                    isPaletteWheelUnlocked = false
                    val layout = listState.layoutInfo
                    val visible = layout.visibleItemsInfo
                    val nearestIndex = if (visible.isEmpty()) {
                        centeredIndex
                    } else {
                        val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                        visible.minByOrNull { item ->
                            abs((item.offset + item.size / 2f) - viewportCenter)
                        }?.index ?: centeredIndex
                    }.coerceIn(0, (wheelOptions.size - 1).coerceAtLeast(0))
                    centeredIndex = nearestIndex
                    coroutineScope.launch {
                        listState.animateScrollToItem(nearestIndex)
                    }
                    customHaptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                    wheelOptions.getOrNull(nearestIndex)?.let { selected ->
                        if (selected.id != currentSelectedId) {
                            turnOffActiveLook()
                            currentOnSelect(selected.id)
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = 216.dp, max = 320.dp)
                        .pointerInput(wheelOptions) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    isPaletteWheelUnlocked = true
                                    customHaptics.play(Haptic.ToggleOn, HapticArea.CARDS_AND_GESTURES)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    coroutineScope.launch {
                                        listState.scrollBy(-dragAmount.y)
                                    }
                                },
                                onDragEnd = { snapAndApplyPaletteWheel() },
                                onDragCancel = { snapAndApplyPaletteWheel() }
                            )
                        }
                        .testTag("palette_wheel_container"),
                    contentAlignment = Alignment.Center
                ) {
                    val dynamicVerticalPadding = ((maxHeight - WHEEL_ITEM_HEIGHT) / 2f).coerceAtLeast(0.dp)
                    val scrimHeight = (dynamicVerticalPadding * 0.65f).coerceIn(20.dp, 52.dp)
                    // Layer A — Resting / Settled capsule drawn BEHIND scrolling list (100% razor-sharp at rest).
                    WheelRestingCapsule(
                        shape = lensShape,
                        lensProgress = lensProgress,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        accentRimColor = previewPrimary,
                        glassActive = glassActive,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .height(WHEEL_ITEM_HEIGHT)
                            .then(
                                if (unlockedPaletteRimAlpha > 0.01f) {
                                    Modifier
                                        .shadow(
                                            elevation = (10f * unlockedPaletteRimAlpha).dp,
                                            shape = lensShape,
                                            clip = false,
                                            ambientColor = previewPrimary.copy(alpha = 0.35f * unlockedPaletteRimAlpha),
                                            spotColor = previewPrimary.copy(alpha = 0.45f * unlockedPaletteRimAlpha)
                                        )
                                        .border(
                                            width = 1.75.dp,
                                            color = previewPrimary.copy(alpha = unlockedPaletteRimAlpha),
                                            shape = lensShape
                                        )
                                } else {
                                    Modifier
                                }
                            )
                    )

                    // Scrolling vertical drum recorded transparently into sibling wheelListBackdrop (never cyclic).
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .vendoredLayerBackdrop(wheelListBackdrop)
                    ) {
                        LazyColumn(
                            state = listState,
                            flingBehavior = flingBehavior,
                            userScrollEnabled = false,
                            contentPadding = PaddingValues(vertical = dynamicVerticalPadding),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("palette_wheel_list")
                        ) {
                            itemsIndexed(
                                items = wheelOptions,
                                key = { _, opt -> opt.id ?: "phone_dynamic" },
                                contentType = { _, _ -> "palette_wheel_option" }
                            ) { index, option ->
                                val isCentered by remember(index) {
                                    derivedStateOf { centeredIndex == index }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(WHEEL_ITEM_HEIGHT)
                                        .padding(horizontal = 20.dp, vertical = 4.dp)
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
                                        .clip(appMediumShape())
                                        .testTag("palette_wheel_item_${option.id ?: "phone_dynamic"}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            if (option.palette == null) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = if (isCentered) dynPrimary else secondaryTextColor,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            Text(
                                                text = option.title,
                                                fontSize = 15.5.sp,
                                                lineHeight = 19.sp,
                                                fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isCentered) primaryTextColor else secondaryTextColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = option.subtitle,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            letterSpacing = (-0.1).sp,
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
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        dotColors.forEach { dotColor ->
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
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
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Soft top & bottom fade scrims into matte page background (skipped over custom wallpaper)
                    if (!wpActive) {
                        val topFadeScrim = remember(flatBgColor) {
                            Brush.verticalGradient(colors = listOf(flatBgColor, Color.Transparent))
                        }
                        val bottomFadeScrim = remember(flatBgColor) {
                            Brush.verticalGradient(colors = listOf(Color.Transparent, flatBgColor))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(scrimHeight)
                                .align(Alignment.TopCenter)
                                .background(topFadeScrim)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(scrimHeight)
                                .align(Alignment.BottomCenter)
                                .background(bottomFadeScrim)
                        )
                    }

                    // Layer B — Active Optical Liquid Glass lens (pure refraction, zero blur, only while moving).
                    WheelActiveOpticalLens(
                        wheelListBackdrop = wheelListBackdrop,
                        backdropBaseColor = flatBgColor,
                        shape = lensShape,
                        lensProgress = lensProgress,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        glassActive = glassActive,
                        refractionHeightDp = 14.dp,
                        refractionAmountDp = 22.dp,
                        accentBorderColor = previewPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .height(WHEEL_ITEM_HEIGHT)
                    )
                }

                Text(
                    text = "Centered palette applies live across the entire app",
                    fontSize = 12.sp,
                    color = secondaryTextColor
                )
            }
            }
        }

        // iOS 27 lineless floating compact top bar
        IosCompactFloatingTopBar(
            title = "Color Palettes",
            isCollapsed = false,
            onBack = onBack,
            hazeState = headerHazeState,
            backdrop = headerBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "color_palettes_back_button",
            modifier = Modifier.align(Alignment.TopCenter)
        )

        if (showCustomAccentPicker) {
            GlassColorPickerDialog(
                title = "Custom Accent",
                initialColor = if (customAccentArgb != 0) Color(customAccentArgb) else previewPrimary,
                defaultColor = com.example.ui.theme.AgriRedPrimary,
                isDark = isDark || isAmoled,
                accentColor = previewPrimary,
                onDismiss = { showCustomAccentPicker = false },
                onDone = { selectedColor, isResetToDefault ->
                    if (isResetToDefault) {
                        DisplayPreferences.setCustomAccentArgb(context, 0)
                    } else {
                        val argb = selectedColor.toArgb()
                        DisplayPreferences.setCustomAccentArgb(context, argb)
                        if (argb != 0) {
                            turnOffActiveLook()
                        }
                    }
                }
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
            .clip(appInputShape())
            .background(color.copy(alpha = if (isDark) 0.22f else 0.14f))
            .border(0.75.dp, color.copy(alpha = 0.35f), appInputShape())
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
