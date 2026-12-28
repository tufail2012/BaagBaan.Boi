package com.example.ui.components

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.animation.iosPressable
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.FontVisibilityLevel
import com.example.ui.theme.HapticArea
import com.example.ui.theme.LiquidGlassArea
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.LiquidGlassScopePreferences
import com.example.ui.theme.LocalFontVisibilityLevel
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.theme.appInputShape
import com.example.ui.theme.boostTextWeight
import com.example.util.WhatsAppHelper
import com.example.ui.components.backdrop.Backdrop
import dev.chrisbanes.haze.HazeState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DossierTimelineInstallment(
    val amount: Double,
    val date: String,
    val modeLabel: String,
    val typeLabel: String
)

data class DossierDetailRowItem(
    val icon: ImageVector,
    val iconTint: Color,
    val label: String,
    val value: String,
    val valueColor: Color? = null,
    val onClick: (() -> Unit)? = null,
    val testTag: String? = null
)

/**
 * 28.dp Apple Wallet-grade surface with a refined top-edge specular rim.
 * Respects Liquid Glass, Material 3 Soft Blur, Pure Flat, and AMOLED modes.
 */
@Composable
fun Modifier.walletPassHeroSurface(
    backdrop: Backdrop?,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    shape: CornerBasedShape = RoundedCornerShape(28.dp)
): Modifier {
    val isDarkOrAmoled = isDark || isAmoled
    val isMaterialLook = MaterialLookPreference.enabled
    val isRecordsGlass = !isMaterialLook &&
        LiquidGlassPreference.enabled &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.RECORDS_AND_CARDS) &&
        backdrop != null &&
        isGlassSupported()

    val specularRim = remember(isDarkOrAmoled, accentColor) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDarkOrAmoled) 0.34f else 0.72f),
                accentColor.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.14f),
                Color.White.copy(alpha = if (isDarkOrAmoled) 0.04f else 0.10f)
            )
        )
    }

    val subtleWash = remember(isDarkOrAmoled, accentColor) {
        Brush.verticalGradient(
            colors = listOf(
                accentColor.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.09f),
                Color.Transparent
            )
        )
    }

    return when {
        isMaterialLook -> this
            .material3SoftBlurCard(backdrop = backdrop, shape = shape)
            .background(subtleWash, shape)
            .border(1.dp, specularRim, shape)

        isRecordsGlass && backdrop != null -> this
            .liquidGlassNav(
                shape = shape,
                backdrop = backdrop,
                area = LiquidGlassArea.RECORDS_AND_CARDS
            )
            .background(subtleWash, shape)
            .border(1.dp, specularRim, shape)

        else -> {
            val baseBg = when {
                isAmoled -> Color(0xFF101114)
                isDark -> Color(0xFF161922)
                else -> MaterialTheme.colorScheme.surfaceContainerLowest
            }
            this
                .clip(shape)
                .background(baseBg, shape)
                .background(subtleWash, shape)
                .border(1.dp, specularRim, shape)
        }
    }
}

private fun dossierStatusStyle(
    statusLabel: String,
    accentColor: Color,
    isDarkOrAmoled: Boolean
): Pair<Color, Color> {
    return when {
        statusLabel.equals("Cancelled", ignoreCase = true) -> {
            val fg = if (isDarkOrAmoled) Color(0xFFFCA5A5) else Color(0xFFDC2626)
            val bg = if (isDarkOrAmoled) Color(0xFF7F1D1D).copy(alpha = 0.50f) else Color(0xFFFEE2E2)
            fg to bg
        }
        statusLabel.equals("Received", ignoreCase = true) ||
            statusLabel.equals("Delivered", ignoreCase = true) -> {
            val fg = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF047857)
            val bg = if (isDarkOrAmoled) Color(0xFF064E3B).copy(alpha = 0.52f) else Color(0xFFD1FAE5)
            fg to bg
        }
        statusLabel.equals("Paid", ignoreCase = true) ||
            statusLabel.equals("Fully Paid", ignoreCase = true) -> {
            val fg = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF15803D)
            val bg = if (isDarkOrAmoled) Color(0xFF14532D).copy(alpha = 0.50f) else Color(0xFFDCFCE7)
            fg to bg
        }
        statusLabel.equals("Partial", ignoreCase = true) ||
            statusLabel.equals("Advance Paid", ignoreCase = true) -> {
            val fg = if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFB45309)
            val bg = if (isDarkOrAmoled) Color(0xFF78350F).copy(alpha = 0.48f) else Color(0xFFFEF3C7)
            fg to bg
        }
        else -> {
            val fg = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.2f)
            val bg = accentColor.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.13f)
            fg to bg
        }
    }
}

private fun dialFarmerNumber(context: Context, phone: String) {
    val clean = phone.trim()
    if (clean.isBlank()) {
        Toast.makeText(context, "Phone number is not available", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
    } catch (_: Exception) {
        Toast.makeText(context, "Could not open phone dialer", Toast.LENGTH_SHORT).show()
    }
}

/**
 * 1. Flagship 28.dp Apple Wallet-Style Booking Hero Pass Card.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletBookingHeroPassCard(
    serviceCategory: String,
    serialNumber: String,
    statusLabel: String,
    farmerName: String,
    address: String,
    bookingDate: String,
    contactNumber: String,
    totalAmount: Double,
    amountPaid: Double,
    remainingBalance: Double,
    isCancelled: Boolean,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    backdrop: Backdrop?,
    context: Context,
    onWhatsAppClick: () -> Unit,
    onReceiptClick: () -> Unit,
    onQuickPayClick: () -> Unit,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkOrAmoled = isDark || isAmoled
    val fontVis = LocalFontVisibilityLevel.current
    val haptics = rememberHaptics()
    val heroShape = RoundedCornerShape(28.dp)

    val primaryText = when (fontVis) {
        FontVisibilityLevel.HIGH_CONTRAST -> if (isDarkOrAmoled) Color.White else Color.Black
        else -> if (isDarkOrAmoled) Color.White else Color(0xFF0B1220)
    }
    val secondaryText = if (isDarkOrAmoled) Color(0xFFCBD5E1) else Color(0xFF475569)
    val mutedText = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerColor = if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color(0xFF0F172A).copy(alpha = 0.08f)
    val pillNeutralBg = if (isDarkOrAmoled) Color.White.copy(alpha = 0.09f) else Color(0xFF0F172A).copy(alpha = 0.055f)
    val pillNeutralBorder = if (isDarkOrAmoled) Color.White.copy(alpha = 0.14f) else Color(0xFF0F172A).copy(alpha = 0.08f)

    val emerald = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val amber = if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val rose = if (isDarkOrAmoled) Color(0xFFFB7185) else Color(0xFFE11D48)

    val isSettled = remainingBalance <= 0.01 && !isCancelled
    val rawRatio = if (totalAmount > 0.0) (amountPaid / totalAmount).toFloat().coerceIn(0f, 1f) else if (isSettled) 1f else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawRatio,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "walletHeroPayProgress"
    )
    val paidPercent = (rawRatio * 100f).toInt().coerceIn(0, 100)
    val progressTint by animateColorAsState(
        targetValue = when {
            isCancelled -> rose
            isSettled -> emerald
            rawRatio > 0f -> amber
            else -> accentColor
        },
        animationSpec = tween(320),
        label = "walletHeroProgressColor"
    )

    val (statusFg, statusBg) = dossierStatusStyle(statusLabel, accentColor, isDarkOrAmoled)
    val catFg = if (isDarkOrAmoled) lerp(accentColor, Color.White, 0.25f) else lerp(accentColor, Color(0xFF0F172A), 0.2f)
    val catBg = accentColor.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.14f)

    val formattedSerial = "#${serialNumber.ifBlank { "01" }.removePrefix("#")}"
    val displayDate = if (bookingDate.isNotBlank()) AppFormatter.formatDisplayDateString(bookingDate) else "Today"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .walletPassHeroSurface(
                backdrop = backdrop,
                accentColor = if (isCancelled) rose else accentColor,
                isDark = isDark,
                isAmoled = isAmoled,
                shape = heroShape
            )
            .testTag("wallet_hero_pass_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row: Service Category Pill + Serial No. Pill + Live Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = catBg,
                        border = BorderStroke(0.75.dp, accentColor.copy(alpha = if (isDarkOrAmoled) 0.35f else 0.25f))
                    ) {
                        Text(
                            text = serviceCategory.ifBlank { "Local Plants" },
                            fontSize = 11.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                            color = catFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = pillNeutralBg,
                        border = BorderStroke(0.75.dp, pillNeutralBorder)
                    ) {
                        Text(
                            text = formattedSerial,
                            fontSize = 11.sp,
                            fontWeight = boostTextWeight(FontWeight.ExtraBold, fontVis),
                            color = primaryText,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                val isSheenStatus = statusLabel.equals("Paid", ignoreCase = true) ||
                    statusLabel.equals("Fully Paid", ignoreCase = true) ||
                    statusLabel.equals("Settled", ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = statusBg,
                    border = BorderStroke(0.75.dp, statusFg.copy(alpha = if (isDarkOrAmoled) 0.40f else 0.28f)),
                    modifier = if (isSheenStatus) {
                        Modifier.liquidMetalSheen(
                            enabled = true,
                            baseTint = Color(0xFF10B981),
                            intensity = 0.65f
                        )
                    } else {
                        Modifier
                    }
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                        color = statusFg,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Identity Block: Farmer Name, Address, Date & Tappable Phone Pill
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = farmerName.ifBlank { "Unnamed Farmer" },
                    fontSize = 22.sp,
                    lineHeight = 26.sp,
                    fontWeight = boostTextWeight(FontWeight.ExtraBold, fontVis),
                    color = primaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (address.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Location",
                            tint = mutedText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = address,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = pillNeutralBg,
                        border = BorderStroke(0.75.dp, pillNeutralBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = "Booking Date",
                                tint = mutedText,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = displayDate,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = secondaryText,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }

                    if (contactNumber.isNotBlank()) {
                        Surface(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                dialFarmerNumber(context, contactNumber)
                            },
                            shape = RoundedCornerShape(percent = 50),
                            color = accentColor.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
                            border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .heightIn(min = 28.dp)
                                .testTag("hero_phone_pill")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = "Call Farmer",
                                    tint = catFg,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = contactNumber,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = catFg,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = dividerColor, thickness = 0.75.dp)

            // Financial Pulse Strip (3 columns + tabular numerals)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    FinancialPulseColumn(
                        label = "Total",
                        value = AppFormatter.formatMoneyWhole(totalAmount),
                        valueColor = primaryText,
                        labelColor = mutedText,
                        alignment = Alignment.Start,
                        modifier = Modifier.weight(1f)
                    )
                    FinancialPulseColumn(
                        label = "Paid",
                        value = AppFormatter.formatMoneyWhole(amountPaid),
                        valueColor = emerald,
                        labelColor = mutedText,
                        alignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Balance Due",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = mutedText,
                            maxLines = 1
                        )
                        if (isSettled) {
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = emerald.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.14f),
                                modifier = Modifier.liquidMetalSheen(
                                    enabled = true,
                                    baseTint = Color(0xFF10B981),
                                    intensity = 0.65f
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Settled",
                                        fontSize = 12.sp,
                                        fontWeight = boostTextWeight(FontWeight.ExtraBold, fontVis),
                                        color = emerald,
                                        maxLines = 1
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Settled",
                                        tint = emerald,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        } else {
                            val dueColor = if (isCancelled) rose else if (amountPaid > 0.0) amber else rose
                            Text(
                                text = AppFormatter.formatMoneyWhole(remainingBalance),
                                fontSize = 16.sp,
                                fontWeight = boostTextWeight(FontWeight.ExtraBold, fontVis),
                                color = dueColor,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Animated 5.dp Payment Completion Progress Bar + % label
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val trackColor = if (isDarkOrAmoled) Color.White.copy(alpha = 0.12f) else Color(0xFF0F172A).copy(alpha = 0.08f)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(trackColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(6.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(progressTint)
                        )
                    }
                    Text(
                        text = if (isCancelled) "Cancelled" else "$paidPercent% Paid",
                        fontSize = 11.5.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                        color = if (isCancelled) rose else progressTint,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(color = dividerColor, thickness = 0.75.dp)

            // 4-Button iOS Circular Quick-Action Row
            val hasDue = remainingBalance > 0.01 && !isCancelled
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top
            ) {
                DossierCircleActionButton(
                    icon = Icons.Rounded.Call,
                    label = "Call",
                    tint = Color(0xFF0EA5E9),
                    isDarkOrAmoled = isDarkOrAmoled,
                    testTag = "hero_action_call",
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        dialFarmerNumber(context, contactNumber)
                    },
                    modifier = Modifier.weight(1f)
                )
                DossierCircleActionButton(
                    icon = Icons.Rounded.Chat,
                    label = "WhatsApp",
                    tint = Color(0xFF22C55E),
                    isDarkOrAmoled = isDarkOrAmoled,
                    testTag = "hero_action_whatsapp",
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onWhatsAppClick()
                    },
                    modifier = Modifier.weight(1f)
                )
                DossierCircleActionButton(
                    icon = Icons.Rounded.ReceiptLong,
                    label = "Receipt",
                    tint = accentColor,
                    isDarkOrAmoled = isDarkOrAmoled,
                    testTag = "hero_action_receipt",
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onReceiptClick()
                    },
                    modifier = Modifier.weight(1f)
                )
                if (hasDue) {
                    DossierCircleActionButton(
                        icon = Icons.Rounded.Payments,
                        label = "+₹ Pay",
                        tint = Color(0xFFF59E0B),
                        isDarkOrAmoled = isDarkOrAmoled,
                        testTag = "hero_action_quick_pay",
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onQuickPayClick()
                        },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    DossierCircleActionButton(
                        icon = Icons.Rounded.ContentCopy,
                        label = "Copy",
                        tint = Color(0xFF8B5CF6),
                        isDarkOrAmoled = isDarkOrAmoled,
                        testTag = "hero_action_copy",
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onCopyClick()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FinancialPulseColumn(
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier
) {
    val fontVis = LocalFontVisibilityLevel.current
    Column(
        modifier = modifier,
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = labelColor,
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = boostTextWeight(FontWeight.ExtraBold, fontVis),
            color = valueColor,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DossierCircleActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    isDarkOrAmoled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontVis = LocalFontVisibilityLevel.current
    val circleBg = tint.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.13f)
    val circleBorder = tint.copy(alpha = if (isDarkOrAmoled) 0.40f else 0.24f)
    val iconColor = if (isDarkOrAmoled) lerp(tint, Color.White, 0.22f) else lerp(tint, Color(0xFF0F172A), 0.15f)
    val labelColor = if (isDarkOrAmoled) Color(0xFFE2E8F0) else Color(0xFF1E293B)

    Column(
        modifier = modifier
            .iosPressable(onClick = onClick, scaleDown = 0.92f)
            .padding(vertical = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .interactiveLiquidPress(shape = CircleShape)
                .clip(CircleShape)
                .background(circleBg)
                .border(0.85.dp, circleBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(21.dp)
            )
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * 2. Visual Order Journey Stepper Card with 1-tap toggle pill for Delivery/Received status.
 */
@Composable
fun DossierJourneyStepperCard(
    steps: List<OrderLifecycleStep>,
    isCancelled: Boolean,
    isDelivered: Boolean,
    deliveredLabel: String = "Mark Received",
    completedDeliveredLabel: String = "Received",
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    backdrop: Backdrop?,
    showTogglePill: Boolean = true,
    cancelledDate: String = "",
    onToggleDelivered: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (steps.isEmpty()) return
    val fontVis = LocalFontVisibilityLevel.current
    val haptics = rememberHaptics()
    val cardShape = RoundedCornerShape(24.dp)

    val primaryText = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val mutedText = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val emerald = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val amber = if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val rose = if (isDarkOrAmoled) Color(0xFFFB7185) else Color(0xFFE11D48)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .bookingDetailLiquidGlass(backdrop = backdrop, shape = cardShape)
            .testTag("dossier_journey_stepper_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row + 1-tap Delivery/Received toggle pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ORDER JOURNEY",
                    fontSize = 11.sp,
                    fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                    letterSpacing = 0.8.sp,
                    color = if (isCancelled) rose else if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f)
                )

                if (showTogglePill && !isCancelled) {
                    val pillColor = if (isDelivered) emerald else accentColor
                    Surface(
                        onClick = {
                            haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                            onToggleDelivered()
                        },
                        shape = RoundedCornerShape(percent = 50),
                        color = if (isDelivered) {
                            pillColor.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.16f)
                        } else {
                            pillColor.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.10f)
                        },
                        border = BorderStroke(if (isDelivered) 1.1.dp else 1.dp, pillColor.copy(alpha = if (isDelivered) 0.65f else 0.50f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 38.dp)
                            .testTag("toggle_delivered_status_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = if (isDelivered) Icons.Rounded.Verified else Icons.Rounded.CheckCircle,
                                contentDescription = if (isDelivered) completedDeliveredLabel else deliveredLabel,
                                tint = pillColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isDelivered) "$completedDeliveredLabel ✓" else deliveredLabel,
                                fontSize = 11.5.sp,
                                fontWeight = boostTextWeight(FontWeight.ExtraBold, fontVis),
                                color = pillColor,
                                maxLines = 1
                            )
                        }
                    }
                } else if (isCancelled) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = rose.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f)
                    ) {
                        val badgeLabel = if (cancelledDate.isNotBlank()) {
                            "Cancelled • ${AppFormatter.formatDisplayDateString(cancelledDate)}"
                        } else {
                            "Cancelled"
                        }
                        Text(
                            text = badgeLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = rose,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Horizontal stepper nodes + connectors
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                steps.forEachIndexed { index, step ->
                    val effectiveState = when {
                        isCancelled && index == steps.lastIndex -> LifecycleStepState.CANCELLED
                        else -> step.state
                    }
                    val nodeColor = when (effectiveState) {
                        LifecycleStepState.COMPLETED -> emerald
                        LifecycleStepState.ACTIVE -> amber
                        LifecycleStepState.CANCELLED -> rose
                        LifecycleStepState.PENDING -> if (isDarkOrAmoled) Color.White.copy(alpha = 0.22f) else Color(0xFFCBD5E1)
                    }
                    val prevCompleted = index > 0 && steps[index - 1].state == LifecycleStepState.COMPLETED && !isCancelled
                    val nextCompleted = index < steps.lastIndex && step.state == LifecycleStepState.COMPLETED && !isCancelled
                    val idleLine = if (isDarkOrAmoled) Color.White.copy(alpha = 0.14f) else Color(0xFFE2E8F0)

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left connector
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(2.5.dp)
                                    .background(
                                        when {
                                            index == 0 -> Color.Transparent
                                            isCancelled && index == steps.lastIndex -> rose.copy(alpha = 0.45f)
                                            prevCompleted -> emerald.copy(alpha = 0.72f)
                                            else -> idleLine
                                        }
                                    )
                            )
                            // Node circle
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (effectiveState) {
                                            LifecycleStepState.COMPLETED,
                                            LifecycleStepState.ACTIVE,
                                            LifecycleStepState.CANCELLED -> nodeColor
                                            LifecycleStepState.PENDING -> if (isDarkOrAmoled) Color.White.copy(alpha = 0.08f) else Color(0xFFF1F5F9)
                                        }
                                    )
                                    .border(
                                        width = if (effectiveState == LifecycleStepState.PENDING) 1.5.dp else 0.dp,
                                        color = if (effectiveState == LifecycleStepState.PENDING) nodeColor else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when (effectiveState) {
                                    LifecycleStepState.COMPLETED -> Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = step.title,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    LifecycleStepState.CANCELLED -> Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Cancelled",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    LifecycleStepState.ACTIVE -> Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                    LifecycleStepState.PENDING -> Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(nodeColor)
                                    )
                                }
                            }
                            // Right connector
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(2.5.dp)
                                    .background(
                                        when {
                                            index == steps.lastIndex -> Color.Transparent
                                            isCancelled && index == steps.lastIndex - 1 -> rose.copy(alpha = 0.45f)
                                            nextCompleted -> emerald.copy(alpha = 0.72f)
                                            else -> idleLine
                                        }
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (isCancelled && index == steps.lastIndex) "Cancelled" else step.title,
                            fontSize = 11.5.sp,
                            fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                            color = when (effectiveState) {
                                LifecycleStepState.CANCELLED -> rose
                                LifecycleStepState.PENDING -> mutedText
                                else -> primaryText
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (step.subtitle.isNotBlank()) {
                            Text(
                                text = step.subtitle,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3. iOS Settings-Style Grouped Detail Card with multi-color rounded-square icon badges.
 */
@Composable
fun DossierGroupedDetailCard(
    headerTitle: String,
    rows: List<DossierDetailRowItem>,
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    extraContent: (@Composable () -> Unit)? = null
) {
    val visibleRows = rows.filter { it.value.isNotBlank() }
    if (visibleRows.isEmpty() && extraContent == null) return

    val fontVis = LocalFontVisibilityLevel.current
    val cardShape = RoundedCornerShape(24.dp)
    val primaryText = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val mutedText = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerColor = if (isDarkOrAmoled) Color.White.copy(alpha = 0.09f) else Color(0xFF0F172A).copy(alpha = 0.07f)
    val titleColor = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .bookingDetailLiquidGlass(backdrop = backdrop, shape = cardShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = headerTitle.uppercase(Locale.getDefault()),
                fontSize = 11.sp,
                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                letterSpacing = 0.8.sp,
                color = titleColor
            )

            if (visibleRows.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    visibleRows.forEachIndexed { idx, row ->
                        val rowModifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (row.testTag != null) Modifier.testTag(row.testTag) else Modifier
                            )
                            .then(
                                if (row.onClick != null) {
                                    Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(onClick = row.onClick)
                                } else Modifier
                            )
                            .padding(vertical = 8.dp)

                        Row(
                            modifier = rowModifier,
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(row.iconTint.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = row.icon,
                                    contentDescription = row.label,
                                    tint = if (isDarkOrAmoled) lerp(row.iconTint, Color.White, 0.2f) else row.iconTint,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Text(
                                text = row.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = mutedText,
                                modifier = Modifier.weight(0.95f)
                            )
                            Text(
                                text = row.value,
                                fontSize = 13.5.sp,
                                fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                color = row.valueColor ?: primaryText,
                                textAlign = TextAlign.End,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1.25f)
                            )
                        }
                        if (idx < visibleRows.lastIndex) {
                            HorizontalDivider(
                                color = dividerColor,
                                thickness = 0.65.dp,
                                modifier = Modifier.padding(start = 44.dp)
                            )
                        }
                    }
                }
            }

            if (extraContent != null) {
                extraContent()
            }
        }
    }
}

/**
 * 4. Vertical Payment Installment Timeline Card with emerald dot track, "+ Add Payment" pill,
 *    delete confirmation trigger, and clean empty state.
 */
@Composable
fun DossierPaymentTimelineCard(
    installments: List<DossierTimelineInstallment>,
    totalPaid: Double,
    remainingBalance: Double,
    isCancelled: Boolean,
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    backdrop: Backdrop?,
    onAddPaymentClick: () -> Unit,
    onDeleteInstallment: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val fontVis = LocalFontVisibilityLevel.current
    val haptics = rememberHaptics()
    val cardShape = RoundedCornerShape(24.dp)
    val emerald = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val lineColor = emerald.copy(alpha = if (isDarkOrAmoled) 0.42f else 0.34f)
    val primaryText = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val mutedText = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val tileBg = if (isDarkOrAmoled) Color.White.copy(alpha = 0.055f) else Color(0xFF0F172A).copy(alpha = 0.035f)
    val tileBorder = if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color(0xFF0F172A).copy(alpha = 0.07f)
    val titleColor = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f)
    val canAddPayment = remainingBalance > 0.01 && !isCancelled

    Box(
        modifier = modifier
            .fillMaxWidth()
            .bookingDetailLiquidGlass(backdrop = backdrop, shape = cardShape)
            .testTag("dossier_payment_timeline_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row: "Payment History" + count pill + "+ Add Payment" pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "PAYMENT HISTORY",
                        fontSize = 11.sp,
                        fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                        letterSpacing = 0.8.sp,
                        color = titleColor
                    )
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = emerald.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.13f)
                    ) {
                        Text(
                            text = "${installments.size}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                if (canAddPayment) {
                    Surface(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            onAddPaymentClick()
                        },
                        shape = RoundedCornerShape(percent = 50),
                        color = accentColor.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f),
                        border = BorderStroke(0.85.dp, accentColor.copy(alpha = 0.40f)),
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .testTag("timeline_add_payment_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = titleColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Add Payment",
                                fontSize = 11.5.sp,
                                fontWeight = boostTextWeight(FontWeight.Bold, fontVis),
                                color = titleColor
                            )
                        }
                    }
                } else if (totalPaid > 0.0) {
                    Text(
                        text = AppFormatter.formatMoneyWhole(totalPaid),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = emerald,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }

            if (installments.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(tileBg)
                        .border(0.75.dp, tileBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = mutedText.copy(alpha = 0.7f),
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "No payments recorded yet",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryText
                    )
                    if (!isCancelled) {
                        Button(
                            onClick = onAddPaymentClick,
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("record_first_payment_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Record First Payment",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    installments.forEachIndexed { index, inst ->
                        val isFirst = index == 0
                        val isLast = index == installments.lastIndex
                        val displayDate = if (inst.date.isNotBlank()) AppFormatter.formatDisplayDateString(inst.date) else "—"

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    val railX = 10.dp.toPx()
                                    val dotR = 4.5.dp.toPx()
                                    val centerY = size.height / 2f
                                    val stroke = 2.dp.toPx()
                                    if (!isFirst) {
                                        drawLine(
                                            color = lineColor,
                                            start = Offset(railX, 0f),
                                            end = Offset(railX, (centerY - dotR - 2.dp.toPx()).coerceAtLeast(0f)),
                                            strokeWidth = stroke,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    if (!isLast) {
                                        drawLine(
                                            color = lineColor,
                                            start = Offset(railX, (centerY + dotR + 2.dp.toPx()).coerceAtMost(size.height)),
                                            end = Offset(railX, size.height),
                                            strokeWidth = stroke,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    drawCircle(
                                        color = emerald.copy(alpha = 0.22f),
                                        radius = dotR + 3.dp.toPx(),
                                        center = Offset(railX, centerY)
                                    )
                                    drawCircle(
                                        color = emerald,
                                        radius = dotR,
                                        center = Offset(railX, centerY)
                                    )
                                }
                                .padding(start = 26.dp, bottom = if (isLast) 0.dp else 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(tileBg)
                                    .border(0.75.dp, tileBorder, RoundedCornerShape(14.dp))
                                    .padding(start = 12.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = inst.typeLabel.ifBlank { "Payment Addition" },
                                        fontSize = 13.sp,
                                        fontWeight = boostTextWeight(FontWeight.SemiBold, fontVis),
                                        color = primaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = displayDate,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = mutedText,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = emerald.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.11f)
                                        ) {
                                            Text(
                                                text = inst.modeLabel.ifBlank { "Cash" },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = emerald,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "+${AppFormatter.formatMoneyWhole(inst.amount)}",
                                    fontSize = 14.5.sp,
                                    fontWeight = boostTextWeight(FontWeight.ExtraBold, fontVis),
                                    color = emerald,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    maxLines = 1
                                )

                                IconButton(
                                    onClick = { onDeleteInstallment(index) },
                                    modifier = Modifier.testTag("delete_installment_button_$index")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete Installment",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                                        modifier = Modifier.size(19.dp)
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

private val DOSSIER_DDMMYYYY_FMT: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
}
private val DOSSIER_PARSE_FMTS: ThreadLocal<List<SimpleDateFormat>> = ThreadLocal.withInitial {
    listOf("dd/MM/yyyy", "dd-MM-yyyy", "yyyy-MM-dd").map { pattern ->
        SimpleDateFormat(pattern, Locale.getDefault()).apply { isLenient = false }
    }
}

internal fun formatDateMillisDdMmYyyy(millis: Long): String {
    return DOSSIER_DDMMYYYY_FMT.get()!!.format(Date(millis))
}

internal fun parseDateToMillisOrNow(dateStr: String): Long {
    val trimmed = dateStr.trim()
    if (trimmed.isBlank()) return System.currentTimeMillis()
    val formatters = DOSSIER_PARSE_FMTS.get()!!
    for (sdf in formatters) {
        try {
            val parsed = sdf.parse(trimmed)
            if (parsed != null) {
                val cal = Calendar.getInstance().apply {
                    time = parsed
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                return cal.timeInMillis
            }
        } catch (_: Exception) {
        }
    }
    return System.currentTimeMillis()
}

private fun startOfNoonCalendar(offsetDays: Int = 0): Calendar {
    return Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, offsetDays)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}

private fun isSameCalendarDay(millisA: Long, millisB: Long): Boolean {
    val a = Calendar.getInstance().apply { timeInMillis = millisA }
    val b = Calendar.getInstance().apply { timeInMillis = millisB }
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

@Composable
internal fun QuickPayDatePickerSection(
    selectedDateMillis: Long,
    onDateSelectedMillis: (Long) -> Unit,
    accentColor: Color,
    isDark: Boolean,
    testTagPrefix: String = "quick_pay",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val todayMillis = remember { startOfNoonCalendar(0).timeInMillis }
    val yesterdayMillis = remember { startOfNoonCalendar(-1).timeInMillis }
    val isToday = isSameCalendarDay(selectedDateMillis, todayMillis)
    val isYesterday = isSameCalendarDay(selectedDateMillis, yesterdayMillis)
    val formattedDate = remember(selectedDateMillis) { formatDateMillisDdMmYyyy(selectedDateMillis) }
    val displayLabel = when {
        isToday -> "Today • $formattedDate"
        isYesterday -> "Yesterday • $formattedDate"
        else -> formattedDate
    }

    val chipBg = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF0F172A).copy(alpha = 0.05f)
    val chipBorder = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF0F172A).copy(alpha = 0.10f)
    val rowBg = if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFF0F172A).copy(alpha = 0.035f)
    val rowBorder = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF0F172A).copy(alpha = 0.12f)
    val tnumStyle = remember { TextStyle(fontFeatureSettings = "tnum") }

    val openDatePicker: () -> Unit = {
        val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                onDateSelectedMillis(picked)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Payment Date",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    Triple("Today", isToday, todayMillis),
                    Triple("Yesterday", isYesterday, yesterdayMillis)
                ).forEach { (label, selected, targetMillis) ->
                    Surface(
                        onClick = {
                            haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                            onDateSelectedMillis(targetMillis)
                        },
                        shape = RoundedCornerShape(percent = 50),
                        color = if (selected) accentColor else chipBg,
                        border = BorderStroke(0.75.dp, if (selected) accentColor else chipBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("${testTagPrefix}_date_${label.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Surface(
            onClick = {
                haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                openDatePicker()
            },
            shape = appInputShape(),
            color = rowBg,
            border = BorderStroke(0.85.dp, rowBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("${testTagPrefix}_date_picker_row")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = "Select payment date",
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = displayLabel,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = tnumStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Change date",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * 5. Fast Quick-Pay Modal Sheet (+₹500 / +₹1,000 / +₹5,000 / Full Due + Date Picker + Payment Mode).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DossierQuickPayDialog(
    farmerName: String,
    remainingBalance: Double,
    defaultDate: String,
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSavePayment: (amount: Double, date: String, mode: String) -> Unit
) {
    val haptics = rememberHaptics()
    var amountText by remember {
        mutableStateOf(
            if (remainingBalance > 0.01) {
                if (remainingBalance % 1.0 == 0.0) remainingBalance.toLong().toString()
                else String.format(Locale.US, "%.2f", remainingBalance)
            } else ""
        )
    }
    var selectedDateMillis by remember(defaultDate) {
        mutableStateOf(parseDateToMillisOrNow(defaultDate))
    }
    var selectedMode by remember { mutableStateOf("Cash") }
    var amountFieldFocused by remember { mutableStateOf(false) }
    val modes = remember { listOf("Cash", "mPay", "GPay", "Bank", "Cheque") }
    val quickPresets = remember(remainingBalance) {
        buildList {
            add("₹500" to 500.0)
            add("₹1,000" to 1000.0)
            add("₹5,000" to 5000.0)
            if (remainingBalance > 0.01) add("Full Due" to remainingBalance)
        }
    }

    val chipBg = if (isDarkOrAmoled) Color.White.copy(alpha = 0.08f) else Color(0xFF0F172A).copy(alpha = 0.05f)
    val chipBorder = if (isDarkOrAmoled) Color.White.copy(alpha = 0.14f) else Color(0xFF0F172A).copy(alpha = 0.10f)
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val canSave = parsedAmount > 0.0 && !isSaving

    MorphAlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Record Payment",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = buildString {
                        append(farmerName.ifBlank { "Farmer" })
                        if (remainingBalance > 0.01) {
                            append(" • Due ${AppFormatter.formatMoneyWhole(remainingBalance)}")
                        }
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick preset amount chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickPresets.forEach { (label, value) ->
                        val isMatch = kotlin.math.abs(parsedAmount - value) < 0.01
                        Surface(
                            onClick = {
                                haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                amountText = if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.US, "%.2f", value)
                            },
                            shape = RoundedCornerShape(percent = 50),
                            color = if (isMatch) accentColor else chipBg,
                            border = BorderStroke(0.75.dp, if (isMatch) accentColor else chipBorder),
                            modifier = Modifier.heightIn(min = 34.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (label == "Full Due") label else "+$label",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMatch) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Amount (₹)") },
                    placeholder = { Text("Enter amount") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = appInputShape(),
                    colors = elevatedInputFieldColors(isDark = isDarkOrAmoled, accentColor = accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassTextMagnifier()
                        .onFocusChanged { amountFieldFocused = it.isFocused }
                        .borderBeam(
                            active = amountFieldFocused,
                            cornerRadius = 16.dp,
                            colors = rememberAccentBeamColors(MaterialTheme.colorScheme.primary),
                            strokeWidth = 1.6.dp
                        )
                        .testTag("quick_pay_amount_input")
                )

                QuickPayDatePickerSection(
                    selectedDateMillis = selectedDateMillis,
                    onDateSelectedMillis = { selectedDateMillis = it },
                    accentColor = Color(0xFF059669),
                    isDark = isDarkOrAmoled,
                    testTagPrefix = "dossier_quick_pay"
                )

                // Payment Mode chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Payment Mode",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        modes.forEach { mode ->
                            val isSelected = selectedMode.equals(mode, ignoreCase = true)
                            Surface(
                                onClick = {
                                    haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                    selectedMode = mode
                                },
                                shape = RoundedCornerShape(percent = 50),
                                color = if (isSelected) Color(0xFF059669) else chipBg,
                                border = BorderStroke(0.75.dp, if (isSelected) Color(0xFF059669) else chipBorder),
                                modifier = Modifier.heightIn(min = 34.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = mode,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (canSave) {
                        onSavePayment(parsedAmount, formatDateMillisDdMmYyyy(selectedDateMillis), selectedMode)
                    }
                },
                enabled = canSave,
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF059669),
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("quick_pay_save_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = if (isSaving) "Saving..." else "Save Payment",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Cancel")
            }
        }
    )
}

/**
 * 6. Quick WhatsApp Menu with polite "Asalamualaikum" Payment Reminder (uses Business Name).
 */
@Composable
fun DossierWhatsAppQuickSheet(
    farmerName: String,
    contactNumber: String,
    serialNumber: String,
    businessName: String,
    remainingBalance: Double,
    isDarkOrAmoled: Boolean,
    context: Context,
    onDismiss: () -> Unit,
    onBookingConfirmation: () -> Unit,
    onTrackingUpdate: () -> Unit
) {
    val cleanBiz = businessName.trim().ifBlank { "BaagBaan Boi" }
    val greetingName = farmerName.trim().takeIf { it.isNotBlank() }?.let { " $it" }.orEmpty()
    val serialTag = serialNumber.ifBlank { "01" }

    MorphAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Send via WhatsApp",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WhatsAppQuickOptionRow(
                    icon = Icons.Rounded.ReceiptLong,
                    tint = Color(0xFF0EA5E9),
                    title = "Booking Confirmation",
                    subtitle = "Choose a formatted template message",
                    isDarkOrAmoled = isDarkOrAmoled,
                    testTag = "wa_option_confirmation",
                    onClick = {
                        onDismiss()
                        onBookingConfirmation()
                    }
                )
                WhatsAppQuickOptionRow(
                    icon = Icons.Rounded.LocalShipping,
                    tint = Color(0xFF8B5CF6),
                    title = "Tracking Update",
                    subtitle = "Share status & payment timeline",
                    isDarkOrAmoled = isDarkOrAmoled,
                    testTag = "wa_option_tracking",
                    onClick = {
                        onDismiss()
                        onTrackingUpdate()
                    }
                )
                WhatsAppQuickOptionRow(
                    icon = Icons.Rounded.Payments,
                    tint = Color(0xFF22C55E),
                    title = if (remainingBalance > 0.01) "Payment Reminder" else "Thank You Note",
                    subtitle = if (remainingBalance > 0.01) {
                        "Polite reminder for ${AppFormatter.formatMoneyWhole(remainingBalance)} due"
                    } else {
                        "Send a warm Asalamualaikum note"
                    },
                    isDarkOrAmoled = isDarkOrAmoled,
                    testTag = "wa_option_reminder",
                    onClick = {
                        onDismiss()
                        if (contactNumber.isBlank()) {
                            Toast.makeText(context, "Phone number is not available", Toast.LENGTH_SHORT).show()
                        } else {
                            val msg = if (remainingBalance > 0.01) {
                                "Asalamualaikum$greetingName, this is a polite reminder from $cleanBiz regarding Booking #$serialTag. " +
                                    "Your pending balance is ${AppFormatter.formatMoneyWhole(remainingBalance)}. " +
                                    "Kindly clear it at your convenience. JazakAllah Khair."
                            } else {
                                "Asalamualaikum$greetingName, thank you for choosing $cleanBiz for Booking #$serialTag. " +
                                    "Your payment is fully settled. JazakAllah Khair!"
                            }
                            WhatsAppHelper.openWhatsAppChat(
                                context = context,
                                rawPhone = contactNumber,
                                messageText = msg
                            )
                        }
                    }
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun WhatsAppQuickOptionRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    isDarkOrAmoled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bg = if (isDarkOrAmoled) Color.White.copy(alpha = 0.07f) else Color(0xFF0F172A).copy(alpha = 0.04f)
    val border = if (isDarkOrAmoled) Color.White.copy(alpha = 0.12f) else Color(0xFF0F172A).copy(alpha = 0.08f)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(0.75.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(tint.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isDarkOrAmoled) lerp(tint, Color.White, 0.2f) else tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}

/**
 * 7. Floating Bottom Glass Action Dock above navigationBarsPadding() with BottomEdgeProgressiveScrim
 *    behind it, primary bold pill ("Record Payment" or "Digital Receipt"), secondary "Edit" pill,
 *    and circular 3-dots overflow button wired with MorphPopupMenu + morphMenuTriggerRecoil.
 */
@Composable
fun DossierFloatingBottomDock(
    hasDue: Boolean,
    isCancelled: Boolean,
    accentColor: Color,
    isDark: Boolean,
    isAmoled: Boolean,
    hazeState: HazeState?,
    backdrop: Backdrop?,
    onPrimaryClick: () -> Unit,
    onEditClick: () -> Unit,
    onReceiptPdfClick: () -> Unit,
    onSmsClick: () -> Unit,
    onTrackingClick: () -> Unit,
    onCopySummaryClick: () -> Unit,
    onToggleCancelClick: () -> Unit,
    onDeleteClick: () -> Unit,
    isReceived: Boolean = false,
    receivedMenuLabel: String = if (isReceived) "Unmark Received" else "Mark as Received",
    onToggleReceivedClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDarkOrAmoled = isDark || isAmoled
    val haptics = rememberHaptics()
    var menuExpanded by remember { mutableStateOf(false) }
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }
    val menuRecoil = rememberMorphTriggerRecoilController()

    val isMaterialLook = MaterialLookPreference.enabled
    val useGlass = !isMaterialLook &&
        LiquidGlassPreference.enabled &&
        isGlassSupported() &&
        LiquidGlassScopePreferences.isEnabled(LiquidGlassArea.NAV_AND_HEADER)

    val dockPillShape = RoundedCornerShape(percent = 50)
    val secondaryBg = if (isDarkOrAmoled) Color.White.copy(alpha = 0.14f) else Color(0xFF0F172A).copy(alpha = 0.08f)
    val secondaryBorder = if (isDarkOrAmoled) Color.White.copy(alpha = 0.22f) else Color(0xFF0F172A).copy(alpha = 0.12f)
    val onSecondary = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)

    val primaryBg = if (hasDue && !isCancelled) Color(0xFF059669) else accentColor
    val primaryLabel = if (hasDue && !isCancelled) "Record Payment" else "Digital Receipt"
    val primaryIcon = if (hasDue && !isCancelled) Icons.Rounded.AddCard else Icons.Rounded.ReceiptLong

    Box(modifier = modifier.fillMaxWidth()) {
        // Soft progressive scrim behind the floating dock (skipped in Liquid Glass mode to avoid double blur)
        if (!com.example.ui.theme.LiquidGlassPreference.enabled || com.example.ui.theme.MaterialLookPreference.enabled) {
            BottomEdgeProgressiveScrim(
                hazeState = hazeState,
                height = 108.dp,
                isDark = isDark,
                isAmoled = isAmoled,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(dockPillShape)
                    .then(
                        when {
                            isMaterialLook -> Modifier.material3SoftBlurSurface(
                                backdrop = backdrop,
                                shape = dockPillShape,
                                blurRadius = 22.dp,
                                darkAlpha = 0.72f,
                                lightAlpha = 0.80f
                            )
                            useGlass && backdrop != null -> Modifier
                                .liquidGlassNav(
                                    shape = dockPillShape,
                                    backdrop = backdrop,
                                    area = LiquidGlassArea.NAV_AND_HEADER
                                )
                                .glassEdge(dockPillShape, LiquidGlassArea.NAV_AND_HEADER)
                            else -> Modifier
                                .background(
                                    color = when {
                                        isAmoled -> Color(0xFF141518).copy(alpha = 0.96f)
                                        isDark -> Color(0xFF1B1E28).copy(alpha = 0.95f)
                                        else -> Color.White.copy(alpha = 0.95f)
                                    },
                                    shape = dockPillShape
                                )
                                .border(
                                    0.75.dp,
                                    if (isDarkOrAmoled) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.08f),
                                    dockPillShape
                                )
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Primary bold pill
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .interactiveLiquidPress(shape = dockPillShape, isWidePill = true)
                        .iosPressable(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                onPrimaryClick()
                            },
                            scaleDown = 0.96f
                        )
                        .clip(dockPillShape)
                        .background(primaryBg)
                        .padding(horizontal = 16.dp)
                        .testTag("dock_primary_action_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = primaryIcon,
                        contentDescription = primaryLabel,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = primaryLabel,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Secondary crisp "Edit" pill
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .interactiveLiquidPress(shape = dockPillShape, isWidePill = true)
                        .iosPressable(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                onEditClick()
                            },
                            scaleDown = 0.94f
                        )
                        .clip(dockPillShape)
                        .background(secondaryBg)
                        .border(0.75.dp, secondaryBorder, dockPillShape)
                        .padding(horizontal = 18.dp)
                        .testTag("dock_edit_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit Booking",
                        tint = onSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Edit",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSecondary,
                        maxLines = 1
                    )
                }

                // Circular 3-dots overflow button with MorphPopupMenu + morphMenuTriggerRecoil
                Box {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .onGloballyPositioned { coords ->
                                anchorBounds = coords.boundsInWindow()
                            }
                            .morphMenuTriggerRecoil(controller = menuRecoil)
                            .clip(CircleShape)
                            .background(secondaryBg)
                            .border(0.75.dp, secondaryBorder, CircleShape)
                            .clickable {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                menuExpanded = true
                            }
                            .testTag("dock_more_overflow_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "More Actions",
                            tint = onSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    MorphPopupMenu(
                        expanded = menuExpanded,
                        anchorBounds = anchorBounds,
                        onDismissRequest = { menuExpanded = false },
                        width = 232.dp,
                        triggerRecoil = menuRecoil
                    ) {
                        val rose = if (isDarkOrAmoled) Color(0xFFFB7185) else Color(0xFFDC2626)
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            text = { Text("Digital Receipt / PDF", fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                menuExpanded = false
                                onReceiptPdfClick()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            text = { Text("Send SMS Confirmation", fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                menuExpanded = false
                                onSmsClick()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            text = { Text("WhatsApp Tracking", fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                menuExpanded = false
                                onTrackingClick()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            text = { Text("Copy Booking Summary", fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                menuExpanded = false
                                onCopySummaryClick()
                            }
                        )
                        if (!isCancelled && onToggleReceivedClick != null) {
                            val emeraldTint = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669)
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isReceived) Icons.Rounded.Verified else Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = emeraldTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                text = {
                                    Text(
                                        text = receivedMenuLabel,
                                        fontWeight = FontWeight.SemiBold,
                                        color = emeraldTint
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleReceivedClick()
                                },
                                modifier = Modifier.testTag("dock_menu_toggle_received")
                            )
                        }
                        HorizontalDivider(
                            color = if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isCancelled) Icons.Rounded.Restore else Icons.Rounded.Block,
                                    contentDescription = null,
                                    tint = if (isCancelled) Color(0xFF059669) else Color(0xFFD97706),
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = if (isCancelled) "Restore Booking" else "Mark Cancelled",
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isCancelled) Color(0xFF059669) else Color(0xFFD97706)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleCancelClick()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = rose,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = "Delete Booking",
                                    fontWeight = FontWeight.Bold,
                                    color = rose
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDeleteClick()
                            }
                        )
                    }
                }
            }
        }
    }
}
