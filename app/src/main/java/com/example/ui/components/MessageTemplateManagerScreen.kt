package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.MessageTemplate
import com.example.data.MessageTemplateRepository
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.components.security.LocalWallpaperScreen
import com.example.ui.components.security.settingsLiquidGlassSurface
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch

@Composable
fun MessageTemplateManagerScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onNavigateBack)
    val haptics = rememberHaptics()

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val flatBgColor = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val flatCardContainerColor = if (isAmoled) Color(0xFF121215) else MaterialTheme.colorScheme.surfaceContainerLow
    val flatCardBorder = BorderStroke(
        width = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.35f else 0.5f)
    )
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val templatesState by MessageTemplateRepository.templatesState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var editingTemplate by remember { mutableStateOf<MessageTemplate?>(null) }

    val allCategories = remember {
        listOf("All") + MessageTemplateRepository.DEFINED_TEMPLATES.map { it.category }.distinct()
    }

    val filteredTemplates = remember(searchQuery, selectedCategory, templatesState) {
        MessageTemplateRepository.DEFINED_TEMPLATES.filter { t ->
            val matchesCat = selectedCategory == "All" || t.category.equals(selectedCategory, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                t.name.contains(searchQuery, ignoreCase = true) ||
                t.description.contains(searchQuery, ignoreCase = true) ||
                t.category.contains(searchQuery, ignoreCase = true) ||
                t.supportedPlaceholders.any { tag ->
                    tag.contains(searchQuery, ignoreCase = true) ||
                        friendlyPlaceholderLabel(tag).contains(searchQuery, ignoreCase = true)
                }
            matchesCat && matchesSearch
        }
    }

    val wpActive = isWallpaperActiveFor(WallpaperScreen.BUSINESS_AND_TEMPLATES, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else flatBgColor
    val templateListState = rememberLazyListState()
    val templateHazeState = remember { HazeState() }
    val isTemplateCollapsed by rememberIsLargeTitleCollapsed(templateListState)
    val searchPillShape = RoundedCornerShape(percent = 50)
    val cardShape = RoundedCornerShape(20.dp)

    androidx.compose.runtime.CompositionLocalProvider(
        com.example.ui.components.LocalAppGlassHazeState provides (if (com.example.ui.theme.isRealGlassActive()) templateHazeState else null)
    ) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paintBgColor)
            .testTag("message_template_manager_screen")
    ) {
        // Background (zIndex=0f) + scrollable list (zIndex=1f) captured separately for floating pill header & blur scrim.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(paintBgColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paintBgColor)
                    .then(
                        if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                            Modifier.hazeSource(state = templateHazeState, zIndex = 0f)
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = MaterialTheme.colorScheme.primary,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.BUSINESS_AND_TEMPLATES
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(paintBgColor))
                }
            }
            CompositionLocalProvider(
                LocalWallpaperScreen provides WallpaperScreen.BUSINESS_AND_TEMPLATES
            ) {
            LazyColumn(
                state = templateListState,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (com.example.ui.theme.MaterialLookPreference.enabled || com.example.ui.theme.isRealGlassActive()) {
                            Modifier.hazeSource(state = templateHazeState, zIndex = 1f)
                        } else {
                            Modifier
                        }
                    ),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = rememberIosLargeTitleContentTopPadding(),
                    bottom = navBarBottomPadding + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "large_title") {
                    IosLargeTitleBlock(
                        title = "Message Templates",
                        subtitle = "${filteredTemplates.size} ${if (filteredTemplates.size == 1) "template" else "templates"}",
                        isCollapsed = isTemplateCollapsed
                    )
                }

                // Sleek Pill Search Bar
                item(key = "search_bar") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .settingsLiquidGlassSurface(
                                shape = searchPillShape,
                                isDark = isDark,
                                isAmoled = isAmoled,
                                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search templates...",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("template_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    haptics.play(Haptic.Tick)
                                    searchQuery = ""
                                }) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Category Filter Pills
                item(key = "category_chips") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(allCategories, key = { it }) { cat ->
                            val isSelected = cat == selectedCategory
                            val chipBg by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    flatCardContainerColor
                                },
                                animationSpec = tween(160),
                                label = "CategoryChipBg"
                            )
                            val chipContentColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = tween(160),
                                label = "CategoryChipFg"
                            )
                            val chipBorder = if (isSelected) {
                                null
                            } else {
                                flatCardBorder
                            }

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(38.dp)
                                    .clip(searchPillShape)
                                    .background(chipBg, searchPillShape)
                                    .then(
                                        if (chipBorder != null) {
                                            Modifier.border(chipBorder, searchPillShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable {
                                        haptics.play(Haptic.Select)
                                        selectedCategory = cat
                                    }
                                    .padding(horizontal = 16.dp)
                                    .testTag("category_chip_$cat"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = chipContentColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Empty State
                if (filteredTemplates.isEmpty()) {
                    item(key = "empty_state") {
                        Card(
                            shape = cardShape,
                            colors = CardDefaults.cardColors(containerColor = flatCardContainerColor),
                            border = flatCardBorder,
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.18f else 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = "No templates found",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Try a different keyword or switch back to All categories.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = {
                                        haptics.play(Haptic.Tap)
                                        searchQuery = ""
                                        selectedCategory = "All"
                                    }
                                ) {
                                    Text("Clear filters", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                } else {
                    items(filteredTemplates, key = { it.id }) { template ->
                        val currentText = templatesState[template.id] ?: template.defaultText
                        val isCustomized = currentText != template.defaultText
                        val previewText = remember(template.id, currentText) {
                            buildReadableTemplatePreview(template, currentText)
                        }

                        TemplateSummaryCard(
                            template = template,
                            previewText = previewText,
                            isCustomized = isCustomized,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            containerColor = flatCardContainerColor,
                            border = if (isCustomized) {
                                BorderStroke(
                                    0.75.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = if (isAmoled) 0.55f else 0.45f)
                                )
                            } else {
                                flatCardBorder
                            },
                            shape = cardShape,
                            onClick = {
                                haptics.play(Haptic.Tap)
                                editingTemplate = template
                            }
                        )
                    }
                }
            }
            }
        }

        // iOS 27 lineless floating compact top bar with progressive blur scrim
        IosCompactFloatingTopBar(
            title = "Message Templates",
            isCollapsed = isTemplateCollapsed,
            onBack = onNavigateBack,
            hazeState = templateHazeState,
                        isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "back_button_templates",
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }

    // Friendly Template Editor Dialog
    editingTemplate?.let { template ->
        TemplateEditorDialog(
            template = template,
            onDismiss = { editingTemplate = null }
        )
    }
    }
}

@Composable
private fun TemplateSummaryCard(
    template: MessageTemplate,
    previewText: String,
    isCustomized: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    containerColor: Color,
    border: BorderStroke,
    shape: CornerBasedShape,
    onClick: () -> Unit
) {
    val (badgeBg, badgeFg) = remember(template.category, isDark) {
        categoryBadgeColors(template.category, isDark)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .settingsLiquidGlassSurface(
                shape = shape,
                isDark = isDark,
                isAmoled = isAmoled,
                area = LiquidGlassArea.DASHBOARD_AND_TOOLS
            )
            .then(
                if (isCustomized) Modifier.border(border, shape) else Modifier
            )
            .clickable(onClick = onClick)
            .testTag("template_card_${template.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Category pill + optional Edited pill + chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(percent = 50)
                    ) {
                        Text(
                            text = template.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    if (isCustomized) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.12f),
                            shape = RoundedCornerShape(percent = 50)
                        ) {
                            Text(
                                text = "Edited",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                ThemedIcon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Edit ${template.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // 2. Title + 1-line description
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = template.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (template.description.isNotBlank()) {
                    Text(
                        text = template.description,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 3. Human-readable 2-line preview with sample data
            Surface(
                color = if (isAmoled) {
                    Color(0xFF1A1A1F)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (isDark) 0.45f else 0.55f)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = previewText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
fun TemplateEditorDialog(
    template: MessageTemplate,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()

    val surfaceColor = if (isAmoled) Color(0xFF121215) else MaterialTheme.colorScheme.surfaceContainerLow
    val surfaceBorder = BorderStroke(
        0.75.dp,
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.35f else 0.5f)
    )

    val initialText = remember(template.id) {
        MessageTemplateRepository.getTemplateText(template.id)
    }
    var draftValue by remember(template.id) {
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }
    var activeTab by remember(template.id) { mutableIntStateOf(0) } // 0 = Edit Message, 1 = Preview
    var isSaving by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val isModified = draftValue.text != template.defaultText

    val livePreview = remember(draftValue.text, template.id) {
        MessageTemplateRepository.renderTemplate(
            templateId = template.id,
            data = template.sampleData,
            customTemplateString = draftValue.text
        )
    }

    val insertSmartField: (String) -> Unit = { tag ->
        val token = "{{$tag}}"
        val current = draftValue
        val start = current.selection.min.coerceIn(0, current.text.length)
        val end = current.selection.max.coerceIn(0, current.text.length)
        val newText = buildString {
            append(current.text.substring(0, start))
            append(token)
            append(current.text.substring(end))
        }
        val newCursor = start + token.length
        haptics.play(Haptic.Tick)
        draftValue = TextFieldValue(
            text = newText,
            selection = TextRange(newCursor)
        )
    }

    MorphDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val dialogShape = RoundedCornerShape(28.dp)
        val isGlassMode = isMorphDialogGlassActive()
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
                .morphDialogGlassSurface(
                    shape = dialogShape,
                    solidFallbackColor = surfaceColor
                )
                .testTag("template_editor_dialog"),
            shape = dialogShape,
            color = if (isGlassMode) Color.Transparent else surfaceColor,
            border = if (isGlassMode) null else surfaceBorder,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = template.name,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${template.category} message",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSaving
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Segmented Pill Switch: Edit Message | Preview
                EditorSegmentedSwitch(
                    selectedIndex = activeTab,
                    onSelect = {
                        haptics.play(Haptic.Select)
                        activeTab = it
                    },
                    isDark = isDark,
                    isAmoled = isAmoled
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Body
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                    },
                    modifier = Modifier.weight(1f),
                    label = "TemplateEditorTab"
                ) { tab ->
                    if (tab == 0) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Clean multi-line message editor (normal font, cursor-aware)
                            OutlinedTextField(
                                value = draftValue,
                                onValueChange = { draftValue = it },
                                placeholder = {
                                    Text(
                                        text = "Write your message here...",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 190.dp, max = 340.dp)
                                    .testTag("template_raw_text_input"),
                                shape = RoundedCornerShape(16.dp),
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = if (isAmoled) {
                                        Color(0xFF1A1A1F)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    unfocusedContainerColor = if (isAmoled) {
                                        Color(0xFF18181D)
                                    } else {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                    },
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                        alpha = if (isAmoled) 0.4f else 0.65f
                                    )
                                )
                            )

                            // Insert Smart Field section
                            if (template.supportedPlaceholders.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Insert Smart Field",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Tap any field below to insert it at your cursor.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        template.supportedPlaceholders.forEach { tag ->
                                            val friendlyLabel = remember(tag) {
                                                friendlyPlaceholderLabel(tag)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(percent = 50))
                                                    .background(
                                                        color = MaterialTheme.colorScheme.primary.copy(
                                                            alpha = if (isDark) 0.18f else 0.1f
                                                        ),
                                                        shape = RoundedCornerShape(percent = 50)
                                                    )
                                                    .border(
                                                        width = 0.75.dp,
                                                        color = MaterialTheme.colorScheme.primary.copy(
                                                            alpha = if (isDark) 0.35f else 0.25f
                                                        ),
                                                        shape = RoundedCornerShape(percent = 50)
                                                    )
                                                    .clickable { insertSmartField(tag) }
                                                    .padding(horizontal = 12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    ThemedIcon(
                                                        imageVector = Icons.Default.Add,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = friendlyLabel,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    } else {
                        // Preview Mode: Realistic WhatsApp-style message bubble
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sample WhatsApp preview",
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )

                                TextButton(
                                    onClick = {
                                        haptics.play(Haptic.Success)
                                        clipboardManager.setText(AnnotatedString(livePreview))
                                        Toast.makeText(context, "Preview copied", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Copy Preview",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Chat backdrop container
                            val chatBackdropColor = if (isAmoled) {
                                Color(0xFF0B0E0D)
                            } else if (isDark) {
                                Color(0xFF0F1714)
                            } else {
                                Color(0xFFECE5DD)
                            }
                            val bubbleColor = if (isDark) {
                                Color(0xFF005C4B)
                            } else {
                                Color(0xFFE7FFDB)
                            }
                            val bubbleTextColor = if (isDark) {
                                Color(0xFFE9EDEF)
                            } else {
                                Color(0xFF111B21)
                            }
                            val bubbleMetaColor = if (isDark) {
                                Color(0xFF9FB8B1)
                            } else {
                                Color(0xFF667781)
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(chatBackdropColor)
                                    .padding(14.dp)
                            ) {
                                Surface(
                                    color = bubbleColor,
                                    shape = RoundedCornerShape(
                                        topStart = 18.dp,
                                        topEnd = 4.dp,
                                        bottomStart = 18.dp,
                                        bottomEnd = 18.dp
                                    ),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier
                                        .fillMaxWidth(0.94f)
                                        .align(Alignment.CenterEnd)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(
                                            start = 14.dp,
                                            end = 14.dp,
                                            top = 12.dp,
                                            bottom = 8.dp
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        SelectionContainer {
                                            Text(
                                                text = livePreview.ifBlank { "Your message preview will appear here." },
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp,
                                                color = bubbleTextColor
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.align(Alignment.End),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "10:30 AM",
                                                fontSize = 11.sp,
                                                color = bubbleMetaColor
                                            )
                                            ThemedIcon(
                                                imageVector = Icons.Default.DoneAll,
                                                contentDescription = "Read",
                                                tint = Color(0xFF53BDEB),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.3f else 0.45f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                // Clean Bottom Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { showResetConfirm = true },
                        enabled = !isSaving && isModified
                    ) {
                        val resetTint = if (isModified && !isSaving) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        }
                        ThemedIcon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = null,
                            tint = resetTint,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Reset",
                            color = resetTint,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            enabled = !isSaving
                        ) {
                            Text(
                                text = "Cancel",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = {
                                isSaving = true
                                coroutineScope.launch {
                                    try {
                                        val result = MessageTemplateRepository.saveTemplate(
                                            templateId = template.id,
                                            newContent = draftValue.text,
                                            context = context
                                        )
                                        if (result.isSuccess) {
                                            haptics.play(Haptic.Success)
                                            Toast.makeText(context, "Template saved", Toast.LENGTH_SHORT).show()
                                            onDismiss()
                                        } else {
                                            haptics.play(Haptic.Error)
                                            Toast.makeText(
                                                context,
                                                "Failed to save: ${result.exceptionOrNull()?.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    } catch (e: Exception) {
                                        haptics.play(Haptic.Error)
                                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                    } finally {
                                        isSaving = false
                                    }
                                }
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(percent = 50),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            modifier = Modifier.testTag("save_template_button")
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = if (isSaving) "Saving..." else "Save",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        MorphAlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset to Default?") },
            text = {
                Text("This restores the original wording for '${template.name}'. Your edits will be cleared.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        val resetText = template.defaultText
                        draftValue = TextFieldValue(
                            text = resetText,
                            selection = TextRange(resetText.length)
                        )
                        coroutineScope.launch {
                            try {
                                MessageTemplateRepository.resetTemplate(template.id, context)
                                haptics.play(Haptic.Success)
                                Toast.makeText(context, "Reset to default wording", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                haptics.play(Haptic.Error)
                                Toast.makeText(context, "Error resetting: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Reset",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun EditorSegmentedSwitch(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    isDark: Boolean,
    isAmoled: Boolean
) {
    val isMaterialLook = MaterialLookPreference.enabled
    val visLevel = com.example.ui.theme.LocalFontVisibilityLevel.current
    val activeColor = if (isMaterialLook) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        adaptiveGlassPillAccent(
            accent = MaterialTheme.colorScheme.primary,
            isDarkOrAmoled = isDark || isAmoled
        )
    }
    val inactiveColor = when {
        isMaterialLook -> MaterialTheme.colorScheme.onSurfaceVariant
        isDark || isAmoled -> Color.White.copy(alpha = com.example.ui.theme.boostMutedAlpha(0.68f, visLevel))
        else -> Color(0xFF0F172A).copy(alpha = com.example.ui.theme.boostMutedAlpha(0.62f, visLevel))
    }
    val options = remember {
        listOf(
            "Edit Message" to Icons.Outlined.Edit,
            "Preview" to Icons.Outlined.Visibility
        )
    }

    RealGlassPillBar(
        itemCount = 2,
        selectedIndex = selectedIndex.coerceIn(0, 1),
        onSelect = onSelect,
        onSelectFromDrag = onSelect,
        testTags = listOf("template_tab_edit", "template_tab_preview"),
        hazeState = LocalAppGlassHazeState.current,
        accentColor = MaterialTheme.colorScheme.primary,
        barHeight = 44.dp,
        modifier = Modifier.fillMaxWidth(),
        tabContent = { index, isSelected, scale ->
            val (label, icon) = options[index]
            val fg by animateColorAsState(
                targetValue = if (isSelected) activeColor else inactiveColor,
                animationSpec = if (isMaterialLook) com.example.ui.theme.ExpressiveSprings.effects() else tween(160),
                label = "SegmentFg_$index"
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    fontSize = 13.5.sp,
                    fontWeight = com.example.ui.theme.boostTextWeight(
                        if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        visLevel
                    ),
                    color = fg,
                    maxLines = 1
                )
            }
        }
    )
}

private fun buildReadableTemplatePreview(
    template: MessageTemplate,
    rawTemplateText: String
): String {
    return MessageTemplateRepository.renderTemplate(
        templateId = template.id,
        data = template.sampleData,
        customTemplateString = rawTemplateText
    )
        .lineSequence()
        .map { it.trim() }
        .filter { line ->
            line.isNotEmpty() && !line.all { ch -> ch == '-' || ch == '=' || ch == '_' }
        }
        .joinToString(" ")
        .ifBlank { "Tap to write your message..." }
}

private fun categoryBadgeColors(category: String, isDark: Boolean): Pair<Color, Color> {
    return when (category) {
        "Bookings" -> if (isDark) {
            Color(0xFF143523) to Color(0xFF86EFAC)
        } else {
            Color(0xFFDCFCE7) to Color(0xFF166534)
        }
        "Payments" -> if (isDark) {
            Color(0xFF1E2247) to Color(0xFFC7D2FE)
        } else {
            Color(0xFFE0E7FF) to Color(0xFF3730A3)
        }
        "Tracking" -> if (isDark) {
            Color(0xFF3D2A0D) to Color(0xFFFDE68A)
        } else {
            Color(0xFFFEF3C7) to Color(0xFF92400E)
        }
        "Attendance" -> if (isDark) {
            Color(0xFF2E1A47) to Color(0xFFD8B4FE)
        } else {
            Color(0xFFF3E8FF) to Color(0xFF6B21A8)
        }
        else -> if (isDark) {
            Color(0xFF23272F) to Color(0xFFCBD5E1)
        } else {
            Color(0xFFE2E8F0) to Color(0xFF334155)
        }
    }
}

private fun friendlyPlaceholderLabel(tag: String): String {
    return when (tag) {
        "farmerName", "farmer_name" -> "Farmer Name"
        "serialNumber", "serial_number" -> "Serial No."
        "totalAmount", "total_amount" -> "Total Amount"
        "amountPaid", "amount_paid" -> "Amount Paid"
        "remainingBalance", "remaining_balance", "balance_due" -> "Balance Due"
        "amountDue", "amount_due" -> "Amount Due"
        "expectedDelivery", "expected_delivery" -> "Delivery Date"
        "bookingDate", "booking_date" -> "Booking Date"
        "contactNumber", "contact_number", "phoneNumber", "phone_number" -> "Phone Number"
        "businessName", "business_name" -> "Business Name"
        "registrationNumber", "registration_number" -> "Reg. No."
        "businessAddress", "business_address" -> "Business Address"
        "businessContact", "business_contact" -> "Business Contact"
        "serviceCategory", "service_category" -> "Category"
        "serviceType", "service_type" -> "Service Type"
        "plantVariety", "plant_variety" -> "Plant Variety"
        "paymentStatus", "payment_status" -> "Payment Status"
        "paymentHistory", "payment_history" -> "Payment History"
        "accountNumber", "account_number" -> "Account No."
        "ifscCode", "ifsc_code" -> "IFSC Code"
        "accountHolderName", "account_holder_name" -> "Account Holder"
        "totalCost", "total_cost" -> "Total Cost"
        "workerName", "worker_name" -> "Worker Name"
        "presentDays", "present_days" -> "Present Days"
        "halfDayDays", "half_day_days" -> "Half Days"
        "absentDays", "absent_days" -> "Absent Days"
        "effectiveDays", "effective_days" -> "Effective Days"
        "dailyRate", "daily_rate" -> "Daily Rate"
        "grossEarnings", "gross_earnings" -> "Gross Earnings"
        "totalAdvance", "total_advance" -> "Total Advance"
        "netBalance", "net_balance" -> "Net Balance"
        "advancePaymentsHistory", "advance_payments_history" -> "Advance History"
        else -> {
            tag
                .replace(Regex("([a-z0-9])([A-Z])"), "$1 $2")
                .replace('_', ' ')
                .trim()
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
                .joinToString(" ") { word ->
                    word.replaceFirstChar { ch ->
                        if (ch.isLowerCase()) ch.titlecase() else ch.toString()
                    }
                }
        }
    }
}
