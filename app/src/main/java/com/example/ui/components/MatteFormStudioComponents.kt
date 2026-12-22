package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CropRecord
import com.example.data.GardenPlanningEntry
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appInputShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.kyant.backdrop.Backdrop
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

// Shared semantic colors for Matte Studio Form 2.0
private val StudioEmerald = Color(0xFF10B981)
private val StudioEmeraldDarkText = Color(0xFF34D399)
private val StudioEmeraldLightText = Color(0xFF047857)
private val StudioDueRedDark = Color(0xFFF87171)
private val StudioDueRedLight = Color(0xFFB91C1C)
private val StudioAmberDark = Color(0xFFFBBF24)
private val StudioAmberLight = Color(0xFFB45309)

/**
 * Interactive jump pill descriptor rendered below the Live Booking Pass.
 */
data class StudioJumpSection(
    val id: String,
    val numberLabel: String,
    val title: String,
    val isComplete: Boolean,
    val itemKey: String
)

/**
 * Recent farmer quick-fill candidate derived from existing bookings.
 */
data class RepeatFarmer(
    val name: String,
    val phone: String,
    val address: String,
    val location: String = ""
)

/**
 * True only when Liquid Glass is active (and Material 3 is off) with the opt-in
 * "New Entry Forms" scope enabled.
 */
@Composable
fun isStudio2FormGlassActive(): Boolean =
    !MaterialLookPreference.enabled &&
        LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NEW_ENTRY_FORMS)

/**
 * Honors the 3 visual modes + AMOLED + dynamic corner roundness for Matte Studio Form 2.0 cards.
 * Solid matte tonal card by default; subtle form glass only when NEW_ENTRY_FORMS glass is active.
 */
@Composable
fun Modifier.studio2CardSurface(
    shape: CornerBasedShape,
    backdrop: Backdrop?,
    isDark: Boolean,
    isAmoled: Boolean,
    accentColor: Color
): Modifier {
    if (isStudio2FormGlassActive()) {
        return this.modernFormCardSurface(
            shape = shape,
            backdrop = backdrop,
            isDark = isDark,
            isAmoled = isAmoled,
            accentColor = accentColor
        )
    }
    val cardColor = when {
        isAmoled -> Color(0xFF101012)
        isDark -> MaterialTheme.colorScheme.surfaceContainer
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val borderColor = when {
        isAmoled -> Color(0xFF27272A)
        isDark -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    }
    val elevation = if (isAmoled) 0.dp else if (isDark) 0.dp else 1.dp
    return this
        .then(
            if (elevation > 0.dp) {
                Modifier.shadow(
                    elevation = elevation,
                    shape = shape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.05f),
                    spotColor = Color.Black.copy(alpha = 0.07f)
                )
            } else {
                Modifier
            }
        )
        .clip(shape)
        .background(cardColor, shape)
        .border(0.75.dp, borderColor, shape)
}

/**
 * Extracts up to [limit] most recent unique farmers across Crop and Garden Planning bookings.
 */
fun extractRecentRepeatFarmers(
    cropRecords: List<CropRecord>,
    gardenEntries: List<GardenPlanningEntry>,
    limit: Int = 5
): List<RepeatFarmer> {
    data class TaggedFarmer(val sortKey: Long, val farmer: RepeatFarmer)

    val combined = buildList {
        cropRecords.forEach { rec ->
            val name = rec.farmerName.trim()
            if (name.isNotBlank()) {
                add(
                    TaggedFarmer(
                        sortKey = rec.id,
                        farmer = RepeatFarmer(
                            name = name,
                            phone = rec.contactNumber.trim(),
                            address = rec.farmerAddress.trim(),
                            location = rec.location.trim()
                        )
                    )
                )
            }
        }
        gardenEntries.forEach { entry ->
            val name = entry.farmerName.trim()
            if (name.isNotBlank()) {
                add(
                    TaggedFarmer(
                        sortKey = entry.id,
                        farmer = RepeatFarmer(
                            name = name,
                            phone = entry.contactNumber.trim(),
                            address = entry.farmerAddress.trim(),
                            location = ""
                        )
                    )
                )
            }
        }
    }.sortedByDescending { it.sortKey }

    val seen = mutableSetOf<String>()
    val result = mutableListOf<RepeatFarmer>()
    for (item in combined) {
        val digits = item.farmer.phone.filter { it.isDigit() }.takeLast(10)
        val dedupeKey = if (digits.length >= 7) "p:$digits" else "n:${item.farmer.name.lowercase(Locale.ROOT)}"
        if (seen.add(dedupeKey)) {
            result.add(item.farmer)
            if (result.size >= limit) break
        }
    }
    return result
}

/**
 * Extracts up to [limit] most frequent village / address entries across existing bookings.
 */
fun extractFrequentVillages(
    cropRecords: List<CropRecord>,
    gardenEntries: List<GardenPlanningEntry>,
    limit: Int = 5
): List<String> {
    val counts = mutableMapOf<String, Int>()
    val display = mutableMapOf<String, String>()
    fun record(raw: String) {
        val cleaned = raw.trim()
        if (cleaned.length < 2) return
        val key = cleaned.lowercase(Locale.ROOT)
        counts[key] = (counts[key] ?: 0) + 1
        display.putIfAbsent(key, cleaned)
    }
    cropRecords.forEach { record(it.farmerAddress) }
    gardenEntries.forEach { record(it.farmerAddress) }
    return counts.entries
        .sortedByDescending { it.value }
        .take(limit)
        .mapNotNull { display[it.key] }
}

/**
 * Formats a quick relative delivery date in DD/MM/YYYY format matching existing form inputs.
 */
fun formatQuickDeliveryDate(daysOffset: Int = 0, monthsOffset: Int = 0): String {
    val cal = Calendar.getInstance()
    if (daysOffset != 0) cal.add(Calendar.DAY_OF_YEAR, daysOffset)
    if (monthsOffset != 0) cal.add(Calendar.MONTH, monthsOffset)
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.time)
}

/**
 * Formats a rounded rupee amount string cleanly without trailing ".0".
 */
fun formatRoundedRupeeInput(value: Double): String {
    if (value <= 0.0) return "0"
    return value.roundToLong().toString()
}

private val PAYMENT_MODE_REGEX = Regex("""\[Payment Mode:\s*([^\]]+)\]""")

/**
 * Extracts the stored payment mode label from notes if previously selected via quick chips.
 */
fun extractPaymentModeFromNotes(notes: String): String =
    PAYMENT_MODE_REGEX.find(notes)?.groupValues?.getOrNull(1)?.trim().orEmpty()

/**
 * Persists the chosen payment mode cleanly into notes without requiring ViewModel schema changes.
 */
fun applyPaymentModeToNotes(notes: String, mode: String): String {
    val tag = "[Payment Mode: $mode]"
    val stripped = notes.replace(PAYMENT_MODE_REGEX, "").trim()
    return when {
        extractPaymentModeFromNotes(notes).equals(mode, ignoreCase = true) -> stripped
        stripped.isBlank() -> tag
        else -> "$stripped\n$tag"
    }
}

/**
 * Matte Studio Form 2.0 Hero Live Booking Pass Card.
 * Draws its 3.5.dp vertical accent stripe with drawBehind (never IntrinsicSize).
 */
@Composable
fun Studio2LiveBookingPassCard(
    serviceName: String,
    serviceIcon: ImageVector,
    serialNumber: String,
    onSerialNumberChange: (String) -> Unit,
    isSerialLocked: Boolean,
    onSaveSerial: () -> Unit,
    onNewSerial: () -> Unit,
    isEditing: Boolean,
    hasAnyInput: Boolean,
    onClearConfirmed: () -> Unit,
    completedSections: Int,
    totalSections: Int,
    totalAmount: Double,
    paidAmount: Double,
    dueAmount: Double,
    qtyDisplayText: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop? = null,
    serialInputTestTag: String = "serial_number_input",
    placeholderText: String = "Type serial (e.g. LP-1001)",
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val activePalette = LocalAppPalette.current
    val primaryAccent = activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    val cardShape = appCardShape()
    val safeTotal = totalSections.coerceAtLeast(1)
    val isAllReady = completedSections >= safeTotal
    val rawProgress = (completedSections.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 320),
        label = "Studio2PassProgress"
    )
    val progressColor by animateColorAsState(
        targetValue = if (isAllReady) StudioEmerald else primaryAccent,
        animationSpec = tween(durationMillis = 240),
        label = "Studio2PassProgressColor"
    )

    val primaryText = matteStudioPrimaryText(isDark)
    val secondaryText = matteStudioSecondaryText(isDark)
    val inputFill = matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled, accentColor = primaryAccent)
    val inputBorder = matteStudioInputBorderColor(isDark = isDark, isAmoled = isAmoled, isFocused = false, accentColor = primaryAccent)
    val dividerColor = if (isAmoled) Color(0xFF27272A) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    var showClearConfirm by remember { mutableStateOf(false) }

    val statusFg = when {
        isAllReady && isDark -> StudioEmeraldDarkText
        isAllReady -> StudioEmeraldLightText
        else -> secondaryText
    }
    val dueFg = when {
        dueAmount > 0.0 -> if (isDark) StudioDueRedDark else StudioDueRedLight
        totalAmount > 0.0 -> if (isDark) StudioEmeraldDarkText else StudioEmeraldLightText
        else -> secondaryText
    }
    val paidFg = when {
        paidAmount > 0.0 -> if (isDark) StudioEmeraldDarkText else StudioEmeraldLightText
        else -> secondaryText
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .studio2CardSurface(
                shape = cardShape,
                backdrop = backdrop,
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = primaryAccent
            )
            .drawBehind {
                val stripeWidth = 3.5.dp.toPx()
                drawRoundRect(
                    color = progressColor,
                    topLeft = Offset(0f, 12.dp.toPx()),
                    size = Size(stripeWidth, (size.height - 24.dp.toPx()).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius(stripeWidth, stripeWidth)
                )
            }
            .testTag("live_booking_pass_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Header row: #Serial pill + Category/Sub-Tab pill + Clear button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val serialChipShape = RoundedCornerShape(percent = 50)
                    Text(
                        text = "#${serialNumber.ifBlank { "NEW" }}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = primaryAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier
                            .clip(serialChipShape)
                            .background(primaryAccent.copy(alpha = if (isDark) 0.16f else 0.10f))
                            .border(0.75.dp, primaryAccent.copy(alpha = 0.34f), serialChipShape)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )

                    Row(
                        modifier = Modifier
                            .clip(serialChipShape)
                            .background(inputFill)
                            .border(0.75.dp, dividerColor, serialChipShape)
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = serviceIcon,
                            contentDescription = null,
                            tint = primaryAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = serviceName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (isEditing) {
                        Text(
                            text = "EDIT",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            color = if (isDark) StudioAmberDark else StudioAmberLight,
                            modifier = Modifier
                                .clip(serialChipShape)
                                .background(StudioAmberDark.copy(alpha = if (isDark) 0.18f else 0.14f))
                                .border(0.75.dp, StudioAmberDark.copy(alpha = 0.42f), serialChipShape)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                // Compact Clear button (enabled only when any field is filled; asks confirmation)
                val clearTint = if (hasAnyInput) {
                    if (isDark) StudioDueRedDark else StudioDueRedLight
                } else {
                    secondaryText.copy(alpha = 0.42f)
                }
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(percent = 50))
                        .clickable(enabled = hasAnyInput) {
                            haptics.play(Haptic.Tick)
                            showClearConfirm = true
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("pass_clear_form_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear form",
                        tint = clearTint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Clear",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = clearTint,
                        maxLines = 1
                    )
                }
            }

            // 2. Inline editable Serial Input + Save / Refresh controls
            var serialFocused by remember { mutableStateOf(false) }
            val serialTextStyle = TextStyle(
                color = primaryText,
                fontSize = 17.5.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum"
            )
            val serialKineticTransformation = if (!isSerialLocked) {
                rememberKineticTypingTransformation(
                    text = serialNumber,
                    accentColor = primaryAccent,
                    baseTextColor = primaryText,
                    textStyle = serialTextStyle
                )
            } else {
                VisualTransformation.None
            }
            val fieldShape = appInputShape()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(fieldShape)
                    .background(inputFill)
                    .border(1.dp, if (serialFocused) primaryAccent else inputBorder, fieldShape)
                    .kineticKeystrokePulse(
                        textLength = serialNumber.length,
                        isFocused = serialFocused && !isSerialLocked,
                        accentColor = primaryAccent,
                        shape = fieldShape
                    )
                    .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isSerialLocked) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = primaryAccent,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                        Text(
                            text = "SERIAL NUMBER",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = secondaryText
                        )
                    }
                    BasicTextField(
                        value = serialNumber,
                        onValueChange = { if (!isSerialLocked) onSerialNumberChange(it) },
                        readOnly = isSerialLocked,
                        singleLine = true,
                        visualTransformation = serialKineticTransformation,
                        textStyle = serialTextStyle,
                        cursorBrush = SolidColor(primaryAccent),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { serialFocused = it.isFocused || it.hasFocus }
                            .testTag(serialInputTestTag),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (serialNumber.isEmpty()) {
                                    Text(
                                        text = placeholderText,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = secondaryText.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                if (!isSerialLocked) {
                    IconButton(
                        onClick = onSaveSerial,
                        modifier = Modifier.testTag("save_serial_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(primaryAccent.copy(alpha = if (isDark) 0.22f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Save Serial Number",
                                tint = primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onNewSerial,
                    modifier = Modifier.testTag("new_serial_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(primaryAccent.copy(alpha = if (isDark) 0.14f else 0.08f))
                            .border(0.75.dp, primaryAccent.copy(alpha = 0.28f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "New Serial",
                            tint = primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 3. Animated Completion Progress Bar (5.dp rounded pill) + status text
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAllReady) "Ready to Save ✓" else "$completedSections of $safeTotal required complete",
                        fontSize = 11.5.sp,
                        fontWeight = if (isAllReady) FontWeight.Bold else FontWeight.SemiBold,
                        color = statusFg,
                        maxLines = 1
                    )
                    Text(
                        text = "${(rawProgress * 100).toInt()}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAllReady) statusFg else secondaryText,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(progressColor.copy(alpha = if (isDark) 0.18f else 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = animatedProgress.coerceIn(0f, 1f))
                            .height(5.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(progressColor)
                    )
                }
            }

            // 4. Compact Live Financial Summary Strip: Total ₹ | Paid ₹ | Due ₹ | Qty
            val stripShape = appMediumShape()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(stripShape)
                    .background(inputFill)
                    .border(0.75.dp, dividerColor, stripShape)
                    .padding(horizontal = 8.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PassSummaryMetric(
                    label = "Total",
                    value = AppFormatter.formatMoneyWhole(totalAmount),
                    valueColor = primaryText,
                    modifier = Modifier.weight(1.1f)
                )
                PassSummaryDivider(color = dividerColor)
                PassSummaryMetric(
                    label = "Paid",
                    value = AppFormatter.formatMoneyWhole(paidAmount),
                    valueColor = paidFg,
                    modifier = Modifier.weight(1f)
                )
                PassSummaryDivider(color = dividerColor)
                PassSummaryMetric(
                    label = "Due",
                    value = if (dueAmount <= 0.0 && totalAmount > 0.0) "Settled" else AppFormatter.formatMoneyWhole(dueAmount),
                    valueColor = dueFg,
                    modifier = Modifier.weight(1f)
                )
                PassSummaryDivider(color = dividerColor)
                PassSummaryMetric(
                    label = "Qty",
                    value = qtyDisplayText.ifBlank { "—" },
                    valueColor = primaryText,
                    modifier = Modifier.weight(0.75f)
                )
            }
        }
    }

    if (showClearConfirm) {
        MorphAlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(text = "Clear this entry?") },
            text = { Text(text = "All typed values in this form will be reset. Existing saved bookings will not be affected.") },
            dismissButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                TextButton(
                    onClick = { requestClose { showClearConfirm = false } },
                    modifier = Modifier.testTag("clear_form_cancel_button")
                ) {
                    Text(text = "Cancel")
                }
            },
            confirmButton = {
                val requestClose = LocalMorphDialogRequestClose.current
                TextButton(
                    onClick = {
                        requestClose {
                            showClearConfirm = false
                            haptics.play(Haptic.Select)
                            onClearConfirmed()
                        }
                    },
                    modifier = Modifier.testTag("clear_form_confirm_button")
                ) {
                    Text(
                        text = "Clear",
                        color = if (isDark) StudioDueRedDark else StudioDueRedLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
private fun PassSummaryMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label.uppercase(Locale.ROOT),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

@Composable
private fun PassSummaryDivider(color: Color) {
    Box(
        modifier = Modifier
            .width(0.75.dp)
            .height(24.dp)
            .background(color)
    )
}

/**
 * Horizontally scrollable interactive Section Jump Stepper placed right below the Live Booking Pass.
 */
@Composable
fun StudioSectionJumpStepper(
    sections: List<StudioJumpSection>,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onJumpTo: (StudioJumpSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val pillShape = RoundedCornerShape(percent = 50)
    val baseFill = when {
        isAmoled -> Color(0xFF121215)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val baseBorder = when {
        isAmoled -> Color(0xFF27272A)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    }

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("section_jump_stepper"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(items = sections, key = { it.id }) { section ->
            val bg = if (section.isComplete) {
                StudioEmerald.copy(alpha = if (isDark) 0.16f else 0.11f)
            } else {
                baseFill
            }
            val border = if (section.isComplete) {
                StudioEmerald.copy(alpha = 0.45f)
            } else {
                baseBorder
            }
            val badgeBg = if (section.isComplete) StudioEmerald else accentColor.copy(alpha = if (isDark) 0.18f else 0.12f)
            val textColor = if (section.isComplete) {
                if (isDark) StudioEmeraldDarkText else StudioEmeraldLightText
            } else {
                matteStudioPrimaryText(isDark)
            }

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(pillShape)
                    .background(bg, pillShape)
                    .border(0.75.dp, border, pillShape)
                    .clickable {
                        haptics.play(Haptic.Tick)
                        onJumpTo(section)
                    }
                    .padding(start = 6.dp, end = 11.dp, top = 7.dp, bottom = 7.dp)
                    .testTag("jump_pill_${section.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(badgeBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (section.isComplete) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Complete",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    } else {
                        Text(
                            text = section.numberLabel,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
                Text(
                    text = section.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Matte Studio Form 2.0 Section Card with animated numbered circular badge that flips to a filled
 * emerald checkmark when complete, subtle status pill, and optional smooth collapsible body.
 */
@Composable
fun Studio2SectionCard(
    sectionNumber: String,
    title: String,
    badgeState: SectionBadgeState = SectionBadgeState.OPTIONAL,
    statusOverrideLabel: String? = null,
    collapsible: Boolean = false,
    expanded: Boolean = true,
    onToggleExpanded: (() -> Unit)? = null,
    collapsedPreview: String? = null,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val haptics = rememberHaptics()
    val activePalette = LocalAppPalette.current
    val primaryAccent = activePalette.getPrimary(isDark = isDark, isAmoled = isAmoled)
    val isComplete = badgeState == SectionBadgeState.COMPLETE

    val statusText = statusOverrideLabel ?: when (badgeState) {
        SectionBadgeState.COMPLETE -> "Complete"
        SectionBadgeState.REQUIRED -> "Required"
        SectionBadgeState.OPTIONAL -> "Optional"
    }
    val statusColor by animateColorAsState(
        targetValue = when {
            statusOverrideLabel?.contains("Attached") == true || isComplete ->
                if (isDark) StudioEmeraldDarkText else StudioEmeraldLightText
            badgeState == SectionBadgeState.REQUIRED ->
                if (isDark) StudioAmberDark else StudioAmberLight
            else -> matteStudioSecondaryText(isDark)
        },
        animationSpec = tween(220),
        label = "Studio2StatusColor_$title"
    )
    val badgeBg by animateColorAsState(
        targetValue = if (isComplete) StudioEmerald else primaryAccent.copy(alpha = if (isDark) 0.18f else 0.12f),
        animationSpec = tween(220),
        label = "Studio2BadgeBg_$title"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "Studio2Chevron_$title"
    )

    val innerSpec = remember(isDark, isAmoled, primaryAccent) {
        FieldGlassSpec(
            backdrop = null,
            hazeState = null,
            isDark = isDark,
            flat = true,
            accent = primaryAccent,
            isAmoled = isAmoled,
            matteStudio = true
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        val headerClickableModifier = if (collapsible && onToggleExpanded != null) {
            Modifier
                .minimumInteractiveComponentSize()
                .clip(appSmallShape())
                .clickable {
                    haptics.play(Haptic.Tick)
                    onToggleExpanded()
                }
        } else {
            Modifier
        }

        // External numbered header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(headerClickableModifier)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(badgeBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = isComplete,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "Studio2BadgeIcon_$title"
                    ) { done ->
                        if (done) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Complete",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Text(
                                text = sectionNumber,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryAccent,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title.uppercase(Locale.ROOT),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = matteStudioSecondaryText(isDark),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (collapsible && !expanded && !collapsedPreview.isNullOrBlank()) {
                        Text(
                            text = collapsedPreview,
                            fontSize = 11.sp,
                            color = matteStudioPrimaryText(isDark).copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = statusText,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(statusColor.copy(alpha = if (isDark) 0.14f else 0.10f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                if (collapsible) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                        tint = matteStudioSecondaryText(isDark),
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(chevronRotation)
                    )
                }
            }
        }

        if (!collapsible) {
            Spacer(modifier = Modifier.height(6.dp))
            CompositionLocalProvider(
                LocalMatteStudioForm provides true,
                LocalFieldGlassSpec provides innerSpec
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .studio2CardSurface(
                            shape = appCardShape(),
                            backdrop = backdrop,
                            isDark = isDark,
                            isAmoled = isAmoled,
                            accentColor = primaryAccent
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )
            }
        } else {
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(6.dp))
                    CompositionLocalProvider(
                        LocalMatteStudioForm provides true,
                        LocalFieldGlassSpec provides innerSpec
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .studio2CardSurface(
                                    shape = appCardShape(),
                                    backdrop = backdrop,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                    accentColor = primaryAccent
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            content = content
                        )
                    }
                }
            }
        }
    }
}

/**
 * 1-Tap Recent Repeat Farmer quick-fill chip strip.
 */
@Composable
fun RepeatFarmerQuickFillRow(
    farmers: List<RepeatFarmer>,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onSelect: (RepeatFarmer) -> Unit,
    modifier: Modifier = Modifier
) {
    if (farmers.isEmpty()) return
    val haptics = rememberHaptics()
    val chipShape = appSmallShape()
    val bg = matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled, accentColor = accentColor)
    val border = if (isAmoled) Color(0xFF27272A) else accentColor.copy(alpha = if (isDark) 0.28f else 0.22f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "Repeat Farmer",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = matteStudioSecondaryText(isDark)
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("repeat_farmer_quick_row")
        ) {
            items(farmers, key = { "${it.name}_${it.phone}" }) { farmer ->
                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(chipShape)
                        .background(bg, chipShape)
                        .border(0.75.dp, border, chipShape)
                        .clickable {
                            haptics.play(Haptic.Select)
                            onSelect(farmer)
                        }
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = farmer.name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = matteStudioPrimaryText(isDark),
                        maxLines = 1
                    )
                    if (farmer.address.isNotBlank()) {
                        Text(
                            text = farmer.address,
                            fontSize = 10.sp,
                            color = matteStudioSecondaryText(isDark),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * 1-Tap Frequent Village / Address quick chips shown below Farmer Address when blank.
 */
@Composable
fun FrequentVillageQuickChipsRow(
    villages: List<String>,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (villages.isEmpty()) return
    val haptics = rememberHaptics()
    val chipShape = RoundedCornerShape(percent = 50)
    val bg = matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled, accentColor = accentColor)
    val border = if (isAmoled) Color(0xFF27272A) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("frequent_village_chips_row"),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items(villages, key = { it }) { village ->
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(chipShape)
                    .background(bg, chipShape)
                    .border(0.75.dp, border, chipShape)
                    .clickable {
                        haptics.play(Haptic.Tick)
                        onSelect(village)
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = village,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = matteStudioPrimaryText(isDark),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 1-Tap Quantity Quick Chips (e.g. 50/100/200/500/1000 or 1/2/3/5).
 */
@Composable
fun QuantityQuickChipsRow(
    quantities: List<Int>,
    currentQuantity: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val currentInt = currentQuantity.trim().toIntOrNull()
    val chipShape = RoundedCornerShape(percent = 50)

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quantity_quick_chips_row"),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items(quantities, key = { it }) { qty ->
            val selected = currentInt == qty
            val bg = if (selected) accentColor else accentColor.copy(alpha = if (isDark) 0.14f else 0.08f)
            val fg = if (selected) MaterialTheme.colorScheme.onPrimary else matteStudioPrimaryText(isDark)
            val border = if (selected) accentColor else accentColor.copy(alpha = if (isDark) 0.30f else 0.22f)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(chipShape)
                    .background(bg, chipShape)
                    .border(0.75.dp, border, chipShape)
                    .clickable {
                        haptics.play(Haptic.Tick)
                        onSelect(qty)
                    }
                    .padding(horizontal = 13.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = qty.toString(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }
    }
}

/**
 * Clean live formula pill showing Qty × ₹Rate (+ Grafting) = ₹Total.
 */
@Composable
fun LivePricingFormulaPill(
    qty: Int,
    unitRate: Double,
    graftingTotal: Double = 0.0,
    totalAmount: Double,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    isMultiVariety: Boolean = false,
    varietyCount: Int = 0,
    modifier: Modifier = Modifier
) {
    if (totalAmount <= 0.0 && qty <= 0) return
    val shape = appInputShape()
    val formulaText = when {
        isMultiVariety -> {
            val base = "$varietyCount varieties · $qty units"
            if (graftingTotal > 0.0) "$base + ${AppFormatter.formatMoneyWhole(graftingTotal)} graft"
            else base
        }
        graftingTotal > 0.0 ->
            "$qty × ${AppFormatter.formatMoneyWhole(unitRate)} + ${AppFormatter.formatMoneyWhole(graftingTotal)} graft"
        else ->
            "$qty × ${AppFormatter.formatMoneyWhole(unitRate)}"
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(accentColor.copy(alpha = if (isDark) 0.14f else 0.08f))
            .border(0.75.dp, accentColor.copy(alpha = if (isDark) 0.34f else 0.22f), shape)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("live_pricing_formula_pill"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formulaText,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = matteStudioSecondaryText(isDark),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = "tnum"),
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "= ${AppFormatter.formatMoneyWhole(totalAmount)}",
            fontSize = 13.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isDark) lerp(accentColor, Color.White, 0.24f) else accentColor,
            maxLines = 1,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

/**
 * 1-Tap Payment Split Chips: 0% (Due) | 25% | 50% | 100% (Full).
 */
@Composable
fun PaymentSplitChipsRow(
    totalAmount: Double,
    currentPaidAmount: Double,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onSelectSplit: (roundedAmount: Double, targetStatus: String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (totalAmount <= 0.0) return
    val haptics = rememberHaptics()
    val splits = remember {
        listOf(
            0 to "0% (Due)",
            25 to "25%",
            50 to "50%",
            100 to "100% (Full)"
        )
    }
    val chipShape = RoundedCornerShape(percent = 50)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("payment_split_chips_row"),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        splits.forEach { (pct, label) ->
            val targetAmount = ((totalAmount * pct) / 100.0).roundToLong().toDouble()
            val targetStatus = when (pct) {
                0 -> "Pending"
                100 -> "Fully Paid"
                else -> "Advance Paid"
            }
            val isSelected = abs(currentPaidAmount - targetAmount) < 1.0 &&
                ((pct == 0 && currentPaidAmount <= 0.5) || pct > 0)
            val bg = if (isSelected) {
                if (pct == 100) StudioEmerald else accentColor
            } else {
                matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled, accentColor = accentColor)
            }
            val fg = if (isSelected) Color.White else matteStudioPrimaryText(isDark)
            val border = if (isSelected) {
                if (pct == 100) StudioEmerald else accentColor
            } else {
                if (isAmoled) Color(0xFF27272A) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(chipShape)
                    .background(bg, chipShape)
                    .border(0.75.dp, border, chipShape)
                    .clickable {
                        haptics.play(Haptic.Select)
                        onSelectSplit(targetAmount, targetStatus)
                    }
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 1-Tap Payment Mode Chips: Cash | UPI | Bank | Cheque.
 */
@Composable
fun PaymentModeChipsRow(
    selectedMode: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onSelectMode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val modes = remember { listOf("Cash", "UPI", "Bank", "Cheque") }
    val chipShape = RoundedCornerShape(percent = 50)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Payment Mode",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = matteStudioSecondaryText(isDark)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("payment_mode_chips_row"),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            modes.forEach { mode ->
                val selected = selectedMode.equals(mode, ignoreCase = true)
                val bg = if (selected) accentColor.copy(alpha = if (isDark) 0.24f else 0.14f)
                else matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled, accentColor = accentColor)
                val fg = if (selected) accentColor else matteStudioPrimaryText(isDark)
                val border = if (selected) accentColor else {
                    if (isAmoled) Color(0xFF27272A) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(chipShape)
                        .background(bg, chipShape)
                        .border(if (selected) 1.dp else 0.75.dp, border, chipShape)
                        .clickable {
                            haptics.play(Haptic.Tick)
                            onSelectMode(mode)
                        }
                        .padding(horizontal = 6.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode,
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * 1-Tap Expected Delivery Quick-Date Chips: Today | +7 Days | +15 Days | +1 Month.
 */
@Composable
fun DeliveryQuickDateChipsRow(
    currentDate: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val options = remember {
        listOf(
            "Today" to formatQuickDeliveryDate(daysOffset = 0),
            "+7 Days" to formatQuickDeliveryDate(daysOffset = 7),
            "+15 Days" to formatQuickDeliveryDate(daysOffset = 15),
            "+1 Month" to formatQuickDeliveryDate(monthsOffset = 1)
        )
    }
    val chipShape = RoundedCornerShape(percent = 50)

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("delivery_quick_date_chips_row"),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items(options, key = { it.first }) { (label, formatted) ->
            val selected = currentDate.trim() == formatted
            val bg = if (selected) accentColor else accentColor.copy(alpha = if (isDark) 0.14f else 0.08f)
            val fg = if (selected) MaterialTheme.colorScheme.onPrimary else matteStudioPrimaryText(isDark)
            val border = if (selected) accentColor else accentColor.copy(alpha = if (isDark) 0.30f else 0.22f)

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(chipShape)
                    .background(bg, chipShape)
                    .border(0.75.dp, border, chipShape)
                    .clickable {
                        haptics.play(Haptic.Tick)
                        onSelectDate(formatted)
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = fg,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Floating Sticky Bottom Save Dock anchored cleanly above AgriBottomNav.
 */
@Composable
fun StudioStickySaveDock(
    totalAmount: Double,
    dueAmount: Double,
    completedCount: Int,
    totalCount: Int,
    isEditing: Boolean,
    isSaving: Boolean,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop? = null,
    onSaveClick: () -> Unit,
    saveButtonTestTag: String = "sticky_save_booking_button",
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val dockShape = appCardShape()
    val isAllReady = completedCount >= totalCount.coerceAtLeast(1)
    val dockBg = when {
        isAmoled -> Color(0xFF141418)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val dockBorder = when {
        isAmoled -> Color(0xFF2E2E35)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    }
    val dueText = when {
        dueAmount > 0.0 -> "Due ${AppFormatter.formatMoneyWhole(dueAmount)}"
        totalAmount > 0.0 -> "Fully Paid ✓"
        else -> "Due ₹0"
    }
    val dueColor = when {
        dueAmount > 0.0 -> if (isDark) StudioDueRedDark else StudioDueRedLight
        totalAmount > 0.0 -> if (isDark) StudioEmeraldDarkText else StudioEmeraldLightText
        else -> matteStudioSecondaryText(isDark)
    }

    Surface(
        shape = dockShape,
        color = dockBg,
        border = BorderStroke(0.75.dp, dockBorder),
        shadowElevation = if (isAmoled) 0.dp else 10.dp,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("sticky_bottom_save_dock")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Total ${AppFormatter.formatMoneyWhole(totalAmount)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = matteStudioPrimaryText(isDark),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = dueText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = dueColor,
                        maxLines = 1,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = "· $completedCount/$totalCount Ready",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isAllReady) {
                            if (isDark) StudioEmeraldDarkText else StudioEmeraldLightText
                        } else {
                            matteStudioSecondaryText(isDark)
                        },
                        maxLines = 1
                    )
                }
            }

            Button(
                onClick = {
                    if (!isSaving) {
                        haptics.play(Haptic.Tap)
                        onSaveClick()
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(saveButtonTestTag)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isEditing) "Update Entry" else "Save Booking",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}
