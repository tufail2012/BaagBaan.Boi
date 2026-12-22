package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.security.settingsGroupSurfaceColor
import com.example.ui.components.security.settingsPageBackgroundColor
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.appCardShape

private val InsetEmeraldDark = Color(0xFF34D399)
private val InsetEmeraldLight = Color(0xFF047857)
private val InsetDueDark = Color(0xFFF87171)
private val InsetDueLight = Color(0xFFB91C1C)

/**
 * Pure Aurora Mist base canvas color (zero custom wallpaper, locked 120Hz).
 */
fun auroraMistBaseColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF000000)
    isDark -> Color(0xFF0B0E13)
    else -> Color(0xFFF4F5F8)
}

fun insetGroupBackgroundColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF121418)
    isDark -> Color(0xFF151922)
    else -> Color(0xFFFFFFFF)
}

fun insetGroupBorderColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color.White.copy(alpha = 0.08f)
    isDark -> Color.White.copy(alpha = 0.09f)
    else -> Color.Black.copy(alpha = 0.06f)
}

fun insetPrimaryTextColor(isDark: Boolean): Color =
    if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)

fun insetSecondaryTextColor(isDark: Boolean): Color =
    if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

fun insetPlaceholderTextColor(isDark: Boolean): Color =
    if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)

fun insetDividerColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color.White.copy(alpha = 0.09f)
    isDark -> Color.White.copy(alpha = 0.08f)
    else -> Color.Black.copy(alpha = 0.07f)
}

/**
 * Exact SettingsScreen-matched solid page background for New Entry (zero wallpaper, zero gradient).
 */
@Composable
fun newEntrySettingsPageBg(isDark: Boolean, isAmoled: Boolean): Color =
    settingsPageBackgroundColor(isDark = isDark, isAmoled = isAmoled)

/**
 * Settings-style inset grouped card matching SettingsScreen.kt surface, shape, and 0.5.dp border.
 */
@Composable
fun NewEntrySettingsGroupCard(
    title: String,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardShape = appCardShape()
    val containerColor = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (isAmoled) 0.34f else 0.28f
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, bottom = 7.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(containerColor, cardShape)
                .border(0.5.dp, borderColor, cardShape),
            content = content
        )
    }
}

/**
 * 0.5.dp inset hairline divider aligned with NewEntrySettingsRow text column.
 */
@Composable
fun NewEntrySettingsDivider(
    isAmoled: Boolean,
    startInset: Dp = 64.dp
) {
    HorizontalDivider(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startInset),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(
            alpha = if (isAmoled) 0.34f else 0.28f
        )
    )
}

/**
 * Settings-style tap-to-edit row with 34.dp soft-tinted icon container, title,
 * live preview subtitle (up to 2 lines), green check indicator when filled, and ">" chevron.
 */
@Composable
fun NewEntrySettingsRow(
    title: String,
    summary: String,
    placeholder: String,
    icon: ImageVector,
    iconTint: Color,
    isFilled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    testTag: String? = null
) {
    val haptics = rememberHaptics()
    val checkColor = if (isDark || isAmoled) InsetEmeraldDark else Color(0xFF059669)
    val iconBg = iconTint.copy(alpha = if (isDark || isAmoled) 0.18f else 0.14f)
    val displaySubtitle = summary.ifBlank { placeholder }
    val subtitleColor = if (summary.isNotBlank()) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable {
                haptics.play(Haptic.Tick)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = displaySubtitle,
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                color = subtitleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isFilled) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Filled",
                    tint = checkColor,
                    modifier = Modifier.size(17.dp)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Edit $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Settings-style live summary card showing Total | Paid | Due in bold tabular numerals.
 */
@Composable
fun NewEntrySettingsSummaryCard(
    totalAmount: Double,
    paidAmount: Double,
    dueAmount: Double,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val cardShape = appCardShape()
    val containerColor = settingsGroupSurfaceColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (isAmoled) 0.34f else 0.28f
    )
    val dueColor = when {
        dueAmount > 0.0 -> if (isDark || isAmoled) InsetDueDark else InsetDueLight
        totalAmount > 0.0 -> if (isDark || isAmoled) InsetEmeraldDark else InsetEmeraldLight
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val paidColor = when {
        paidAmount > 0.0 -> if (isDark || isAmoled) InsetEmeraldDark else InsetEmeraldLight
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(containerColor, cardShape)
            .border(0.5.dp, borderColor, cardShape)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("new_entry_summary_card"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SummaryColumn(
            label = "TOTAL",
            amount = totalAmount,
            valueColor = if (totalAmount > 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(0.5.dp)
                .height(30.dp)
                .background(borderColor)
        )
        SummaryColumn(
            label = "PAID",
            amount = paidAmount,
            valueColor = paidColor,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(0.5.dp)
                .height(30.dp)
                .background(borderColor)
        )
        SummaryColumn(
            label = "DUE",
            amount = dueAmount,
            valueColor = dueColor,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Flush ModalBottomSheet editor container opened when tapping any NewEntrySettingsRow.
 * Includes a crisp header with Title, optional Next button, and accent Done pill button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewEntryEditorSheet(
    title: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onDismiss: () -> Unit,
    subtitle: String? = null,
    nextLabel: String? = null,
    onNext: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = if (isAmoled) Color(0xFF101012) else MaterialTheme.colorScheme.surface
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (isAmoled) 0.34f else 0.28f
    )
    val haptics = rememberHaptics()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = sheetBg,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(sheetBg)
                .imePadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 14.dp, top = 4.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onNext != null && !nextLabel.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.11f))
                                .clickable {
                                    haptics.play(Haptic.Tick)
                                    onNext()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("sheet_next_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = nextLabel,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(accentColor)
                            .clickable {
                                haptics.play(Haptic.Select)
                                onDismiss()
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("sheet_done_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Done",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 0.5.dp,
                color = dividerColor
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }
    }
}

/**
 * Apple iOS-style Inset Grouped card section with an uppercase tracked header outside above.
 */
@Composable
fun InsetFormGroup(
    title: String,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingBadge: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardShape = RoundedCornerShape(20.dp)
    val bgColor = insetGroupBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = insetGroupBorderColor(isDark = isDark, isAmoled = isAmoled)
    val headerColor = insetSecondaryTextColor(isDark)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 10.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = headerColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = title.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = headerColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailingBadge != null) {
                trailingBadge()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(bgColor, cardShape)
                .border(0.5.dp, borderColor, cardShape),
            content = content
        )
    }
}

/**
 * 0.5.dp hairline inset row divider matching Apple iOS inset grouped lists.
 */
@Composable
fun InsetRowDivider(
    isDark: Boolean,
    isAmoled: Boolean,
    startInset: Dp = 52.dp
) {
    HorizontalDivider(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startInset),
        thickness = 0.5.dp,
        color = insetDividerColor(isDark = isDark, isAmoled = isAmoled)
    )
}

@Composable
private fun InsetIconBadge(
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun Modifier.insetFocusBar(
    isFocused: Boolean,
    accentColor: Color,
    errorState: Boolean = false
): Modifier = drawBehind {
    if (isFocused || errorState) {
        val barColor = if (errorState) Color(0xFFEF4444) else accentColor
        val barW = 2.5.dp.toPx()
        val insetY = 8.dp.toPx()
        val barH = (size.height - insetY * 2f).coerceAtLeast(0f)
        drawRoundRect(
            color = barColor,
            topLeft = Offset(0f, insetY),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(barW, barW)
        )
    }
}

/**
 * Slim single-line edit banner displayed only when editing an existing booking.
 */
@Composable
fun InsetEditModeBanner(
    serialNumber: String,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onCancelEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(14.dp)
    val bg = accentColor.copy(alpha = if (isDark || isAmoled) 0.18f else 0.12f)
    val border = accentColor.copy(alpha = if (isDark || isAmoled) 0.35f else 0.25f)
    val haptics = rememberHaptics()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(pillShape)
            .background(bg, pillShape)
            .border(0.75.dp, border, pillShape)
            .clickable {
                haptics.play(Haptic.Tick)
                onCancelEdit()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("editing_mode_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "Editing #${serialNumber.ifBlank { "Booking" }}  •  Tap to cancel",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = insetPrimaryTextColor(isDark),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Cancel editing",
            tint = insetSecondaryTextColor(isDark),
            modifier = Modifier.size(16.dp)
        )
    }
}

/**
 * Compact inline Serial Number row for Group 1 (FARMER DETAILS).
 * Keeps full edit, lock/save, and regenerate behavior with zero bulky card chrome.
 */
@Composable
fun InsetSerialRow(
    serialNumber: String,
    onSerialNumberChange: (String) -> Unit,
    isSerialLocked: Boolean,
    onSaveSerial: () -> Unit,
    onNewSerial: () -> Unit,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    placeholderText: String = "e.g. LP-1001",
    inputTestTag: String = "serial_number_input"
) {
    val haptics = rememberHaptics()
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .insetFocusBar(isFocused = isFocused, accentColor = accentColor)
            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        InsetIconBadge(
            icon = Icons.Rounded.Tag,
            accentColor = accentColor,
            isDark = isDark,
            isAmoled = isAmoled
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Serial Number",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isFocused) accentColor else insetSecondaryTextColor(isDark),
                maxLines = 1
            )
            BasicTextField(
                value = serialNumber,
                onValueChange = { if (!isSerialLocked) onSerialNumberChange(it) },
                enabled = !isSerialLocked,
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = insetPrimaryTextColor(isDark),
                    fontFeatureSettings = "tnum"
                ),
                cursorBrush = SolidColor(accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
                    .testTag(inputTestTag),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (serialNumber.isEmpty()) {
                            Text(
                                text = placeholderText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                color = insetPlaceholderTextColor(isDark)
                            )
                        }
                        inner()
                    }
                }
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!isSerialLocked) {
                IconButton(
                    onClick = {
                        haptics.play(Haptic.Select)
                        onSaveSerial()
                    },
                    modifier = Modifier.testTag("save_serial_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = "Lock serial number",
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Serial number locked",
                    tint = insetSecondaryTextColor(isDark),
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .size(16.dp)
                )
            }
            IconButton(
                onClick = {
                    haptics.play(Haptic.Tick)
                    onNewSerial()
                },
                modifier = Modifier.testTag("new_serial_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Generate new serial",
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

/**
 * Borderless iOS Inset text input row backed by BasicTextField (String overload).
 */
@Composable
fun InsetTextInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    inputTestTag: String? = null,
    isError: Boolean = false,
    supportingError: String? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    belowRowContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .insetFocusBar(isFocused = isFocused, accentColor = accentColor, errorState = isError)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .padding(
                    start = 14.dp,
                    end = if (trailingContent != null) 4.dp else 14.dp,
                    top = 9.dp,
                    bottom = 9.dp
                ),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = if (!singleLine) Modifier.padding(top = 2.dp) else Modifier) {
                InsetIconBadge(
                    icon = icon,
                    accentColor = accentColor,
                    isDark = isDark,
                    isAmoled = isAmoled
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = when {
                        isError -> if (isDark) InsetDueDark else InsetDueLight
                        isFocused -> accentColor
                        else -> insetSecondaryTextColor(isDark)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    minLines = minLines,
                    maxLines = maxLines,
                    keyboardOptions = keyboardOptions,
                    textStyle = TextStyle(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = insetPrimaryTextColor(isDark)
                    ),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .bringIntoViewOnFocus()
                        .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.TopStart) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = insetPlaceholderTextColor(isDark),
                                    maxLines = if (singleLine) 1 else 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            inner()
                        }
                    }
                )
                if (!supportingError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = supportingError,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) InsetDueDark else InsetDueLight
                    )
                }
            }

            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailingContent
                )
            }
        }

        if (belowRowContent != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 12.dp, bottom = 10.dp),
                content = belowRowContent
            )
        }
    }
}

/**
 * Borderless iOS Inset text input row backed by BasicTextField (TextFieldValue overload).
 * Used for "+91 " cursor-locked phone numbers and auto-slash DD/MM/YYYY date fields.
 */
@Composable
fun InsetTextInputRow(
    label: String,
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholder: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    tabularNumerals: Boolean = false,
    inputTestTag: String? = null,
    onFocusChangedExtra: ((Boolean) -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    belowRowContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .insetFocusBar(isFocused = isFocused, accentColor = accentColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .padding(
                    start = 14.dp,
                    end = if (trailingContent != null) 4.dp else 14.dp,
                    top = 9.dp,
                    bottom = 9.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsetIconBadge(
                icon = icon,
                accentColor = accentColor,
                isDark = isDark,
                isAmoled = isAmoled
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isFocused) accentColor else insetSecondaryTextColor(isDark),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    keyboardOptions = keyboardOptions,
                    textStyle = TextStyle(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = insetPrimaryTextColor(isDark),
                        fontFeatureSettings = if (tabularNumerals) "tnum" else null
                    ),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            isFocused = focusState.isFocused
                            onFocusChangedExtra?.invoke(focusState.isFocused)
                        }
                        .bringIntoViewOnFocus()
                        .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.text.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = insetPlaceholderTextColor(isDark)
                                )
                            }
                            inner()
                        }
                    }
                )
            }

            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailingContent
                )
            }
        }

        if (belowRowContent != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 12.dp, bottom = 10.dp),
                content = belowRowContent
            )
        }
    }
}

/**
 * Split iOS numeric value row: Left icon + label, Right bold right-aligned BasicTextField
 * with optional unit prefix/suffix and tabular numerals, plus optional quick-chip strip below.
 */
@Composable
fun InsetNumericValueRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    unitPrefix: String = "",
    unitSuffix: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isError: Boolean = false,
    supportingError: String? = null,
    inputTestTag: String? = null,
    quickChips: List<Pair<String, () -> Unit>> = emptyList(),
    selectedChipLabel: String? = null,
    belowRowContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val haptics = rememberHaptics()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .insetFocusBar(isFocused = isFocused, accentColor = accentColor, errorState = isError)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsetIconBadge(
                icon = icon,
                accentColor = accentColor,
                isDark = isDark,
                isAmoled = isAmoled
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = when {
                        isError -> if (isDark) InsetDueDark else InsetDueLight
                        isFocused -> accentColor
                        else -> insetPrimaryTextColor(isDark)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!supportingError.isNullOrBlank()) {
                    Text(
                        text = supportingError,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) InsetDueDark else InsetDueLight,
                        maxLines = 2
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.widthIn(min = 96.dp, max = 160.dp)
            ) {
                if (unitPrefix.isNotEmpty()) {
                    Text(
                        text = unitPrefix,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (value.isNotEmpty()) accentColor else insetPlaceholderTextColor(isDark),
                        modifier = Modifier.padding(end = 2.dp)
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = keyboardOptions,
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = insetPrimaryTextColor(isDark),
                        textAlign = TextAlign.End,
                        fontFeatureSettings = "tnum"
                    ),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .onFocusChanged { isFocused = it.isFocused }
                        .bringIntoViewOnFocus()
                        .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterEnd) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = insetPlaceholderTextColor(isDark),
                                    textAlign = TextAlign.End
                                )
                            }
                            inner()
                        }
                    }
                )
                if (unitSuffix.isNotEmpty()) {
                    Text(
                        text = unitSuffix,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = insetSecondaryTextColor(isDark),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }

        if (quickChips.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 12.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(quickChips, key = { it.first }) { (chipLabel, onChipClick) ->
                    val isSelected = selectedChipLabel != null && selectedChipLabel == chipLabel
                    val chipBg = if (isSelected) {
                        accentColor
                    } else {
                        accentColor.copy(alpha = if (isDark || isAmoled) 0.14f else 0.09f)
                    }
                    val chipFg = if (isSelected) {
                        Color.White
                    } else {
                        if (isDark) Color(0xFFE2E8F0) else accentColor
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(chipBg, CircleShape)
                            .clickable {
                                haptics.play(Haptic.Tick)
                                onChipClick()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = chipLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = chipFg,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
        }

        if (belowRowContent != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 12.dp, bottom = 10.dp),
                content = belowRowContent
            )
        }
    }
}

/**
 * Tappable selector row: Left icon badge + label, Right bold value / muted placeholder + chevron.
 */
@Composable
fun InsetSelectorRow(
    label: String,
    value: String,
    placeholder: String,
    icon: ImageVector,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: ImageVector = Icons.Rounded.UnfoldMore,
    testTag: String? = null
) {
    val haptics = rememberHaptics()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable {
                haptics.play(Haptic.Tick)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        InsetIconBadge(
            icon = icon,
            accentColor = accentColor,
            isDark = isDark,
            isAmoled = isAmoled
        )
        Text(
            text = label,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium,
            color = insetPrimaryTextColor(isDark),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value.ifBlank { placeholder },
                fontSize = 14.5.sp,
                fontWeight = if (value.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                color = if (value.isNotBlank()) insetPrimaryTextColor(isDark) else insetPlaceholderTextColor(isDark),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp)
            )
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = insetSecondaryTextColor(isDark),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Collapsible inset section header + animated group container for Additional Details.
 */
@Composable
fun InsetCollapsibleSectionHeader(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeLabel: String? = null,
    headerTestTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val haptics = rememberHaptics()
    val cardShape = RoundedCornerShape(20.dp)
    val bgColor = insetGroupBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = insetGroupBorderColor(isDark = isDark, isAmoled = isAmoled)
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "InsetCollapseChevron"
    )
    val badgeColor by animateColorAsState(
        targetValue = if (badgeLabel != null) accentColor else insetSecondaryTextColor(isDark),
        animationSpec = tween(200),
        label = "InsetCollapseBadgeColor"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(bgColor, cardShape)
            .border(0.5.dp, borderColor, cardShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable {
                    haptics.play(Haptic.Tick)
                    onToggle()
                }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .then(if (headerTestTag != null) Modifier.testTag(headerTestTag) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsetIconBadge(
                icon = icon,
                accentColor = accentColor,
                isDark = isDark,
                isAmoled = isAmoled
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = insetPrimaryTextColor(isDark),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!expanded && !subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = insetSecondaryTextColor(isDark),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!badgeLabel.isNullOrBlank()) {
                Text(
                    text = badgeLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = if (isDark || isAmoled) 0.16f else 0.10f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                tint = insetSecondaryTextColor(isDark),
                modifier = Modifier
                    .size(20.dp)
                    .rotate(rotation)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = 0.5.dp,
                        color = insetDividerColor(isDark = isDark, isAmoled = isAmoled)
                    )
                    content()
                }
            )
        }
    }
}

/**
 * Crisp 1-row inline summary bar placed cleanly above the primary Save pill button:
 * Total ₹...  |  Paid ₹...  |  Due ₹...
 */
@Composable
fun InsetInlineSummaryBar(
    totalAmount: Double,
    paidAmount: Double,
    dueAmount: Double,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(18.dp)
    val bgColor = insetGroupBackgroundColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = insetGroupBorderColor(isDark = isDark, isAmoled = isAmoled)
    val dueColor = when {
        dueAmount > 0.0 -> if (isDark) InsetDueDark else InsetDueLight
        totalAmount > 0.0 -> if (isDark) InsetEmeraldDark else InsetEmeraldLight
        else -> insetSecondaryTextColor(isDark)
    }
    val paidColor = when {
        paidAmount > 0.0 -> if (isDark) InsetEmeraldDark else InsetEmeraldLight
        else -> insetSecondaryTextColor(isDark)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(bgColor, cardShape)
            .border(0.5.dp, borderColor, cardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("inset_inline_summary_bar"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SummaryColumn(
            label = "TOTAL",
            amount = totalAmount,
            valueColor = if (totalAmount > 0.0) insetPrimaryTextColor(isDark) else insetSecondaryTextColor(isDark),
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(0.5.dp)
                .height(28.dp)
                .background(insetDividerColor(isDark = isDark, isAmoled = isAmoled))
        )
        SummaryColumn(
            label = "PAID",
            amount = paidAmount,
            valueColor = paidColor,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(0.5.dp)
                .height(28.dp)
                .background(insetDividerColor(isDark = isDark, isAmoled = isAmoled))
        )
        SummaryColumn(
            label = "DUE",
            amount = dueAmount,
            valueColor = dueColor,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryColumn(
    label: String,
    amount: Double,
    valueColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp,
            color = insetSecondaryTextColor(isDark),
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = AppFormatter.formatMoneyWhole(amount),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}
