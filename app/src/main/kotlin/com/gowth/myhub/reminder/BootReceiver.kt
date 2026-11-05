package com.gowth.myhub.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.gowth.myhub.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            Log.d(TAG, "Device rebooted or package replaced ($action). Rescheduling pending task and habit reminders...")

            val pendingResult = goAsync()

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getInstance(context)

                    // 1. Tasks
                    val pendingTasks = db.taskDao().getPendingTasksWithDueTime(System.currentTimeMillis())
                    Log.d(TAG, "Found ${pendingTasks.size} pending tasks to reschedule.")
                    for (task in pendingTasks) {
                        AlarmScheduler.scheduleReminder(context, task)
                    }

                    // 2. Habits
                    val habitsWithReminders = db.habitDao().getHabitsWithRemindersSync()
                    Log.d(TAG, "Found ${habitsWithReminders.size} habit reminders to reschedule.")
                    for (habit in habitsWithReminders) {
                        AlarmScheduler.scheduleHabitReminder(context, habit)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error rescheduling reminders on reboot", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        private const val TAG = "BootReceiver"
    }
}
