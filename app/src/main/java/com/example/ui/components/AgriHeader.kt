package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.rotate
import androidx.compose.runtime.collectAsState
import com.example.data.FirestoreSyncManager
import com.example.data.SyncState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.example.ui.AppThemeMode

import androidx.compose.animation.animateColorAsState
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.theme.FontVisibilityLevel
import com.example.ui.theme.GlassStyle
import com.example.ui.theme.HeaderStyle
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.LocalLiquidGlassConfig
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.boostTextWeight
import com.example.ui.theme.getSectionAccentColor
import com.example.ui.theme.legibilityTextShadow
import com.wexpa.liquidglass.GlassEffectContainer
import com.wexpa.liquidglass.glassEffectID
import com.wexpa.liquidglass.rememberGlassNamespace
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import androidx.compose.foundation.shape.CornerBasedShape

private const val HEADER_GLOBAL_SEARCH_GLASS_ID = "header_global_search"

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AgriHeader(
    title: String,
    themeMode: AppThemeMode,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    accentColor: Color? = null,
    selectedColorHex: String = "#D32F2F",
    onSelectColorHex: (String) -> Unit = {},
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    isSearchActive: Boolean = false,
    onSearchActiveChange: (Boolean) -> Unit = {},
    onToggleSearch: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToBookings: () -> Unit = {},
    onNavigateToBackupRestore: () -> Unit = {},
    onNavigateToContactDirectory: () -> Unit = {},
    onNavigateToPaymentReminders: () -> Unit = {},
    onNavigateToSeasonalReminders: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToPayFlow: () -> Unit = {},
    onNavigateToInventory: () -> Unit = {},
    onOpenRecycleBin: () -> Unit = {},
    onOpenThemeDialog: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToGardenPlanning: () -> Unit = {},
    onNavigateToSettings: (() -> Unit)? = null,
    onNavigateToBusinessInfo: () -> Unit = {},
    onNavigateToMessageTemplates: () -> Unit = {},
    unreadNotificationCount: Int = 0,
    onOpenNotifications: () -> Unit = {},
    currentUserEmail: String? = null,
    currentUserPhotoUrl: String? = null,
    onLogout: () -> Unit = {},
    onManualSync: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    hazeState: HazeState,
    isScrolling: Boolean = false,
    scrollOffset: Float = 0f,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = com.example.ui.haptics.rememberHaptics()
    val authUser = remember(currentUserEmail) { com.example.util.SafeFirebase.getAuth(context)?.currentUser }
    val effectivePhotoUrl = currentUserPhotoUrl ?: authUser?.photoUrl?.toString()

    var menuExpanded by remember { mutableStateOf(false) }
    var showSyncDetailsDialog by remember { mutableStateOf(false) }

    val syncState by FirestoreSyncManager.syncState.collectAsState()
    val lastSyncedTime by FirestoreSyncManager.lastSyncedTime.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "SyncRotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Rotation"
    )

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val fontVisibility = LocalFontVisibilityLevel.current
    val focusRequester = remember { FocusRequester() }

    val materialHeaderPrimary = MaterialTheme.colorScheme.primary
    val sectionAccent = if (com.example.ui.theme.DisplayPreferences.sectionAccentEnabled) {
        accentColor ?: materialHeaderPrimary
    } else {
        materialHeaderPrimary
    }
    val animatedAccentColor by animateColorAsState(
        targetValue = sectionAccent,
        animationSpec = tween(durationMillis = 280),
        label = "HeaderAccentColor"
    )

    val isAttendanceScreen = title.equals("Worker Attendance", ignoreCase = true) || title.equals("Attendance", ignoreCase = true)
    val activeSearchMode = (isSearchActive || searchQuery.isNotEmpty()) && !isAttendanceScreen
    val headerStyle = com.example.ui.theme.DisplayPreferences.headerStyle

    LaunchedEffect(isSearchActive) {
        if (isSearchActive && !isAttendanceScreen) {
            try {
                focusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    val headerShape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .fillMaxWidth()
    ) {
        TopHeaderScrollScrim(
            isScrolling = isScrolling,
            hazeState = hazeState,
            scrollOffset = scrollOffset,
            scrollOffsetProvider = { scrollOffset }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    horizontal = 16.dp,
                    vertical = 6.dp
                )
        ) {
        val headerContext = LocalContext.current
        val isHeaderLiquidGlass = LiquidGlassPreference.enabled &&
            !MaterialLookPreference.enabled &&
            LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) &&
            isGlassSupported()
        val headerAdaptiveGlassForeground = isHeaderLiquidGlass &&
            com.example.ui.theme.LocalLiquidGlassConfig.current.adaptiveContrast
        val headerGlassNamespace = rememberGlassNamespace()
        val animateHeaderSearch = com.example.ui.theme.DisplayPreferences.animationsEnabled &&
            !com.example.ui.animation.IosMotion.isReducedMotion(headerContext)
        val searchBoundsTransform = { _: Rect, _: Rect ->
            if (animateHeaderSearch) {
                spring<Rect>(dampingRatio = 0.85f, stiffness = 420f)
            } else {
                snap<Rect>()
            }
        }
        val headerContent: @Composable () -> Unit = {
        SharedTransitionLayout {
            AnimatedContent(
                targetState = activeSearchMode,
                transitionSpec = {
                    when {
                        !animateHeaderSearch -> {
                            EnterTransition.None togetherWith ExitTransition.None
                        }
                        isHeaderLiquidGlass -> {
                            // Never wrap glassEffect in an ancestor alpha fade; morph via scale/bounds instead.
                            val speedFactor = com.example.ui.theme.DisplayPreferences.animationSpeed.coerceIn(0.5f, 2f)
                            val dur = (220f / speedFactor).toInt().coerceIn(90, 360)
                            (scaleIn(
                                initialScale = 0.94f,
                                animationSpec = tween(dur)
                            ) togetherWith scaleOut(
                                targetScale = 0.94f,
                                animationSpec = tween((dur * 0.75f).toInt().coerceAtLeast(60))
                            )).using(androidx.compose.animation.SizeTransform(clip = false))
                        }
                        else -> {
                            val speedFactor = com.example.ui.theme.DisplayPreferences.animationSpeed.coerceIn(0.5f, 2f)
                            val dur = (180f / speedFactor).toInt().coerceIn(80, 320)
                            fadeIn(tween(dur)) togetherWith fadeOut(tween((dur * 0.75f).toInt().coerceAtLeast(60)))
                        }
                    }
                },
                label = "agri_header_search_morph"
            ) { isSearching ->
        if (isSearching) {
            // Global Search Bar active in Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isHeaderLiquidGlass) 2.dp else 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = {
                        onSearchActiveChange(false)
                        onSearchQueryChange("")
                    },
                    modifier = Modifier
                        .size(if (isHeaderLiquidGlass) 40.dp else 38.dp)
                        .then(
                            if (isHeaderLiquidGlass) {
                                Modifier
                                    .interactiveLiquidPress(shape = CircleShape)
                                    .liquidGlassNav(shape = CircleShape)
                            } else {
                                Modifier
                            }
                        )
                ) {
                    if (headerAdaptiveGlassForeground) {
                        GlassForeground(icon = true) { readable ->
                            ThemedIcon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Close Search",
                                tint = readable(glassContentColor()),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        ThemedIcon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Close Search",
                            tint = if (isHeaderLiquidGlass) glassContentColor() else animatedAccentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { onSearchQueryChange(capitalizeWordsNaturally(it)) },
                    placeholder = {
                        Text(
                            "Search farmer name, serial no., contact no...",
                            fontSize = 12.sp,
                            fontWeight = boostTextWeight(FontWeight.Normal, fontVisibility),
                            color = when (fontVisibility) {
                                FontVisibilityLevel.HIGH_CONTRAST -> if (isDark || isAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                FontVisibilityLevel.CRISP -> if (isDark || isAmoled) Color(0xFFCBD5E1) else Color(0xFF334155)
                                FontVisibilityLevel.NORMAL -> if (isDark) Color.Gray else Color.DarkGray
                            }
                        )
                    },
                    keyboardOptions = AppDefaultWordKeyboardOptions,
                    singleLine = true,
                    leadingIcon = {
                        ThemedIcon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = animatedAccentColor,
                            modifier = Modifier
                                .size(18.dp)
                                .sharedElement(
                                    sharedContentState = rememberSharedContentState(key = "agri_header_search_icon"),
                                    animatedVisibilityScope = this@AnimatedContent
                                )
                        )
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchQueryChange("") },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = if (isDark) Color.White else Color.DarkGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            VoiceSearchIconButton(
                                onQueryChange = { recognizedText ->
                                    onSearchQueryChange(capitalizeWordsNaturally(recognizedText))
                                },
                                accentColor = animatedAccentColor,
                                isDark = isDark,
                                buttonSize = 34.dp,
                                iconSize = 18.dp,
                                testTag = "global_header_voice_search_button"
                            )
                        }
                    },
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isHeaderLiquidGlass) animatedAccentColor.copy(alpha = 0.72f) else animatedAccentColor,
                        unfocusedBorderColor = if (isHeaderLiquidGlass) Color.Transparent else if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0),
                        focusedContainerColor = when {
                            isHeaderLiquidGlass -> Color.Transparent
                            themeMode == AppThemeMode.AMOLED -> Color(0xFF000000)
                            isDark -> Color(0xFF1E293B)
                            else -> Color(0xFFFFFFFF)
                        },
                        unfocusedContainerColor = when {
                            isHeaderLiquidGlass -> Color.Transparent
                            themeMode == AppThemeMode.AMOLED -> Color(0xFF000000)
                            isDark -> Color(0xFF1E293B)
                            else -> Color(0xFFFFFFFF)
                        },
                        focusedTextColor = if (isDark) Color.White else Color(0xFF0F172A),
                        unfocusedTextColor = if (isDark) Color.White else Color(0xFF0F172A)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .then(
                            if (isHeaderLiquidGlass) {
                                Modifier
                                    .liquidGlassNav(shape = CircleShape)
                                    .then(
                                        if (animateHeaderSearch) {
                                            Modifier.glassEffectID(HEADER_GLOBAL_SEARCH_GLASS_ID, headerGlassNamespace)
                                        } else {
                                            Modifier
                                        }
                                    )
                            } else {
                                Modifier.sharedBounds(
                                    sharedContentState = rememberSharedContentState(key = "agri_header_search_toolbar"),
                                    animatedVisibilityScope = this@AnimatedContent,
                                    boundsTransform = searchBoundsTransform,
                                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds
                                )
                            }
                        )
                        .focusRequester(focusRequester)
                        .testTag("global_header_search_input")
                )

                // Profile Avatar menu button inside search bar header
                var searchProfileAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                val searchProfileRecoil = rememberMorphTriggerRecoilController()
                Box {
                    HeaderProfileAvatar(
                        photoUrl = effectivePhotoUrl,
                        currentUserEmail = currentUserEmail,
                        isDark = isDark,
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .then(
                                if (isHeaderLiquidGlass) {
                                    Modifier
                                        .interactiveLiquidPress(shape = CircleShape)
                                        .liquidGlassNav(shape = CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                            .onGloballyPositioned { searchProfileAnchorBounds = it.boundsInWindow() }
                            .morphMenuTriggerRecoil(controller = searchProfileRecoil)
                    )

                    MorphPopupMenu(
                        expanded = menuExpanded,
                        anchorBounds = searchProfileAnchorBounds,
                        onDismissRequest = { menuExpanded = false },
                        width = 270.dp,
                        panelShape = RoundedCornerShape(22.dp),
                        hazeState = hazeState,
                        triggerRecoil = searchProfileRecoil
                    ) {
                        OverflowMenuContent(
                            themeMode = themeMode,
                            currentUserEmail = currentUserEmail,
                            tagSuffix = "",
                            parsedPaletteColor = sectionAccent,
                            hazeState = hazeState,
                            onDismiss = { menuExpanded = false },
                            onNavigateToDashboard = onNavigateToDashboard,
                            onNavigateToPayFlow = onNavigateToPayFlow,
                            onNavigateToInventory = onNavigateToInventory,
                            onNavigateToAttendance = onNavigateToAttendance,
                            onNavigateToContactDirectory = onNavigateToContactDirectory,
                            onNavigateToPaymentReminders = onNavigateToPaymentReminders,
                            onNavigateToSeasonalReminders = onNavigateToSeasonalReminders,
                            onNavigateToBackupRestore = onNavigateToBackupRestore,
                            onNavigateToLogin = onNavigateToLogin,
                            onNavigateToGardenPlanning = onNavigateToGardenPlanning,
                            onNavigateToSettings = onNavigateToSettings,
                            onNavigateToBusinessInfo = onNavigateToBusinessInfo,
                            onNavigateToMessageTemplates = onNavigateToMessageTemplates,
                            onLogout = onLogout,
                            onOpenThemeDialog = onOpenThemeDialog,
                            onOpenRecycleBin = onOpenRecycleBin
                        )
                    }
                }
            }
        } else if (headerStyle == HeaderStyle.SPLIT_ISLAND) {
            // iOS 27 Split Island Header: Open containerless title + compact Floating Glass Action Island
            val islandSurfaceModifier = when {
                com.example.ui.theme.MaterialLookPreference.enabled -> {
                    val supportsBlur = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
                    val islandBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                        alpha = if (isDark) 0.35f else 0.45f
                    )
                    if (supportsBlur) {
                        Modifier
                            .clip(headerShape)
                            .hazeEffect(
                                state = hazeState,
                                style = HazeStyle(
                                    backgroundColor = Color.Transparent,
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
                            .border(0.75.dp, islandBorderColor, headerShape)
                    } else {
                        Modifier
                            .clip(headerShape)
                            .background(
                                MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                    alpha = if (isDark) 0.62f else 0.72f
                                ),
                                headerShape
                            )
                            .border(0.75.dp, islandBorderColor, headerShape)
                    }
                }
                !LiquidGlassPreference.enabled ||
                    !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER) -> {
                    val flatIslandBg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
                    Modifier
                        .clip(headerShape)
                        .background(flatIslandBg, headerShape)
                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), headerShape)
                }
                isGlassSupported() -> {
                    Modifier
                        .liquidGlassNav(shape = headerShape)
                        .glassEdge(headerShape, LiquidGlassArea.NAV_AND_HEADER)
                }
                else -> {
                    Modifier
                        .clip(headerShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), headerShape)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // LEFT SIDE: Open Title (NO pill or card wrapper around the title)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (onBack != null || isAttendanceScreen) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .interactiveLiquidPress(shape = CircleShape)
                                .then(islandSurfaceModifier)
                                .clickable {
                                    haptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                                    onBack?.invoke()
                                }
                                .testTag("header_back_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (headerAdaptiveGlassForeground) {
                                GlassForeground(icon = true) { readable ->
                                    ThemedIcon(
                                        imageVector = Icons.Default.ArrowBack,
                                        contentDescription = "Back",
                                        tint = readable(glassContentColor()),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            } else {
                                ThemedIcon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = glassContentColor(),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    val isAppLogo = when (title.lowercase()) {
                        "agricrop", "baagbaan boi", "home", "dashboard" -> true
                        "local", "local plants", "imported", "imported plants", "rootstocks", "imported rootstocks", "site visit", "pruning", "bookings", "garden planning", "garden", "attendance", "worker attendance" -> false
                        else -> false
                    }

                    val headerBadgeIcon = when (title.lowercase()) {
                        "local", "local plants" -> AgriNavIcons.LocalPlantsFilled
                        "imported", "imported plants" -> AgriNavIcons.ImportedPlantsFilled
                        "rootstocks", "imported rootstocks" -> AgriNavIcons.RootstocksFilled
                        "site visit" -> AgriNavIcons.SiteVisitFilled
                        "pruning" -> AgriNavIcons.PruningFilled
                        "bookings" -> Icons.Default.PlaylistAddCheck
                        "garden planning", "garden" -> AgriNavIcons.GardenPlanningFilled
                        "attendance", "worker attendance" -> Icons.Default.CalendarToday
                        else -> null
                    }

                    if (isAppLogo || headerBadgeIcon == null) {
                        AppBrandLogo(
                            size = 30.dp,
                            shape = RoundedCornerShape(9.dp),
                            elevation = 1.dp,
                            contentDescription = "App Logo"
                        )
                    } else {
                        val headerPalettePrimary = com.example.ui.theme.LocalAppPalette.current.getPrimary(
                            isDark = isDark,
                            isAmoled = isAmoled
                        )
                        ThemedIcon(
                            imageVector = headerBadgeIcon,
                            contentDescription = "$title Icon",
                            tint = headerPalettePrimary,
                            keepTint = true,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    val splitTitleWeight = when (fontVisibility) {
                        FontVisibilityLevel.NORMAL -> FontWeight.Bold
                        FontVisibilityLevel.CRISP -> FontWeight.ExtraBold
                        FontVisibilityLevel.HIGH_CONTRAST -> FontWeight.ExtraBold
                    }
                    val splitTitleColor = if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
                    val splitTitleShadow = legibilityTextShadow(fontVisibility, isDark || isAmoled)
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = splitTitleWeight,
                            fontSize = 19.sp,
                            letterSpacing = (-0.5).sp,
                            shadow = splitTitleShadow
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = splitTitleColor
                    )
                }

                // RIGHT SIDE: Compact Floating Glass Action Island
                if (!isAttendanceScreen) {
                    Row(
                        modifier = if (isHeaderLiquidGlass) {
                            Modifier.padding(vertical = 2.dp)
                        } else {
                            Modifier
                                .then(islandSurfaceModifier)
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isHeaderLiquidGlass) 6.dp else 2.dp)
                    ) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .size(if (isHeaderLiquidGlass) 40.dp else 38.dp)
                                .interactiveLiquidPress(shape = CircleShape)
                                .then(
                                    if (isHeaderLiquidGlass) {
                                        Modifier.liquidGlassNav(shape = CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .testTag("header_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationCount > 0) {
                                        Badge(
                                            containerColor = com.example.ui.theme.paletteTertiaryAccent(),
                                            contentColor = com.example.ui.theme.getAccessibleTextColor(com.example.ui.theme.paletteTertiaryAccent())
                                        ) {
                                            Text(
                                                text = if (unreadNotificationCount > 99) "99+" else "$unreadNotificationCount",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            ) {
                                if (headerAdaptiveGlassForeground) {
                                    GlassForeground(icon = true) { readable ->
                                        ThemedIcon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = "Notification Center",
                                            tint = readable(glassContentColor())
                                        )
                                    }
                                } else {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = "Notification Center",
                                        tint = glassContentColor()
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                haptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                                onSearchActiveChange(true)
                                onToggleSearch()
                            },
                            modifier = Modifier
                                .size(if (isHeaderLiquidGlass) 40.dp else 38.dp)
                                .then(
                                    if (isHeaderLiquidGlass) {
                                        Modifier
                                            .liquidGlassNav(shape = CircleShape)
                                            .then(
                                                if (animateHeaderSearch) {
                                                    Modifier.glassEffectID(HEADER_GLOBAL_SEARCH_GLASS_ID, headerGlassNamespace)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                    } else {
                                        Modifier.sharedBounds(
                                            sharedContentState = rememberSharedContentState(key = "agri_header_search_toolbar"),
                                            animatedVisibilityScope = this@AnimatedContent,
                                            boundsTransform = searchBoundsTransform,
                                            resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds
                                        )
                                    }
                                )
                                .interactiveLiquidPress(shape = CircleShape)
                                .testTag("header_search_button")
                        ) {
                            if (headerAdaptiveGlassForeground) {
                                GlassForeground(icon = true) { readable ->
                                    ThemedIcon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search Records",
                                        tint = readable(glassContentColor()),
                                        modifier = if (animateHeaderSearch) {
                                            Modifier
                                        } else {
                                            Modifier.sharedElement(
                                                sharedContentState = rememberSharedContentState(key = "agri_header_search_icon"),
                                                animatedVisibilityScope = this@AnimatedContent
                                            )
                                        }
                                    )
                                }
                            } else {
                                ThemedIcon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Records",
                                    tint = glassContentColor(),
                                    modifier = if (isHeaderLiquidGlass && animateHeaderSearch) {
                                        Modifier
                                    } else {
                                        Modifier.sharedElement(
                                            sharedContentState = rememberSharedContentState(key = "agri_header_search_icon"),
                                            animatedVisibilityScope = this@AnimatedContent
                                        )
                                    }
                                )
                            }
                        }

                        var profileAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                        val profileRecoil = rememberMorphTriggerRecoilController()
                        Box {
                            HeaderProfileAvatar(
                                photoUrl = effectivePhotoUrl,
                                currentUserEmail = currentUserEmail,
                                isDark = isDark,
                                onClick = {
                                    haptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                                    menuExpanded = true
                                },
                                modifier = Modifier
                                    .then(
                                        if (isHeaderLiquidGlass) {
                                            Modifier
                                                .interactiveLiquidPress(shape = CircleShape)
                                                .liquidGlassNav(shape = CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .onGloballyPositioned { profileAnchorBounds = it.boundsInWindow() }
                                    .morphMenuTriggerRecoil(controller = profileRecoil)
                            )

                            MorphPopupMenu(
                                expanded = menuExpanded,
                                anchorBounds = profileAnchorBounds,
                                onDismissRequest = { menuExpanded = false },
                                width = 270.dp,
                                panelShape = RoundedCornerShape(22.dp),
                                hazeState = hazeState,
                                triggerRecoil = profileRecoil
                            ) {
                                OverflowMenuContent(
                                    themeMode = themeMode,
                                    currentUserEmail = currentUserEmail,
                                    tagSuffix = "_2",
                                    parsedPaletteColor = sectionAccent,
                                    hazeState = hazeState,
                                    onDismiss = { menuExpanded = false },
                                    onNavigateToDashboard = onNavigateToDashboard,
                                    onNavigateToPayFlow = onNavigateToPayFlow,
                                    onNavigateToInventory = onNavigateToInventory,
                                    onNavigateToAttendance = onNavigateToAttendance,
                                    onNavigateToContactDirectory = onNavigateToContactDirectory,
                                    onNavigateToPaymentReminders = onNavigateToPaymentReminders,
                                    onNavigateToSeasonalReminders = onNavigateToSeasonalReminders,
                                    onNavigateToBackupRestore = onNavigateToBackupRestore,
                                    onNavigateToLogin = onNavigateToLogin,
                                    onNavigateToGardenPlanning = onNavigateToGardenPlanning,
                                    onNavigateToSettings = onNavigateToSettings,
                                    onNavigateToBusinessInfo = onNavigateToBusinessInfo,
                                    onNavigateToMessageTemplates = onNavigateToMessageTemplates,
                                    onLogout = onLogout,
                                    onOpenThemeDialog = onOpenThemeDialog,
                                    onOpenRecycleBin = onOpenRecycleBin
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Standard Header with Title and Search Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (com.example.ui.theme.MaterialLookPreference.enabled) {
                            val headerPillShape = RoundedCornerShape(percent = 50)
                            val supportsBlur = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
                            val headerBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = if (isDark) 0.35f else 0.45f
                            )
                            if (supportsBlur) {
                                Modifier
                                    .clip(headerPillShape)
                                    .hazeEffect(
                                        state = hazeState,
                                        style = HazeStyle(
                                            backgroundColor = Color.Transparent,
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
                                    .border(0.75.dp, headerBorderColor, headerPillShape)
                            } else {
                                Modifier
                                    .clip(headerPillShape)
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                                            alpha = if (isDark) 0.62f else 0.72f
                                        ),
                                        headerPillShape
                                    )
                                    .border(0.75.dp, headerBorderColor, headerPillShape)
                            }
                        } else if (!LiquidGlassPreference.enabled ||
                            !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
                                com.example.ui.theme.LiquidGlassArea.NAV_AND_HEADER
                            )
                        ) {
                            val flatHeaderShape = RoundedCornerShape(percent = 50)
                            val flatHeaderBg = if (isAppInAmoledMode()) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
                            Modifier
                                .clip(flatHeaderShape)
                                .background(flatHeaderBg, flatHeaderShape)
                                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), flatHeaderShape)
                        } else if (isGlassSupported()) {
                            // In Liquid Glass mode, title pill and action buttons are sibling glass pieces
                            // inside GlassEffectContainer so the action buttons form smooth liquid necks.
                            Modifier
                        } else {
                            Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                        }
                    )
                    .padding(if (isHeaderLiquidGlass) 2.dp else 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left App Logo Badge & Title
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = !isHeaderLiquidGlass)
                            .then(
                                if (isHeaderLiquidGlass) {
                                    Modifier
                                        .padding(end = 8.dp)
                                        .liquidGlassNav(shape = headerShape)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                } else {
                                    Modifier
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onBack != null || isAttendanceScreen) {
                            IconButton(
                                onClick = {
                                    haptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                                    onBack?.invoke()
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("header_back_button")
                            ) {
                                if (headerAdaptiveGlassForeground) {
                                    GlassForeground(icon = true) { readable ->
                                        ThemedIcon(
                                            imageVector = Icons.Default.ArrowBack,
                                            contentDescription = "Back",
                                            tint = readable(glassContentColor())
                                        )
                                    }
                                } else {
                                    ThemedIcon(
                                        imageVector = Icons.Default.ArrowBack,
                                        contentDescription = "Back",
                                        tint = glassContentColor()
                                    )
                                }
                            }
                        }

                        val isAppLogo = when (title.lowercase()) {
                            "agricrop", "baagbaan boi", "home", "dashboard" -> true
                            "local", "local plants", "imported", "imported plants", "rootstocks", "imported rootstocks", "site visit", "pruning", "bookings", "garden planning", "garden", "attendance", "worker attendance" -> false
                            else -> false
                        }

                        val headerBadgeIcon = when (title.lowercase()) {
                            "local", "local plants" -> AgriNavIcons.LocalPlantsFilled
                            "imported", "imported plants" -> AgriNavIcons.ImportedPlantsFilled
                            "rootstocks", "imported rootstocks" -> AgriNavIcons.RootstocksFilled
                            "site visit" -> AgriNavIcons.SiteVisitFilled
                            "pruning" -> AgriNavIcons.PruningFilled
                            "bookings" -> Icons.Default.PlaylistAddCheck
                            "garden planning", "garden" -> AgriNavIcons.GardenPlanningFilled
                            "attendance", "worker attendance" -> Icons.Default.CalendarToday
                            else -> null
                        }

                        if (isAppLogo || headerBadgeIcon == null) {
                            AppBrandLogo(
                                size = 38.dp,
                                shape = RoundedCornerShape(10.dp),
                                elevation = 1.dp,
                                contentDescription = "App Logo"
                            )
                        } else {
                            val headerPalettePrimary = com.example.ui.theme.LocalAppPalette.current.getPrimary(
                                isDark = isDark,
                                isAmoled = isAppInAmoledMode()
                            )
                            Box(
                                modifier = Modifier.size(44.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = headerBadgeIcon,
                                    contentDescription = "$title Icon",
                                    tint = headerPalettePrimary,
                                    keepTint = true,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        val headerTitleWeight = when (fontVisibility) {
                            FontVisibilityLevel.NORMAL -> FontWeight.SemiBold
                            FontVisibilityLevel.CRISP -> FontWeight.Bold
                            FontVisibilityLevel.HIGH_CONTRAST -> FontWeight.ExtraBold
                        }
                        val headerTitleColor = when (fontVisibility) {
                            FontVisibilityLevel.HIGH_CONTRAST -> if (isDark || isAmoled) Color.White else Color.Black
                            FontVisibilityLevel.CRISP -> if (isDark || isAmoled) Color.White else Color(0xFF0F172A)
                            FontVisibilityLevel.NORMAL -> glassContentColor()
                        }
                        val headerTitleShadow = legibilityTextShadow(fontVisibility, isDark || isAmoled)
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = headerTitleWeight,
                                fontSize = 18.sp,
                                shadow = headerTitleShadow
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = headerTitleColor,
                            modifier = Modifier
                        )
                    }

                    if (!isAttendanceScreen) {
                        // Right Action Buttons
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier
                                    .size(if (isHeaderLiquidGlass) 40.dp else 38.dp)
                                    .then(
                                        if (isHeaderLiquidGlass) {
                                            Modifier
                                                .interactiveLiquidPress(shape = CircleShape)
                                                .liquidGlassNav(shape = CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("header_notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotificationCount > 0) {
                                            Badge(
                                                containerColor = com.example.ui.theme.paletteTertiaryAccent(),
                                                contentColor = com.example.ui.theme.getAccessibleTextColor(com.example.ui.theme.paletteTertiaryAccent())
                                            ) {
                                                Text(
                                                    text = if (unreadNotificationCount > 99) "99+" else "$unreadNotificationCount",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    if (headerAdaptiveGlassForeground) {
                                        GlassForeground(icon = true) { readable ->
                                            ThemedIcon(
                                                imageVector = Icons.Default.Notifications,
                                                contentDescription = "Notification Center",
                                                tint = readable(glassContentColor())
                                            )
                                        }
                                    } else {
                                        ThemedIcon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = "Notification Center",
                                            tint = glassContentColor()
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    haptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                                    onSearchActiveChange(true)
                                    onToggleSearch()
                                },
                                modifier = Modifier
                                    .size(if (isHeaderLiquidGlass) 40.dp else 38.dp)
                                    .then(
                                        if (isHeaderLiquidGlass) {
                                            Modifier
                                                .liquidGlassNav(shape = CircleShape)
                                                .then(
                                                    if (animateHeaderSearch) {
                                                        Modifier.glassEffectID(HEADER_GLOBAL_SEARCH_GLASS_ID, headerGlassNamespace)
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                                .interactiveLiquidPress(shape = CircleShape)
                                        } else {
                                            Modifier.sharedBounds(
                                                sharedContentState = rememberSharedContentState(key = "agri_header_search_toolbar"),
                                                animatedVisibilityScope = this@AnimatedContent,
                                                boundsTransform = searchBoundsTransform,
                                                resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds
                                            )
                                        }
                                    )
                                    .testTag("header_search_button")
                            ) {
                                if (headerAdaptiveGlassForeground) {
                                    GlassForeground(icon = true) { readable ->
                                        ThemedIcon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Search Records",
                                            tint = readable(glassContentColor()),
                                            modifier = if (animateHeaderSearch) {
                                                Modifier
                                            } else {
                                                Modifier.sharedElement(
                                                    sharedContentState = rememberSharedContentState(key = "agri_header_search_icon"),
                                                    animatedVisibilityScope = this@AnimatedContent
                                                )
                                            }
                                        )
                                    }
                                } else {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search Records",
                                        tint = glassContentColor(),
                                        modifier = if (isHeaderLiquidGlass && animateHeaderSearch) {
                                            Modifier
                                        } else {
                                            Modifier.sharedElement(
                                                sharedContentState = rememberSharedContentState(key = "agri_header_search_icon"),
                                                animatedVisibilityScope = this@AnimatedContent
                                            )
                                        }
                                    )
                                }
                            }

                            // Profile Avatar Menu containing Theme & Account options
                            var profileAnchorBounds by remember { mutableStateOf(Rect.Zero) }
                            val profileRecoil = rememberMorphTriggerRecoilController()
                            Box {
                                HeaderProfileAvatar(
                                    photoUrl = effectivePhotoUrl,
                                    currentUserEmail = currentUserEmail,
                                    isDark = isDark,
                                    onClick = {
                                        haptics.play(com.example.ui.haptics.Haptic.Tap, com.example.ui.theme.HapticArea.BUTTONS_AND_ACTIONS)
                                        menuExpanded = true
                                    },
                                    modifier = Modifier
                                        .then(
                                            if (isHeaderLiquidGlass) {
                                                Modifier
                                                    .interactiveLiquidPress(shape = CircleShape)
                                                    .liquidGlassNav(shape = CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .onGloballyPositioned { profileAnchorBounds = it.boundsInWindow() }
                                        .morphMenuTriggerRecoil(controller = profileRecoil)
                                )

                                MorphPopupMenu(
                                    expanded = menuExpanded,
                                    anchorBounds = profileAnchorBounds,
                                    onDismissRequest = { menuExpanded = false },
                                    width = 270.dp,
                                    panelShape = RoundedCornerShape(22.dp),
                                    hazeState = hazeState,
                                    triggerRecoil = profileRecoil
                                ) {
                                    OverflowMenuContent(
                                        themeMode = themeMode,
                                        currentUserEmail = currentUserEmail,
                                        tagSuffix = "_2",
                                        parsedPaletteColor = sectionAccent,
                                        hazeState = hazeState,
                                        onDismiss = { menuExpanded = false },
                                        onNavigateToDashboard = onNavigateToDashboard,
                                        onNavigateToPayFlow = onNavigateToPayFlow,
                                        onNavigateToInventory = onNavigateToInventory,
                                        onNavigateToAttendance = onNavigateToAttendance,
                                        onNavigateToContactDirectory = onNavigateToContactDirectory,
                                        onNavigateToPaymentReminders = onNavigateToPaymentReminders,
                                        onNavigateToSeasonalReminders = onNavigateToSeasonalReminders,
                                        onNavigateToBackupRestore = onNavigateToBackupRestore,
                                        onNavigateToLogin = onNavigateToLogin,
                                        onNavigateToGardenPlanning = onNavigateToGardenPlanning,
                                        onNavigateToSettings = onNavigateToSettings,
                                        onNavigateToBusinessInfo = onNavigateToBusinessInfo,
                                        onNavigateToMessageTemplates = onNavigateToMessageTemplates,
                                        onLogout = onLogout,
                                        onOpenThemeDialog = onOpenThemeDialog,
                                        onOpenRecycleBin = onOpenRecycleBin
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
            }
        }
        }
        if (isHeaderLiquidGlass) {
            GlassEffectContainer(
                modifier = Modifier.fillMaxWidth(),
                spacing = 12.dp
            ) {
                headerContent()
            }
        } else {
            headerContent()
        }
        }
    }

    if (showSyncDetailsDialog) {
        SyncStatusDialog(
            syncState = syncState,
            lastSyncedTime = lastSyncedTime,
            onDismiss = { showSyncDetailsDialog = false },
            onManualSync = {
                onManualSync?.invoke()
            }
        )
    }
}

@Composable
private fun SyncStatusDialog(
    syncState: SyncState,
    lastSyncedTime: Long,
    onDismiss: () -> Unit,
    onManualSync: () -> Unit
) {
    val isDark = isAppInDarkMode()
    val formattedTime = remember(lastSyncedTime) {
        if (lastSyncedTime == 0L) "Not synced yet"
        else {
            val diffMs = System.currentTimeMillis() - lastSyncedTime
            if (diffMs < 30_000) "Just now"
            else if (diffMs < 60_000) "Less than a minute ago"
            else {
                val diffMins = diffMs / 60_000
                if (diffMins < 60) "$diffMins min ago"
                else {
                    val sdf = java.text.SimpleDateFormat("MMM d, hh:mm a", java.util.Locale.getDefault())
                    sdf.format(java.util.Date(lastSyncedTime))
                }
            }
        }
    }

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            when (syncState) {
                                SyncState.SYNCED -> Color(0xFFE8F5E9)
                                SyncState.SYNCING -> Color(0xFFE1F5FE)
                                SyncState.OFFLINE -> Color(0xFFFFF3E0)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = when (syncState) {
                            SyncState.SYNCED -> Icons.Default.CloudDone
                            SyncState.SYNCING -> Icons.Default.CloudSync
                            SyncState.OFFLINE -> Icons.Default.CloudOff
                        },
                        contentDescription = null,
                        tint = when (syncState) {
                            SyncState.SYNCED -> Color(0xFF2E7D32)
                            SyncState.SYNCING -> Color(0xFF0288D1)
                            SyncState.OFFLINE -> Color(0xFFE65100)
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = "Cloud Sync Status",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (syncState) {
                        SyncState.SYNCED -> Color(0xFFE8F5E9)
                        SyncState.SYNCING -> Color(0xFFE1F5FE)
                        SyncState.OFFLINE -> Color(0xFFFFF3E0)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Real-Time Sync",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = when (syncState) {
                                    SyncState.SYNCED -> "Firestore Live & Synced"
                                    SyncState.SYNCING -> "Synchronizing with Cloud..."
                                    SyncState.OFFLINE -> "Offline / Local Mode"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (syncState) {
                                    SyncState.SYNCED -> Color(0xFF2E7D32)
                                    SyncState.SYNCING -> Color(0xFF0288D1)
                                    SyncState.OFFLINE -> Color(0xFFE65100)
                                }
                            )
                        }

                        if (syncState == SyncState.SYNCED) {
                            ThemedIcon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Last Synced:",
                        fontSize = 13.sp,
                        color = if (isDark) Color.LightGray else Color.DarkGray
                    )
                    Text(
                        text = formattedTime,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) Color.White else Color.Black
                    )
                }

                Text(
                    text = "All crop bookings, worker records, attendance logs, and financial advance payments are saved locally and automatically synced with Google Firebase Firestore.",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = if (isDark) Color.Gray else Color.DarkGray
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onManualSync()
                    onDismiss()
                },
                enabled = syncState != SyncState.SYNCING
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Sync Now",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Close",
                    color = if (isDark) Color.LightGray else Color.DarkGray
                )
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    )
}

@Composable
private fun OverflowMenuContent(
    themeMode: AppThemeMode,
    currentUserEmail: String?,
    tagSuffix: String = "",
    parsedPaletteColor: Color? = null,
    hazeState: HazeState? = null,
    onDismiss: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToPayFlow: () -> Unit = {},
    onNavigateToInventory: () -> Unit,
    onNavigateToAttendance: () -> Unit,
    onNavigateToContactDirectory: () -> Unit,
    onNavigateToPaymentReminders: () -> Unit = {},
    onNavigateToSeasonalReminders: () -> Unit = {},
    onNavigateToBackupRestore: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToGardenPlanning: () -> Unit = {},
    onNavigateToSettings: (() -> Unit)? = null,
    onNavigateToBusinessInfo: () -> Unit = {},
    onNavigateToMessageTemplates: () -> Unit = {},
    onLogout: () -> Unit,
    onOpenThemeDialog: () -> Unit,
    onOpenRecycleBin: () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
    }
    val isAmoled = themeMode == AppThemeMode.AMOLED || (themeMode == AppThemeMode.SYSTEM && isAppInAmoledMode())
    val glassConfig = LocalLiquidGlassConfig.current
    val itemTextColor = if (glassConfig.adaptiveContrast) {
        if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    } else {
        glassConfig.glassTextColor
    }

    val menuAccent = parsedPaletteColor ?: MaterialTheme.colorScheme.primary

    // 1. Dashboard
    DropdownMenuItem(
        text = {
            FrostedMenuItemContent(
                icon = Icons.Default.Dashboard,
                title = "Dashboard",
                accentColor = menuAccent,
                textColor = itemTextColor,
                isDark = isDark
            )
        },
        onClick = {
            onDismiss()
            onNavigateToDashboard()
        },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_menu_item$tagSuffix")
    )

    // 1b. PayFlow (Credit & Debit Ledger)
    DropdownMenuItem(
        text = {
            FrostedMenuItemContent(
                icon = Icons.Default.AccountBalanceWallet,
                title = "PayFlow",
                accentColor = menuAccent,
                textColor = itemTextColor,
                isDark = isDark
            )
        },
        onClick = {
            onDismiss()
            onNavigateToPayFlow()
        },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("payflow_menu_item$tagSuffix")
    )

    // 2. Inventory
    DropdownMenuItem(
        text = {
            FrostedMenuItemContent(
                icon = Icons.Default.Inventory2,
                title = "Inventory",
                accentColor = menuAccent,
                textColor = itemTextColor,
                isDark = isDark
            )
        },
        onClick = {
            onDismiss()
            onNavigateToInventory()
        },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("inventory_menu_item$tagSuffix")
    )

    // 3. Attendance
    DropdownMenuItem(
        text = {
            FrostedMenuItemContent(
                icon = Icons.Default.EventAvailable,
                title = "Attendance",
                accentColor = menuAccent,
                textColor = itemTextColor,
                isDark = isDark
            )
        },
        onClick = {
            onDismiss()
            onNavigateToAttendance()
        },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("attendance_menu_item$tagSuffix")
    )

    // 4. Contact Directory
    DropdownMenuItem(
        text = {
            FrostedMenuItemContent(
                icon = Icons.Default.Contacts,
                title = "Contact Directory",
                accentColor = menuAccent,
                textColor = itemTextColor,
                isDark = isDark
            )
        },
        onClick = {
            onDismiss()
            onNavigateToContactDirectory()
        },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contact_directory_menu_item$tagSuffix")
    )

    // 5. Payment Reminder
    DropdownMenuItem(
        text = {
            FrostedMenuItemContent(
                icon = Icons.Default.ReceiptLong,
                title = "Payment Reminder",
                accentColor = menuAccent,
                textColor = itemTextColor,
                isDark = isDark
            )
        },
        onClick = {
            onDismiss()
            onNavigateToPaymentReminders()
        },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("payment_reminders_menu_item$tagSuffix")
    )

    // 6. Seasonal Reminders
    DropdownMenuItem(
        text = {
            FrostedMenuItemContent(
                icon = Icons.Default.Park,
                title = "Seasonal Reminders",
                accentColor = menuAccent,
                textColor = itemTextColor,
                isDark = isDark
            )
        },
        onClick = {
            onDismiss()
            onNavigateToSeasonalReminders()
        },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("seasonal_reminders_menu_item$tagSuffix")
    )

    // Divider before Settings with subtle neutral line (no gradient, no border)
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.08f)
    )

    // 8. Settings
    DropdownMenuItem(
        text = {
            FrostedMenuItemContent(
                icon = Icons.Default.Settings,
                title = "Settings",
                accentColor = menuAccent,
                textColor = itemTextColor,
                isDark = isDark
            )
        },
        onClick = {
            onDismiss()
            onNavigateToSettings?.invoke()
        },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_menu_item$tagSuffix")
    )
}

@Composable
private fun HeaderProfileAvatar(
    photoUrl: String?,
    currentUserEmail: String?,
    isDark: Boolean,
    onClick: () -> Unit,
    isScrolling: Boolean = false,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .testTag("overflow_menu_button")
    ) {
        val onGlass = false
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "Profile Options",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .then(
                        if (!onGlass) {
                            Modifier.border(
                                width = 1.5.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                        } else {
                            Modifier
                        }
                    )
            )
        } else if (!currentUserEmail.isNullOrBlank()) {
            val initial = currentUserEmail.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .then(
                        if (!onGlass) {
                            Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (onGlass) glassContentColor() else MaterialTheme.colorScheme.onPrimary
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .then(
                        if (!onGlass) {
                            Modifier
                                .clip(CircleShape)
                                .background(if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primaryContainer)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Profile Options",
                    tint = if (onGlass) glassContentColor() else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * True Frosted Liquid Glass Menu Background Modifier for the Profile Menu.
 * Rendering concept based on reference image and LiquidGlass specification:
 * BACKDROP → BLUR/SATURATION → TRANSLUCENT GLASS → EDGE SHEEN → CONTENT
 *
 * - Real backdrop blur of the content behind the menu via Haze.
 * - Background colors softly visible and diffused through the glass.
 * - Very transparent glass surface, NOT grey/blue/opaque.
 * - Subtle accent color diffusion and tactile micro-grain.
 * - Thin bright 1dp glass rim with specular top highlight.
 * - Very subtle top inner specular reflection.
 * - Soft floating 3D elevation shadow.
 * - Text and icons remain perfectly sharp inside.
 * - Explicit HazeStyle.backgroundColor maintained in every theme to prevent crashes.
 */
@Composable
fun Modifier.frostedLiquidGlassMenuBackground(
    hazeState: HazeState,
    isDark: Boolean = isAppInDarkMode(),
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    accentColor: Color = Color(0xFF10B981),
    shape: Shape = RoundedCornerShape(22.dp)
): Modifier {
    if (com.example.ui.theme.MaterialLookPreference.enabled || !LiquidGlassPreference.enabled) {
        val solidBg = if (isAppInAmoledMode()) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
        return this
            .clip(shape)
            .background(solidBg, shape)
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), shape)
    }
    val isAmoled = themeMode == AppThemeMode.AMOLED || (themeMode == AppThemeMode.SYSTEM && isAppInAmoledMode())

    // Crisp neutral liquid-glass rim reflection (no colored wash)
    val glassRimBrush = Brush.linearGradient(
        colors = if (isDark || isAmoled) {
            listOf(
                Color.White.copy(alpha = 0.35f), // Crisp specular reflection along top edge
                Color.White.copy(alpha = 0.16f), // Clear lateral glass sides
                Color.White.copy(alpha = 0.08f), // Ambient neutral edge reflection
                Color.White.copy(alpha = 0.05f)  // Soft specular bottom return
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.90f), // Crisp specular reflection along top edge
                Color.White.copy(alpha = 0.50f), // Clear lateral glass sides
                Color.White.copy(alpha = 0.30f), // Ambient neutral edge reflection
                Color.White.copy(alpha = 0.40f)  // Soft specular bottom return
            )
        }
    )

    // Neutral Frosted Liquid Glass HazeStyle: blurRadius 48.dp, strong neutral diffusion, no accent color wash
    val hazeStyle = HazeStyle(
        backgroundColor = if (isAmoled) {
            Color.Black.copy(alpha = 0.55f)
        } else if (isDark) {
            Color(0xFF16141D).copy(alpha = 0.48f)
        } else {
            Color.White.copy(alpha = 0.52f)
        },
        blurRadius = 48.dp,
        tints = listOf(
            HazeTint(
                color = if (isAmoled) Color.Black.copy(alpha = 0.30f)
                        else if (isDark) Color(0xFF16141D).copy(alpha = 0.28f)
                        else Color.White.copy(alpha = 0.30f)
            )
        ),
        noiseFactor = 0.05f
    )

    return this
        // 1. Soft floating drop shadow with clean neutral ambient shadow
        .shadow(
            elevation = 16.dp,
            shape = shape,
            spotColor = if (isAmoled) Color.Black.copy(alpha = 0.55f) else if (isDark) Color.Black.copy(alpha = 0.35f) else Color(0x22000000),
            ambientColor = if (isAmoled) Color.Black.copy(alpha = 0.40f) else if (isDark) Color.Black.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.08f)
        )
        .clip(shape)
        // 2. Real optical backdrop blur via Haze
        .hazeEffect(state = hazeState, style = hazeStyle)
        // 4. Soft noise grain overlay and pure white specular top highlight
        .drawWithContent {
            drawContent()
            val w = size.width
            val highlightHeight = 1.5.dp.toPx()
            val margin = 12.dp.toPx()

            // Soft procedural micro-grain overlay for tactile frosted noisy blur
            drawRect(
                brush = SoftNoiseTexture.getOrCreateBrush(),
                alpha = if (isDark || isAmoled) 0.06f else 0.08f
            )

            // Top specular shine with pure white reflection
            val highlightWhiteAlpha = if (isDark || isAmoled) 0.35f else 0.65f

            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = highlightWhiteAlpha * 0.4f),
                        Color.White.copy(alpha = highlightWhiteAlpha),
                        Color.White.copy(alpha = highlightWhiteAlpha * 0.4f),
                        Color.Transparent
                    ),
                    startX = margin,
                    endX = w - margin
                ),
                topLeft = Offset(margin, 1.dp.toPx()),
                size = Size(w - (margin * 2), highlightHeight)
            )
        }
        // 5. Thin bright 1dp glass rim
        .border(
            border = BorderStroke(width = 1.dp, brush = glassRimBrush),
            shape = shape
        )
}

/**
 * Frosted Liquid Glass Modifier for settings and profile menu items:
 * Dashboard, Inventory, Attendance, Contact Directory, Payment Reminder, Seasonal Reminders, etc.
 *
 * Provides a soft, translucent glassy pill with subtle optical blur via Haze,
 * delicate specular rim lighting, item accent refraction, and a soft 3D elevation.
 */
@Composable
fun Modifier.frostedLiquidGlassMenuItem(
    hazeState: HazeState? = null,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = RoundedCornerShape(14.dp)
): Modifier {
    if (com.example.ui.theme.MaterialLookPreference.enabled ||
        !LiquidGlassPreference.enabled ||
        !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
        )
    ) {
        return this.clip(shape)
    }
    val hazeStyle = if (hazeState != null) {
        HazeStyle(
            backgroundColor = if (isDark || isAmoled) Color(0xFF14121A).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.45f),
            blurRadius = 16.dp,
            tints = listOf(
                HazeTint(
                    color = if (isDark || isAmoled) {
                        accentColor.copy(alpha = 0.10f)
                    } else {
                        Color.White.copy(alpha = 0.50f)
                    }
                )
            ),
            noiseFactor = 0.20f
        )
    } else null

    // Subtle 1dp glass rim with top specular sheen and accent refraction
    val glassRimBrush = Brush.verticalGradient(
        colors = if (isDark || isAmoled) {
            listOf(
                Color.White.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.12f),
                accentColor.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.05f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.90f),
                Color.White.copy(alpha = 0.45f),
                accentColor.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.30f)
            )
        }
    )

    // Soft translucent liquid glass gradient letting background hints come through gently
    val glassGradient = if (isDark || isAmoled) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.12f),
                Color(0xFF221F28).copy(alpha = 0.35f),
                accentColor.copy(alpha = 0.10f),
                Color(0xFF100F14).copy(alpha = 0.45f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.85f),
                Color.White.copy(alpha = 0.60f),
                accentColor.copy(alpha = 0.10f),
                Color(0xFFF8EEEA).copy(alpha = 0.60f)
            )
        )
    }

    return this
        .shadow(
            elevation = 2.dp,
            shape = shape,
            spotColor = if (isDark || isAmoled) accentColor.copy(alpha = 0.18f) else Color(0x15000000),
            ambientColor = if (isDark || isAmoled) Color.Black.copy(alpha = 0.25f) else Color(0x0A000000)
        )
        .clip(shape)
        .then(
            if (hazeState != null && hazeStyle != null) {
                Modifier.hazeEffect(state = hazeState, style = hazeStyle)
            } else {
                Modifier
            }
        )
        .background(brush = glassGradient, shape = shape)
        .drawWithContent {
            drawContent()
            val w = size.width
            val highlightHeight = 1.2.dp.toPx()
            val margin = 8.dp.toPx()

            // Soft procedural micro-grain overlay for tactile frosted noisy blur
            drawRect(
                brush = SoftNoiseTexture.getOrCreateBrush(),
                alpha = if (isDark || isAmoled) 0.12f else 0.15f
            )

            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = if (isDark || isAmoled) 0.40f else 0.75f),
                        Color.Transparent
                    ),
                    startX = margin,
                    endX = w - margin
                ),
                topLeft = Offset(margin, 0.8.dp.toPx()),
                size = Size(w - (margin * 2), highlightHeight)
            )
        }
        .border(
            border = BorderStroke(width = 1.dp, brush = glassRimBrush),
            shape = shape
        )
}

/**
 * Liquid Glass Modifier strictly for the Profile Menu and popup dropdowns.
 * Uses [LocalLiquidGlassConfig.current.menuBackdropResolution] as its capture scale.
 */
@Composable
fun Modifier.profileMenuLiquidGlass(
    hazeState: HazeState? = null,
    shape: CornerBasedShape = RoundedCornerShape(22.dp)
): Modifier {
    val config = LocalLiquidGlassConfig.current
    val blurRadius = config.blurRadius.coerceAtLeast(0f).dp
    val surfaceTintColor = config.surfaceTintColor
    val surfaceOpacity = config.surfaceOpacity.coerceIn(0f, 1f)
    val glassStyle = config.glassStyle
    val edgeBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.05f)
        )
    )

    if (!LiquidGlassPreference.enabled ||
        !isGlassSupported() ||
        !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.MENUS_AND_DIALOGS
        )
    ) {
        val solidColor = when {
            com.example.ui.theme.MaterialLookPreference.enabled -> MaterialTheme.colorScheme.surfaceContainerHigh
            isAppInAmoledMode() -> Color(0xFF141416)
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        }
        return this
            .clip(shape)
            .background(solidColor, shape)
            .border(
                width = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                shape = shape
            )
    }

    val baseModifier = this.clip(shape)
    val styledModifier = when (glassStyle) {
        GlassStyle.LIQUID -> {
            val tintColor = surfaceTintColor.copy(alpha = surfaceOpacity)
            if (hazeState != null) {
                val fallbackStyle = HazeStyle(
                    backgroundColor = Color.Transparent,
                    blurRadius = blurRadius,
                    tints = listOf(HazeTint(color = tintColor)),
                    noiseFactor = 0.04f
                )
                baseModifier.hazeEffect(state = hazeState, style = fallbackStyle)
            } else {
                baseModifier.background(tintColor, shape)
            }
        }
        GlassStyle.BLUR -> {
            if (hazeState != null) {
                val fallbackStyle = HazeStyle(
                    backgroundColor = Color.Transparent,
                    blurRadius = blurRadius,
                    tints = emptyList(),
                    noiseFactor = 0.04f
                )
                baseModifier.hazeEffect(state = hazeState, style = fallbackStyle)
            } else {
                baseModifier
            }
        }
        GlassStyle.TRANSPARENT -> baseModifier
    }

    return styledModifier.border(
        width = 0.5.dp,
        brush = edgeBrush,
        shape = shape
    )
}

/**
 * Clean Backdrop Blur Modifier strictly for the Profile Menu.
 * - Proper optical backdrop blur via Haze with generous blur radius (40.dp).
 * - Flat translucent neutral surface without gradient colors.
 * - Borderless: completely removes borders and gradient rims.
 * - Soft neutral elevation shadow for floating depth.
 */
@Composable
fun Modifier.profileMenuBackdropBlur(
    hazeState: HazeState,
    isDark: Boolean = isAppInDarkMode(),
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = RoundedCornerShape(22.dp)
): Modifier = this.frostedLiquidGlassMenuBackground(
    hazeState = hazeState,
    isDark = isDark,
    themeMode = themeMode,
    accentColor = accentColor,
    shape = shape
)

/**
 * Clean Profile Menu Item Modifier without individual card/container backgrounds or borders.
 */
@Composable
fun Modifier.profileMenuItem(
    isDark: Boolean,
    shape: Shape = RoundedCornerShape(12.dp)
): Modifier = this

/**
 * Profile Menu item row:
 * [ ICON in circular translucent accent backdrop ]   Caption
 * No individual cards, no borders, no trailing arrow/chevron.
 * For Dark Mode: subtle colored circular palette-style background behind it, icon itself is WHITE.
 * For Light Mode: subtle colored circular background, icon uses accent color.
 */
@Composable
private fun FrostedMenuItemContent(
    icon: ImageVector,
    title: String,
    accentColor: Color,
    textColor: Color,
    isDark: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Subtle colored circular palette-style background behind the icon
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    color = iconTileColor(icon, accentColor.copy(alpha = if (isDark) 0.22f else 0.14f), isDark),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDark) Color.White else accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = textColor
        )
    }
}

