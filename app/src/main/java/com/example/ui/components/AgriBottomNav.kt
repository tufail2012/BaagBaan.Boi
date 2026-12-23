package com.example.ui.components

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.components.backdrop.Backdrop as NavBackdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.NavIndicatorStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlin.math.roundToInt

data class AgriNavItem(
    val title: String,
    val serviceCategory: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val testTag: String
)

// Same numbers as the reference design (FloatingBottomBar / GlassNavBar / FloatingTabBar defaults).
private val PILL_INSET = 6.dp
private val TAB_VERTICAL_PADDING = 9.dp
private val TAB_ICON_LABEL_GAP = 2.dp
private val TAB_SPACING = 0.dp
private val BAR_GUTTER = 16.dp
private val GESTURE_BAR_FLOOR = 15.dp

private val navBarInsets: WindowInsets
    @Composable get() = WindowInsets.navigationBars.union(WindowInsets(bottom = GESTURE_BAR_FLOOR))

/**
 * Floating pill bottom navigation bar - a 1:1 port of the reference app's expanded
 * liquid-glass tab bar (GlassNavBar + FloatingTabBar's ExpandedTabs).
 *
 * Glass: [glassBackdrop] must be a vendored LayerBackdrop recorded from the
 * page (see AgriCropMainScreen). When it is null or glass is unsupported the
 * bar falls back to the Haze material with a flat selection pill.
 *
 * Pill: rests flat under the tabs; while lifted/travelling it is a clear lens
 * ([GlassSelectionPill]) refracting the page, the bar glass and the tab row.
 * Motion physics live in [GlassPillMotion]. A page swipe on [pagerState] feeds
 * the same physics as a direct drag on the bar.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun AgriBottomNav(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    pagerState: PagerState? = null,
    glassBackdrop: NavBackdrop? = null
) {
    val navItems = remember {
        listOf(
            AgriNavItem("Local", "Local Plants", AgriNavIcons.LocalPlantsOutlined, AgriNavIcons.LocalPlantsFilled, "nav_local"),
            AgriNavItem("Imported", "Imported", AgriNavIcons.ImportedPlantsOutlined, AgriNavIcons.ImportedPlantsFilled, "nav_imported"),
            AgriNavItem("Rootstock", "Rootstocks", AgriNavIcons.RootstocksOutlined, AgriNavIcons.RootstocksFilled, "nav_rootstocks"),
            AgriNavItem("Site Visit", "Site Visit", AgriNavIcons.SiteVisitOutlined, AgriNavIcons.SiteVisitFilled, "nav_site_visit"),
            AgriNavItem("Pruning", "Pruning", AgriNavIcons.PruningOutlined, AgriNavIcons.PruningFilled, "nav_pruning"),
            AgriNavItem("Garden", "Garden Planning", AgriNavIcons.GardenPlanningOutlined, AgriNavIcons.GardenPlanningFilled, "nav_garden_planning")
        )
    }

    val haptics = rememberHaptics()
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val context = LocalContext.current
    val reduceMotion = remember(context) { IosMotion.isReducedMotion(context) }
    val skipMotion = reduceMotion || !DisplayPreferences.animationsEnabled
    val glassSpec: AnimationSpec<Float> = if (skipMotion) snap() else NavGlassSpring
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val selectedIndex = remember(selectedCategory) {
        val idx = navItems.indexOfFirst { item ->
            selectedCategory.equals(item.serviceCategory, ignoreCase = true) ||
                    (selectedCategory.equals("Local", ignoreCase = true) && item.serviceCategory.equals("Local Plants", ignoreCase = true)) ||
                    (selectedCategory.equals("Garden", ignoreCase = true) && item.serviceCategory.equals("Garden Planning", ignoreCase = true))
        }
        if (idx >= 0) idx else 0
    }
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)

    val pillShape = remember { RoundedCornerShape(percent = 50) }
    val tabShape = remember { RoundedCornerShape(percent = 100) }
    val container = MaterialTheme.colorScheme.surface
    val n = navItems.size

    val isMaterialLook = com.example.ui.theme.MaterialLookPreference.enabled
    val navGlassAreaOn = com.example.ui.theme.LiquidGlassPreference.enabled &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.NAV_AND_HEADER
        )
    val isPureFlat = !isMaterialLook && !navGlassAreaOn
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val config = LocalLiquidGlassConfig.current
    val navGlassEnabled = config.navBarGlassEnabled &&
        com.example.ui.theme.LiquidGlassScopePreferences.navAndHeaderEnabled &&
        !isMaterialLook &&
        !isPureFlat
    val showLabels = DisplayPreferences.navShowLabels
    val indicatorStyle = DisplayPreferences.navIndicatorStyle
    val resolvedAccent = accentColor ?: MaterialTheme.colorScheme.primary
    val useFlatColors = isMaterialLook || isPureFlat || !navGlassEnabled
    val contentColor = if (useFlatColors) MaterialTheme.colorScheme.onSurface else glassContentColor()
    val pillActiveAccent = adaptiveGlassPillAccent(
        accent = resolvedAccent,
        isDarkOrAmoled = isDark || isAmoled
    )
    val selectedTabColor = if (indicatorStyle != NavIndicatorStyle.PILL) {
        resolvedAccent
    } else {
        pillActiveAccent
    }
    val selectedLabelColor = if (indicatorStyle != NavIndicatorStyle.PILL) {
        resolvedAccent
    } else {
        pillActiveAccent
    }
    val fontVisibility = com.example.ui.theme.LocalFontVisibilityLevel.current
    val unselectedColor = if (isDark || isAmoled) {
        Color.White.copy(alpha = com.example.ui.theme.boostMutedAlpha(0.65f, fontVisibility))
    } else {
        Color(0xFF0F172A).copy(alpha = com.example.ui.theme.boostMutedAlpha(0.58f, fontVisibility))
    }
    val indicatorColor = resolvedAccent

    val useGlass = navGlassEnabled && glassBackdrop != null && isGlassSupported()

    // --- Pill geometry (reference ExpandedTabs) -------------------------------------
    val motion = remember { GlassPillMotion(coroutineScope, selectedIndex) }
    motion.reduceMotion = skipMotion
    val navAnimSpeed = com.example.ui.theme.DisplayPreferences.animationSpeed.coerceIn(
        com.example.ui.theme.DisplayPreferences.MIN_ANIMATION_SPEED,
        com.example.ui.theme.DisplayPreferences.MAX_ANIMATION_SPEED
    )
    motion.stiffnessScale = (
        com.example.ui.theme.DisplayPreferences.motionStyle.stiffnessMultiplier * navAnimSpeed * navAnimSpeed
    ).coerceAtLeast(0.4f)
    val barGlass = rememberLayerBackdrop()
    val tabRow = rememberLayerBackdrop()

    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var lastHapticTab by remember { mutableIntStateOf(selectedIndex) }

    val tabSpacingPx = with(density) { TAB_SPACING.toPx() }
    val tabWidthPx = if (rowSize.width > 0) (rowSize.width - tabSpacingPx * (n - 1)) / n else 0f
    val tabStepPx = if (rowSize.width > 0) (rowSize.width + tabSpacingPx) / n else 0f
    motion.stepDp = tabStepPx / density.density

    val padPx = with(density) { PILL_INSET.toPx() }
    val rowHeightPx = rowSize.height.toFloat()
    val restSize = Size(tabWidthPx, rowHeightPx)
    val liftedHeightPx = rowHeightPx + padPx * 2 + with(density) { PILL_GROW_HEIGHT.toPx() }
    val liftedSize = if (rowHeightPx > 0f) {
        Size(liftedHeightPx * tabWidthPx / rowHeightPx, liftedHeightPx)
    } else {
        restSize
    }
    // Subtle 1.07x scale boost for the adaptive resting pill while travelling in non-lens modes.
    val flatLiftedSize = Size(restSize.width * 1.07f, restSize.height * 1.07f)
    val pillCenterInRow: (Float) -> Offset = { position ->
        val x = position * tabStepPx + tabWidthPx / 2f
        Offset(if (isRtl) rowSize.width - x else x, rowHeightPx / 2f)
    }
    val showPill = tabWidthPx > 0f

    // External selection (tap on a tab, or deep-link) that isn't already where
    // the pill's drag/travel has it - lift and travel there.
    LaunchedEffect(selectedIndex) {
        if (!motion.isFlat && motion.index == selectedIndex) return@LaunchedEffect
        motion.animateTo(selectedIndex)
        lastHapticTab = selectedIndex
    }

    // A manual finger swipe on the pager drives the exact same physics as a direct
    // pill drag. Programmatic animateScrollToPage() from tapping a tab MUST NOT
    // call startDrag(), otherwise it cancels the tap's liquid droplet lift/stretch.
    if (pagerState != null) {
        val isPagerDragged by pagerState.interactionSource.collectIsDraggedAsState()
        val currentIsPagerDragged by rememberUpdatedState(isPagerDragged)
        LaunchedEffect(pagerState) {
            var swiping = false
            snapshotFlow {
                PagerDragSnapshot(
                    scrolling = pagerState.isScrollInProgress,
                    page = pagerState.currentPage,
                    offsetFraction = pagerState.currentPageOffsetFraction,
                    dragged = currentIsPagerDragged
                )
            }.collect { snap ->
                val nowSwiping = snap.scrolling && snap.offsetFraction != 0f
                if (nowSwiping && !swiping && snap.dragged) {
                    swiping = true
                    motion.startDrag()
                }
                if (swiping && nowSwiping) {
                    motion.dragTo((snap.page + snap.offsetFraction).coerceIn(0f, (n - 1).toFloat()))
                } else if (swiping) {
                    swiping = false
                    motion.release(snap.page.coerceIn(0, n - 1))
                }
            }
        }
    }

    // Unclipped outer box: the lifted pill stands past the bar's edges, so it is
    // drawn here, over the bar, rather than inside the bar's clip.
    Box(
        modifier = modifier
            .windowInsetsPadding(navBarInsets)
            .padding(horizontal = BAR_GUTTER)
            .padding(bottom = 2.dp)
            .fillMaxWidth()
    ) {
        // The bar's glass is exported for the lens to refract.
        CompositionLocalProvider(LocalNavGlassExport provides barGlass) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        if (!skipMotion) {
                            val m = motion.material
                            scaleX = 1f + 0.018f * m
                            scaleY = 1f + 0.024f * m
                        }
                    }
                    .clip(pillShape)
                    .then(
                        if (isMaterialLook) {
                            val supportsBlur = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
                            val navBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = if (isDark) 0.35f else 0.45f
                            )
                            if (supportsBlur) {
                                Modifier
                                    .hazeEffect(
                                        state = hazeState,
                                        style = HazeStyle(
                                            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                                alpha = if (isDark) 0.68f else 0.76f
                                            ),
                                            blurRadius = 20.dp,
                                            tints = listOf(
                                                HazeTint(
                                                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                                        alpha = if (isDark) 0.58f else 0.65f
                                                    )
                                                )
                                            ),
                                            noiseFactor = 0.02f
                                        )
                                    )
                                    .border(0.75.dp, navBorderColor, pillShape)
                            } else {
                                Modifier
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                            alpha = if (isDark) 0.72f else 0.78f
                                        ),
                                        pillShape
                                    )
                                    .border(0.75.dp, navBorderColor, pillShape)
                            }
                        } else if (isPureFlat) {
                            val flatNavBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
                            val flatNavBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            Modifier
                                .background(flatNavBg, pillShape)
                                .border(0.75.dp, flatNavBorder, pillShape)
                        } else if (!navGlassEnabled) {
                            val flatNavBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
                            val flatNavBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            Modifier
                                .background(flatNavBg, pillShape)
                                .border(0.75.dp, flatNavBorder, pillShape)
                        } else if (useGlass && glassBackdrop != null) {
                            Modifier.navLiquidGlass(shape = pillShape, backdrop = glassBackdrop)
                        } else {
                            Modifier
                                .hazeEffect(state = hazeState, style = HazeMaterials.regular(container))
                                .border(0.5.dp, Color.White.copy(alpha = 0.10f), pillShape)
                        }
                    )
                    .padding(PILL_INSET)
            ) {
                if (indicatorStyle == NavIndicatorStyle.PILL && showPill && (!useGlass || motion.isFlat)) {
                    FlatSelectionPill(
                        color = resolvedAccent,
                        modifier = Modifier
                            .matchParentSize()
                            .pillPlacement(
                                center = { pillCenterInRow(motion.position) },
                                size = { motion.liveSize(restSize, flatLiftedSize) },
                            ),
                    )
                }

                NavTabRow(
                    selectedIndex = selectedIndex,
                    navItems = navItems,
                    useGlass = useGlass,
                    tabRow = tabRow,
                    tabShape = tabShape,
                    selectedColor = selectedTabColor,
                    selectedLabelColor = selectedLabelColor,
                    unselectedColor = unselectedColor,
                    showLabels = showLabels,
                    indicatorStyle = indicatorStyle,
                    dotColor = resolvedAccent,
                    glassSpec = glassSpec,
                    onRowSize = { rowSize = it },
                    dragModifier = Modifier.pointerInput(n, tabStepPx, currentSelectedIndex, isRtl) {
                        if (tabStepPx <= 0f) return@pointerInput

                        // In tab order, whichever way the row runs.
                        val direction = if (isRtl) -1f else 1f
                        var totalDrag = 0f
                        detectHorizontalDragGestures(
                            onDragStart = {
                                totalDrag = 0f
                                motion.startDrag()
                            },
                            onDragCancel = { motion.release(currentSelectedIndex) },
                            onDragEnd = {
                                val ratio = totalDrag / tabStepPx
                                val shift = when {
                                    ratio > 0.35f -> maxOf(1, ratio.roundToInt())
                                    ratio < -0.35f -> minOf(-1, ratio.roundToInt())
                                    else -> 0
                                }
                                val newIndex = (currentSelectedIndex + shift).coerceIn(0, n - 1)
                                motion.release(newIndex)
                                if (newIndex != currentSelectedIndex) {
                                    onCategorySelected(navItems[newIndex].serviceCategory)
                                }
                            },
                            onHorizontalDrag = { _, delta ->
                                totalDrag += delta * direction
                                val dragOffset = when {
                                    totalDrag > 0 && currentSelectedIndex == n - 1 -> totalDrag * 0.25f
                                    totalDrag < 0 && currentSelectedIndex == 0 -> totalDrag * 0.25f
                                    else -> totalDrag
                                }
                                motion.dragTo(currentSelectedIndex + dragOffset / tabStepPx)

                                val approximateTab = (currentSelectedIndex + dragOffset / tabStepPx)
                                    .coerceIn(0f, (n - 1).toFloat())
                                    .roundToInt()
                                if (approximateTab != lastHapticTab) {
                                    haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                    lastHapticTab = approximateTab
                                }
                            }
                        )
                    },
                    onTabClick = { index, item ->
                        motion.animateTo(index)
                        if (index != currentSelectedIndex) {
                            lastHapticTab = index
                            haptics.play(Haptic.Select, HapticArea.NAV_AND_PILLS)
                        }
                        onCategorySelected(item.serviceCategory)
                    }
                )
            }
        }

        if (indicatorStyle == NavIndicatorStyle.PILL && useGlass && glassBackdrop != null && showPill && !motion.isFlat) {
            GlassSelectionPill(
                motion = motion,
                fillColor = indicatorColor,
                page = glassBackdrop,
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

private data class PagerDragSnapshot(
    val scrolling: Boolean,
    val page: Int,
    val offsetFraction: Float,
    val dragged: Boolean,
)

/** The tab row: equal-weight tabs, recorded into [tabRow] so the lens can refract it. */
@Composable
private fun NavTabRow(
    selectedIndex: Int,
    navItems: List<AgriNavItem>,
    useGlass: Boolean,
    tabRow: com.example.ui.components.backdrop.backdrops.LayerBackdrop,
    tabShape: androidx.compose.ui.graphics.Shape,
    selectedColor: Color,
    selectedLabelColor: Color = selectedColor,
    unselectedColor: Color,
    showLabels: Boolean,
    indicatorStyle: NavIndicatorStyle,
    dotColor: Color,
    glassSpec: AnimationSpec<Float>,
    onRowSize: (IntSize) -> Unit,
    dragModifier: Modifier,
    onTabClick: (Int, AgriNavItem) -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = Arrangement.spacedBy(TAB_SPACING),
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged(onRowSize)
            .then(if (useGlass) Modifier.layerBackdrop(tabRow) else Modifier)
            .then(dragModifier)
    ) {
        navItems.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            val iconTint = if (isSelected) selectedColor else unselectedColor
            val labelTint = if (isSelected) selectedLabelColor else unselectedColor
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.05f else 1f,
                animationSpec = glassSpec,
                label = "glassTabScale"
            )
            val popScale = rememberSelectionBounce(isSelected)
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .testTag(item.testTag)
                    .clip(tabShape)
                    .clickable(
                        onClick = { onTabClick(index, item) },
                        indication = LocalIndication.current,
                        interactionSource = remember { MutableInteractionSource() }
                    )
                    .padding(vertical = TAB_VERTICAL_PADDING)
            ) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        val combinedScale = if (isSelected) iconScale * popScale.value else 1f
                        scaleX = combinedScale
                        scaleY = combinedScale
                    }
                ) {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.icon,
                        contentDescription = item.title,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
                if (showLabels) {
                    val navVis = com.example.ui.theme.LocalFontVisibilityLevel.current
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = com.example.ui.theme.boostTextWeight(
                                if (isSelected) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Medium,
                                navVis
                            ),
                            letterSpacing = (-0.2).sp
                        ),
                        color = labelTint,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = TAB_ICON_LABEL_GAP, start = 1.dp, end = 1.dp)
                    )
                }
                if (indicatorStyle == NavIndicatorStyle.DOT) {
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) dotColor else Color.Transparent)
                    )
                }
            }
        }
    }
}
