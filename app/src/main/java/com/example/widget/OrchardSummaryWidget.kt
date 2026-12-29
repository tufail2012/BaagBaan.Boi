package com.example.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.data.CropRecord
import com.example.data.GardenPlanningEntry
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTxType
import com.example.data.calculateRemainingBalance
import com.example.util.SafeFirebase
import kotlinx.coroutines.flow.first
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

class OrchardSummaryWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val authUser = try {
            SafeFirebase.getAuth(context)?.currentUser
        } catch (_: Exception) {
            null
        }

        if (authUser == null) {
            provideContent {
                SignedOutSummaryContent(context)
            }
            return
        }

        val db = AppDatabase.getDatabase(context)

        val cropRecords = try {
            db.cropRecordDao().getAllRecordsList()
        } catch (_: Exception) {
            emptyList<CropRecord>()
        }

        val gardenEntries = try {
            db.gardenPlanningDao().getAllEntriesList()
        } catch (_: Exception) {
            emptyList<GardenPlanningEntry>()
        }

        val payFlowTxs = try {
            db.payFlowDao().getAllTransactions().first()
        } catch (_: Exception) {
            emptyList<PayFlowTransaction>()
        }

        val totalBookings = cropRecords.size + gardenEntries.size

        var pendingBalance = 0.0
        cropRecords.forEach { crop ->
            val remDue = crop.calculateRemainingBalance()
            if (!crop.paymentStatus.equals("Fully Paid", ignoreCase = true) && remDue > 0.01) {
                pendingBalance += remDue
            }
        }
        gardenEntries.forEach { garden ->
            val remDue = (garden.totalCost - garden.amountPaid).coerceAtLeast(0.0)
            if (!garden.paymentStatus.equals("Fully Paid", ignoreCase = true) && remDue > 0.01) {
                pendingBalance += remDue
            }
        }

        var totalGave = 0.0
        var totalGot = 0.0
        payFlowTxs.forEach { tx ->
            when {
                tx.type.equals(PayFlowTxType.GAVE, ignoreCase = true) -> totalGave += tx.amount
                tx.type.equals(PayFlowTxType.GOT, ignoreCase = true) -> totalGot += tx.amount
            }
        }
        val payFlowReceivable = totalGave - totalGot

        val formattedPending = formatCompactInr(pendingBalance)
        val formattedReceivable = formatCompactInr(payFlowReceivable)

        provideContent {
            OrchardSummaryContent(
                context = context,
                totalBookings = totalBookings,
                formattedPending = formattedPending,
                formattedReceivable = formattedReceivable,
                isReceivablePositive = payFlowReceivable > 0.01
            )
        }
    }

    @Composable
    private fun SignedOutSummaryContent(context: Context) {
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val primaryText = ColorProvider(day = Color(0xFF0F172A), night = Color(0xFFF8FAFC))
        val secondaryText = ColorProvider(day = Color(0xFF475569), night = Color(0xFFCBD5E1))
        val emeraldAccent = ColorProvider(day = Color(0xFF059669), night = Color(0xFF34D399))

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_liquid_glass_bg))
                .cornerRadius(28.dp)
                .clickable(actionStartActivity(openAppIntent))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        provider = ImageProvider(R.mipmap.ic_launcher),
                        contentDescription = "BaagBaan Boi",
                        modifier = GlanceModifier
                            .size(28.dp)
                            .cornerRadius(8.dp)
                    )
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Text(
                        text = "BaagBaan Boi",
                        style = TextStyle(
                            color = primaryText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = GlanceModifier.height(6.dp))
                Text(
                    text = "Sign in to view live orchard bookings, pending dues, and PayFlow balance.",
                    style = TextStyle(
                        color = secondaryText,
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center
                    ),
                    maxLines = 2
                )
                Spacer(modifier = GlanceModifier.height(10.dp))
                Box(
                    modifier = GlanceModifier
                        .background(ImageProvider(R.drawable.widget_liquid_glass_pill))
                        .cornerRadius(999.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Open App",
                        style = TextStyle(
                            color = emeraldAccent,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }

    @Composable
    private fun OrchardSummaryContent(
        context: Context,
        totalBookings: Int,
        formattedPending: String,
        formattedReceivable: String,
        isReceivablePositive: Boolean
    ) {
        val primaryText = ColorProvider(day = Color(0xFF0F172A), night = Color(0xFFF8FAFC))
        val secondaryText = ColorProvider(day = Color(0xFF475569), night = Color(0xFF94A3B8))
        val emeraldAccent = ColorProvider(day = Color(0xFF059669), night = Color(0xFF34D399))
        val amberAccent = ColorProvider(day = Color(0xFFD97706), night = Color(0xFFFBBF24))
        val receivableAccent = if (isReceivablePositive) {
            ColorProvider(day = Color(0xFF2563EB), night = Color(0xFF60A5FA))
        } else {
            emeraldAccent
        }
        val pillText = ColorProvider(day = Color(0xFF0F172A), night = Color(0xFFF1F5F9))

        val newEntryIntent = buildWidgetActionIntent(context, "new_entry")
        val recordsIntent = buildWidgetActionIntent(context, "records")
        val payFlowIntent = buildWidgetActionIntent(context, "payflow")

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_liquid_glass_bg))
                .cornerRadius(28.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Header Row
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    provider = ImageProvider(R.mipmap.ic_launcher),
                    contentDescription = "BaagBaan Boi",
                    modifier = GlanceModifier
                        .size(28.dp)
                        .cornerRadius(8.dp)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "BaagBaan Boi",
                        style = TextStyle(
                            color = primaryText,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "Orchard Summary",
                        style = TextStyle(
                            color = secondaryText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
                Box(
                    modifier = GlanceModifier
                        .size(32.dp)
                        .background(ImageProvider(R.drawable.widget_liquid_glass_pill))
                        .cornerRadius(999.dp)
                        .clickable(actionRunCallback<RefreshOrchardSummaryAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_refresh),
                        contentDescription = "Refresh summary",
                        colorFilter = ColorFilter.tint(secondaryText),
                        modifier = GlanceModifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Middle Row: 3 equal-weight frosted KPI tiles
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KpiGlassTile(
                    label = "Bookings",
                    value = totalBookings.toString(),
                    valueColor = emeraldAccent,
                    labelColor = secondaryText,
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                KpiGlassTile(
                    label = "Pending",
                    value = formattedPending,
                    valueColor = amberAccent,
                    labelColor = secondaryText,
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                KpiGlassTile(
                    label = "To Receive",
                    value = formattedReceivable,
                    valueColor = receivableAccent,
                    labelColor = secondaryText,
                    modifier = GlanceModifier.defaultWeight()
                )
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Bottom Row: 3 equal-weight 1-tap quick-action glass pills
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickActionGlassPill(
                    label = "+ New Entry",
                    textColor = emeraldAccent,
                    intent = newEntryIntent,
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                QuickActionGlassPill(
                    label = "Records",
                    textColor = pillText,
                    intent = recordsIntent,
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                QuickActionGlassPill(
                    label = "PayFlow",
                    textColor = pillText,
                    intent = payFlowIntent,
                    modifier = GlanceModifier.defaultWeight()
                )
            }
        }
    }

    @Composable
    private fun KpiGlassTile(
        label: String,
        value: String,
        valueColor: ColorProvider,
        labelColor: ColorProvider,
        modifier: GlanceModifier = GlanceModifier
    ) {
        Column(
            modifier = modifier
                .background(ImageProvider(R.drawable.widget_liquid_glass_tile))
                .cornerRadius(18.dp)
                .padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                style = TextStyle(
                    color = valueColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = label,
                style = TextStyle(
                    color = labelColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1
            )
        }
    }

    @Composable
    private fun QuickActionGlassPill(
        label: String,
        textColor: ColorProvider,
        intent: Intent,
        modifier: GlanceModifier = GlanceModifier
    ) {
        Box(
            modifier = modifier
                .height(32.dp)
                .background(ImageProvider(R.drawable.widget_liquid_glass_pill))
                .cornerRadius(999.dp)
                .clickable(actionStartActivity(intent))
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = TextStyle(
                    color = textColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1
            )
        }
    }

    private fun buildWidgetActionIntent(context: Context, actionKey: String): Intent {
        return Intent(context, MainActivity::class.java).apply {
            action = "com.baagbaan.boi.ACTION_WIDGET_$actionKey"
            data = Uri.parse("baagbaanboi://widget/$actionKey")
            putExtra("widget_action", actionKey)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
    }

    companion object {
        private val INDIAN_LOCALE: Locale = Locale.Builder()
            .setLanguage("en")
            .setRegion("IN")
            .build()

        internal fun formatCompactInr(amount: Double): String {
            val isNegative = amount < -0.01
            val absAmount = abs(amount)
            val sign = if (isNegative) "-" else ""
            return when {
                absAmount >= 1_00_00_000.0 -> {
                    val cr = absAmount / 1_00_00_000.0
                    val num = formatDecimalTrimZero(cr)
                    "${sign}₹${num}Cr"
                }
                absAmount >= 1_00_000.0 -> {
                    val lakhs = absAmount / 1_00_000.0
                    val num = formatDecimalTrimZero(lakhs)
                    "${sign}₹${num}L"
                }
                else -> {
                    val nf = NumberFormat.getNumberInstance(INDIAN_LOCALE).apply {
                        maximumFractionDigits = 0
                    }
                    "${sign}₹${nf.format(absAmount)}"
                }
            }
        }

        private fun formatDecimalTrimZero(value: Double): String {
            val rounded = String.format(Locale.US, "%.1f", value)
            return rounded.removeSuffix(".0")
        }
    }
}

class RefreshOrchardSummaryAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        OrchardSummaryWidget().update(context, glanceId)
    }
}
