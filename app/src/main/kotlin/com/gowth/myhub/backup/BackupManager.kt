package com.gowth.myhub.backup

import android.content.Context
import android.net.Uri
import com.gowth.myhub.data.database.AppDatabase
import com.gowth.myhub.data.model.AppLimit
import com.gowth.myhub.data.model.Checklist
import com.gowth.myhub.data.model.Countdown
import com.gowth.myhub.data.model.Expense
import com.gowth.myhub.data.model.FocusSession
import com.gowth.myhub.data.model.Habit
import com.gowth.myhub.data.model.HabitCheckIn
import com.gowth.myhub.data.model.JournalEntry
import com.gowth.myhub.data.model.MoodLog
import com.gowth.myhub.data.model.Note
import com.gowth.myhub.data.model.Task
import com.gowth.myhub.data.model.TimetableBlock
import com.gowth.myhub.data.model.WaterLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

object BackupManager {

    suspend fun exportDataToJson(context: Context, destinationUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val db = AppDatabase.getInstance(context)

            val root = JSONObject().apply {
                put("app", "MyHub")
                put("schemaVersion", 5)
                put("exportedAt", System.currentTimeMillis())

                // Tasks
                val tasksArray = JSONArray()
                db.taskDao().getPendingTasksWithDueTime(0).forEach { task ->
                    tasksArray.put(JSONObject().apply {
                        put("id", task.id)
                        put("title", task.title)
                        put("notes", task.notes)
                        put("dueTime", task.dueTime ?: JSONObject.NULL)
                        put("isDone", task.isDone)
                        put("createdAt", task.createdAt)
                        put("priority", task.priority)
                        put("category", task.category)
                        put("subtasksJson", task.subtasksJson)
                        put("recurringType", task.recurringType)
                    })
                }
                put("tasks", tasksArray)

                // Notes
                val notesArray = JSONArray()
                db.noteDao().getAllNotesSync().forEach { note ->
                    notesArray.put(JSONObject().apply {
                        put("id", note.id)
                        put("title", note.title)
                        put("body", note.body)
                        put("colorTag", note.colorTag)
                        put("isPinned", note.isPinned)
                        put("createdAt", note.createdAt)
                        put("updatedAt", note.updatedAt)
                    })
                }
                put("notes", notesArray)

                // Habits
                val habitsArray = JSONArray()
                db.habitDao().getAllHabitsSync().forEach { habit ->
                    habitsArray.put(JSONObject().apply {
                        put("id", habit.id)
                        put("name", habit.name)
                        put("icon", habit.icon)
                        put("color", habit.color)
                        put("scheduleDays", habit.scheduleDays)
                        put("reminderHour", habit.reminderHour ?: JSONObject.NULL)
                        put("reminderMinute", habit.reminderMinute ?: JSONObject.NULL)
                    })
                }
                put("habits", habitsArray)

                // Water
                val waterArray = JSONArray()
                db.lifeHubDao().getAllWaterLogsSync().forEach { water ->
                    waterArray.put(JSONObject().apply {
                        put("amountMl", water.amountMl)
                        put("date", water.date)
                        put("timestamp", water.timestamp)
                    })
                }
                put("water_logs", waterArray)

                // Expenses
                val expensesArray = JSONArray()
                db.lifeHubDao().getAllExpensesSync().forEach { expense ->
                    expensesArray.put(JSONObject().apply {
                        put("amount", expense.amount)
                        put("category", expense.category)
                        put("note", expense.note)
                        put("date", expense.date)
                    })
                }
                put("expenses", expensesArray)

                // Journal
                val journalArray = JSONArray()
                db.lifeHubDao().getAllJournalEntriesSync().forEach { j ->
                    journalArray.put(JSONObject().apply {
                        put("title", j.title)
                        put("content", j.content)
                        put("date", j.date)
                        put("createdAt", j.createdAt)
                    })
                }
                put("journal_entries", journalArray)

                // Countdowns
                val countdownsArray = JSONArray()
                db.lifeHubDao().getAllCountdownsSync().forEach { c ->
                    countdownsArray.put(JSONObject().apply {
                        put("title", c.title)
                        put("targetDate", c.targetDate)
                        put("category", c.category)
                    })
                }
                put("countdowns", countdownsArray)

                // Timetable
                val timetableArray = JSONArray()
                db.lifeHubDao().getAllTimetableBlocksSync().forEach { t ->
                    timetableArray.put(JSONObject().apply {
                        put("title", t.title)
                        put("dayOfWeek", t.dayOfWeek)
                        put("startTime", t.startTime)
                        put("endTime", t.endTime)
                        put("location", t.location)
                        put("color", t.color)
                    })
                }
                put("timetable_blocks", timetableArray)

                // Checklists
                val checklistsArray = JSONArray()
                db.lifeHubDao().getAllChecklistsSync().forEach { cl ->
                    checklistsArray.put(JSONObject().apply {
                        put("title", cl.title)
                        put("itemsJson", cl.itemsJson)
                    })
                }
                put("checklists", checklistsArray)
            }

            context.contentResolver.openOutputStream(destinationUri)?.use { stream ->
                OutputStreamWriter(stream).use { writer ->
                    writer.write(root.toString(2))
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun importDataFromJson(context: Context, sourceUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val content = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).readText()
            } ?: return@withContext false

            val root = JSONObject(content)
            val db = AppDatabase.getInstance(context)

            // Import Notes
            if (root.has("notes")) {
                val notesArray = root.getJSONArray("notes")
                for (i in 0 until notesArray.length()) {
                    val obj = notesArray.getJSONObject(i)
                    db.noteDao().insertNote(
                        Note(
                            title = obj.getString("title"),
                            body = obj.getString("body"),
                            colorTag = obj.optInt("colorTag", 0),
                            isPinned = obj.optBoolean("isPinned", false)
                        )
                    )
                }
            }

            // Import Water
            if (root.has("water_logs")) {
                val arr = root.getJSONArray("water_logs")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    db.lifeHubDao().insertWaterLog(
                        WaterLog(
                            amountMl = obj.getInt("amountMl"),
                            date = obj.getString("date"),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }

            // Import Expenses
            if (root.has("expenses")) {
                val arr = root.getJSONArray("expenses")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    db.lifeHubDao().insertExpense(
                        Expense(
                            amount = obj.getDouble("amount"),
                            category = obj.getString("category"),
                            note = obj.optString("note", ""),
                            date = obj.getString("date")
                        )
                    )
                }
            }

            // Import Countdowns
            if (root.has("countdowns")) {
                val arr = root.getJSONArray("countdowns")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    db.lifeHubDao().insertCountdown(
                        Countdown(
                            title = obj.getString("title"),
                            targetDate = obj.getString("targetDate"),
                            category = obj.optString("category", "General")
                        )
                    )
                }
            }

            // Import Journal
            if (root.has("journal_entries")) {
                val arr = root.getJSONArray("journal_entries")
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    db.lifeHubDao().insertJournalEntry(
                        JournalEntry(
                            title = obj.getString("title"),
                            content = obj.getString("content"),
                            date = obj.getString("date")
                        )
                    )
                }
            }

            true
        } catch (_: Exception) {
            false
        }
    }
}
