package com.gowth.myhub.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.gowth.myhub.MainActivity
import com.gowth.myhub.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HabitAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra(AlarmScheduler.EXTRA_HABIT_ID, -1L)
        if (habitId == -1L) return

        val habitName = intent.getStringExtra(AlarmScheduler.EXTRA_HABIT_NAME) ?: "Daily Habit"

        createNotificationChannel(context)

        // Intent to open MainActivity on click
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAVIGATE_TO, "habits")
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            (habitId + 3000000).toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Quick action: "Check In"
        val checkInIntent = Intent(context, HabitActionReceiver::class.java).apply {
            action = AlarmScheduler.ACTION_HABIT_CHECK_IN
            putExtra(AlarmScheduler.EXTRA_HABIT_ID, habitId)
        }
        val checkInPendingIntent = PendingIntent.getBroadcast(
            context,
            (habitId + 4000000).toInt(),
            checkInIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Habit: $habitName")
            .setContentText("Time to complete your habit today! Keep the streak alive \uD83D\uDD25")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent)
            .addAction(android.R.drawable.checkbox_on_background, "Check In", checkInPendingIntent)
            .build()

        if (AlarmScheduler.hasNotificationPermission(context)) {
            try {
                NotificationManagerCompat.from(context).notify((habitId + 2000000).toInt(), notification)
            } catch (e: SecurityException) {
                // Ignore if permission revoked
            }
        }

        // Reschedule next recurrence
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context)
                val habit = db.habitDao().getHabitByIdSync(habitId)
                if (habit != null && habit.reminderHour != null && habit.reminderMinute != null) {
                    AlarmScheduler.scheduleHabitReminder(context, habit)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Habit Reminders"
            val descriptionText = "Daily reminders to maintain positive offline habits"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "myhub_habit_reminders_channel"
        const val EXTRA_NAVIGATE_TO = "extra_navigate_to"
    }
}
