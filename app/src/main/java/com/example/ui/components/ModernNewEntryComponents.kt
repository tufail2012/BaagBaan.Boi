package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import java.text.NumberFormat
import java.util.Locale

private val EmeraldReady = Color(0xFF10B981)
private val AmberIncomplete = Color(0xFFF59E0B)
private val CoralBalance = Color(0xFFF97316)

/**
 * Marks a subtree (the 6 New Entry forms) as rendering in 100% solid Matte Studio mode:
 * zero custom wallpaper bleed-through, zero Liquid Glass, zero backdrop blur, lightweight vector icons.
 */
val LocalMatteStudioForm = staticCompositionLocalOf { false }

val MATTE_CARD_SHAPE = RoundedCornerShape(20.dp)
val MATTE_FIELD_SHAPE = RoundedCornerShape(14.dp)

// ============================================================
// MATTE STUDIO COLOR TOKENS
// ============================================================

fun matteStudioCanvasColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF000000)
    isDark -> Color(0xFF0F1116)
    else -> Color(0xFFF4F6F9)
}

fun matteStudioCardColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF111114)
    isDark -> Color(0xFF171A21)
    else -> Color(0xFFFFFFFF)
}

fun matteStudioCardBorderColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF222228)
    isDark -> Color(0xFF262B36)
    else -> Color(0xFFE2E8F0)
}

fun matteStudioInputFillColor(isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> Color(0xFF1A1A1F)
    isDark -> Color(0xFF20242E)
    else -> Color(0xFFF1F4F8)
}

fun matteStudioInputFocusedFillColor(accentColor: Color, isDark: Boolean, isAmoled: Boolean): Color = when {
    isAmoled -> lerp(Color(0xFF1A1A1F), accentColor, 0.10f)
    isDark -> lerp(Color(0xFF20242E), accentColor, 0.10f)
    else -> lerp(Color.White, accentColor, 0.06f)
}

fun matteStudioPrimaryText(isDark: Boolean): Color =
    if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)

fun matteStudioSecondaryText(isDark: Boolean): Color =
    if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

/**
 * 100% solid Matte Studio card surface (no Liquid Glass, no backdrop blur, no haze).
 * Applies regardless of the global Liquid Glass / Material 3 Soft Blur / Pure Flat setting.
 */
@Composable
fun Modifier.modernFormCardSurface(
    shape: CornerBasedShape = MATTE_CARD_SHAPE,
    backdrop: Backdrop? = null,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary
): Modifier {
    val bg = matteStudioCardColor(isDark = isDark, isAmoled = isAmoled)
    val borderColor = matteStudioCardBorderColor(isDark = isDark, isAmoled = isAmoled)
    return this
        .clip(shape)
        .background(bg, shape)
        .border(0.75.dp, borderColor, shape)
}

/**
 * Clean solid tonal input modifier for Matte Studio forms:
 * - Unfocused: #F1F4F8 (Light), #20242E (Dark), #1A1A1F (AMOLED) + 0.75.dp hairline border
 * - Focused: subtle accent tint over white/slate + crisp 1.5.dp accentColor focus ring
 */
@Composable
fun Modifier.matteStudioInputSurface(
    shape: CornerBasedShape = MATTE_FIELD_SHAPE,
    isDark: Boolean = isAppInDarkMode(),
    isAmoled: Boolean = isAppInAmoledMode(),
    accentColor: Color = MaterialTheme.colorScheme.primary
): Modifier {
    var isFocused by remember { mutableStateOf(false) }
    val fillColor by animateColorAsState(
        targetValue = if (isFocused) {
            matteStudioInputFocusedFillColor(accentColor = accentColor, isDark = isDark, isAmoled = isAmoled)
        } else {
            matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled)
        },
        animationSpec = tween(durationMillis = 150),
        label = "MatteFieldFill"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) accentColor else matteStudioCardBorderColor(isDark = isDark, isAmoled = isAmoled),
        animationSpec = tween(durationMillis = 150),
        label = "MatteFieldBorder"
    )
    return this
        .onFocusChanged { isFocused = it.isFocused || it.hasFocus }
        .clip(shape)
        .background(fillColor, shape)
        .border(
            width = if (isFocused) 1.5.dp else 0.75.dp,
            color = borderColor,
            shape = shape
        )
}

/**
 * Recessed modern input container fill used inside New Entry forms.
 */
@Composable
fun modernInputInnerFill(isDark: Boolean, isAmoled: Boolean): Color =
    matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled)

/**
 * Completion status badge style for [ModernFormSectionCard].
 */
enum class SectionBadgeState {
    COMPLETE,
    REQUIRED,
    OPTIONAL
}

/**
 * Compact Top Studio Entry Header replacing the old bulky glass LiveBookingPassCard.
 * Single solid card with a crisp 3.dp left vertical accent bar in the active palette color,
 * inline serial input + tonal save/refresh buttons, completion pill, and live total badge.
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
    backdrop: Backdrop? = null,
    serialInputTestTag: String = "serial_number_input",
    placeholderText: String = "Type serial (e.g. LP-1001)",
    modifier: Modifier = Modifier
) {
    val cardShape = MATTE_CARD_SHAPE
    val safeTotal = totalSections.coerceAtLeast(1)
    val rawProgress = (completedSections.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 320),
        label = "StudioHeaderProgress"
    )
    val isAllReady = completedSections >= safeTotal
    val progressColor by animateColorAsState(
        targetValue = if (isAllReady) EmeraldReady else accentColor,
        animationSpec = tween(durationMillis = 240),
        label = "StudioHeaderProgressColor"
    )

    val primaryText = matteStudioPrimaryText(isDark)
    val secondaryText = matteStudioSecondaryText(isDark)
    val inputFill = matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled)
    val cardBorder = matteStudioCardBorderColor(isDark = isDark, isAmoled = isAmoled)
    val inrFormat = remember { NumberFormat.getNumberInstance(Locale("en", "IN")) }

    val badgeFg = when {
        isAllReady && isDark -> Color(0xFF34D399)
        isAllReady -> Color(0xFF047857)
        else -> primaryText
    }
    val totalFg = if (totalAmount > 0.0) {
        if (isDark) lerp(accentColor, Color.White, 0.22f) else accentColor
    } else {
        secondaryText
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .modernFormCardSurface(
                shape = cardShape,
                isDark = isDark,
                isAmoled = isAmoled,
                accentColor = accentColor
            )
    ) {
        // Crisp 3.dp vertical accent stripe in the active curated palette color
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(accentColor)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Service tag pill (+ EDITING badge) | Completion pill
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
                            .background(inputFill)
                            .border(0.75.dp, cardBorder, RoundedCornerShape(percent = 50))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = serviceIcon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = serviceName,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (isEditing) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(AmberIncomplete.copy(alpha = if (isDark) 0.18f else 0.14f))
                                .border(
                                    width = 0.75.dp,
                                    color = AmberIncomplete.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(percent = 50)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "EDITING",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                color = if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Compact completion pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(
                            if (isAllReady) EmeraldReady.copy(alpha = if (isDark) 0.18f else 0.12f)
                            else inputFill
                        )
                        .border(
                            width = 0.75.dp,
                            color = if (isAllReady) EmeraldReady.copy(alpha = 0.45f) else cardBorder,
                            shape = RoundedCornerShape(percent = 50)
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Canvas(modifier = Modifier.size(13.dp)) {
                        val strokePx = 2.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        drawArc(
                            color = progressColor.copy(alpha = 0.22f),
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
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        maxLines = 1
                    )
                }
            }

            // Bottom Row: Inline Serial Input + Save/Refresh buttons | Live Total Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(MATTE_FIELD_SHAPE)
                        .background(inputFill)
                        .border(0.75.dp, cardBorder, MATTE_FIELD_SHAPE)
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
                                    tint = secondaryText,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                            Text(
                                text = "SERIAL NO.",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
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
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            cursorBrush = SolidColor(accentColor),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            modifier = Modifier
                                .fillMaxWidth()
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
                                    .background(accentColor.copy(alpha = if (isDark) 0.18f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = "Save Serial Number",
                                    tint = accentColor,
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
                                .background(
                                    matteStudioCardColor(isDark = isDark, isAmoled = isAmoled)
                                )
                                .border(0.75.dp, cardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "New Serial",
                                tint = secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Right-aligned live total badge
                Column(
                    modifier = Modifier
                        .clip(MATTE_FIELD_SHAPE)
                        .background(
                            if (totalAmount > 0.0) accentColor.copy(alpha = if (isDark) 0.12f else 0.08f)
                            else inputFill
                        )
                        .border(
                            width = 0.75.dp,
                            color = if (totalAmount > 0.0) accentColor.copy(alpha = 0.32f) else cardBorder,
                            shape = MATTE_FIELD_SHAPE
                        )
                        .padding(horizontal = 11.dp, vertical = 9.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (totalAmount > 0.0) "TOTAL" else "STATUS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = secondaryText,
                        maxLines = 1
                    )
                    Text(
                        text = if (totalAmount > 0.0) "₹${inrFormat.format(totalAmount.toLong())}" else "New Entry",
                        fontSize = if (totalAmount > 0.0) 14.5.sp else 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = totalFg,
                        maxLines = 1,
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum")
                    )
                }
            }
        }
    }
}

/**
 * Outlined Studio Section Group: minimal external header slightly above a clean solid card.
 * Forces all child inputs into Matte Studio mode (zero glass, zero blur, lightweight vector icons).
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
    val secondaryText = matteStudioSecondaryText(isDark)

    val statusText = when (badgeState) {
        SectionBadgeState.COMPLETE -> "Done ✓"
        SectionBadgeState.REQUIRED -> "Required"
        SectionBadgeState.OPTIONAL -> "Optional"
    }
    val statusColor = when (badgeState) {
        SectionBadgeState.COMPLETE -> if (isDark) Color(0xFF34D399) else Color(0xFF047857)
        SectionBadgeState.REQUIRED -> if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
        SectionBadgeState.OPTIONAL -> if (isDark) Color(0xFF64748B) else Color(0xFF64748B)
    }

    val innerSpec = remember(isDark, isAmoled, accentColor) {
        FieldGlassSpec(
            backdrop = null,
            hazeState = null,
            isDark = isDark,
            flat = true,
            accent = accentColor,
            isAmoled = isAmoled,
            matteStudio = true
        )
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // External minimal section header above the card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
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
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = title.uppercase(),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = statusText,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = statusColor,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Clean solid Matte Studio card housing this section's fields
        CompositionLocalProvider(
            LocalMatteStudioForm provides true,
            LocalFieldGlassSpec provides innerSpec
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .modernFormCardSurface(
                        shape = MATTE_CARD_SHAPE,
                        isDark = isDark,
                        isAmoled = isAmoled,
                        accentColor = accentColor
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

/**
 * Compact solid read-only calculated readout pod matching the Matte Studio input style.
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
        isDark -> Color(0xFF34D399)
        else -> Color(0xFF047857)
    }
    val secondaryText = matteStudioSecondaryText(isDark)

    Column(
        modifier = modifier
            .clip(MATTE_FIELD_SHAPE)
            .background(
                lerp(
                    matteStudioInputFillColor(isDark = isDark, isAmoled = isAmoled),
                    podTint,
                    if (isDark) 0.12f else 0.07f
                ),
                MATTE_FIELD_SHAPE
            )
            .border(
                width = 0.75.dp,
                color = podTint.copy(alpha = if (isDark) 0.35f else 0.28f),
                shape = MATTE_FIELD_SHAPE
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
