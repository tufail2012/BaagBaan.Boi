package com.example.ui.components.attendance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.AdvancePayment
import com.example.data.MessageTemplateRepository
import com.example.data.Worker
import com.example.ui.components.AppBrandLogo
import com.example.ui.components.MorphDialog
import com.example.ui.components.ThemedIcon
import com.example.ui.components.isMorphDialogGlassActive
import com.example.ui.components.morphDialogGlassSurface
import com.example.ui.haptics.Haptic
import com.example.ui.haptics.rememberHaptics
import com.example.ui.theme.HapticArea
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DigitalReceiptDialog(
    worker: Worker,
    presentDays: Int,
    absentDays: Int,
    advancePayments: List<AdvancePayment>,
    onDismiss: () -> Unit,
    halfDayDays: Int = 0,
    monthYear: String = "",
    onSettleSalary: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val palette = rememberAttendancePalette()
    val dailyRate = worker.dailyRate
    val effectiveDays = effectiveWorkedDays(presentDays, halfDayDays)
    val grossEarnings = effectiveDays * dailyRate
    val displayedAdvances = remember(advancePayments, monthYear) {
        if (monthYear.isNotBlank()) {
            advancePayments.filter { advanceMatchesYearMonth(it.date, monthYear) }
        } else {
            advancePayments
        }
    }
    val totalAdvance = remember(worker, advancePayments, monthYear) {
        if (monthYear.isNotBlank()) {
            computeWorkerMonthAdvance(
                worker = worker,
                allWorkerAdvances = advancePayments,
                yearMonth = monthYear
            )
        } else {
            worker.advancePaid
        }
    }
    val remainingBalance = grossEarnings - totalAdvance
    val isOverAdvanced = remainingBalance < -0.01
    val netBalanceLabel = if (isOverAdvanced) {
        "Over-Advanced ${formatRupees(-remainingBalance)}"
    } else {
        formatRupees(remainingBalance)
    }
    val currentDateStr = remember(monthYear) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
    }

    val advanceText = if (displayedAdvances.isNotEmpty()) {
        buildString {
            append("\n📝 *RECORDED ADVANCE PAYMENTS*\n")
            displayedAdvances.take(5).forEach { payment ->
                append("• ${payment.date}: ${formatRupees(payment.amount)}")
                if (payment.note.isNotBlank()) append(" (${payment.note})")
                append("\n")
            }
        }
    } else ""

    val rawReceiptText = MessageTemplateRepository.renderTemplate(
        templateId = "worker_payroll_receipt",
        data = mapOf(
            "date" to currentDateStr,
            "workerName" to worker.name,
            "phoneNumber" to worker.phoneNumber,
            "presentDays" to presentDays.toString(),
            "halfDayDays" to halfDayDays.toString(),
            "absentDays" to absentDays.toString(),
            "effectiveDays" to formatEffectiveDays(effectiveDays),
            "dailyRate" to "${formatRupees(dailyRate)}/day",
            "grossEarnings" to formatRupees(grossEarnings),
            "totalAdvance" to formatRupees(totalAdvance),
            "netBalance" to netBalanceLabel,
            "advancePaymentsHistory" to advanceText
        )
    )
    val formattedReceiptText = rememberSafeAsalamualaikumReceipt(rawReceiptText, worker.name)

    MorphDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            val cardShape = RoundedCornerShape(24.dp)
            val isGlassMode = isMorphDialogGlassActive()
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .aspectRatio(9f / 16f)
                    .morphDialogGlassSurface(
                        shape = cardShape,
                        solidFallbackColor = MaterialTheme.colorScheme.surface
                    )
                    .testTag("digital_receipt_9_16_card"),
                shape = cardShape,
                colors = CardDefaults.cardColors(
                    containerColor = if (isGlassMode) Color.Transparent else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isGlassMode) 0.dp else 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = {
                                haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                onDismiss()
                            },
                            modifier = Modifier.testTag("close_receipt_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            AppBrandLogo(
                                size = 38.dp,
                                shape = RoundedCornerShape(10.dp),
                                elevation = 1.dp,
                                contentDescription = "Baagbaan Boi Logo"
                            )
                            Column {
                                Text(
                                    text = "Baagbaan Boi",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Registration Number: 01EBWPG3946L1Z7",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Official Worker Payroll Receipt",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    // Scrollable Receipt Body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "GENERATED: $currentDateStr",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = worker.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (worker.phoneNumber.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.Phone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = worker.phoneNumber,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "ATTENDANCE SUMMARY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ReceiptStatCell("Present", "$presentDays", palette.presentColor, palette.presentContainer, Modifier.weight(1f))
                            ReceiptStatCell("Half-Day", "$halfDayDays", palette.halfDayColor, palette.halfDayContainer, Modifier.weight(1f))
                            ReceiptStatCell("Absent", "$absentDays", palette.absentColor, palette.absentContainer, Modifier.weight(1f))
                        }

                        Text(
                            text = "PAYROLL BREAKDOWN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.42f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ReceiptRow("Daily Wage Rate", "${formatRupees(dailyRate)}/day", MaterialTheme.colorScheme.onSurface)
                            ReceiptRow("Effective Days Worked", "${formatEffectiveDays(effectiveDays)} days", palette.presentColor)
                            ReceiptRow("1. Gross Earned (${formatEffectiveDays(effectiveDays)}d)", formatRupees(grossEarnings), MaterialTheme.colorScheme.onSurface)
                            ReceiptRow("2. Less: Advances Taken", "-${formatRupees(totalAdvance)}", palette.halfDayColor)
                            ReceiptRow("Account No", "0018010100007537", MaterialTheme.colorScheme.onSurfaceVariant)
                            ReceiptRow("IFSC Code", "JAKA0SHOPAN", MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (isOverAdvanced) "3. Over-Advanced" else "3. Net Payable",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOverAdvanced) palette.halfDayColor else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = formatRupees(if (isOverAdvanced) -remainingBalance else remainingBalance),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isOverAdvanced) palette.halfDayColor else palette.presentColor
                                )
                            }
                        }

                        if (displayedAdvances.isNotEmpty()) {
                            Text(
                                text = "RECENT ADVANCE PAYMENTS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 0.5.sp
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                displayedAdvances.take(5).forEach { payment ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(payment.date, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurface)
                                            if (payment.note.isNotBlank()) {
                                                Text(payment.note, fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Text(
                                            formatRupees(payment.amount),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.halfDayColor
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Text(
                        text = "This is an official receipt of Baagbaan Boi.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("official_receipt_footer")
                    )

                    if (remainingBalance > 0.01 && onSettleSalary != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    haptics.play(Haptic.Tap, HapticArea.BUTTONS_AND_ACTIONS)
                                    onSettleSalary()
                                },
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(48.dp)
                                    .testTag("receipt_settle_salary_button"),
                                shape = RoundedCornerShape(percent = 50),
                                border = BorderStroke(1.25.dp, palette.presentColor),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.presentContainer.copy(alpha = 0.45f),
                                    contentColor = palette.presentColor
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = palette.presentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Settle ${formatRupees(remainingBalance)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                    openWorkerWhatsApp(context, worker.phoneNumber, formattedReceiptText)
                                },
                                modifier = Modifier
                                    .weight(1.05f)
                                    .height(48.dp)
                                    .testTag("share_receipt_whatsapp_button"),
                                shape = RoundedCornerShape(percent = 50),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.whatsappColor)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ThemedIcon(
                                        imageVector = Icons.Rounded.Chat,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = "WhatsApp",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                haptics.play(Haptic.Success, HapticArea.SUCCESS_AND_ALERTS)
                                openWorkerWhatsApp(context, worker.phoneNumber, formattedReceiptText)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("share_receipt_whatsapp_button"),
                            shape = RoundedCornerShape(percent = 50),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.whatsappColor)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Rounded.Chat,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Share via WhatsApp",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptStatCell(
    label: String,
    value: String,
    fg: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 10.sp, color = fg, fontWeight = FontWeight.Medium)
            Text("$value d", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = fg)
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

private fun rememberSafeAsalamualaikumReceipt(raw: String, workerName: String): String {
    val sanitized = raw
        .replace(Regex("(?i)\\b(namaste|namaskar)\\b[,!\\s]*"), "")
        .trimStart()
    return if (sanitized.startsWith("Asalamualaikum", ignoreCase = true) ||
        sanitized.startsWith("Assalam", ignoreCase = true)
    ) {
        sanitized
    } else {
        "Asalamualaikum $workerName,\n\n$sanitized"
    }
}
