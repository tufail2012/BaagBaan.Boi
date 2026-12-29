package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.data.CropRecord
import com.example.data.GardenPlanningEntry
import com.example.data.PayFlowTransaction
import com.example.data.PayFlowTxType
import com.example.data.calculateRemainingBalance
import com.example.util.SafeFirebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object OrchardSummaryWidget {

    private const val TAG = "OrchardSummaryWidget"

    private const val REQ_OPEN_APP = 1000
    private const val REQ_NEW_ENTRY = 1001
    private const val REQ_RECORDS = 1002
    private const val REQ_PAYFLOW = 1003
    private const val REQ_REFRESH = 1004

    private val INDIAN_LOCALE: Locale = Locale.Builder()
        .setLanguage("en")
        .setRegion("IN")
        .build()

    fun updateAll(context: Context) {
        val appContext = context.applicationContext ?: context
        CoroutineScope(Dispatchers.IO).launch {
            updateAllSuspend(appContext)
        }
    }

    suspend fun updateAllSuspend(context: Context) {
        try {
            val appContext = context.applicationContext ?: context
            val appWidgetManager = AppWidgetManager.getInstance(appContext)
            val componentName = ComponentName(appContext, OrchardSummaryWidgetReceiver::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            if (appWidgetIds.isEmpty()) return

            val views = buildRemoteViews(appContext)
            appWidgetIds.forEach { appWidgetId ->
                try {
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } catch (e: Throwable) {
                    Log.e(TAG, "Failed to push RemoteViews for widget $appWidgetId", e)
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to update OrchardSummaryWidget", e)
        }
    }

    private suspend fun buildRemoteViews(context: Context): RemoteViews = withContext(Dispatchers.IO) {
        val views = RemoteViews(context.packageName, R.layout.widget_orchard_summary)
        wireClickIntents(context, views)

        val authUser = try {
            SafeFirebase.getAuth(context)?.currentUser
        } catch (_: Throwable) {
            null
        }

        if (authUser == null) {
            views.setTextViewText(R.id.widget_kpi_bookings, "—")
            views.setTextViewText(R.id.widget_kpi_pending, "—")
            views.setTextViewText(R.id.widget_kpi_receivable, "—")
            views.setViewVisibility(R.id.widget_signed_out_banner, View.VISIBLE)
            return@withContext views
        }

        val db = try {
            AppDatabase.getDatabase(context)
        } catch (e: Throwable) {
            Log.e(TAG, "Could not open AppDatabase", e)
            null
        }

        val cropRecords = try {
            db?.cropRecordDao()?.getAllRecordsList() ?: emptyList()
        } catch (_: Throwable) {
            emptyList<CropRecord>()
        }

        val gardenEntries = try {
            db?.gardenPlanningDao()?.getAllEntriesList() ?: emptyList()
        } catch (_: Throwable) {
            emptyList<GardenPlanningEntry>()
        }

        val payFlowTxs = try {
            db?.payFlowDao()?.getAllTransactionsList() ?: emptyList()
        } catch (_: Throwable) {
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

        views.setTextViewText(R.id.widget_kpi_bookings, totalBookings.toString())
        views.setTextViewText(R.id.widget_kpi_pending, formatCompactInr(pendingBalance))
        views.setTextViewText(R.id.widget_kpi_receivable, formatCompactInr(payFlowReceivable))
        views.setTextColor(
            R.id.widget_kpi_receivable,
            ContextCompat.getColor(
                context,
                if (payFlowReceivable > 0.01) R.color.widget_summary_blue else R.color.widget_summary_emerald
            )
        )
        views.setViewVisibility(R.id.widget_signed_out_banner, View.GONE)

        views
    }

    private fun wireClickIntents(context: Context, views: RemoteViews) {
        val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        views.setOnClickPendingIntent(
            R.id.widget_root,
            PendingIntent.getActivity(context, REQ_OPEN_APP, openAppIntent, piFlags)
        )

        views.setOnClickPendingIntent(
            R.id.widget_btn_new_entry,
            PendingIntent.getActivity(
                context,
                REQ_NEW_ENTRY,
                buildWidgetActionIntent(context, "new_entry"),
                piFlags
            )
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_records,
            PendingIntent.getActivity(
                context,
                REQ_RECORDS,
                buildWidgetActionIntent(context, "records"),
                piFlags
            )
        )
        views.setOnClickPendingIntent(
            R.id.widget_btn_payflow,
            PendingIntent.getActivity(
                context,
                REQ_PAYFLOW,
                buildWidgetActionIntent(context, "payflow"),
                piFlags
            )
        )

        val refreshIntent = Intent(context, OrchardSummaryWidgetReceiver::class.java).apply {
            action = OrchardSummaryWidgetReceiver.ACTION_REFRESH
        }
        views.setOnClickPendingIntent(
            R.id.widget_btn_refresh,
            PendingIntent.getBroadcast(context, REQ_REFRESH, refreshIntent, piFlags)
        )
    }

    private fun buildWidgetActionIntent(context: Context, actionKey: String): Intent {
        return Intent(context, MainActivity::class.java).apply {
            action = "com.baagbaan.boi.ACTION_WIDGET_$actionKey"
            data = Uri.parse("baagbaanboi://widget/$actionKey")
            putExtra("widget_action", actionKey)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
    }

    internal fun formatCompactInr(amount: Double): String {
        val isNegative = amount < -0.01
        val absAmount = abs(amount)
        val sign = if (isNegative) "-" else ""
        return when {
            absAmount >= 1_00_00_000.0 -> {
                val cr = absAmount / 1_00_00_000.0
                "${sign}₹${formatDecimalTrimZero(cr)}Cr"
            }
            absAmount >= 1_00_000.0 -> {
                val lakhs = absAmount / 1_00_000.0
                "${sign}₹${formatDecimalTrimZero(lakhs)}L"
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
        return String.format(Locale.US, "%.1f", value).removeSuffix(".0")
    }
}
