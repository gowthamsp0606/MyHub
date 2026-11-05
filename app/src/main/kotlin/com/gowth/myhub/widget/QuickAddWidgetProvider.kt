package com.gowth.myhub.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.Toast
import com.gowth.myhub.MainActivity
import com.gowth.myhub.R
import com.gowth.myhub.data.database.AppDatabase
import com.gowth.myhub.data.model.WaterLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QuickAddWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_quick_add).apply {
                // Task Intent
                val taskIntent = Intent(context, MainActivity::class.java).apply {
                    putExtra("EXTRA_QUICK_ACTION", "task")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val taskPi = PendingIntent.getActivity(
                    context, 101, taskIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.btn_quick_task, taskPi)

                // Note Intent
                val noteIntent = Intent(context, MainActivity::class.java).apply {
                    putExtra("EXTRA_QUICK_ACTION", "note")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val notePi = PendingIntent.getActivity(
                    context, 102, noteIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.btn_quick_note, notePi)

                // Water Intent
                val waterIntent = Intent(context, QuickAddWidgetProvider::class.java).apply {
                    action = ACTION_ADD_WATER
                }
                val waterPi = PendingIntent.getBroadcast(
                    context, 103, waterIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.btn_quick_water, waterPi)

                // Expense Intent
                val expenseIntent = Intent(context, MainActivity::class.java).apply {
                    putExtra("EXTRA_QUICK_ACTION", "expense")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val expensePi = PendingIntent.getActivity(
                    context, 104, expenseIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.btn_quick_expense, expensePi)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_ADD_WATER) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getInstance(context)
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    db.lifeHubDao().insertWaterLog(WaterLog(amountMl = 250, date = today))
                    CoroutineScope(Dispatchers.Main).launch {
                        Toast.makeText(context, "+250 ml Water logged!", Toast.LENGTH_SHORT).show()
                    }
                } catch (_: Exception) {}
            }
        }
    }

    companion object {
        const val ACTION_ADD_WATER = "com.gowth.myhub.ACTION_WIDGET_ADD_WATER"
    }
}
