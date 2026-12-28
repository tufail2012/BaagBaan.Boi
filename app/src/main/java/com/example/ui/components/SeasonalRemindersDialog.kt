package com.example.ui.components

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.BusinessInfoRepository
import com.example.data.SeasonalTask
import com.example.data.SeasonalTaskRepository
import com.example.ui.animation.DisablePlatformOverscroll
import com.example.ui.animation.iosElasticOverscroll
import com.example.ui.animation.iosSwipeBack
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.WallpaperScreen
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appDialogShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.boostTextWeight
import com.example.ui.theme.getAppDimBackgroundBrush
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.layerBackdrop
import com.example.ui.components.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

private val MONTH_NAMES = DateFormatSymbols().months.take(12)
private val SHORT_MONTH_NAMES = DateFormatSymbols().shortMonths.take(12)

private val SeasonalEmerald = Color(0xFF10B981)
private val SeasonalAmber = Color(0xFFF59E0B)
private val SeasonalSky = Color(0xFF0EA5E9)
private val SeasonalViolet = Color(0xFF8B5CF6)
private val SeasonalWhatsApp = Color(0xFF22C55E)

private enum class SeasonalChecklistFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed")
}

private fun currentSeasonLabel(): Pair<String, String> {
    val cal = Calendar.getInstance()
    val monthIdx = cal.get(Calendar.MONTH).coerceIn(0, 11)
    val monthName = MONTH_NAMES[monthIdx]
    val season = when (monthIdx + 1) {
        12, 1, 2 -> "Winter Dormant"
        3, 4, 5 -> "Spring Bloom"
        6, 7, 8 -> "Summer Care"
        else -> "Autumn Harvest"
    }
    return monthName to season
}

private fun categoryAccentColor(category: String, fallback: Color): Color {
    val c = category.lowercase(Locale.ROOT)
    return when {
        c.contains("prun") -> SeasonalSky
        c.contains("graft") -> SeasonalViolet
        c.contains("spray") -> SeasonalAmber
        c.contains("fertil") -> SeasonalEmerald
        c.contains("harvest") -> Color(0xFFEC4899)
        c.contains("irrig") -> Color(0xFF06B6D4)
        else -> fallback
    }
}

private fun shareSeasonalTaskViaWhatsApp(
    context: android.content.Context,
    task: SeasonalTask,
    businessName: String,
    dateFormatted: String
) {
    val biz = businessName.trim().ifBlank { "BaagBaan Boi" }
    val title = task.title.ifBlank { task.category.ifBlank { "Orchard Task" } }
    val notesLine = if (task.notes.isNotBlank()) "\n\nNotes: ${task.notes}" else ""
    val message = "Asalamualaikum,\n\nSeasonal orchard reminder from $biz:\n\n" +
        "• Task: $title\n" +
        (if (task.category.isNotBlank()) "• Category: ${task.category}\n" else "") +
        "• Timing: $dateFormatted$notesLine\n\n" +
        "Wishing you a healthy and prosperous harvest!"

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        val waIntent = Intent(sendIntent).apply { setPackage("com.whatsapp") }
        context.startActivity(waIntent)
    } catch (_: Exception) {
        try {
            val w4bIntent = Intent(sendIntent).apply { setPackage("com.whatsapp.w4b") }
            context.startActivity(w4bIntent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent.createChooser(sendIntent, "Share Orchard Reminder").apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to open sharing app", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeasonalRemindersDialog(
    onDismiss: () -> Unit,
    viewModel: com.example.ui.CropViewModel? = null,
    customPaletteColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val tasks by SeasonalTaskRepository.tasks.collectAsState()
    val businessInfo by BusinessInfoRepository.businessInfo.collectAsState()
    val currentYear = remember { SeasonalCompletionPreferences.currentYear() }
    var completedIds by remember { mutableStateOf(SeasonalCompletionPreferences.getCompletedTaskIdsForYear(context, currentYear)) }
    var selectedFilterName by rememberSaveable { mutableStateOf(SeasonalChecklistFilter.ALL.name) }
    val selectedFilter = remember(selectedFilterName) {
        SeasonalChecklistFilter.entries.firstOrNull { it.name == selectedFilterName } ?: SeasonalChecklistFilter.ALL
    }

    var taskToEdit by remember { mutableStateOf<SeasonalTask?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var taskToDelete by remember { mutableStateOf<SeasonalTask?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val completedCount = remember(tasks, completedIds) { tasks.count { completedIds.contains(it.id) } }
    val pendingCount = (tasks.size - completedCount).coerceAtLeast(0)
    val filteredTasks = remember(tasks, completedIds, selectedFilter) {
        when (selectedFilter) {
            SeasonalChecklistFilter.ALL -> tasks
            SeasonalChecklistFilter.PENDING -> tasks.filter { !completedIds.contains(it.id) }
            SeasonalChecklistFilter.COMPLETED -> tasks.filter { completedIds.contains(it.id) }
        }
    }

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled

    val vmAccentHex by (viewModel?.accentColorHex ?: remember { MutableStateFlow(null) }).collectAsState()
    val isMaterialLookSeasonal = MaterialLookPreference.enabled
    val isLiquidGlassSeasonal = LiquidGlassPreference.enabled
    val useRealGlassSeasonal = !isMaterialLookSeasonal &&
        isLiquidGlassSeasonal &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS)
    val materialSeasonalPrimary = MaterialTheme.colorScheme.primary
    val parsedPaletteColor = remember(vmAccentHex, customPaletteColor, isMaterialLookSeasonal, materialSeasonalPrimary) {
        if (isMaterialLookSeasonal) return@remember materialSeasonalPrimary
        if (customPaletteColor != null) return@remember customPaletteColor
        val hex = vmAccentHex
        if (hex != null) {
            try {
                Color(android.graphics.Color.parseColor(hex))
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    val seasonalAccent = parsedPaletteColor ?: MaterialTheme.colorScheme.primary
    val seasonalBgColor = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val seasonalBgBrush = remember(isDark, isAmoled, seasonalAccent, isMaterialLookSeasonal, seasonalBgColor) {
        if (isMaterialLookSeasonal) SolidColor(seasonalBgColor)
        else getAppDimBackgroundBrush(seasonalAccent, isDark = isDark)
    }
    val fallbackSurfaceColor = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
    val fallbackBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

    val wpActive = isWallpaperActiveFor(WallpaperScreen.REMINDERS, isDark = isDark, isAmoled = isAmoled)
    val paintBgColor = if (wpActive) Color.Transparent else seasonalBgColor
    val seasonalListState = rememberLazyListState()
    val seasonalHazeState = remember { HazeState() }
    val seasonalPaintBackdrop: ContentDrawScope.() -> Unit = remember(paintBgColor) {
        {
            drawRect(paintBgColor)
            drawContent()
        }
    }
    val seasonalOverlayBackdrop = rememberLayerBackdrop(onDraw = seasonalPaintBackdrop)
    val seasonalCardsBackdrop = rememberLayerBackdrop(onDraw = seasonalPaintBackdrop)
    val isSeasonalCollapsed by rememberIsLargeTitleCollapsed(seasonalListState)
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BackHandler(onBack = onDismiss)

    Box(
        modifier = modifier
            .fillMaxSize()
            .iosSwipeBack(onBack = onDismiss)
            .then(if (wpActive) Modifier else Modifier.background(seasonalBgBrush))
            .testTag("seasonal_reminders_dialog")
    ) {
        // Outer content Box recorded into hazeSource + seasonalOverlayBackdrop for floating overlays outside it.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = seasonalHazeState)
                .layerBackdrop(seasonalOverlayBackdrop)
        ) {
            // Strictly CLOSED background-only sibling Box recorded into seasonalCardsBackdrop (ZERO cycles).
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(seasonalCardsBackdrop)
            ) {
                if (wpActive) {
                    PremiumGlassAmbientBackdrop(
                        accentColor = seasonalAccent,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        screen = WallpaperScreen.REMINDERS
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(seasonalBgBrush)
                    )
                }
            }

            // Scrollable sibling AFTER the closed background Box — cards sample ONLY seasonalCardsBackdrop.
            DisablePlatformOverscroll {
                LazyColumn(
                    state = seasonalListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .iosElasticOverscroll(allowTopPull = true, allowBottomPull = true),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = rememberIosLargeTitleContentTopPadding(),
                        bottom = navBarBottomPadding + 108.dp
                    )
                ) {
                    item(key = "large_title") {
                        IosLargeTitleBlock(
                            title = "Seasonal Reminders",
                            subtitle = "$completedCount of ${tasks.size} done • $currentYear schedule",
                            isCollapsed = isSeasonalCollapsed
                        )
                    }

                    // 1. Flagship 28.dp Seasonal Orchard Progress Hero Card
                    item(key = "seasonal_hero") {
                        SeasonalProgressHeroCard(
                            totalTasks = tasks.size,
                            completedTasks = completedCount,
                            pendingTasks = pendingCount,
                            activeFilter = selectedFilter,
                            year = currentYear,
                            accent = seasonalAccent,
                            isDark = isDarkOrAmoled,
                            isAmoled = isAmoled,
                            backdrop = seasonalCardsBackdrop,
                            onSelectFilter = { filter ->
                                haptics.play(Haptic.Tick, HapticArea.NAV_AND_PILLS)
                                selectedFilterName = filter.name
                            },
                            onAddTask = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                taskToEdit = SeasonalTask(category = "Custom Task")
                                showEditDialog = true
                            }
                        )
                    }

                    if (filteredTasks.isEmpty()) {
                        item(key = "empty_state") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp, bottom = 36.dp)
                                    .recordsCardSurface(
                                        backdrop = seasonalCardsBackdrop,
                                        shape = appCardShape(),
                                        isDark = isDarkOrAmoled,
                                        isAmoled = isAmoled,
                                        activeBorderColor = seasonalAccent.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.16f),
                                        activeBorderWidthDp = 1f
                                    )
                                    .padding(horizontal = 24.dp, vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    ThemedIcon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = when {
                                            tasks.isEmpty() -> "No seasonal tasks configured"
                                            selectedFilter == SeasonalChecklistFilter.COMPLETED -> "No completed tasks yet"
                                            else -> "All seasonal tasks completed!"
                                        },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDarkOrAmoled) Color(0xFFF8FAFC) else Color(0xFF0F172A)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (tasks.isEmpty()) "Tap 'Add Task' or 'Reset' to get started" else "Switch filter pills to view other tasks",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isDarkOrAmoled) Color(0xFFCBD5E1) else Color(0xFF475569)
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredTasks, key = { it.id }) { task ->
                            val isDone = completedIds.contains(task.id)
                            SeasonalTaskCard(
                                task = task,
                                isCompleted = isDone,
                                isDark = isDarkOrAmoled,
                                isAmoled = isAmoled,
                                seasonalAccent = seasonalAccent,
                                backdrop = seasonalCardsBackdrop,
                                onToggleCompleted = { nextDone ->
                                    haptics.play(Haptic.Tick, HapticArea.BUTTONS_AND_ACTIONS)
                                    SeasonalCompletionPreferences.setCompleted(context, task.id, nextDone, currentYear)
                                    completedIds = SeasonalCompletionPreferences.getCompletedTaskIdsForYear(context, currentYear)
                                },
                                onEdit = {
                                    taskToEdit = task
                                    showEditDialog = true
                                },
                                onDelete = {
                                    taskToDelete = task
                                },
                                onShareWhatsApp = { dateFormatted ->
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    shareSeasonalTaskViaWhatsApp(
                                        context = context,
                                        task = task,
                                        businessName = businessInfo.businessName,
                                        dateFormatted = dateFormatted
                                    )
                                },
                                onToggleEnabled = { isEnabled ->
                                    scope.launch {
                                        val updated = task.copy(isEnabled = isEnabled)
                                        SeasonalTaskRepository.addOrUpdateTask(updated, context)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // iOS 27 lineless floating compact top bar with progressive blur scrim
        IosCompactFloatingTopBar(
            title = "Seasonal Reminders",
            isCollapsed = isSeasonalCollapsed,
            onBack = onDismiss,
            hazeState = seasonalHazeState,
            backdrop = seasonalOverlayBackdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            backButtonTestTag = "seasonal_reminders_close_button",
            modifier = Modifier.align(Alignment.TopCenter),
            trailingContent = {
                TextButton(
                    onClick = { showResetConfirm = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("seasonal_reset_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = "Reset Seeds",
                        tint = if (isDarkOrAmoled) Color(0xFFE2E8F0) else Color(0xFF334155),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Reset",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDarkOrAmoled) Color(0xFFE2E8F0) else Color(0xFF334155),
                        maxLines = 1
                    )
                }
            }
        )

        // Bottom Done button offset cleanly left so it never collides with the bottom-right '+' button.
        Button(
            onClick = onDismiss,
            shape = RoundedCornerShape(percent = 50),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 88.dp, bottom = 24.dp)
                .widthIn(min = 160.dp, max = 220.dp)
                .fillMaxWidth()
                .height(48.dp)
                .testTag("seasonal_reminders_done_button")
        ) {
            Text("Done", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        // Compact Bottom-Right Circular '+' Icon Button (Liquid Glass / Material 3 Soft Blur, zero elevation shadow).
        val addFabShape = CircleShape
        val addFabInteractionSource = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 20.dp)
                .pressScale(addFabInteractionSource)
                .size(56.dp)
                .clip(addFabShape)
                .then(
                    when {
                        useRealGlassSeasonal -> Modifier
                            .liquidGlassNav(
                                shape = addFabShape,
                                backdrop = seasonalOverlayBackdrop,
                                area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
                            )
                            .glassEdge(addFabShape, com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS)
                        isMaterialLookSeasonal -> Modifier.material3SoftBlurSurface(
                            backdrop = seasonalOverlayBackdrop,
                            shape = addFabShape,
                            blurRadius = 22.dp,
                            darkAlpha = 0.68f,
                            lightAlpha = 0.78f
                        )
                        else -> Modifier
                            .background(color = fallbackSurfaceColor, shape = addFabShape)
                            .border(width = 0.75.dp, color = fallbackBorderColor, shape = addFabShape)
                    }
                )
                .clickable(
                    interactionSource = addFabInteractionSource,
                    indication = LocalIndication.current,
                    onClick = {
                        taskToEdit = SeasonalTask(category = "Custom Task")
                        showEditDialog = true
                    }
                )
                .testTag("seasonal_add_task_button"),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Task",
                tint = if (isMaterialLookSeasonal) MaterialTheme.colorScheme.primary else seasonalAccent,
                modifier = Modifier.size(26.dp)
            )
        }
    }

    // Edit/Add Task Dialog
    val editingTask = taskToEdit
    if (showEditDialog && editingTask != null) {
        SeasonalTaskEditDialog(
            task = editingTask,
            seasonalAccent = seasonalAccent,
            onDismiss = {
                showEditDialog = false
                taskToEdit = null
            },
            onSave = { updatedTask ->
                scope.launch {
                    SeasonalTaskRepository.addOrUpdateTask(updatedTask, context)
                    Toast.makeText(context, "Seasonal reminder saved!", Toast.LENGTH_SHORT).show()
                }
                showEditDialog = false
                taskToEdit = null
            }
        )
    }

    // Delete Confirmation Dialog
    if (taskToDelete != null) {
        MorphAlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Delete Seasonal Task?") },
            text = { Text("Are you sure you want to remove '${taskToDelete?.title}' from your annual schedule?") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = taskToDelete?.id
                        taskToDelete = null
                        if (id != null) {
                            scope.launch {
                                SeasonalTaskRepository.deleteTask(id, context)
                                Toast.makeText(context, "Task removed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("seasonal_delete_confirm_button")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Reset Confirmation Dialog
    if (showResetConfirm) {
        MorphAlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset to Default Seeds?") },
            text = { Text("This will restore the 5 default orchard categories (Pruning, Grafting, Spraying, Fertilizing, Harvest). Your current edits will be replaced.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        scope.launch {
                            SeasonalTaskRepository.saveTasks(SeasonalTask.DEFAULT_SEEDS, context)
                            Toast.makeText(context, "Restored default seasonal categories!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("seasonal_reset_confirm_button")
                ) {
                    Text("Reset")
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
private fun SeasonalProgressHeroCard(
    totalTasks: Int,
    completedTasks: Int,
    pendingTasks: Int,
    activeFilter: SeasonalChecklistFilter,
    year: Int,
    accent: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop?,
    onSelectFilter: (SeasonalChecklistFilter) -> Unit,
    onAddTask: () -> Unit
) {
    val cardShape = RoundedCornerShape(28.dp)
    val (monthName, seasonName) = remember { currentSeasonLabel() }
    val progressTarget = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(550, easing = EaseOutCubic),
        label = "seasonalOrchardProgress"
    )
    val pct = (progressTarget * 100f).toInt().coerceIn(0, 100)
    val textPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = accent.copy(alpha = if (isDark) 0.28f else 0.18f),
                activeBorderWidthDp = 1f
            )
            .clip(cardShape)
            .testTag("seasonal_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Active Season / Month Pill + Quick Add Task
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent.copy(alpha = if (isDark) 0.22f else 0.13f),
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$monthName • $seasonName",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    color = accent,
                    shape = CircleShape,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onAddTask)
                        .testTag("seasonal_hero_add_task")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Task",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Add Task",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Progress Figure & Ratio Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "$year Orchard Checklist",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary
                    )
                    Text(
                        text = "$completedTasks / $totalTasks done",
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = boostTextWeight(FontWeight.ExtraBold, LocalFontVisibilityLevel.current),
                            color = textPrimary,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
                Text(
                    text = "$pct% • $pendingTasks left",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SeasonalEmerald,
                        fontFeatureSettings = "tnum"
                    )
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(SeasonalEmerald)
                )
            }

            // Filter Pills: All | Pending | Completed
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(SeasonalChecklistFilter.entries, key = { it.name }) { filter ->
                    val count = when (filter) {
                        SeasonalChecklistFilter.ALL -> totalTasks
                        SeasonalChecklistFilter.PENDING -> pendingTasks
                        SeasonalChecklistFilter.COMPLETED -> completedTasks
                    }
                    val isSelected = activeFilter == filter
                    val pillAccent = when (filter) {
                        SeasonalChecklistFilter.COMPLETED -> SeasonalEmerald
                        SeasonalChecklistFilter.PENDING -> SeasonalAmber
                        SeasonalChecklistFilter.ALL -> accent
                    }
                    val useRealGlassFilter = LiquidGlassPreference.enabled &&
                        !MaterialLookPreference.enabled &&
                        isGlassSupported() &&
                        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.DASHBOARD_AND_TOOLS) &&
                        backdrop != null
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .then(
                                when {
                                    isSelected -> Modifier
                                        .background(pillAccent, CircleShape)
                                        .border(0.75.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                    useRealGlassFilter -> Modifier
                                        .liquidGlassNav(
                                            shape = CircleShape,
                                            backdrop = backdrop,
                                            area = LiquidGlassArea.DASHBOARD_AND_TOOLS
                                        )
                                        .border(
                                            0.75.dp,
                                            Color.White.copy(alpha = if (isDark) 0.22f else 0.55f),
                                            CircleShape
                                        )
                                    else -> Modifier
                                        .background(
                                            if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f),
                                            CircleShape
                                        )
                                        .border(
                                            0.6.dp,
                                            if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f),
                                            CircleShape
                                        )
                                }
                            )
                            .clickable { onSelectFilter(filter) }
                            .testTag("seasonal_filter_${filter.name.lowercase(Locale.ROOT)}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${filter.label} ($count)",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) Color.White else textSecondary,
                                fontFeatureSettings = "tnum"
                            ),
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonalTaskCard(
    task: SeasonalTask,
    isCompleted: Boolean,
    isDark: Boolean,
    isAmoled: Boolean,
    seasonalAccent: Color,
    backdrop: Backdrop?,
    onToggleCompleted: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onShareWhatsApp: (String) -> Unit,
    onToggleEnabled: (Boolean) -> Unit
) {
    val monthVal = task.reminderMonth
    val dayVal = task.reminderDay
    val hasDate = monthVal != null && monthVal in 1..12 && dayVal != null && dayVal in 1..31
    val dateFormatted = if (hasDate && monthVal != null) {
        val monthStr = MONTH_NAMES[(monthVal - 1).coerceIn(0, 11)]
        "$monthStr $dayVal"
    } else {
        "No date set"
    }
    val catColor = remember(task.category, seasonalAccent) { categoryAccentColor(task.category, seasonalAccent) }
    val checkBg by animateColorAsState(
        targetValue = if (isCompleted) SeasonalEmerald else Color.Transparent,
        animationSpec = tween(220),
        label = "seasonalCheckBg"
    )
    val checkBorder by animateColorAsState(
        targetValue = if (isCompleted) SeasonalEmerald else (if (isDark) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.25f)),
        animationSpec = tween(220),
        label = "seasonalCheckBorder"
    )
    val cardShape = appCardShape()
    val cardTintColor = if (isCompleted) SeasonalEmerald else catColor

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .recordsCardSurface(
                backdrop = backdrop,
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                activeBorderColor = cardTintColor.copy(alpha = if (isDark) 0.30f else 0.22f),
                activeBorderWidthDp = 1f
            )
            .clip(cardShape)
            .clickable { onEdit() }
            .testTag("seasonal_task_card_${task.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Animated Completion Checkbox (48.dp touch target)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onToggleCompleted(!isCompleted) }
                        .testTag("seasonal_task_checkbox_${task.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(checkBg)
                            .border(width = 2.dp, color = checkBorder, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            ThemedIcon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Mark incomplete",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Category Badge + Title
                Column(modifier = Modifier.weight(1f)) {
                    if (task.category.isNotBlank()) {
                        Surface(
                            color = catColor.copy(alpha = if (isDark) 0.22f else 0.13f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = task.category,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = catColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Text(
                        text = task.title.ifBlank { task.category.ifBlank { "Untitled Task" } },
                        fontWeight = boostTextWeight(FontWeight.Bold, LocalFontVisibilityLevel.current),
                        fontSize = 15.sp,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        color = when {
                            isCompleted -> if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                            task.isEnabled -> if (isDark) Color.White else Color(0xFF0F172A)
                            else -> if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                GlassRefractToggle(
                    checked = task.isEnabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("seasonal_task_switch_${task.id}"),
                    description = task.title.ifBlank { task.category.ifBlank { "Untitled Task" } },
                    activeColor = catColor,
                    inactiveColor = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0),
                    backdrop = backdrop
                )
            }

            if (task.notes.isNotBlank()) {
                Text(
                    text = task.notes,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 48.dp)
                )
            }

            // Bottom Row: Due Date Chip + Recurring + Share via WhatsApp + Edit/Delete (48.dp targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = if (isDark) Color(0xFF1E293B).copy(alpha = 0.85f) else Color(0xFFF1F5F9),
                        shape = CircleShape,
                        border = BorderStroke(
                            width = 0.75.dp,
                            color = if (hasDate) catColor.copy(alpha = 0.35f) else Color.Gray.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ThemedIcon(
                                imageVector = if (hasDate) Icons.Default.Alarm else Icons.Default.AlarmOff,
                                contentDescription = null,
                                tint = if (hasDate) catColor else (if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = dateFormatted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (hasDate) (if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)) else (if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)),
                                maxLines = 1
                            )
                            if (task.recurring && hasDate) {
                                ThemedIcon(
                                    imageVector = Icons.Default.EventRepeat,
                                    contentDescription = "Yearly Recurring",
                                    tint = catColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    // 1-tap Share via WhatsApp pill
                    Surface(
                        color = SeasonalWhatsApp.copy(alpha = if (isDark) 0.18f else 0.12f),
                        shape = CircleShape,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { onShareWhatsApp(dateFormatted) }
                            .testTag("seasonal_share_wa_${task.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.Chat,
                                contentDescription = "Share via WhatsApp",
                                tint = SeasonalWhatsApp,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Share",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SeasonalWhatsApp,
                                maxLines = 1
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        ThemedIcon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Task",
                            tint = seasonalAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        ThemedIcon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Task",
                            tint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeasonalTaskEditDialog(
    task: SeasonalTask,
    seasonalAccent: Color,
    onDismiss: () -> Unit,
    onSave: (SeasonalTask) -> Unit
) {
    var title by remember { mutableStateOf(task.title.ifBlank { task.category }) }
    var category by remember { mutableStateOf(task.category) }
    var notes by remember { mutableStateOf(task.notes) }
    var selectedMonth by remember { mutableStateOf(task.reminderMonth) }
    var selectedDay by remember { mutableStateOf(task.reminderDay) }
    var isRecurring by remember { mutableStateOf(task.recurring) }
    var isEnabled by remember { mutableStateOf(task.isEnabled) }

    var showMonthPicker by remember { mutableStateOf(false) }

    val presetCategories = listOf(
        "Dormant Pruning",
        "Grafting Window",
        "Spray Schedule",
        "Fertilizing",
        "Harvest",
        "Irrigation",
        "Thinning",
        "Cover Crop"
    )

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isMaterialLook = MaterialLookPreference.enabled
    val useDialogGlass = LiquidGlassPreference.enabled &&
        !isMaterialLook &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.MENUS_AND_DIALOGS)
    val dialogBaseBg = when {
        isAmoled -> Color(0xFF0E1015)
        isDark -> Color(0xFF151820)
        else -> MaterialTheme.colorScheme.surface
    }
    val dialogPaint: ContentDrawScope.() -> Unit = remember(dialogBaseBg) {
        {
            drawRect(dialogBaseBg)
            drawContent()
        }
    }
    val dialogBackdrop = rememberLayerBackdrop(onDraw = dialogPaint)
    val dialogShape = appDialogShape()

    MorphDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .clip(dialogShape)
                    .testTag("seasonal_task_edit_dialog")
            ) {
                // Safe in-dialog closed background-only sibling layer (zero cross-window sampling)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .layerBackdrop(dialogBackdrop)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(getAppDimBackgroundBrush(seasonalAccent, isDark = isDark || isAmoled))
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            when {
                                useDialogGlass -> Modifier
                                    .liquidGlassNav(
                                        shape = dialogShape,
                                        backdrop = dialogBackdrop,
                                        isMenu = true,
                                        area = LiquidGlassArea.MENUS_AND_DIALOGS
                                    )
                                    .border(
                                        0.9.dp,
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = if (isDark || isAmoled) 0.30f else 0.78f),
                                                Color.White.copy(alpha = if (isDark || isAmoled) 0.08f else 0.24f)
                                            )
                                        ),
                                        dialogShape
                                    )
                                isMaterialLook -> Modifier.material3SoftBlurSurface(
                                    backdrop = dialogBackdrop,
                                    shape = dialogShape,
                                    blurRadius = 24.dp,
                                    darkAlpha = 0.76f,
                                    lightAlpha = 0.86f
                                )
                                else -> Modifier
                                    .background(dialogBaseBg, dialogShape)
                                    .border(
                                        0.75.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                        dialogShape
                                    )
                            }
                        )
                ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (task.id.startsWith("seed_")) "Edit Seasonal Task" else "Seasonal Task",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = onDismiss) {
                            ThemedIcon(imageVector = Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }

                // Category selection chips
                item {
                    Text(
                        text = "Category",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        presetCategories.forEach { cat ->
                            FilterChip(
                                selected = category.equals(cat, ignoreCase = true),
                                onClick = {
                                    category = cat
                                    if (title.isBlank() || presetCategories.contains(title)) {
                                        title = cat
                                    }
                                },
                                label = { Text(cat, fontSize = 11.sp) },
                                shape = appSmallShape(),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }

                // Task Title
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Task Title") },
                        placeholder = { Text("e.g. Dormant Oil Spray (HMO)") },
                        shape = appInputShape(),
                        colors = elevatedInputFieldColors(accentColor = seasonalAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seasonal_title_input")
                    )
                }

                // Annual Timing / Date Selector (Month + Day)
                item {
                    Text(
                        text = "Annual Timing (Month & Day)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val selMonth = selectedMonth
                    val dateText = if (selMonth != null && selectedDay != null) {
                        "${MONTH_NAMES[(selMonth - 1).coerceIn(0, 11)]} $selectedDay (Every Year)"
                    } else {
                        "Tap to set reminder date"
                    }

                    Card(
                        shape = appMediumShape(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMonthPicker = !showMonthPicker }
                            .testTag("seasonal_date_selector_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ThemedIcon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = dateText,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = if (selectedMonth != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (selectedMonth != null) "Yearly alarm fires automatically" else "No annual date selected",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (selectedMonth != null && selectedDay != null) {
                                TextButton(
                                    onClick = {
                                        selectedMonth = null
                                        selectedDay = null
                                    }
                                ) {
                                    Text("Clear", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Inline Month & Day Picker if open
                if (showMonthPicker) {
                    item {
                        Card(
                            shape = appMediumShape(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "1. Select Month",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    for (m in 1..12) {
                                        val isSel = selectedMonth == m
                                        Box(
                                            modifier = Modifier
                                                .clip(appSmallShape())
                                                .background(
                                                    if (isSel) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surface
                                                )
                                                .clickable {
                                                    selectedMonth = m
                                                    if (selectedDay == null) selectedDay = 1
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = SHORT_MONTH_NAMES[m - 1],
                                                fontSize = 11.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                selectedMonth?.let { activeMonth ->
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "2. Select Day in ${MONTH_NAMES[(activeMonth - 1).coerceIn(0, 11)]}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    val maxDays = Calendar.getInstance().apply {
                                        set(Calendar.MONTH, (activeMonth - 1).coerceIn(0, 11))
                                    }.getActualMaximum(Calendar.DAY_OF_MONTH)

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        for (d in 1..maxDays) {
                                            val isSel = selectedDay == d
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSel) MaterialTheme.colorScheme.secondary
                                                        else MaterialTheme.colorScheme.surface
                                                    )
                                                    .clickable { selectedDay = d }
                                                    .padding(4.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "$d",
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSel) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Notes Field
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Timing Details & Notes") },
                        placeholder = { Text("e.g. Apply 2% HMO spray right after pruning when daytime temperature stays above 5°C.") },
                        minLines = 3,
                        maxLines = 5,
                        shape = appInputShape(),
                        colors = elevatedInputFieldColors(accentColor = seasonalAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seasonal_notes_input")
                    )
                }

                // Toggles: Recurring & Enabled
                item {
                    Card(
                        shape = appMediumShape(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Recurring Annual Alarm", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("Recompute and alert every year on this date", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                GlassRefractToggle(
                                    checked = isRecurring,
                                    onCheckedChange = { isRecurring = it },
                                    modifier = Modifier.testTag("seasonal_recurring_switch"),
                                    description = "Recurring Annual Alarm",
                                    activeColor = seasonalAccent,
                                    backdrop = dialogBackdrop
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Enable Reminder", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("Turn alarm active/inactive without deleting", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                GlassRefractToggle(
                                    checked = isEnabled,
                                    onCheckedChange = { isEnabled = it },
                                    modifier = Modifier.testTag("seasonal_enabled_switch"),
                                    description = "Enable Reminder",
                                    activeColor = seasonalAccent,
                                    backdrop = dialogBackdrop
                                )
                            }
                        }
                    }
                }

                // Action Buttons (Cancel / Save)
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = appInputShape(),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                val updated = task.copy(
                                    category = category.trim(),
                                    title = title.trim().ifBlank { category.trim().ifBlank { "Seasonal Task" } },
                                    notes = notes.trim(),
                                    reminderMonth = selectedMonth,
                                    reminderDay = selectedDay,
                                    recurring = isRecurring,
                                    isEnabled = isEnabled,
                                    updatedAt = System.currentTimeMillis()
                                )
                                onSave(updated)
                            },
                            shape = appInputShape(),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("seasonal_save_task_button")
                        ) {
                            ThemedIcon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Task")
                        }
                    }
                }
            }
            }
        }
    }
}
}
