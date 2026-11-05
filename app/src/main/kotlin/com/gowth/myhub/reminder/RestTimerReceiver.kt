package com.gowth.myhub.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class RestTimerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == RestTimerManager.ACTION_REST_TIMER_EXPIRED) {
            // Vibrate device: 2 pulses
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    val vibrator = vibratorManager?.defaultVibrator
                    val effect = VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 500), -1)
                    vibrator?.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    val effect = VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 500), -1)
                    vibrator?.vibrate(effect)
                }
            } catch (e: Exception) {
                // Ignore vibration failure
            }

            // Update notification to alert user that rest is over
            val builder = NotificationCompat.Builder(context, RestTimerManager.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Rest Finished! \uD83D\uDCAA")
                .setContentText("Time for your next set. Let's get it done!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)

            if (AlarmScheduler.hasNotificationPermission(context)) {
                try {
                    NotificationManagerCompat.from(context).notify(RestTimerManager.NOTIFICATION_ID, builder.build())
                } catch (e: Exception) {
                    // Ignore
                }
            }

            // Clear in-memory timer
            RestTimerManager.cancelRestTimer(context)
        }
    }
}
