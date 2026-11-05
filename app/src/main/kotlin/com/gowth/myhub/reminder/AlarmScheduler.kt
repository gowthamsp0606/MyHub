package com.gowth.myhub.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.gowth.myhub.data.model.Habit
import com.gowth.myhub.data.model.Task
import com.gowth.myhub.domain.habits.HabitStreakCalculator
import java.util.Calendar

object AlarmScheduler {

    private const val TAG = "AlarmScheduler"

    const val ACTION_TASK_REMINDER = "com.gowth.myhub.ACTION_TASK_REMINDER"
    const val ACTION_DONE = "com.gowth.myhub.ACTION_TASK_DONE"
    const val ACTION_SNOOZE = "com.gowth.myhub.ACTION_TASK_SNOOZE"

    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TASK_TITLE = "extra_task_title"
    const val EXTRA_TASK_NOTES = "extra_task_notes"

    const val ACTION_HABIT_REMINDER = "com.gowth.myhub.ACTION_HABIT_REMINDER"
    const val ACTION_HABIT_CHECK_IN = "com.gowth.myhub.ACTION_HABIT_CHECK_IN"
    const val EXTRA_HABIT_ID = "extra_habit_id"
    const val EXTRA_HABIT_NAME = "extra_habit_name"

    private const val HABIT_REQUEST_OFFSET = 2000000

    fun canScheduleExactAlarms(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                alarmManager?.canScheduleExactAlarms() ?: false
            } else {
                true
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to check exact alarm permission", e)
            false
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to check notification permission", e)
            false
        }
    }

    fun scheduleReminder(context: Context, task: Task) {
        val dueTime = task.dueTime
        if (dueTime == null || dueTime <= System.currentTimeMillis() || task.isDone) {
            cancelReminder(context, task.id)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, TaskAlarmReceiver::class.java).apply {
            action = ACTION_TASK_REMINDER
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TASK_TITLE, task.title)
            putExtra(EXTRA_TASK_NOTES, task.notes)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        dueTime,
                        pendingIntent
                    )
                    Log.d(TAG, "Scheduled exact alarm for task ${task.id} at $dueTime")
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        dueTime,
                        pendingIntent
                    )
                    Log.w(TAG, "Exact alarm permission missing. Fallback to inexact alarm for task ${task.id}")
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    dueTime,
                    pendingIntent
                )
                Log.d(TAG, "Scheduled exact alarm for task ${task.id} at $dueTime")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while scheduling exact alarm for task ${task.id}", e)
        }
    }

    fun calculateNextHabitTime(habit: Habit, fromMillis: Long = System.currentTimeMillis()): Long? {
        val hour = habit.reminderHour ?: return null
        val minute = habit.reminderMinute ?: return null
        val cal = Calendar.getInstance().apply {
            timeInMillis = fromMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= fromMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        for (i in 0..7) {
            if (HabitStreakCalculator.isScheduled(cal.get(Calendar.DAY_OF_WEEK), habit.scheduleDays)) {
                return cal.timeInMillis
            }
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun scheduleHabitReminder(context: Context, habit: Habit) {
        val nextTime = calculateNextHabitTime(habit)
        if (nextTime == null) {
            cancelHabitReminder(context, habit.id)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, HabitAlarmReceiver::class.java).apply {
            action = ACTION_HABIT_REMINDER
            putExtra(EXTRA_HABIT_ID, habit.id)
            putExtra(EXTRA_HABIT_NAME, habit.name)
        }

        val requestCode = (HABIT_REQUEST_OFFSET + habit.id).toInt()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        nextTime,
                        pendingIntent
                    )
                    Log.d(TAG, "Scheduled exact alarm for habit ${habit.id} at $nextTime")
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        nextTime,
                        pendingIntent
                    )
                    Log.w(TAG, "Exact alarm permission missing. Fallback to inexact alarm for habit ${habit.id}")
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTime,
                    pendingIntent
                )
                Log.d(TAG, "Scheduled exact alarm for habit ${habit.id} at $nextTime")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while scheduling exact alarm for habit ${habit.id}", e)
        }
    }

    fun cancelHabitReminder(context: Context, habitId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, HabitAlarmReceiver::class.java).apply {
            action = ACTION_HABIT_REMINDER
        }
        val requestCode = (HABIT_REQUEST_OFFSET + habitId).toInt()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d(TAG, "Cancelled habit alarm for habit $habitId")
        }
    }

    fun scheduleTestReminder(context: Context, delaySeconds: Long = 10L) {
        val testDueTime = System.currentTimeMillis() + (delaySeconds * 1000L)
        val testTask = Task(
            id = 999999L,
            title = "Test Reminder (${delaySeconds}s)",
            notes = "Your exact alarm reminder fired right on time!",
            dueTime = testDueTime,
            isDone = false
        )
        scheduleReminder(context, testTask)
    }

    fun cancelReminder(context: Context, taskId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, TaskAlarmReceiver::class.java).apply {
            action = ACTION_TASK_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d(TAG, "Cancelled alarm for task $taskId")
        }
    }
}
