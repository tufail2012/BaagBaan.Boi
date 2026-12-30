package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.IosMotion
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.DisplayPreferences
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.NavIndicatorStyle
import com.example.ui.theme.getContrastingOnColor
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

data class AgriNavItem(
    val title: String,
    val serviceCategory: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val testTag: String
)

// Same numbers as the reference design (FloatingBottomBar / GlassNavBar / FloatingTabBar defaults).
private val PILL_INSET = 6.dp
private val TAB_VERTICAL_PADDING = 7.dp
private val TAB_ICON_LABEL_GAP = 2.dp
private val TAB_SPACING = 0.dp
private val BAR_GUTTER = 12.dp
private val GESTURE_BAR_FLOOR = 15.dp
private const val TAB_MAGNIFY_SCALE = 1.15f
private const val PLATTER_BREATHE_SCALE = 1.018f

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
    glassBackdrop: Backdrop? = null
) {
    val navItems = remember {
        listOf(
            AgriNavItem("Local", "Local Plants", AgriNavIcons.LocalPlantsOutlined, AgriNavIcons.LocalPlantsFilled, "nav_local"),
            AgriNavItem("Imported", "Imported", AgriNavIcons.ImportedPlantsOutlined, AgriNavIcons.ImportedPlantsFilled, "nav_imported"),
            AgriNavItem("Rootstock", "Rootstocks", AgriNavIcons.RootstocksOutlined, AgriNavIcons.RootstocksFilled, "nav_rootstocks"),
            AgriNavItem("Visits", "Site Visit", AgriNavIcons.SiteVisitOutlined, AgriNavIcons.SiteVisitFilled, "nav_site_visit"),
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
    val showLabels = true
    val indicatorStyle = DisplayPreferences.navIndicatorStyle
    val resolvedAccent = accentColor ?: MaterialTheme.colorScheme.primary
    val useGlass = navGlassEnabled && glassBackdrop != null && isGlassSupported()
    val selectedTabColor = resolvedAccent
    val selectedLabelColor = resolvedAccent
    val unselectedColor = if (isDark || isAmoled) Color.White else Color.Black
    val indicatorColor = resolvedAccent

    val navAnimSpeed = com.example.ui.theme.DisplayPreferences.animationSpeed.coerceIn(
        com.example.ui.theme.DisplayPreferences.MIN_ANIMATION_SPEED,
        com.example.ui.theme.DisplayPreferences.MAX_ANIMATION_SPEED
    )
    val stiffnessScale = (
        com.example.ui.theme.DisplayPreferences.motionStyle.stiffnessMultiplier * navAnimSpeed * navAnimSpeed
    ).coerceAtLeast(0.4f)

    val containerModifier = rememberNavBarContainerModifier(
        pillShape = pillShape,
        isMaterialLook = isMaterialLook,
        isPureFlat = isPureFlat,
        navGlassEnabled = navGlassEnabled,
        useGlass = useGlass,
        isDark = isDark,
        isAmoled = isAmoled,
        containerColor = container,
        hazeState = hazeState,
        glassBackdrop = glassBackdrop
    )

    // --- Pill geometry (reference ExpandedTabs — Classic Pill untouched) ------------
    val motion = remember { GlassPillMotion(coroutineScope, selectedIndex) }
    motion.reduceMotion = skipMotion
    motion.stiffnessScale = stiffnessScale
    val barGlass = rememberLayerBackdrop()
    val tabRow = rememberLayerBackdrop()

    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var lastHapticTab by remember { mutableIntStateOf(selectedIndex) }
    var isNavPressed by remember { mutableStateOf(false) }
    var isNavDragging by remember { mutableStateOf(false) }
    val isLensActive = (isNavPressed || isNavDragging) && !skipMotion && !isPureFlat
    val lensProgress = remember { Animatable(0f) }
    val pressGlowProgress = remember { Animatable(0f) }
    LaunchedEffect(isLensActive, skipMotion) {
        if (skipMotion || isPureFlat) {
            lensProgress.snapTo(0f)
            pressGlowProgress.snapTo(0f)
        } else {
            launch {
                lensProgress.animateTo(
                    targetValue = if (isLensActive) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f, visibilityThreshold = 0.001f)
                )
            }
            launch {
                pressGlowProgress.animateTo(
                    targetValue = if (isLensActive) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 360f, visibilityThreshold = 0.001f)
                )
            }
        }
    }
    val hoveredTabIndex by remember(selectedIndex, n) {
        derivedStateOf {
            if (isNavPressed || isNavDragging) {
                motion.position.coerceIn(0f, (n - 1).toFloat()).roundToInt()
            } else {
                selectedIndex
            }
        }
    }
    val panelOffsetAnim = remember { Animatable(0f) }
    val interactiveHighlight = remember(coroutineScope) { LiquidInteractiveHighlight(coroutineScope) }
    val panelOffsetPx by remember(density) {
        derivedStateOf {
            val fraction = (panelOffsetAnim.value / rowSize.width.coerceAtLeast(1).toFloat()).coerceIn(-1f, 1f)
            with(density) { 4.dp.toPx() * sign(fraction) * EaseOut.transform(abs(fraction)) }
        }
    }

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
            .graphicsLayer {
                translationX = panelOffsetPx
                val breathe = if (skipMotion || isPureFlat) 1f else 1f + (PLATTER_BREATHE_SCALE - 1f) * lensProgress.value
                scaleX = breathe
                scaleY = breathe
            }
    ) {
        // The bar's glass is exported for the lens to refract.
        CompositionLocalProvider(LocalNavGlassExport provides barGlass) {
            Box(
                modifier = containerModifier
                    .opticalGlassElasticPull(enabled = useGlass)
                    .drawWithContent {
                        drawContent()
                        val glowP = pressGlowProgress.value
                        if (useGlass && glowP > 0.005f && size.width > 0f && size.height > 0f) {
                            val pillX = (pillCenterInRow(motion.position).x + padPx).coerceIn(0f, size.width)
                            val center = Offset(pillX, size.height * 0.5f)
                            val radius = size.height * 1.35f
                            val isDarkOrAmoled = isDark || isAmoled
                            val peakAlpha = (if (isDarkOrAmoled) 0.25f else 0.18f) * glowP
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = peakAlpha),
                                        Color.White.copy(alpha = peakAlpha * 0.35f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = radius
                                ),
                                radius = radius,
                                center = center,
                                blendMode = if (isDarkOrAmoled) BlendMode.Screen else BlendMode.SrcOver
                            )
                        }
                    }
                    .padding(PILL_INSET)
            ) {
                if (indicatorStyle == NavIndicatorStyle.PILL && showPill && (!useGlass || motion.isFlat)) {
                    FlatSelectionPill(
                        color = resolvedAccent,
                        isGlassMode = useGlass,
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
                    hoveredIndex = hoveredTabIndex,
                    lensPosition = { motion.position },
                    lensProgress = { lensProgress.value },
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
                    dragModifier = Modifier
                        .pointerInput(motion) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                isNavPressed = true
                                motion.beginPress()
                                waitForUpOrCancellation(pass = PointerEventPass.Initial)
                                isNavPressed = false
                                motion.endPress()
                            }
                        }
                        .pointerInput(n, tabStepPx, currentSelectedIndex, isRtl) {
                            if (tabStepPx <= 0f) return@pointerInput

                            // In tab order, whichever way the row runs.
                            val direction = if (isRtl) -1f else 1f
                            var totalDrag = 0f
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    totalDrag = 0f
                                    isNavDragging = true
                                    coroutineScope.launch { panelOffsetAnim.snapTo(0f) }
                                    motion.startDrag()
                                },
                                onDragCancel = {
                                    isNavDragging = false
                                    coroutineScope.launch {
                                        panelOffsetAnim.animateTo(0f, spring(dampingRatio = 1f, stiffness = 300f))
                                    }
                                    motion.release(currentSelectedIndex)
                                },
                                onDragEnd = {
                                    isNavDragging = false
                                    coroutineScope.launch {
                                        panelOffsetAnim.animateTo(0f, spring(dampingRatio = 1f, stiffness = 300f))
                                    }
                                    val ratio = totalDrag / tabStepPx
                                    val shift = if (abs(ratio) > 0.30f) {
                                        ratio.roundToInt()
                                    } else {
                                        0
                                    }
                                    val newIndex = (currentSelectedIndex + shift).coerceIn(0, n - 1)
                                    motion.release(newIndex)
                                    if (newIndex != currentSelectedIndex) {
                                        onCategorySelected(navItems[newIndex].serviceCategory)
                                    }
                                },
                                onHorizontalDrag = { _, delta ->
                                    totalDrag += delta * direction
                                    coroutineScope.launch { panelOffsetAnim.snapTo(panelOffsetAnim.value + delta) }
                                    val dragOffset = when {
                                        totalDrag > 0 && currentSelectedIndex == n - 1 -> totalDrag * 0.25f
                                        totalDrag < 0 && currentSelectedIndex == 0 -> totalDrag * 0.25f
                                        else -> totalDrag
                                    }
                                    val livePos = (currentSelectedIndex + dragOffset / tabStepPx)
                                        .coerceIn(-0.22f, (n - 1) + 0.22f)
                                    motion.dragTo(livePos)

                                    val approximateTab = livePos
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

/**
 * Shared 3-mode outer floating bar container surface (Material 3 Soft Blur, Pure Flat / AMOLED,
 * Real Liquid Glass via navLiquidGlass, and HazeMaterials fallback). Kept 100% identical to the
 * original Classic Floating Pill surface tokens and alphas so all 3 nav bar styles match seamlessly.
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun rememberNavBarContainerModifier(
    pillShape: RoundedCornerShape,
    isMaterialLook: Boolean,
    isPureFlat: Boolean,
    navGlassEnabled: Boolean,
    useGlass: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    containerColor: Color,
    hazeState: HazeState,
    glassBackdrop: Backdrop?
): Modifier = Modifier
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
            Modifier.navLiquidGlass(
                shape = pillShape,
                backdrop = glassBackdrop,
                maxSurfaceOpacity = 0.40f
            )
        } else {
            val flatNavBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
            val flatNavBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            Modifier
                .background(flatNavBg, pillShape)
                .border(0.75.dp, flatNavBorder, pillShape)
        }
    )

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
    hoveredIndex: Int = selectedIndex,
    lensPosition: () -> Float = { selectedIndex.toFloat() },
    lensProgress: () -> Float = { 0f },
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
            val isHovered = index == hoveredIndex
            val iconTint = if (isHovered) selectedColor else unselectedColor
            val labelTint = if (isHovered) selectedLabelColor else unselectedColor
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
                    .graphicsLayer {
                        val p = lensProgress().coerceIn(0f, 1f)
                        val dist = abs(lensPosition() - index.toFloat())
                        val hoverFactor = (1f - dist).coerceIn(0f, 1f)
                        val magScale = 1f + (TAB_MAGNIFY_SCALE - 1f) * p * hoverFactor
                        scaleX = magScale
                        scaleY = magScale
                    }
            ) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        val p = lensProgress().coerceIn(0f, 1f)
                        val baseScale = if (isSelected) iconScale * popScale.value else 1f
                        val settledScale = baseScale + (1f - baseScale) * p
                        scaleX = settledScale
                        scaleY = settledScale
                    }
                ) {
                    Icon(
                        imageVector = if (isHovered) item.selectedIcon else item.icon,
                        contentDescription = item.title,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (showLabels) {
                    val navVis = com.example.ui.theme.LocalFontVisibilityLevel.current
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = com.example.ui.theme.boostTextWeight(
                                if (isHovered) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Medium,
                                navVis
                            ),
                            letterSpacing = (-0.2).sp
                        ),
                        color = labelTint,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = TAB_ICON_LABEL_GAP, start = 2.dp, end = 2.dp)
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


