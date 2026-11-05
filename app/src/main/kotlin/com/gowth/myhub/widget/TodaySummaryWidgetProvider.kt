package com.gowth.myhub.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.gowth.myhub.MainActivity
import com.gowth.myhub.R
import com.gowth.myhub.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TodaySummaryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dateStr = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context)
                val tasks = db.taskDao().getPendingTasksWithDueTime(System.currentTimeMillis())
                val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val habits = db.habitDao().getHabitsForTodaySync()
                val checkIns = db.habitDao().getCheckInsForDateSync(todayKey)

                val pendingTasksCount = tasks.size.toString()
                val habitsRatio = "${checkIns.count { it.done }}/${habits.size}"

                for (appWidgetId in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_today_summary).apply {
                        setTextViewText(R.id.widget_date, dateStr)
                        setTextViewText(R.id.widget_tasks_count, pendingTasksCount)
                        setTextViewText(R.id.widget_habits_count, habitsRatio)
                        setOnClickPendingIntent(R.id.widget_title, pendingIntent)
                    }
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            } catch (_: Exception) {
                // Fallback default views
                for (appWidgetId in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_today_summary).apply {
                        setTextViewText(R.id.widget_date, dateStr)
                        setOnClickPendingIntent(R.id.widget_title, pendingIntent)
                    }
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            }
        }
    }
}
