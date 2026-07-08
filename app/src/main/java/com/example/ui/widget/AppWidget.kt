package com.example.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AppRepository
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class AppWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Perform updates for each active widget
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        // If a transaction or event is added, we can manually trigger widget updates
        if (intent.action == ACTION_WIDGET_REFRESH) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, AppWidget::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    companion object {
        const val ACTION_WIDGET_REFRESH = "com.example.ui.widget.ACTION_WIDGET_REFRESH"

        fun triggerRefresh(context: Context) {
            val intent = Intent(context, AppWidget::class.java).apply {
                action = ACTION_WIDGET_REFRESH
            }
            context.sendBroadcast(intent)
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)

            // 1. PendingIntent to open MainActivity
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                0,
                openAppIntent,
                pendingIntentFlags
            )
            views.setOnClickPendingIntent(R.id.widget_open_button, openAppPendingIntent)

            // 2. Query Room DB in IO scope to populate widget text
            val repository = AppRepository.getInstance(context)
            val todayStart = MainViewModel.getTodayStartMillis()
            val todayEnd = todayStart + 24 * 60 * 60 * 1000 - 1

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Fetch today's events/tasks
                    val events = repository.getEventsForDate(todayStart)
                    val pendingTasksCount = events.count { it.isTask && !it.isCompleted }

                    // Fetch today's spending transactions
                    val transactions = repository.allTransactionsFlow.first()
                    val todaySpend = transactions
                        .filter { !it.isIncome && it.dateMillis in todayStart..todayEnd }
                        .sumOf { it.amount }

                    // Format spending
                    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
                    val formattedSpend = currencyFormat.format(todaySpend)

                    // Update layouts
                    views.setTextViewText(
                        R.id.widget_tasks_text,
                        "Today's Tasks: $pendingTasksCount remaining"
                    )
                    views.setTextViewText(
                        R.id.widget_budget_text,
                        "Today's Spend: $formattedSpend"
                    )

                    // Refresh widget manager
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                } catch (e: Exception) {
                    views.setTextViewText(R.id.widget_tasks_text, "Today's Tasks: Error loading")
                    views.setTextViewText(R.id.widget_budget_text, "Today's Spend: Error loading")
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            }
        }
    }
}
