package com.gowth.myhub.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.gowth.myhub.data.database.AppDatabase
import com.gowth.myhub.data.model.HabitCheckIn
import com.gowth.myhub.domain.habits.HabitStreakCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HabitActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra(AlarmScheduler.EXTRA_HABIT_ID, -1L)
        if (habitId == -1L) return

        // Dismiss the notification
        try {
            NotificationManagerCompat.from(context).cancel((habitId + 2000000).toInt())
        } catch (e: Exception) {
            // Ignore
        }

        if (intent.action == AlarmScheduler.ACTION_HABIT_CHECK_IN) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getInstance(context)
                    val todayDate = HabitStreakCalculator.formatDate(System.currentTimeMillis())
                    db.habitDao().insertCheckIn(
                        HabitCheckIn(
                            habitId = habitId,
                            date = todayDate,
                            done = true
                        )
                    )
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
