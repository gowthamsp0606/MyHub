package com.example.myhub.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.example.myhub.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(AlarmScheduler.EXTRA_TASK_ID, -1L)
        if (taskId == -1L) return

        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancel(taskId.toInt())

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context)
                val taskDao = db.taskDao()

                when (intent.action) {
                    AlarmScheduler.ACTION_DONE -> {
                        AlarmScheduler.cancelReminder(context, taskId)
                        taskDao.setTaskDone(taskId, true)
                    }

                    AlarmScheduler.ACTION_SNOOZE -> {
                        val snoozeMillis = 10 * 60 * 1000L // 10 minutes
                        val newDueTime = System.currentTimeMillis() + snoozeMillis

                        taskDao.updateDueTime(taskId, newDueTime)
                        val updatedTask = taskDao.getTaskById(taskId)
                        if (updatedTask != null) {
                            AlarmScheduler.scheduleReminder(context, updatedTask)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
