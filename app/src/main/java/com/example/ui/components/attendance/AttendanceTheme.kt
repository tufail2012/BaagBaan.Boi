package com.example.ui.components.attendance

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.glassCardBackground
import com.example.ui.components.isAppInAmoledMode
import com.example.ui.components.isAppInDarkMode
import com.example.ui.components.isGlassSupported
import com.example.ui.components.material3SoftBlurCard
import com.example.ui.components.material3SoftBlurSurface
import com.example.ui.components.recordsLiquidGlass
import com.example.ui.theme.MaterialLookPreference
import com.kyant.backdrop.Backdrop
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

@Immutable
data class AttendancePalette(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val isMaterialLook: Boolean,
    val presentColor: Color,
    val presentContainer: Color,
    val presentBorder: Color,
    val halfDayColor: Color,
    val halfDayContainer: Color,
    val halfDayBorder: Color,
    val absentColor: Color,
    val absentContainer: Color,
    val absentBorder: Color,
    val unmarkedColor: Color,
    val unmarkedContainer: Color,
    val whatsappColor: Color
) {
    val isDarkOrAmoled: Boolean get() = isDark || isAmoled
}

@Composable
fun rememberAttendancePalette(): AttendancePalette {
    val isDark = isAppInDarkMode()
    val isAmoled = isAppInAmoledMode()
    val isDarkOrAmoled = isDark || isAmoled
    val isMaterialLook = MaterialLookPreference.enabled

    val presentColor = if (isDarkOrAmoled) Color(0xFF4ADE80) else Color(0xFF16A34A)
    val halfDayColor = if (isDarkOrAmoled) Color(0xFFFBBF24) else Color(0xFFD97706)
    val absentColor = MaterialTheme.colorScheme.error
    val unmarkedColor = MaterialTheme.colorScheme.onSurfaceVariant

    return AttendancePalette(
        isDark = isDark,
        isAmoled = isAmoled,
        isMaterialLook = isMaterialLook,
        presentColor = presentColor,
        presentContainer = presentColor.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.12f),
        presentBorder = presentColor.copy(alpha = if (isDarkOrAmoled) 0.42f else 0.34f),
        halfDayColor = halfDayColor,
        halfDayContainer = halfDayColor.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.12f),
        halfDayBorder = halfDayColor.copy(alpha = if (isDarkOrAmoled) 0.42f else 0.34f),
        absentColor = absentColor,
        absentContainer = absentColor.copy(alpha = if (isDarkOrAmoled) 0.16f else 0.11f),
        absentBorder = absentColor.copy(alpha = if (isDarkOrAmoled) 0.42f else 0.32f),
        unmarkedColor = unmarkedColor,
        unmarkedContainer = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
            alpha = if (isDarkOrAmoled) 0.52f else 0.72f
        ),
        whatsappColor = Color(0xFF25D366)
    )
}

@Composable
fun Modifier.attendanceCardSurface(
    backdrop: Backdrop?,
    cornerRadius: Dp = 22.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val isDark = isAppInDarkMode() || isAppInAmoledMode()
    return if (MaterialLookPreference.enabled) {
        this.material3SoftBlurCard(backdrop = backdrop, shape = shape)
    } else if (backdrop != null && isGlassSupported()) {
        this.recordsLiquidGlass(backdrop = backdrop, shape = shape)
    } else {
        this.glassCardBackground(
            cornerRadius = cornerRadius,
            accentColor = accentColor,
            isDark = isDark
        )
    }
}

@Composable
fun Modifier.attendanceHeaderPillSurface(
    backdrop: Backdrop?,
    shape: Shape = RoundedCornerShape(percent = 50),
    accentColor: Color = MaterialTheme.colorScheme.primary
): Modifier {
    val isDark = isAppInDarkMode() || isAppInAmoledMode()
    return if (MaterialLookPreference.enabled) {
        this.material3SoftBlurSurface(
            backdrop = backdrop,
            shape = shape,
            blurRadius = 20.dp,
            darkAlpha = 0.62f,
            lightAlpha = 0.72f
        )
    } else if (backdrop != null && isGlassSupported()) {
        this.recordsLiquidGlass(backdrop = backdrop, shape = shape)
    } else {
        this.glassCardBackground(
            cornerRadius = 28.dp,
            accentColor = accentColor,
            isDark = isDark
        )
    }
}

internal fun effectiveWorkedDays(presentCount: Int, halfDayCount: Int): Double =
    presentCount + (halfDayCount * 0.5)

internal fun formatEffectiveDays(days: Double): String {
    return if (days % 1.0 == 0.0) {
        days.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", days)
    }
}

internal fun formatRupees(amount: Double): String {
    val formatter = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount.roundToLong())}"
}

internal fun workerInitials(name: String): String {
    val parts = name.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts.last().first()}".uppercase()
    }
}

internal fun formatMonthDisplay(yearMonth: String): String = try {
    val sdfIn = SimpleDateFormat("yyyy-MM", Locale.US)
    val sdfOut = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val date = sdfIn.parse(yearMonth)
    if (date != null) sdfOut.format(date) else yearMonth
} catch (_: Exception) {
    yearMonth
}

internal fun formatFullDateDisplay(dateStr: String): String = try {
    val sdfIn = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val sdfOut = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
    val date = sdfIn.parse(dateStr)
    if (date != null) sdfOut.format(date) else dateStr
} catch (_: Exception) {
    dateStr
}

internal fun formatDateDdMmYyyy(dateStr: String): String {
    if (dateStr.isBlank()) return ""
    return try {
        if (dateStr.contains("-")) {
            val parts = dateStr.split("-")
            if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else dateStr
        } else dateStr
    } catch (_: Exception) {
        dateStr
    }
}

internal fun attendancePreviousMonth(yearMonth: String): String = try {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
    val cal = Calendar.getInstance()
    cal.time = sdf.parse(yearMonth) ?: Date()
    cal.add(Calendar.MONTH, -1)
    sdf.format(cal.time)
} catch (_: Exception) {
    yearMonth
}

internal fun attendanceNextMonth(yearMonth: String): String = try {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
    val cal = Calendar.getInstance()
    cal.time = sdf.parse(yearMonth) ?: Date()
    cal.add(Calendar.MONTH, 1)
    sdf.format(cal.time)
} catch (_: Exception) {
    yearMonth
}

internal fun attendancePreviousDay(dateStr: String): String = try {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    cal.time = sdf.parse(dateStr) ?: Date()
    cal.add(Calendar.DAY_OF_MONTH, -1)
    sdf.format(cal.time)
} catch (_: Exception) {
    dateStr
}

internal fun attendanceNextDay(dateStr: String): String = try {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    cal.time = sdf.parse(dateStr) ?: Date()
    cal.add(Calendar.DAY_OF_MONTH, 1)
    sdf.format(cal.time)
} catch (_: Exception) {
    dateStr
}

internal fun openWorkerDialer(context: Context, phone: String) {
    val digits = phone.replace("[^0-9+]".toRegex(), "")
    if (digits.replace("+", "").length < 7) {
        Toast.makeText(context, "No valid phone number saved", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")))
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show()
    }
}

internal fun openWorkerWhatsApp(context: Context, phone: String, message: String? = null) {
    val cleanPhone = phone.replace("[^0-9]".toRegex(), "")
    val targetPhone = if (cleanPhone.length == 10) "91$cleanPhone" else cleanPhone
    try {
        val intent = if (targetPhone.length >= 10) {
            val encoded = if (!message.isNullOrBlank()) "&text=${Uri.encode(message)}" else ""
            Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=$targetPhone$encoded"))
        } else if (!message.isNullOrBlank()) {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                setPackage("com.whatsapp")
            }
        } else {
            Toast.makeText(context, "Please add a valid phone number first", Toast.LENGTH_SHORT).show()
            return
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        if (!message.isNullOrBlank()) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share via"))
        } else {
            Toast.makeText(context, "WhatsApp not available", Toast.LENGTH_SHORT).show()
        }
    }
}
