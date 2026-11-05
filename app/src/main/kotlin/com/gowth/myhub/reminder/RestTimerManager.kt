package com.gowth.myhub.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.gowth.myhub.MainActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveRestTimer(
    val finishTimeMillis: Long,
    val totalSeconds: Int
)

object RestTimerManager {

    private const val TAG = "RestTimerManager"

    const val CHANNEL_ID = "myhub_rest_timer_channel"
    const val NOTIFICATION_ID = 55555

    const val ACTION_REST_TIMER_EXPIRED = "com.gowth.myhub.ACTION_REST_TIMER_EXPIRED"
    const val ACTION_CANCEL_REST_TIMER = "com.gowth.myhub.ACTION_CANCEL_REST_TIMER"
    const val ACTION_ADD_REST_TIME = "com.gowth.myhub.ACTION_ADD_REST_TIME"

    private val _activeTimer = MutableStateFlow<ActiveRestTimer?>(null)
    val activeTimer: StateFlow<ActiveRestTimer?> = _activeTimer.asStateFlow()

    fun startRestTimer(context: Context, seconds: Int = 90) {
        val now = System.currentTimeMillis()
        val finishTime = now + (seconds * 1000L)

        _activeTimer.value = ActiveRestTimer(finishTime, seconds)

        createNotificationChannel(context)
        scheduleExactAlarm(context, finishTime)
        postOngoingNotification(context, finishTime, seconds)
    }

    fun addTime(context: Context, additionalSeconds: Int = 30) {
        val current = _activeTimer.value ?: return
        val newFinishTime = current.finishTimeMillis + (additionalSeconds * 1000L)
        val newTotal = current.totalSeconds + additionalSeconds

        _activeTimer.value = ActiveRestTimer(newFinishTime, newTotal)

        scheduleExactAlarm(context, newFinishTime)
        postOngoingNotification(context, newFinishTime, newTotal)
    }

    fun cancelRestTimer(context: Context) {
        _activeTimer.value = null
        cancelExactAlarm(context)
        try {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        } catch (e: Exception) {
            Log.e(TAG, "Error cancelling rest notification", e)
        }
    }

    private fun scheduleExactAlarm(context: Context, finishTimeMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, RestTimerReceiver::class.java).apply {
            action = ACTION_REST_TIMER_EXPIRED
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        finishTimeMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        finishTimeMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    finishTimeMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while scheduling rest timer alarm", e)
        }
    }

    private fun cancelExactAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, RestTimerReceiver::class.java).apply {
            action = ACTION_REST_TIMER_EXPIRED
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun postOngoingNotification(context: Context, finishTimeMillis: Long, totalSeconds: Int) {
        if (!AlarmScheduler.hasNotificationPermission(context)) return

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("extra_navigate_to", "gym")
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID + 1,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Cancel / Skip Action
        val cancelIntent = Intent(context, RestTimerActionReceiver::class.java).apply {
            action = ACTION_CANCEL_REST_TIMER
        }
        val cancelPendingIntent = PendingIntent.getBroadcast(
            context,
            NOTIFICATION_ID + 2,
            cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // +30s Action
        val addIntent = Intent(context, RestTimerActionReceiver::class.java).apply {
            action = ACTION_ADD_REST_TIME
        }
        val addPendingIntent = PendingIntent.getBroadcast(
            context,
            NOTIFICATION_ID + 3,
            addIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Chronometer countdown
        val durationMillis = finishTimeMillis - System.currentTimeMillis()
        val baseChronometer = SystemClock.elapsedRealtime() + durationMillis

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Rest Timer")
            .setContentText("Resting before next set...")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setContentIntent(openAppPendingIntent)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setWhen(baseChronometer)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Skip", cancelPendingIntent)
            .addAction(android.R.drawable.ic_input_add, "+30s", addPendingIntent)

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
        } catch (e: SecurityException) {
            Log.e(TAG, "Notification permission missing", e)
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Workout Rest Timer",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Countdown and completion alarms for gym rest intervals"
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}
