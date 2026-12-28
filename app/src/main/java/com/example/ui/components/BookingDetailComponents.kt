package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VarietyLine
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import com.example.ui.theme.appCardShape
import com.example.ui.theme.appMediumShape
import com.example.ui.theme.appSmallShape
import com.example.util.MapHelper
import com.example.util.MessagePreviewComponent
import com.example.util.WhatsAppHelper
import com.example.ui.components.backdrop.Backdrop
import kotlin.math.roundToInt

/**
 * Copies text to the Android clipboard and shows a concise confirmation toast.
 */
fun copyTextToClipboard(
    context: Context,
    label: String,
    text: String,
    toastMessage: String = "Booking summary copied"
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    if (clipboard != null) {
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
    }
}

/**
 * Builds a clean, share-ready text summary for the Quick Action Dock "Copy" button.
 */
fun buildBookingSummaryText(
    serialNumber: String,
    farmerName: String,
    contactNumber: String,
    address: String,
    serviceCategory: String,
    statusLabel: String,
    totalQuantityLabel: String,
    totalAmount: Double,
    amountPaid: Double,
    remainingBalance: Double,
    bookingDate: String,
    expectedDelivery: String,
    notes: String = "",
    extraLines: List<Pair<String, String>> = emptyList()
): String = buildString {
    appendLine("Baagbaan Boi Booking #${serialNumber.ifBlank { "01" }}")
    appendLine("Farmer: ${farmerName.ifBlank { "N/A" }}")
    if (contactNumber.isNotBlank()) appendLine("Phone: $contactNumber")
    if (address.isNotBlank()) appendLine("Address: $address")
    appendLine("Category: $serviceCategory")
    appendLine("Status: $statusLabel")
    if (totalQuantityLabel.isNotBlank()) appendLine("Quantity: $totalQuantityLabel")
    extraLines.forEach { (k, v) ->
        if (v.isNotBlank()) appendLine("$k: $v")
    }
    appendLine("Total: ${AppFormatter.formatMoneyWhole(totalAmount)}")
    appendLine("Paid: ${AppFormatter.formatMoneyWhole(amountPaid)}")
    appendLine("Balance Due: ${AppFormatter.formatMoneyWhole(remainingBalance)}")
    if (bookingDate.isNotBlank()) appendLine("Booking Date: $bookingDate")
    if (expectedDelivery.isNotBlank()) appendLine("Expected Delivery: $expectedDelivery")
    if (notes.isNotBlank()) appendLine("Notes: $notes")
}.trimEnd()

enum class LifecycleStepState {
    COMPLETED,
    ACTIVE,
    PENDING,
    CANCELLED
}

data class OrderLifecycleStep(
    val title: String,
    val subtitle: String = "",
    val state: LifecycleStepState
)

data class SpecGridTile(
    val label: String,
    val value: String,
    val accentValueColor: Color? = null
)

/**
 * Shared tonal inset surface used inside Executive Dossier cards across all 3 visual modes.
 */
@Composable
private fun insetTileColors(isDarkOrAmoled: Boolean): Pair<Color, Color> {
    val bg = if (isDarkOrAmoled) {
        Color.White.copy(alpha = 0.06f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.045f)
    }
    val border = if (isDarkOrAmoled) {
        Color.White.copy(alpha = 0.11f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.09f)
    }
    return bg to border
}

private fun statusPalette(statusLabel: String, accent: Color, isDark: Boolean): Pair<Color, Color> {
    return when {
        statusLabel.equals("Cancelled", ignoreCase = true) -> {
            val fg = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
            val bg = if (isDark) Color(0xFF7F1D1D).copy(alpha = 0.45f) else Color(0xFFFEE2E2)
            fg to bg
        }
        statusLabel.equals("Received", ignoreCase = true) -> {
            val fg = if (isDark) Color(0xFF67E8F9) else Color(0xFF0E7490)
            val bg = if (isDark) Color(0xFF164E63).copy(alpha = 0.45f) else Color(0xFFCFFAFE)
            fg to bg
        }
        statusLabel.equals("Fully Paid", ignoreCase = true) -> {
            val fg = if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D)
            val bg = if (isDark) Color(0xFF14532D).copy(alpha = 0.48f) else Color(0xFFDCFCE7)
            fg to bg
        }
        statusLabel.equals("Advance Paid", ignoreCase = true) -> {
            val fg = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
            val bg = if (isDark) Color(0xFF78350F).copy(alpha = 0.45f) else Color(0xFFFEF3C7)
            fg to bg
        }
        else -> {
            val fg = if (isDark) accent else lerp(accent, Color(0xFF0F172A), 0.2f)
            val bg = accent.copy(alpha = if (isDark) 0.24f else 0.14f)
            fg to bg
        }
    }
}

/**
 * 1. Hero Farmer Profile Card + 4-Button Quick Action Dock (Call, WhatsApp, Receipt, Copy).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExecutiveHeroFarmerCard(
    farmerName: String,
    serviceCategory: String,
    bookingDate: String,
    statusLabel: String,
    contactNumber: String,
    address: String,
    location: String,
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    backdrop: Backdrop?,
    context: Context,
    onWhatsAppClick: () -> Unit,
    onReceiptClick: () -> Unit,
    onCopySummary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val sectionTitleColor = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f)
    val detailValueColor = if (isDarkOrAmoled) Color.White else Color(0xFF020617)
    val detailLabelColor = if (isDarkOrAmoled) Color(0xFFCBD5E1) else Color(0xFF475569)
    val (statusFg, statusBg) = statusPalette(statusLabel, accentColor, isDarkOrAmoled)
    val initial = farmerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "F"
    val displayDate = bookingDate.takeIf { it.isNotBlank() }?.let { AppFormatter.formatDisplayDateString(it) } ?: ""

    Box(
        modifier = modifier
            .fillMaxWidth()
            .bookingDetailLiquidGlass(backdrop = backdrop, shape = appCardShape())
            .testTag("executive_hero_farmer_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Identity Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 54.dp Tonal Gradient Circular Initial Avatar with Status Ring
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .border(width = 2.dp, color = statusFg.copy(alpha = 0.85f), shape = CircleShape)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    accentColor,
                                    lerp(accentColor, if (isDarkOrAmoled) Color(0xFF0F172A) else Color(0xFF1E293B), 0.32f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Category pill + Status badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = appSmallShape(),
                            color = accentColor.copy(alpha = if (isDarkOrAmoled) 0.24f else 0.14f),
                            border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.42f))
                        ) {
                            Text(
                                text = serviceCategory.ifBlank { "Local Plants" },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = sectionTitleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = statusBg,
                            border = BorderStroke(0.75.dp, statusFg.copy(alpha = 0.45f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(statusFg)
                                )
                                Text(
                                    text = statusLabel,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusFg,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Text(
                        text = farmerName.ifBlank { "Farmer Name" },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = detailValueColor,
                        lineHeight = 24.sp
                    )

                    if (displayDate.isNotBlank()) {
                        Text(
                            text = "Booked $displayDate",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = detailLabelColor
                        )
                    }
                }
            }

            // Contact / Address / Maps metadata strip
            val (tileBg, tileBorder) = insetTileColors(isDarkOrAmoled)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(appSmallShape())
                    .background(tileBg)
                    .border(0.75.dp, tileBorder, appSmallShape())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                if (contactNumber.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .combinedClickable(
                                onClick = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contactNumber")))
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onLongClick = {
                                    haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                                    copyTextToClipboard(context, "Phone", contactNumber, "Phone number copied")
                                }
                            )
                            .padding(vertical = 2.dp)
                            .testTag("hero_contact_row")
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Tap to dial, long-press to copy",
                            tint = sectionTitleColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = contactNumber,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = detailValueColor,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Hold to copy",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = detailLabelColor
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = detailLabelColor,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = address.ifBlank { "Village / address not specified" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = detailLabelColor,
                        lineHeight = 18.sp
                    )
                }

                if (MapHelper.isGoogleMapsUrl(location)) {
                    val mapColor = if (isDarkOrAmoled) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
                    Surface(
                        onClick = {
                            haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                            MapHelper.openGoogleMaps(context, location)
                        },
                        shape = RoundedCornerShape(percent = 50),
                        color = mapColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f),
                        border = BorderStroke(0.75.dp, mapColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .testTag("hero_open_maps_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Place,
                                contentDescription = "Open in Google Maps",
                                tint = mapColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Open in Google Maps",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = mapColor
                            )
                        }
                    }
                }
            }

            // 4-Button Quick Action Dock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val callColor = if (isDarkOrAmoled) Color(0xFF60A5FA) else Color(0xFF2563EB)
                val waColor = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF16A34A)
                val receiptColor = sectionTitleColor
                val copyColor = if (isDarkOrAmoled) Color(0xFFC084FC) else Color(0xFF7C3AED)

                HeroDockButton(
                    icon = Icons.Default.Call,
                    label = "Call",
                    tint = callColor,
                    isDarkOrAmoled = isDarkOrAmoled,
                    enabled = contactNumber.isNotBlank(),
                    testTag = "hero_quick_call_button",
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        if (contactNumber.isNotBlank()) {
                            try {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contactNumber")))
                            } catch (_: Exception) {
                                Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(context, "No phone number saved", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                HeroDockButton(
                    icon = Icons.Default.Chat,
                    label = "WhatsApp",
                    tint = waColor,
                    isDarkOrAmoled = isDarkOrAmoled,
                    enabled = true,
                    testTag = "hero_quick_whatsapp_button",
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onWhatsAppClick()
                    },
                    modifier = Modifier.weight(1f)
                )

                HeroDockButton(
                    icon = Icons.Default.ReceiptLong,
                    label = "Receipt",
                    tint = receiptColor,
                    isDarkOrAmoled = isDarkOrAmoled,
                    enabled = true,
                    testTag = "hero_quick_receipt_button",
                    onClick = {
                        haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                        onReceiptClick()
                    },
                    modifier = Modifier.weight(1f)
                )

                HeroDockButton(
                    icon = Icons.Default.ContentCopy,
                    label = "Copy",
                    tint = copyColor,
                    isDarkOrAmoled = isDarkOrAmoled,
                    enabled = true,
                    testTag = "hero_quick_copy_button",
                    onClick = {
                        haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                        onCopySummary()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroDockButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    isDarkOrAmoled: Boolean,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgAlpha = if (enabled) {
        if (isDarkOrAmoled) 0.16f else 0.11f
    } else {
        if (isDarkOrAmoled) 0.05f else 0.04f
    }
    val effectiveTint = if (enabled) tint else tint.copy(alpha = 0.42f)
    val shape = appSmallShape()

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = tint.copy(alpha = bgAlpha),
        border = BorderStroke(0.75.dp, effectiveTint.copy(alpha = if (enabled) 0.34f else 0.16f)),
        modifier = modifier
            .heightIn(min = 56.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = label,
                tint = effectiveTint,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (enabled) {
                    if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
                } else {
                    if (isDarkOrAmoled) Color(0xFF64748B) else Color(0xFF94A3B8)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 2. Visual Order Lifecycle Timeline Stepper (3-step for Crop, 4-step for Garden with Trellis).
 */
@Composable
fun OrderLifecycleStepperCard(
    steps: List<OrderLifecycleStep>,
    isCancelled: Boolean,
    cancelledDate: String = "",
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier
) {
    val emerald = if (isDarkOrAmoled) Color(0xFF34D399) else Color(0xFF059669)
    val amber = if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val danger = if (isDarkOrAmoled) Color(0xFFF87171) else Color(0xFFDC2626)
    val muted = if (isDarkOrAmoled) Color(0xFF475569) else Color(0xFFCBD5E1)
    val labelPrimary = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val labelSecondary = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .bookingDetailLiquidGlass(backdrop = backdrop, shape = appCardShape())
            .testTag("order_lifecycle_stepper_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ORDER LIFECYCLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f)
                )
                if (isCancelled) {
                    Text(
                        text = "Cancelled",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = danger
                    )
                }
            }

            if (isCancelled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(appSmallShape())
                        .background(danger.copy(alpha = if (isDarkOrAmoled) 0.18f else 0.10f))
                        .border(0.75.dp, danger.copy(alpha = 0.42f), appSmallShape())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = "Booking Cancelled",
                        tint = danger,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "This booking has been cancelled",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = danger
                        )
                        val sub = if (cancelledDate.isNotBlank()) {
                            "Cancelled on ${AppFormatter.formatDisplayDateString(cancelledDate)}"
                        } else {
                            "Order progression stopped"
                        }
                        Text(
                            text = sub,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = labelSecondary
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    steps.forEachIndexed { index, step ->
                        val nodeColor by animateColorAsState(
                            targetValue = when (step.state) {
                                LifecycleStepState.COMPLETED -> emerald
                                LifecycleStepState.ACTIVE -> amber
                                LifecycleStepState.CANCELLED -> danger
                                LifecycleStepState.PENDING -> muted
                            },
                            animationSpec = tween(durationMillis = 320),
                            label = "lifecycle_node_$index"
                        )
                        val hasLeft = index > 0
                        val hasRight = index < steps.lastIndex
                        val leftFilledTarget = if (hasLeft && (steps[index - 1].state == LifecycleStepState.COMPLETED && step.state != LifecycleStepState.PENDING)) 1f else 0f
                        val rightFilledTarget = if (hasRight && (step.state == LifecycleStepState.COMPLETED && steps[index + 1].state != LifecycleStepState.PENDING)) 1f else 0f
                        val leftProgress by animateFloatAsState(
                            targetValue = leftFilledTarget,
                            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                            label = "lifecycle_left_$index"
                        )
                        val rightProgress by animateFloatAsState(
                            targetValue = rightFilledTarget,
                            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                            label = "lifecycle_right_$index"
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp)
                                    .drawBehind {
                                        val centerY = size.height / 2f
                                        val halfW = size.width / 2f
                                        val nodeRadius = 12.dp.toPx()
                                        val lineStroke = 3.dp.toPx()
                                        if (hasLeft) {
                                            val startX = 0f
                                            val endX = (halfW - nodeRadius).coerceAtLeast(startX)
                                            drawLine(
                                                color = muted.copy(alpha = if (isDarkOrAmoled) 0.55f else 0.7f),
                                                start = Offset(startX, centerY),
                                                end = Offset(endX, centerY),
                                                strokeWidth = lineStroke,
                                                cap = StrokeCap.Round
                                            )
                                            if (leftProgress > 0.01f) {
                                                drawLine(
                                                    color = emerald,
                                                    start = Offset(startX, centerY),
                                                    end = Offset(startX + (endX - startX) * leftProgress, centerY),
                                                    strokeWidth = lineStroke,
                                                    cap = StrokeCap.Round
                                                )
                                            }
                                        }
                                        if (hasRight) {
                                            val startX = (halfW + nodeRadius).coerceAtMost(size.width)
                                            val endX = size.width
                                            drawLine(
                                                color = muted.copy(alpha = if (isDarkOrAmoled) 0.55f else 0.7f),
                                                start = Offset(startX, centerY),
                                                end = Offset(endX, centerY),
                                                strokeWidth = lineStroke,
                                                cap = StrokeCap.Round
                                            )
                                            if (rightProgress > 0.01f) {
                                                drawLine(
                                                    color = emerald,
                                                    start = Offset(startX, centerY),
                                                    end = Offset(startX + (endX - startX) * rightProgress, centerY),
                                                    strokeWidth = lineStroke,
                                                    cap = StrokeCap.Round
                                                )
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (step.state) {
                                                LifecycleStepState.COMPLETED -> nodeColor
                                                LifecycleStepState.ACTIVE -> nodeColor.copy(alpha = 0.22f)
                                                else -> nodeColor.copy(alpha = 0.16f)
                                            }
                                        )
                                        .border(
                                            width = if (step.state == LifecycleStepState.COMPLETED) 0.dp else 2.dp,
                                            color = nodeColor,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when (step.state) {
                                        LifecycleStepState.COMPLETED -> {
                                            ThemedIcon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "${step.title} complete",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        LifecycleStepState.ACTIVE -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(nodeColor)
                                            )
                                        }
                                        else -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(nodeColor.copy(alpha = 0.7f))
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = step.title,
                                fontSize = 11.5.sp,
                                fontWeight = if (step.state == LifecycleStepState.PENDING) FontWeight.Medium else FontWeight.Bold,
                                color = if (step.state == LifecycleStepState.PENDING) labelSecondary else labelPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (step.subtitle.isNotBlank()) {
                                Text(
                                    text = step.subtitle,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when (step.state) {
                                        LifecycleStepState.COMPLETED -> emerald
                                        LifecycleStepState.ACTIVE -> amber
                                        else -> labelSecondary
                                    },
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3A. Modern 2-Column Spec Grid using soft inset tiles (zero IntrinsicSize).
 */
@Composable
fun ExecutiveSpecGrid(
    tiles: List<SpecGridTile>,
    isDarkOrAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    if (tiles.isEmpty()) return
    val (tileBg, tileBorder) = insetTileColors(isDarkOrAmoled)
    val labelColor = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val valueColorDefault = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tiles.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { tile ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(appSmallShape())
                            .background(tileBg)
                            .border(0.75.dp, tileBorder, appSmallShape())
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = tile.label.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tile.value.ifBlank { "—" },
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = tile.accentValueColor ?: valueColorDefault,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * 3B. Structured Itemized Variety Breakdown Table with subtotal column and Total row.
 */
@Composable
fun ItemizedVarietyTable(
    lines: List<VarietyLine>,
    totalFallback: Double,
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    unitLabel: String = "",
    modifier: Modifier = Modifier
) {
    if (lines.isEmpty()) return
    val (tileBg, tileBorder) = insetTileColors(isDarkOrAmoled)
    val sectionTitleColor = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f)
    val primaryColor = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val mutedColor = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerColor = if (isDarkOrAmoled) Color.White.copy(alpha = 0.10f) else Color(0xFFCBD5E1)

    val computedTotalQty = lines.sumOf { it.effectiveQuantity }
    val computedTotalAmt = lines.sumOf { it.effectiveQuantity * it.unitPrice }.let { if (it > 0.0) it else totalFallback }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(appMediumShape())
            .background(tileBg)
            .border(0.75.dp, tileBorder, appMediumShape())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ITEMIZED VARIETIES (${lines.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = sectionTitleColor
            )
            Text(
                text = "SUBTOTAL",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                color = mutedColor
            )
        }

        lines.forEachIndexed { idx, line ->
            val qty = line.effectiveQuantity
            val lineTotal = qty * line.unitPrice
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = buildString {
                            append("${idx + 1}. ${line.variety.ifBlank { "Variety" }}")
                            if (line.rootstock.isNotBlank()) append(" • ${line.rootstock}")
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                    val meta = buildString {
                        append(AppFormatter.formatNumber(qty))
                        if (unitLabel.isNotBlank()) append(" $unitLabel")
                        append(" × ${AppFormatter.formatMoneyWhole(line.unitPrice)}")
                        if (line.feathers.isNotBlank()) append(" • F: ${line.feathers}")
                    }
                    Text(
                        text = meta,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = mutedColor
                    )
                    if (line.saplingAge.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(NewEntryFieldAccordionColors.SaplingAge.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f))
                                .border(
                                    0.6.dp,
                                    NewEntryFieldAccordionColors.SaplingAge.copy(alpha = if (isDarkOrAmoled) 0.40f else 0.26f),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Age: ${line.saplingAge.trim()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDarkOrAmoled) Color(0xFFE7D3B7) else Color(0xFF6B5335)
                            )
                        }
                    }
                }

                Text(
                    text = AppFormatter.formatMoneyWhole(lineTotal),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = sectionTitleColor
                )
            }
            if (idx < lines.lastIndex) {
                HorizontalDivider(color = dividerColor, thickness = 0.6.dp)
            }
        }

        HorizontalDivider(color = accentColor.copy(alpha = 0.35f), thickness = 1.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total (${AppFormatter.formatNumber(computedTotalQty)}${if (unitLabel.isNotBlank()) " $unitLabel" else ""})",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = primaryColor
            )
            Text(
                text = AppFormatter.formatMoneyWhole(computedTotalAmt),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = primaryColor
            )
        }
    }
}

/**
 * 3C. Dedicated Notes Callout with 3.dp left accent bar drawn via Modifier.drawBehind (NO IntrinsicSize).
 */
@Composable
fun BookingNotesCallout(
    notes: String,
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    modifier: Modifier = Modifier
) {
    if (notes.isBlank()) return
    val (tileBg, tileBorder) = insetTileColors(isDarkOrAmoled)
    val labelColor = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f)
    val textColor = if (isDarkOrAmoled) Color(0xFFE2E8F0) else Color(0xFF1E293B)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(appSmallShape())
            .background(tileBg)
            .border(0.75.dp, tileBorder, appSmallShape())
            .drawBehind {
                val barW = 3.dp.toPx()
                val inset = 8.dp.toPx()
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(0f, inset),
                    size = Size(barW, (size.height - inset * 2f).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
            }
            .padding(start = 15.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ThemedIcon(
                imageVector = Icons.Default.Notes,
                contentDescription = null,
                tint = labelColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "BOOKING NOTES",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = labelColor
            )
        }
        Text(
            text = notes.trim(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = textColor,
            lineHeight = 18.sp
        )
    }
}

/**
 * 4A. Financial Command Center Header: progress bar + 3-column metric strip + 1-tap WA Due Reminder.
 */
@Composable
fun PaymentCommandHeader(
    totalAmount: Double,
    totalPaid: Double,
    remainingBalance: Double,
    isCancelled: Boolean,
    farmerName: String,
    serialNumber: String,
    contactNumber: String,
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    context: Context,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val emerald = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF15803D)
    val danger = if (isDarkOrAmoled) Color(0xFFF87171) else Color(0xFFB91C1C)
    val amber = if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFB45309)
    val rawRatio = if (totalAmount > 0.0) (totalPaid / totalAmount).toFloat().coerceIn(0f, 1f) else if (totalPaid > 0.0) 1f else 0f
    val animatedRatio by animateFloatAsState(
        targetValue = rawRatio,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "payment_command_progress"
    )
    val pct = (rawRatio * 100f).roundToInt()
    val isSettled = !isCancelled && remainingBalance <= 0.01 && (totalAmount > 0.0 || totalPaid > 0.0)

    val (pillText, pillFg, pillBg) = when {
        isCancelled -> Triple("Cancelled", danger, danger.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f))
        isSettled -> Triple("Settled ✓", emerald, emerald.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.14f))
        totalPaid > 0.0 -> Triple("$pct% Paid", amber, amber.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.14f))
        else -> Triple("0% Paid", if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f), accentColor.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f))
    }
    val barColor = when {
        isCancelled -> danger
        isSettled -> emerald
        totalPaid > 0.0 -> amber
        else -> accentColor
    }
    val trackColor = if (isDarkOrAmoled) Color.White.copy(alpha = 0.12f) else Color(0xFF0F172A).copy(alpha = 0.10f)
    val (tileBg, tileBorder) = insetTileColors(isDarkOrAmoled)
    val titleColor = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f)
    val primaryText = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val mutedText = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Title + % Paid Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = "Payment Overview",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleColor
                )
            }

            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = pillBg,
                border = BorderStroke(0.75.dp, pillFg.copy(alpha = 0.45f))
            ) {
                Text(
                    text = pillText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = pillFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Animated 7.dp horizontal progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedRatio)
                    .height(7.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(barColor)
            )
        }

        // 3-Column Inset Metric Strip (Total Value | Total Paid | Balance Due)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(appSmallShape())
                    .background(tileBg)
                    .border(0.75.dp, tileBorder, appSmallShape())
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "TOTAL VALUE",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = mutedText,
                    maxLines = 1
                )
                Text(
                    text = AppFormatter.formatMoneyWhole(totalAmount),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(appSmallShape())
                    .background(emerald.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f))
                    .border(0.75.dp, emerald.copy(alpha = 0.30f), appSmallShape())
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "TOTAL PAID",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = emerald.copy(alpha = 0.9f),
                    maxLines = 1
                )
                Text(
                    text = AppFormatter.formatMoneyWhole(totalPaid),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = emerald,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val dueTone = if (remainingBalance <= 0.01) emerald else danger
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(appSmallShape())
                    .background(dueTone.copy(alpha = if (isDarkOrAmoled) 0.14f else 0.08f))
                    .border(0.75.dp, dueTone.copy(alpha = 0.32f), appSmallShape())
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "BALANCE DUE",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = dueTone.copy(alpha = 0.9f),
                    maxLines = 1
                )
                Text(
                    text = AppFormatter.formatMoneyWhole(remainingBalance),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = dueTone,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 1-Tap WhatsApp Payment Reminder pill when balance due > 0 && !isCancelled
        if (remainingBalance > 0.01 && !isCancelled) {
            val waGreen = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF15803D)
            Surface(
                onClick = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    val safeName = farmerName.ifBlank { "Farmer" }
                    val safeSerial = serialNumber.ifBlank { "01" }
                    val reminderMsg = buildString {
                        append("Assalam-o-Alaikum $safeName, ")
                        append("this is a polite payment reminder from Baagbaan Boi for Booking #$safeSerial.\n\n")
                        append("Total Amount: ${AppFormatter.formatMoneyWhole(totalAmount)}\n")
                        append("Paid So Far: ${AppFormatter.formatMoneyWhole(totalPaid)}\n")
                        append("Remaining Balance Due: ${AppFormatter.formatMoneyWhole(remainingBalance)}\n\n")
                        append("Please let us know when it is convenient to clear the balance. Thank you!")
                    }
                    WhatsAppHelper.openWhatsAppChat(
                        context = context,
                        rawPhone = contactNumber,
                        messageText = reminderMsg
                    )
                },
                shape = RoundedCornerShape(percent = 50),
                color = waGreen.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
                border = BorderStroke(0.75.dp, waGreen.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .testTag("whatsapp_due_reminder_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = waGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "Send Due Reminder on WhatsApp",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = waGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * 4B. Quick Amount Chips & Payment Mode Chips with haptic feedback.
 */
@Composable
fun QuickPaymentChips(
    remainingBalance: Double,
    selectedMode: String,
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    onSelectAmount: (Double) -> Unit,
    onSelectMode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val (tileBg, tileBorder) = insetTileColors(isDarkOrAmoled)
    val labelColor = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val primaryText = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val activeFg = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f)

    val amountChips = remember(remainingBalance) {
        buildList {
            if (remainingBalance > 0.01) {
                add("Full Due (${AppFormatter.formatMoneyWhole(remainingBalance)})" to remainingBalance)
                val half = (remainingBalance / 2.0).roundToInt().toDouble()
                if (half > 0.0 && half < remainingBalance) {
                    add("50%" to half)
                }
            }
            add("₹5,000" to 5000.0)
            add("₹10,000" to 10000.0)
        }
    }
    val modeChips = remember { listOf("Cash", "UPI", "Bank Transfer", "Cheque") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Quick Amount Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            amountChips.forEach { (label, value) ->
                Surface(
                    onClick = {
                        haptics.play(Haptic.Tick, HapticArea.BUTTONS_AND_ACTIONS)
                        onSelectAmount(value)
                    },
                    shape = RoundedCornerShape(percent = 50),
                    color = accentColor.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
                    border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.36f)),
                    modifier = Modifier.heightIn(min = 36.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = activeFg,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Mode Chips Row
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "PAYMENT MODE",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                color = labelColor
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                modeChips.forEach { mode ->
                    val isSelected = selectedMode.trim().equals(mode, ignoreCase = true)
                    Surface(
                        onClick = {
                            haptics.play(Haptic.Select, HapticArea.BUTTONS_AND_ACTIONS)
                            onSelectMode(mode)
                        },
                        shape = RoundedCornerShape(percent = 50),
                        color = if (isSelected) accentColor else tileBg,
                        border = BorderStroke(0.75.dp, if (isSelected) accentColor else tileBorder),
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
                                color = if (isSelected) Color.White else primaryText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 4C. Visual Payment History Timeline Row (vertical connector drawn via Modifier.drawBehind, NO IntrinsicSize).
 */
@Composable
fun PaymentHistoryTimelineRow(
    amount: Double,
    date: String,
    modeLabel: String,
    typeLabel: String,
    isFirst: Boolean,
    isLast: Boolean,
    isDarkOrAmoled: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emerald = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF15803D)
    val lineColor = emerald.copy(alpha = if (isDarkOrAmoled) 0.42f else 0.35f)
    val (tileBg, tileBorder) = insetTileColors(isDarkOrAmoled)
    val primaryText = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
    val mutedText = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)
    val displayDate = if (date.isNotBlank()) AppFormatter.formatDisplayDateString(date) else "—"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val railX = 11.dp.toPx()
                val dotRadius = 5.dp.toPx()
                val dotCenterY = size.height / 2f
                val stroke = 2.dp.toPx()
                if (!isFirst) {
                    drawLine(
                        color = lineColor,
                        start = Offset(railX, 0f),
                        end = Offset(railX, (dotCenterY - dotRadius - 2.dp.toPx()).coerceAtLeast(0f)),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                }
                if (!isLast) {
                    drawLine(
                        color = lineColor,
                        start = Offset(railX, (dotCenterY + dotRadius + 2.dp.toPx()).coerceAtMost(size.height)),
                        end = Offset(railX, size.height),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(
                    color = emerald.copy(alpha = 0.22f),
                    radius = dotRadius + 3.dp.toPx(),
                    center = Offset(railX, dotCenterY)
                )
                drawCircle(
                    color = emerald,
                    radius = dotRadius,
                    center = Offset(railX, dotCenterY)
                )
            }
            .padding(start = 28.dp, bottom = if (isLast) 0.dp else 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(appMediumShape())
                .background(tileBg)
                .border(0.75.dp, tileBorder, appMediumShape())
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "+ ${AppFormatter.formatMoneyWhole(amount)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = emerald
                    )
                    Surface(
                        shape = appSmallShape(),
                        color = emerald.copy(alpha = if (isDarkOrAmoled) 0.20f else 0.12f)
                    ) {
                        Text(
                            text = modeLabel.ifBlank { "Cash" },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = emerald,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "$displayDate • ${typeLabel.ifBlank { "Payment Addition" }}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_installment_button")
            ) {
                ThemedIcon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Installment",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * 5A. Collapsible Message Templates & Preview Hub (collapsed by default).
 */
@Composable
fun CollapsibleMessagingHub(
    selectedTemplate: String,
    onSelectTemplate: (String) -> Unit,
    generatedMessage: String,
    accentColor: Color,
    isDark: Boolean,
    isDarkOrAmoled: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val haptics = rememberHaptics()
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 240),
        label = "msg_hub_chevron"
    )
    val titleColor = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.22f)
    val subtitleColor = if (isDarkOrAmoled) Color(0xFF94A3B8) else Color(0xFF64748B)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .bookingDetailLiquidGlass(backdrop = backdrop, shape = appCardShape())
            .testTag("collapsible_messaging_hub")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clickable {
                        haptics.play(Haptic.Tick, HapticArea.BUTTONS_AND_ACTIONS)
                        expanded = !expanded
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(appSmallShape())
                        .background(accentColor.copy(alpha = if (isDarkOrAmoled) 0.22f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Message,
                        contentDescription = null,
                        tint = titleColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Message Templates & Preview",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A)
                    )
                    Text(
                        text = if (expanded) "Tap to collapse preview" else "Active: $selectedTemplate",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ThemedIcon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse message templates" else "Expand message templates",
                    tint = subtitleColor,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                ) {
                    MessagePreviewComponent(
                        selectedTemplate = selectedTemplate,
                        onSelectTemplate = onSelectTemplate,
                        generatedMessage = generatedMessage,
                        isDark = isDark,
                        backdrop = backdrop
                    )
                }
            }
        }
    }
}

/**
 * 5B. Balanced 2x2 Tactile Action Grid (Digital Receipt, WhatsApp Confirm, SMS Confirm, Send Tracking).
 */
@Composable
fun ExecutiveActionGrid2x2(
    accentColor: Color,
    isDarkOrAmoled: Boolean,
    onReceiptClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onSmsClick: () -> Unit,
    onTrackingClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    val emerald = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF16A34A)
    val blue = if (isDarkOrAmoled) Color(0xFF60A5FA) else Color(0xFF2563EB)
    val teal = if (isDarkOrAmoled) Color(0xFF2DD4BF) else Color(0xFF0D9488)
    val primaryAccent = if (isDarkOrAmoled) accentColor else lerp(accentColor, Color(0xFF0F172A), 0.16f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionGridTile(
                icon = Icons.Default.ReceiptLong,
                title = "Digital Receipt",
                subtitle = "Preview & Print",
                tint = primaryAccent,
                isDarkOrAmoled = isDarkOrAmoled,
                testTag = "action_grid_receipt_button",
                onClick = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    onReceiptClick()
                },
                modifier = Modifier.weight(1f)
            )
            ActionGridTile(
                icon = Icons.Default.Chat,
                title = "WhatsApp",
                subtitle = "Send Confirm",
                tint = emerald,
                isDarkOrAmoled = isDarkOrAmoled,
                testTag = "action_grid_whatsapp_button",
                onClick = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    onWhatsAppClick()
                },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionGridTile(
                icon = Icons.Default.Sms,
                title = "SMS Confirm",
                subtitle = "Text Message",
                tint = blue,
                isDarkOrAmoled = isDarkOrAmoled,
                testTag = "action_grid_sms_button",
                onClick = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    onSmsClick()
                },
                modifier = Modifier.weight(1f)
            )
            ActionGridTile(
                icon = Icons.Default.LocalShipping,
                title = "Send Tracking",
                subtitle = "Via WhatsApp",
                tint = teal,
                isDarkOrAmoled = isDarkOrAmoled,
                testTag = "action_grid_tracking_button",
                onClick = {
                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                    onTrackingClick()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ActionGridTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    isDarkOrAmoled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = appMediumShape()
    Surface(
        onClick = onClick,
        shape = shape,
        color = tint.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.10f),
        border = BorderStroke(0.9.dp, tint.copy(alpha = if (isDarkOrAmoled) 0.40f else 0.32f)),
        modifier = modifier
            .heightIn(min = 66.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(appSmallShape())
                    .background(tint.copy(alpha = if (isDarkOrAmoled) 0.28f else 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkOrAmoled) Color.White else Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDarkOrAmoled) Color(0xFFCBD5E1) else Color(0xFF475569),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
