package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OrchardSummaryWidgetReceiver : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext ?: context
        CoroutineScope(Dispatchers.IO).launch {
            try {
                OrchardSummaryWidget.updateAllSuspend(appContext)
            } catch (_: Throwable) {
            } finally {
                try {
                    pendingResult.finish()
                } catch (_: Throwable) {
                }
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val pendingResult = goAsync()
            val appContext = context.applicationContext ?: context
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    OrchardSummaryWidget.updateAllSuspend(appContext)
                } catch (_: Throwable) {
                } finally {
                    try {
                        pendingResult.finish()
                    } catch (_: Throwable) {
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.baagbaan.boi.ACTION_REFRESH_ORCHARD_SUMMARY"
    }
}
