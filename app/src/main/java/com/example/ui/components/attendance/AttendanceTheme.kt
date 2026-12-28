package com.example.ui.components.attendance

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.theme.LiquidGlassPreference
import com.example.ui.theme.MaterialLookPreference
import com.example.ui.components.backdrop.Backdrop
import com.example.ui.components.backdrop.backdrops.LayerBackdrop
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
    val isAmoled = isAppInAmoledMode()
    val isDark = isAppInDarkMode() || isAmoled
    val dashboardGlassOn = LiquidGlassPreference.enabled &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
        )
    return when {
        MaterialLookPreference.enabled -> this.material3SoftBlurCard(backdrop = backdrop, shape = shape)
        !dashboardGlassOn -> this
            .clip(shape)
            .background(if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh, shape)
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), shape)
        backdrop != null && isGlassSupported() -> this.recordsLiquidGlass(
            backdrop = backdrop,
            shape = shape,
            area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
        )
        else -> this.glassCardBackground(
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
    val isAmoled = isAppInAmoledMode()
    val isDark = isAppInDarkMode() || isAmoled
    val navGlassOn = LiquidGlassPreference.enabled &&
        com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.NAV_AND_HEADER
        )
    return when {
        MaterialLookPreference.enabled -> this.material3SoftBlurSurface(
            backdrop = backdrop,
            shape = shape,
            blurRadius = 20.dp,
            darkAlpha = 0.62f,
            lightAlpha = 0.72f
        )
        !navGlassOn -> this
            .clip(shape)
            .background(if (isAmoled) Color(0xFF141416) else MaterialTheme.colorScheme.surfaceContainerHigh, shape)
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), shape)
        backdrop != null && isGlassSupported() -> this.recordsLiquidGlass(
            backdrop = backdrop,
            shape = shape,
            area = com.example.ui.theme.LiquidGlassArea.NAV_AND_HEADER
        )
        else -> this.glassCardBackground(
            cornerRadius = 28.dp,
            accentColor = accentColor,
            isDark = isDark
        )
    }
}

@Composable
fun Modifier.attendanceButtonSurface(
    backdrop: LayerBackdrop?,
    shape: Shape = RoundedCornerShape(16.dp),
    isSelected: Boolean = false,
    accentColor: Color? = null,
    isPrimary: Boolean = false
): Modifier {
    val isDark = isAppInDarkMode() || isAppInAmoledMode()
    val cornerShape = shape as? CornerBasedShape ?: RoundedCornerShape(16.dp)
    val resolvedAccent = accentColor ?: MaterialTheme.colorScheme.primary

    val isAmoled = isAppInAmoledMode()
    val isPureFlat = !MaterialLookPreference.enabled &&
        (!LiquidGlassPreference.enabled || !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
        ))

    return if (isPureFlat) {
        val flatFill = when {
            isPrimary -> resolvedAccent
            isSelected -> MaterialTheme.colorScheme.secondaryContainer
            else -> if (isAmoled) Color(0xFF1A1A1E) else MaterialTheme.colorScheme.surfaceContainerHigh
        }
        val flatBorder = when {
            isPrimary -> resolvedAccent
            isSelected -> resolvedAccent
            accentColor != null -> accentColor.copy(alpha = 0.55f)
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        }
        this
            .clip(cornerShape)
            .background(flatFill, cornerShape)
            .border(BorderStroke(if (isSelected) 1.25.dp else 0.75.dp, flatBorder), cornerShape)
    } else if (MaterialLookPreference.enabled) {
        when {
            isPrimary -> this
                .material3SoftBlurSurface(
                    backdrop = backdrop,
                    shape = cornerShape,
                    blurRadius = 16.dp,
                    darkAlpha = 0.22f,
                    lightAlpha = 0.24f
                )
                .background(
                    resolvedAccent.copy(alpha = if (isDark) 0.80f else 0.88f),
                    cornerShape
                )
                .border(
                    BorderStroke(0.75.dp, Color.White.copy(alpha = if (isDark) 0.28f else 0.38f)),
                    cornerShape
                )
            isSelected -> this
                .material3SoftBlurSurface(
                    backdrop = backdrop,
                    shape = cornerShape,
                    blurRadius = 18.dp,
                    darkAlpha = 0.28f,
                    lightAlpha = 0.32f
                )
                .background(
                    resolvedAccent.copy(alpha = if (isDark) 0.26f else 0.18f),
                    cornerShape
                )
                .border(
                    BorderStroke(1.25.dp, resolvedAccent.copy(alpha = if (isDark) 0.78f else 0.65f)),
                    cornerShape
                )
            accentColor != null -> this
                .material3SoftBlurSurface(
                    backdrop = backdrop,
                    shape = cornerShape,
                    blurRadius = 18.dp,
                    darkAlpha = 0.44f,
                    lightAlpha = 0.56f
                )
                .background(
                    accentColor.copy(alpha = if (isDark) 0.14f else 0.10f),
                    cornerShape
                )
                .border(
                    BorderStroke(0.75.dp, accentColor.copy(alpha = if (isDark) 0.38f else 0.30f)),
                    cornerShape
                )
            else -> this.material3SoftBlurSurface(
                backdrop = backdrop,
                shape = cornerShape,
                blurRadius = 18.dp,
                darkAlpha = 0.58f,
                lightAlpha = 0.70f
            )
        }
    } else if (backdrop != null && isGlassSupported()) {
        val glassBase = this.recordsLiquidGlass(backdrop = backdrop, shape = cornerShape)
        when {
            isPrimary -> glassBase
                .background(
                    resolvedAccent.copy(alpha = if (isDark) 0.68f else 0.78f),
                    cornerShape
                )
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (isDark) 0.55f else 0.65f),
                                resolvedAccent.copy(alpha = 0.45f),
                                Color.White.copy(alpha = if (isDark) 0.18f else 0.28f)
                            )
                        )
                    ),
                    cornerShape
                )
            isSelected -> glassBase
                .background(
                    resolvedAccent.copy(alpha = if (isDark) 0.26f else 0.18f),
                    cornerShape
                )
                .border(
                    BorderStroke(
                        1.25.dp,
                        Brush.verticalGradient(
                            listOf(
                                resolvedAccent.copy(alpha = if (isDark) 0.95f else 0.85f),
                                resolvedAccent.copy(alpha = if (isDark) 0.55f else 0.45f)
                            )
                        )
                    ),
                    cornerShape
                )
            accentColor != null -> glassBase
                .background(
                    accentColor.copy(alpha = if (isDark) 0.16f else 0.12f),
                    cornerShape
                )
                .border(
                    BorderStroke(
                        0.9.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (isDark) 0.40f else 0.55f),
                                accentColor.copy(alpha = if (isDark) 0.48f else 0.36f),
                                accentColor.copy(alpha = if (isDark) 0.22f else 0.16f)
                            )
                        )
                    ),
                    cornerShape
                )
            else -> glassBase
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                        alpha = if (isDark) 0.22f else 0.28f
                    ),
                    cornerShape
                )
                .border(
                    BorderStroke(
                        0.9.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (isDark) 0.42f else 0.58f),
                                Color.White.copy(alpha = if (isDark) 0.14f else 0.24f),
                                Color.White.copy(alpha = if (isDark) 0.06f else 0.12f)
                            )
                        )
                    ),
                    cornerShape
                )
        }
    } else {
        val fallbackFill = when {
            isPrimary -> resolvedAccent.copy(alpha = if (isDark) 0.86f else 0.92f)
            isSelected -> resolvedAccent.copy(alpha = if (isDark) 0.28f else 0.20f)
            accentColor != null -> accentColor.copy(alpha = if (isDark) 0.16f else 0.12f)
            else -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.72f else 0.82f)
        }
        val fallbackBorder = when {
            isPrimary -> Color.White.copy(alpha = if (isDark) 0.26f else 0.36f)
            isSelected -> resolvedAccent.copy(alpha = if (isDark) 0.78f else 0.65f)
            accentColor != null -> accentColor.copy(alpha = if (isDark) 0.40f else 0.32f)
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.42f else 0.50f)
        }
        this
            .clip(cornerShape)
            .background(fallbackFill, cornerShape)
            .border(BorderStroke(if (isSelected) 1.25.dp else 0.75.dp, fallbackBorder), cornerShape)
    }
}

@Composable
fun Modifier.attendanceIconCircleSurface(
    backdrop: LayerBackdrop?,
    size: Dp = 36.dp,
    accentColor: Color? = null
): Modifier {
    val isDark = isAppInDarkMode() || isAppInAmoledMode()
    val tintOverlay = accentColor?.copy(alpha = if (isDark) 0.18f else 0.12f)
    val rimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.46f else 0.62f),
            accentColor?.copy(alpha = if (isDark) 0.42f else 0.32f)
                ?: Color.White.copy(alpha = if (isDark) 0.18f else 0.28f),
            Color.White.copy(alpha = if (isDark) 0.08f else 0.14f)
        )
    )
    val sized = this.size(size)

    val isAmoled = isAppInAmoledMode()
    val isPureFlat = !MaterialLookPreference.enabled &&
        (!LiquidGlassPreference.enabled || !com.example.ui.theme.LiquidGlassScopePreferences.isEnabled(
            com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
        ))

    return if (isPureFlat) {
        val flatFill = if (accentColor != null) {
            MaterialTheme.colorScheme.secondaryContainer
        } else if (isAmoled) {
            Color(0xFF1A1A1E)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
        val flatBorder = accentColor?.copy(alpha = 0.5f)
            ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        sized
            .clip(CircleShape)
            .background(flatFill, CircleShape)
            .border(0.75.dp, flatBorder, CircleShape)
    } else if (MaterialLookPreference.enabled) {
        sized
            .material3SoftBlurSurface(
                backdrop = backdrop,
                shape = CircleShape,
                blurRadius = 16.dp,
                darkAlpha = 0.46f,
                lightAlpha = 0.62f
            )
            .then(
                if (accentColor != null) {
                    Modifier
                        .background(accentColor.copy(alpha = if (isDark) 0.18f else 0.12f), CircleShape)
                        .border(0.75.dp, accentColor.copy(alpha = if (isDark) 0.38f else 0.30f), CircleShape)
                } else Modifier
            )
    } else if (backdrop != null && isGlassSupported()) {
        sized
            .recordsLiquidGlass(
                backdrop = backdrop,
                shape = CircleShape,
                area = com.example.ui.theme.LiquidGlassArea.DASHBOARD_AND_TOOLS
            )
            .then(
                if (accentColor != null) Modifier.background(accentColor.copy(alpha = if (isDark) 0.18f else 0.12f), CircleShape)
                else Modifier.background(
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.22f else 0.28f),
                    CircleShape
                )
            )
            .border(0.9.dp, rimBrush, CircleShape)
    } else {
        val fallbackFill = tintOverlay ?: MaterialTheme.colorScheme.surfaceContainerHigh.copy(
            alpha = if (isDark) 0.68f else 0.78f
        )
        val fallbackBorder = accentColor?.copy(alpha = if (isDark) 0.38f else 0.30f)
            ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.40f else 0.48f)
        sized
            .clip(CircleShape)
            .background(fallbackFill, CircleShape)
            .border(0.75.dp, fallbackBorder, CircleShape)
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

internal val ATTENDANCE_YM_FMT = ThreadLocal.withInitial {
    SimpleDateFormat("yyyy-MM", Locale.US)
}
internal val ATTENDANCE_ISO_DATE_FMT = ThreadLocal.withInitial {
    SimpleDateFormat("yyyy-MM-dd", Locale.US)
}
private val ATTENDANCE_MONTH_DISPLAY_FMT = ThreadLocal.withInitial {
    SimpleDateFormat("MMMM yyyy", Locale.getDefault())
}
private val ATTENDANCE_FULL_DATE_DISPLAY_FMT = ThreadLocal.withInitial {
    SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
}

internal fun formatMonthDisplay(yearMonth: String): String = try {
    val date = ATTENDANCE_YM_FMT.get()!!.parse(yearMonth)
    if (date != null) ATTENDANCE_MONTH_DISPLAY_FMT.get()!!.format(date) else yearMonth
} catch (_: Exception) {
    yearMonth
}

internal fun formatFullDateDisplay(dateStr: String): String = try {
    val date = ATTENDANCE_ISO_DATE_FMT.get()!!.parse(dateStr)
    if (date != null) ATTENDANCE_FULL_DATE_DISPLAY_FMT.get()!!.format(date) else dateStr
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
    val sdf = ATTENDANCE_YM_FMT.get()!!
    val cal = Calendar.getInstance()
    cal.time = sdf.parse(yearMonth) ?: Date()
    cal.add(Calendar.MONTH, -1)
    sdf.format(cal.time)
} catch (_: Exception) {
    yearMonth
}

internal fun attendanceNextMonth(yearMonth: String): String = try {
    val sdf = ATTENDANCE_YM_FMT.get()!!
    val cal = Calendar.getInstance()
    cal.time = sdf.parse(yearMonth) ?: Date()
    cal.add(Calendar.MONTH, 1)
    sdf.format(cal.time)
} catch (_: Exception) {
    yearMonth
}

internal fun attendancePreviousDay(dateStr: String): String = try {
    val sdf = ATTENDANCE_ISO_DATE_FMT.get()!!
    val cal = Calendar.getInstance()
    cal.time = sdf.parse(dateStr) ?: Date()
    cal.add(Calendar.DAY_OF_MONTH, -1)
    sdf.format(cal.time)
} catch (_: Exception) {
    dateStr
}

internal fun attendanceNextDay(dateStr: String): String = try {
    val sdf = ATTENDANCE_ISO_DATE_FMT.get()!!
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
