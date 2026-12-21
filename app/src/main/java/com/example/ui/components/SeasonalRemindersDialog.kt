package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SeasonalTask
import com.example.data.SeasonalTaskRepository
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appDialogShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.ui.theme.getAppDimBackgroundBrush
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import java.text.DateFormatSymbols
import java.util.Calendar

private val MONTH_NAMES = DateFormatSymbols().months.take(12)
private val SHORT_MONTH_NAMES = DateFormatSymbols().shortMonths.take(12)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeasonalRemindersDialog(
    onDismiss: () -> Unit,
    viewModel: com.example.ui.CropViewModel? = null,
    customPaletteColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tasks by SeasonalTaskRepository.tasks.collectAsState()

    var taskToEdit by remember { mutableStateOf<SeasonalTask?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var taskToDelete by remember { mutableStateOf<SeasonalTask?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled

    val vmAccentHex by (viewModel?.accentColorHex ?: kotlinx.coroutines.flow.MutableStateFlow(null)).collectAsState()
    val isMaterialLookSeasonal = MaterialLookPreference.enabled
    val isLiquidGlassSeasonal = LiquidGlassPreference.enabled
    val useRealGlassSeasonal = !isMaterialLookSeasonal &&
        isLiquidGlassSeasonal &&
        isGlassSupported() &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
        )
    val materialSeasonalPrimary = MaterialTheme.colorScheme.primary
    val parsedPaletteColor = remember(vmAccentHex, customPaletteColor, isMaterialLookSeasonal, materialSeasonalPrimary) {
        if (isMaterialLookSeasonal) return@remember materialSeasonalPrimary
        if (customPaletteColor != null) return@remember customPaletteColor
        val hex = vmAccentHex
        if (hex != null) {
            try {
                Color(android.graphics.Color.parseColor(hex))
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    val seasonalAccent = parsedPaletteColor ?: MaterialTheme.colorScheme.primary
    val seasonalBgColor = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val seasonalBgBrush = remember(isDark, isAmoled, seasonalAccent, isMaterialLookSeasonal, seasonalBgColor) {
        if (isMaterialLookSeasonal) {
            SolidColor(seasonalBgColor)
        } else {
            getAppDimBackgroundBrush(seasonalAccent, isDark = isDark)
        }
    }
    val fallbackSurfaceColor = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh
    val fallbackBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

    val seasonalListState = rememberLazyListState()
    val seasonalHazeState = remember { HazeState() }
    val seasonalPaintBackdrop: ContentDrawScope.() -> Unit = remember(seasonalBgColor) {
        {
            drawRect(seasonalBgColor)
            drawContent()
        }
    }
    val seasonalOverlayBackdrop = rememberLayerBackdrop(onDraw = seasonalPaintBackdrop)
    val seasonalScrollOffset by remember {
        derivedStateOf {
            seasonalListState.firstVisibleItemIndex * 200f + seasonalListState.firstVisibleItemScrollOffset
        }
    }
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BackHandler(onBack = onDismiss)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(seasonalBgBrush)
            .testTag("seasonal_reminders_dialog")
    ) {
        // Single parent Box capturing background + scrolling list for header pill, '+' button, and scroll scrim.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = seasonalHazeState)
                .layerBackdrop(seasonalOverlayBackdrop)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(seasonalBgBrush)
            )

            LazyColumn(
                state = seasonalListState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = rememberScrollUnderHeaderTopPadding() + 8.dp,
                    bottom = navBarBottomPadding + 108.dp
                )
            ) {
                item(key = "section_heading") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Orchard Schedule (${tasks.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (isDarkOrAmoled) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                        )
                    }
                }

                if (tasks.isEmpty()) {
                    item(key = "empty_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 96.dp, bottom = 48.dp),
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
                                    text = "No seasonal tasks configured",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDarkOrAmoled) Color(0xFFF8FAFC) else Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap '+' or 'Reset Seeds' to get started",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isDarkOrAmoled) Color(0xFFCBD5E1) else Color(0xFF475569)
                                )
                            }
                        }
                    }
                } else {
                    items(tasks, key = { it.id }) { task ->
                        SeasonalTaskCard(
                            task = task,
                            isDark = isDarkOrAmoled,
                            seasonalAccent = seasonalAccent,
                            onEdit = {
                                taskToEdit = task
                                showEditDialog = true
                            },
                            onDelete = {
                                taskToDelete = task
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

        // Progressive top scroll blur scrim above list and below floating pill header.
        TopHeaderScrollScrim(
            isScrolling = seasonalListState.canScrollBackward,
            scrollOffset = seasonalScrollOffset,
            hazeState = seasonalHazeState,
            isDark = isDark,
            isAmoled = isAmoled,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Dual-Mode Floating Pill Header sampling seasonalOverlayBackdrop.
        val headerShape = RoundedCornerShape(percent = 50)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .align(Alignment.TopCenter)
                .clip(headerShape)
                .then(
                    when {
                        useRealGlassSeasonal -> Modifier
                            .liquidGlassNav(
                                shape = headerShape,
                                backdrop = seasonalOverlayBackdrop,
                                area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
                            )
                            .glassEdge(headerShape, com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS)
                        isMaterialLookSeasonal -> Modifier.material3SoftBlurSurface(
                            backdrop = seasonalOverlayBackdrop,
                            shape = headerShape,
                            blurRadius = 22.dp,
                            darkAlpha = 0.64f,
                            lightAlpha = 0.72f
                        )
                        else -> Modifier
                            .background(color = fallbackSurfaceColor, shape = headerShape)
                            .border(width = 0.75.dp, color = fallbackBorderColor, shape = headerShape)
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("seasonal_reminders_close_button")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = seasonalAccent
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .then(
                                if (isMaterialLookSeasonal) {
                                    Modifier.background(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDarkOrAmoled) 0.82f else 0.90f),
                                        CircleShape
                                    )
                                } else {
                                    Modifier
                                        .background(seasonalAccent.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.16f), CircleShape)
                                        .border(
                                            1.dp,
                                            Brush.verticalGradient(
                                                listOf(Color.White.copy(alpha = 0.70f), seasonalAccent.copy(alpha = 0.40f))
                                            ),
                                            CircleShape
                                        )
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Park,
                            contentDescription = null,
                            tint = if (isMaterialLookSeasonal) MaterialTheme.colorScheme.onPrimaryContainer else seasonalAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                        Text(
                            text = "Seasonal Reminders",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${tasks.count { it.isEnabled }} active • ${tasks.size} tasks",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    shape = RoundedCornerShape(percent = 50),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isDarkOrAmoled) Color(0xFFE2E8F0) else Color(0xFF334155)
                    ),
                    border = BorderStroke(
                        0.75.dp,
                        if (isDarkOrAmoled) Color.White.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("seasonal_reset_button")
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        tint = if (isDarkOrAmoled) Color(0xFFE2E8F0) else Color(0xFF334155),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Reset Seeds", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }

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
    if (showEditDialog && taskToEdit != null) {
        SeasonalTaskEditDialog(
            task = taskToEdit!!,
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
private fun SeasonalTaskCard(
    task: SeasonalTask,
    isDark: Boolean,
    seasonalAccent: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit
) {
    val hasDate = task.reminderMonth != null && task.reminderMonth in 1..12 &&
            task.reminderDay != null && task.reminderDay in 1..31

    val dateFormatted = if (hasDate) {
        val monthStr = MONTH_NAMES[(task.reminderMonth!! - 1).coerceIn(0, 11)]
        "$monthStr ${task.reminderDay}"
    } else {
        "No date set"
    }

    Card(
        shape = appCardShape(),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        border = null,
        modifier = Modifier
            .fillMaxWidth()
            .glassCardBackground(
                shape = appCardShape(),
                accentColor = seasonalAccent,
                isDark = isDark,
            )
            .clickable { onEdit() }
            .testTag("seasonal_task_card_${task.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Category Chip + Title
                Column(modifier = Modifier.weight(1f)) {
                    if (task.category.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(appSmallShape())
                                .background(
                                    if (isDark) seasonalAccent.copy(alpha = 0.22f)
                                    else seasonalAccent.copy(alpha = 0.12f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isDark) seasonalAccent.copy(alpha = 0.45f) else seasonalAccent.copy(alpha = 0.3f),
                                    shape = appSmallShape()
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = task.category,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF86EFAC) else Color(0xFF15803D),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Text(
                        text = task.title.ifBlank { task.category.ifBlank { "Untitled Task" } },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (task.isEnabled) {
                            if (isDark) Color(0xFFFFFFFF) else Color(0xFF0F172A)
                        } else {
                            if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Switch + Action Buttons
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassRefractToggle(
                        checked = task.isEnabled,
                        onCheckedChange = onToggleEnabled,
                        modifier = Modifier.testTag("seasonal_task_switch_${task.id}"),
                        description = task.title.ifBlank { task.category.ifBlank { "Untitled Task" } },
                        activeColor = seasonalAccent,
                        inactiveColor = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0),
                        backdrop = null
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(34.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Task",
                            tint = seasonalAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(34.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Task",
                            tint = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Notes
            if (task.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = task.notes,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Date & Recurrence Metadata Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(appSmallShape())
                        .background(
                            if (hasDate) {
                                if (isDark) Color(0xFF1E293B).copy(alpha = 0.85f)
                                else Color(0xFFF1F5F9).copy(alpha = 0.95f)
                            } else {
                                if (isDark) Color(0xFF0F172A).copy(alpha = 0.6f)
                                else Color(0xFFF8FAFC).copy(alpha = 0.9f)
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (hasDate) {
                                if (isDark) seasonalAccent.copy(alpha = 0.4f) else seasonalAccent.copy(alpha = 0.3f)
                            } else {
                                if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f)
                            },
                            shape = appSmallShape()
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    ThemedIcon(
                        imageVector = if (hasDate) Icons.Default.Alarm else Icons.Default.AlarmOff,
                        contentDescription = null,
                        tint = if (hasDate) seasonalAccent else (if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dateFormatted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasDate) {
                            if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
                        } else {
                            if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                        }
                    )
                }

                if (task.recurring && hasDate) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.EventRepeat,
                            contentDescription = "Yearly Recurring",
                            tint = seasonalAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Repeats yearly",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155)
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
            Surface(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .testTag("seasonal_task_edit_dialog"),
                shape = appDialogShape(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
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

                    val dateText = if (selectedMonth != null && selectedDay != null) {
                        "${MONTH_NAMES[(selectedMonth!! - 1).coerceIn(0, 11)]} $selectedDay (Every Year)"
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

                                if (selectedMonth != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "2. Select Day in ${MONTH_NAMES[(selectedMonth!! - 1).coerceIn(0, 11)]}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    val maxDays = Calendar.getInstance().apply {
                                        set(Calendar.MONTH, (selectedMonth!! - 1).coerceIn(0, 11))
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
                                    backdrop = null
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
                                    backdrop = null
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
