package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.kyant.backdrop.Backdrop
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private val EmeraldReady = Color(0xFF10B981)
private val AmberIncomplete = Color(0xFFF59E0B)
private val CoralBalance = Color(0xFFF97316)

/**
 * Shared 3-mode surface modifier for the Orchard Booking Studio New Entry experience.
 * Cleanly adapts across Liquid Glass, Material 3 Soft Blur, and Pure Flat Solid modes
 * with guaranteed legibility in Light, Dark, and AMOLED themes.
 */
@Composable
fun Modifier.modernFormCardSurface(
    shape: CornerBasedShape = RoundedCornerShape(26.dp),
    backdrop: Backdrop? = null,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary
): Modifier {
    val isLiquidGlass = LiquidGlassPreference.enabled && !MaterialLookPreference.enabled
    val isMaterialBlur = MaterialLookPreference.enabled && !LiquidGlassPreference.enabled
    val glassSupported = isGlassSupported()

    return when {
        isLiquidGlass && backdrop != null -> {
            val veilColor = when {
                isAmoled -> Color(0xFF0E1016).copy(alpha = if (glassSupported) 0.66f else 0.94f)
                isDark -> Color(0xFF141B29).copy(alpha = if (glassSupported) 0.64f else 0.93f)
                else -> Color.White.copy(alpha = if (glassSupported) 0.80f else 0.95f)
            }
            this
                .clip(shape)
                .liquidGlassNav(shape = shape, backdrop = backdrop)
                .background(veilColor, shape)
                .glassEdge(shape)
        }
        isMaterialBlur && backdrop != null -> {
            this
                .clip(shape)
                .material3SoftBlurSurface(
                    backdrop = backdrop,
                    shape = shape,
                    blurRadius = 22.dp,
                    darkAlpha = 0.72f,
                    lightAlpha = 0.84f
                )
        }
        else -> {
            val bg = if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerLow
            val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.40f else 0.55f)
            this
                .clip(shape)
                .background(bg, shape)
                .border(0.75.dp, borderColor, shape)
        }
    }
}

/**
 * Recessed modern input container fill used inside [ModernFormSectionCard] and [LiveBookingPassCard].
 */
@Composable
fun modernInputInnerFill(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF1C1C22)
    isDark -> Color.White.copy(alpha = 0.06f)
    else -> Color(0xFF0F172A).copy(alpha = 0.04f)
}

/**
 * Data item representing one quick-jump step in [FormSectionJumpRail].
 */
data class FormSectionStep(
    val label: String,
    val isComplete: Boolean,
    val itemIndex: Int
)

/**
 * Completion status badge style for [ModernFormSectionCard].
 */
enum class SectionBadgeState {
    COMPLETE,
    REQUIRED,
    OPTIONAL
}

/**
 * Hero top pass card replacing the standalone Serial Number section across all 6 New Entry tabs.
 */
@Composable
fun LiveBookingPassCard(
    serviceName: String,
    serviceIcon: ImageVector,
    serialNumber: String,
    onSerialNumberChange: (String) -> Unit,
    isSerialLocked: Boolean,
    onSaveSerial: () -> Unit,
    onNewSerial: () -> Unit,
    isEditing: Boolean,
    completedSections: Int,
    totalSections: Int,
    farmerName: String,
    scaleText: String,
    totalAmount: Double,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop?,
    serialInputTestTag: String = "serial_number_input",
    placeholderText: String = "Type serial (e.g. LP-1001)",
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(28.dp)
    val safeTotal = totalSections.coerceAtLeast(1)
    val rawProgress = (completedSections.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 360),
        label = "PassProgress"
    )
    val isAllReady = completedSections >= safeTotal
    val progressColor by animateColorAsState(
        targetValue = if (isAllReady) EmeraldReady else accentColor,
        animationSpec = tween(durationMillis = 280),
        label = "PassProgressColor"
    )

    val primaryText = if (isDark) Color.White else Color(0xFF0F172A)
    val secondaryText = if (isDark) Color(0xFFB4BED0) else Color(0xFF475569)
    val dividerColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color(0xFF0F172A).copy(alpha = 0.14f)
    val inrFormat = remember { NumberFormat.getNumberInstance(Locale("en", "IN")) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .modernFormCardSurface(
                shape = cardShape,
                backdrop = backdrop,
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = accentColor
            )
    ) {
        // Subtle top gradient highlight strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (isDark) 0.22f else 0.18f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Service pill + EDITING badge | Completion Progress Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(accentColor.copy(alpha = if (isDark) 0.24f else 0.14f))
                            .border(
                                width = 0.75.dp,
                                color = accentColor.copy(alpha = if (isDark) 0.45f else 0.30f),
                                shape = RoundedCornerShape(percent = 50)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = serviceIcon,
                            contentDescription = null,
                            tint = if (isDark) lerp(accentColor, Color.White, 0.32f) else accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = serviceName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (isEditing) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(AmberIncomplete.copy(alpha = if (isDark) 0.24f else 0.16f))
                                .border(
                                    width = 0.75.dp,
                                    color = AmberIncomplete.copy(alpha = 0.50f),
                                    shape = RoundedCornerShape(percent = 50)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "EDITING",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                                color = if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Live Completion Progress Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(progressColor.copy(alpha = if (isDark) 0.20f else 0.12f))
                        .border(
                            width = 0.75.dp,
                            color = progressColor.copy(alpha = if (isDark) 0.45f else 0.32f),
                            shape = RoundedCornerShape(percent = 50)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        val strokePx = 2.4.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        drawArc(
                            color = progressColor.copy(alpha = 0.24f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = progressColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "$completedSections/$safeTotal Ready",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAllReady) {
                            if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                        } else {
                            primaryText
                        },
                        maxLines = 1
                    )
                }
            }

            // Middle Row: Hero Serial Number + Save/Lock & Refresh buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(modernInputInnerFill(isDark = isDark, isAmoled = isAmoled))
                    .border(
                        width = 1.dp,
                        color = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFF0F172A).copy(alpha = 0.08f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isSerialLocked) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = secondaryText,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = "SERIAL NO.",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = secondaryText
                        )
                    }
                    BasicTextField(
                        value = serialNumber,
                        onValueChange = {
                            if (!isSerialLocked) onSerialNumberChange(it)
                        },
                        readOnly = isSerialLocked,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = primaryText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        cursorBrush = SolidColor(accentColor),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 1.dp)
                            .testTag(serialInputTestTag),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (serialNumber.isEmpty()) {
                                    Text(
                                        text = placeholderText,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = secondaryText.copy(alpha = 0.65f)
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
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = if (isDark) 0.24f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Save Serial Number",
                                tint = if (isDark) lerp(accentColor, Color.White, 0.30f) else accentColor,
                                modifier = Modifier.size(18.dp)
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
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDark) Color.White.copy(alpha = 0.10f)
                                else Color(0xFF0F172A).copy(alpha = 0.06f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "New Serial",
                            tint = if (isDark) Color.White else accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Dashed Digital Ticket Divider
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
            ) {
                drawLine(
                    color = dividerColor,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            }

            // Bottom Live Summary Strip (3 compact inline readout chips)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PassSummaryChip(
                    label = "Farmer",
                    value = farmerName.trim().ifBlank { "New Farmer" },
                    valueColor = primaryText,
                    secondaryText = secondaryText,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    modifier = Modifier.weight(1.1f)
                )
                PassSummaryChip(
                    label = "Scale",
                    value = scaleText,
                    valueColor = primaryText,
                    secondaryText = secondaryText,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    modifier = Modifier.weight(1f)
                )
                PassSummaryChip(
                    label = "Total",
                    value = if (totalAmount > 0.0) "₹${inrFormat.format(totalAmount.toLong())}" else "Pending",
                    valueColor = if (totalAmount > 0.0) {
                        if (isDark) lerp(accentColor, Color.White, 0.25f) else accentColor
                    } else {
                        secondaryText
                    },
                    secondaryText = secondaryText,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    tabular = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PassSummaryChip(
    label: String,
    value: String,
    valueColor: Color,
    secondaryText: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    tabular: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isAmoled -> Color.White.copy(alpha = 0.05f)
                    isDark -> Color.White.copy(alpha = 0.06f)
                    else -> Color(0xFF0F172A).copy(alpha = 0.035f)
                }
            )
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = secondaryText,
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = if (tabular) {
                MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum")
            } else {
                MaterialTheme.typography.bodySmall
            }
        )
    }
}

/**
 * Horizontal quick-jump stepper rail allowing one-tap scrolling to any New Entry section.
 */
@Composable
fun FormSectionJumpRail(
    steps: List<FormSectionStep>,
    listState: LazyListState,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val pillShape = RoundedCornerShape(percent = 50)
    val primaryText = if (isDark) Color.White else Color(0xFF0F172A)

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("form_section_jump_rail"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        itemsIndexed(steps, key = { idx, step -> "${idx}_${step.label}" }) { index, step ->
            val chipTint = if (step.isComplete) EmeraldReady else accentColor
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .modernFormCardSurface(
                        shape = pillShape,
                        backdrop = backdrop,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        accentColor = chipTint
                    )
                    .clickable {
                        coroutineScope.launch {
                            listState.animateScrollToItem(step.itemIndex.coerceAtLeast(0))
                        }
                    }
                    .padding(horizontal = 11.dp, vertical = 8.dp)
                    .testTag("jump_step_${step.label.lowercase().replace(' ', '_')}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (step.isComplete) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Complete",
                        tint = if (isDark) Color(0xFF34D399) else EmeraldReady,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(17.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = if (isDark) 0.28f else 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) Color.White else accentColor
                        )
                    }
                }
                Text(
                    text = step.label,
                    fontSize = 12.sp,
                    fontWeight = if (step.isComplete) FontWeight.Bold else FontWeight.SemiBold,
                    color = primaryText,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Modern inset section card replacing ClaySectionCard inside New Entry forms.
 */
@Composable
fun ModernFormSectionCard(
    title: String,
    icon: ImageVector,
    badgeState: SectionBadgeState = SectionBadgeState.OPTIONAL,
    iconTileColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    backdrop: Backdrop? = null,
    hazeState: dev.chrisbanes.haze.HazeState? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardShape = RoundedCornerShape(26.dp)
    val titleColor = if (isDark) Color.White else Color(0xFF0F172A)

    val outerSpec = LocalFieldGlassSpec.current
    val isPureFlat = !LiquidGlassPreference.enabled && !MaterialLookPreference.enabled
    val innerSpec = remember(backdrop, hazeState, isDark, isAmoled, accentColor, isPureFlat, outerSpec) {
        FieldGlassSpec(
            backdrop = backdrop ?: outerSpec?.backdrop,
            hazeState = hazeState ?: outerSpec?.hazeState,
            isDark = isDark,
            flat = isPureFlat,
            accent = accentColor,
            isAmoled = isAmoled
        )
    }

    val badgeLabel = when (badgeState) {
        SectionBadgeState.COMPLETE -> "Complete"
        SectionBadgeState.REQUIRED -> "Required"
        SectionBadgeState.OPTIONAL -> "Optional"
    }
    val badgeBg = when (badgeState) {
        SectionBadgeState.COMPLETE -> EmeraldReady.copy(alpha = if (isDark) 0.22f else 0.13f)
        SectionBadgeState.REQUIRED -> AmberIncomplete.copy(alpha = if (isDark) 0.22f else 0.14f)
        SectionBadgeState.OPTIONAL -> if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF0F172A).copy(alpha = 0.06f)
    }
    val badgeFg = when (badgeState) {
        SectionBadgeState.COMPLETE -> if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
        SectionBadgeState.REQUIRED -> if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
        SectionBadgeState.OPTIONAL -> if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .modernFormCardSurface(
                shape = cardShape,
                backdrop = backdrop,
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = accentColor
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(iconTileColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(badgeBg)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badgeLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg,
                    maxLines = 1
                )
            }
        }

        androidx.compose.runtime.CompositionLocalProvider(
            LocalFieldGlassSpec provides innerSpec
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

/**
 * Compact read-only calculated readout pod used alongside numeric inputs in 2-column Bento pairs.
 */
@Composable
fun ModernReadonlyBalancePod(
    label: String,
    amount: Double,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    val inrFormat = remember { NumberFormat.getNumberInstance(Locale("en", "IN")) }
    val isPending = amount > 0.0
    val podTint = if (isPending) CoralBalance else EmeraldReady
    val valueColor = when {
        isPending && isDark -> Color(0xFFFDBA74)
        isPending -> Color(0xFFC2410C)
        isDark -> Color(0xFF6EE7B7)
        else -> Color(0xFF047857)
    }
    val secondaryText = if (isDark) Color(0xFFB4BED0) else Color(0xFF475569)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                lerp(
                    modernInputInnerFill(isDark = isDark, isAmoled = isAmoled),
                    podTint,
                    if (isDark) 0.14f else 0.08f
                )
            )
            .border(
                width = 1.dp,
                color = podTint.copy(alpha = if (isDark) 0.35f else 0.25f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "₹${inrFormat.format(amount.toLong())}",
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum")
        )
    }
}

/**
 * Floating bottom summary + primary save CTA pill dock, IME-aware so it clears
 * both the floating bottom navigation bar and the soft keyboard.
 */
@Composable
fun FloatingSaveSummaryDock(
    totalAmount: Double,
    remainingBalance: Double,
    isEditing: Boolean,
    isSaving: Boolean = false,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop?,
    hasBottomNavOverlay: Boolean = true,
    onSaveClick: () -> Unit,
    saveTestTag: String = "floating_save_entry_button",
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(24.dp)
    val inrFormat = remember { NumberFormat.getNumberInstance(Locale("en", "IN")) }
    val primaryText = if (isDark) Color.White else Color(0xFF0F172A)
    val secondaryText = if (isDark) Color(0xFFB4BED0) else Color(0xFF64748B)

    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val navBottomPx = WindowInsets.navigationBars.getBottom(density)
    val isImeVisible = imeBottomPx > navBottomPx
    val bottomPadding: Dp = when {
        isImeVisible -> with(density) { imeBottomPx.toDp() } + 8.dp
        hasBottomNavOverlay -> with(density) { maxOf(navBottomPx, with(density) { 15.dp.roundToPx() }).toDp() } + 78.dp
        else -> with(density) { navBottomPx.toDp() } + 12.dp
    }

    val statusText: String
    val statusColor: Color
    when {
        remainingBalance > 0.0 -> {
            statusText = "Balance ₹${inrFormat.format(remainingBalance.toLong())}"
            statusColor = if (isDark) Color(0xFFFDBA74) else Color(0xFFC2410C)
        }
        totalAmount > 0.0 -> {
            statusText = "Fully Paid ✓"
            statusColor = if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
        }
        else -> {
            statusText = "Fill required details"
            statusColor = secondaryText
        }
    }

    val ctaStart = accentColor
    val ctaEnd = lerp(accentColor, Color(0xFF0F172A), if (isDark) 0.10f else 0.18f)
    val ctaInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = bottomPadding)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isDark) 10.dp else 8.dp,
                    shape = dockShape,
                    clip = false
                )
                .modernFormCardSurface(
                    shape = dockShape,
                    backdrop = backdrop,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    accentColor = accentColor
                )
                .padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Total ₹${inrFormat.format(totalAmount.toLong())}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum")
                )
                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            val ctaShape = RoundedCornerShape(percent = 50)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clip(ctaShape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = if (isSaving) {
                                listOf(ctaStart.copy(alpha = 0.65f), ctaEnd.copy(alpha = 0.65f))
                            } else {
                                listOf(ctaStart, ctaEnd)
                            }
                        ),
                        shape = ctaShape
                    )
                    .pressScale(ctaInteraction)
                    .clickable(
                        enabled = !isSaving,
                        interactionSource = ctaInteraction,
                        indication = null,
                        onClick = onSaveClick
                    )
                    .padding(horizontal = 18.dp)
                    .testTag(saveTestTag),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = if (isEditing) "Update" else "Save Entry",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
