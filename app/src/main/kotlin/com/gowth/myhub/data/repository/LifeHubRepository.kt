package com.gowth.myhub.data.repository

import com.gowth.myhub.data.database.LifeHubDao
import com.gowth.myhub.data.model.AppLimit
import com.gowth.myhub.data.model.Checklist
import com.gowth.myhub.data.model.Countdown
import com.gowth.myhub.data.model.Expense
import com.gowth.myhub.data.model.FocusSession
import com.gowth.myhub.data.model.JournalEntry
import com.gowth.myhub.data.model.MoodLog
import com.gowth.myhub.data.model.TimetableBlock
import com.gowth.myhub.data.model.WaterLog
import kotlinx.coroutines.flow.Flow

interface LifeHubRepository {
    // Water
    fun getTodayWaterLogs(date: String): Flow<List<WaterLog>>
    fun getAllWaterLogs(): Flow<List<WaterLog>>
    suspend fun addWater(amountMl: Int, date: String): Long
    suspend fun removeLatestWater(date: String)

    // Mood
    fun getAllMoodLogs(): Flow<List<MoodLog>>
    fun getTodayMood(date: String): Flow<MoodLog?>
    suspend fun recordMood(rating: Int, note: String, date: String): Long

    // Journal
    fun getAllJournalEntries(): Flow<List<JournalEntry>>
    fun searchJournal(query: String): Flow<List<JournalEntry>>
    suspend fun saveJournalEntry(entry: JournalEntry): Long
    suspend fun deleteJournalEntry(entry: JournalEntry)

    // Expenses
    fun getAllExpenses(): Flow<List<Expense>>
    fun getExpensesForMonth(monthPrefix: String): Flow<List<Expense>>
    suspend fun addExpense(amount: Double, category: String, note: String, date: String): Long
    suspend fun deleteExpense(expense: Expense)

    // Countdowns
    fun getAllCountdowns(): Flow<List<Countdown>>
    suspend fun addCountdown(title: String, targetDate: String, category: String): Long
    suspend fun deleteCountdown(countdown: Countdown)

    // Timetable
    fun getAllTimetableBlocks(): Flow<List<TimetableBlock>>
    fun getBlocksForDay(dayOfWeek: Int): Flow<List<TimetableBlock>>
    suspend fun addTimetableBlock(block: TimetableBlock): Long
    suspend fun deleteTimetableBlock(block: TimetableBlock)

    // Checklists
    fun getAllChecklists(): Flow<List<Checklist>>
    suspend fun saveChecklist(checklist: Checklist): Long
    suspend fun deleteChecklist(checklist: Checklist)

    // Focus
    fun getAllFocusSessions(): Flow<List<FocusSession>>
    suspend fun recordFocusSession(durationMinutes: Int, tag: String): Long

    // App limits
    fun getAllAppLimits(): Flow<List<AppLimit>>
    suspend fun saveAppLimit(limit: AppLimit)
    suspend fun deleteAppLimit(packageName: String)
}

class DefaultLifeHubRepository(
    private val dao: LifeHubDao
) : LifeHubRepository {

    override fun getTodayWaterLogs(date: String): Flow<List<WaterLog>> = dao.getTodayWaterLogs(date)
    override fun getAllWaterLogs(): Flow<List<WaterLog>> = dao.getAllWaterLogs()
    override suspend fun addWater(amountMl: Int, date: String): Long =
        dao.insertWaterLog(WaterLog(amountMl = amountMl, date = date))

    override suspend fun removeLatestWater(date: String) = dao.removeLatestWaterEntry(date)

    override fun getAllMoodLogs(): Flow<List<MoodLog>> = dao.getAllMoodLogs()
    override fun getTodayMood(date: String): Flow<MoodLog?> = dao.getTodayMood(date)
    override suspend fun recordMood(rating: Int, note: String, date: String): Long =
        dao.insertMoodLog(MoodLog(rating = rating, note = note, date = date))

    override fun getAllJournalEntries(): Flow<List<JournalEntry>> = dao.getAllJournalEntries()
    override fun searchJournal(query: String): Flow<List<JournalEntry>> = dao.searchJournalEntries(query)
    override suspend fun saveJournalEntry(entry: JournalEntry): Long {
        return if (entry.id == 0L) {
            dao.insertJournalEntry(entry)
        } else {
            dao.updateJournalEntry(entry)
            entry.id
        }
    }
    override suspend fun deleteJournalEntry(entry: JournalEntry) = dao.deleteJournalEntry(entry)

    override fun getAllExpenses(): Flow<List<Expense>> = dao.getAllExpenses()
    override fun getExpensesForMonth(monthPrefix: String): Flow<List<Expense>> = dao.getExpensesByMonth(monthPrefix)
    override suspend fun addExpense(amount: Double, category: String, note: String, date: String): Long =
        dao.insertExpense(Expense(amount = amount, category = category, note = note, date = date))
    override suspend fun deleteExpense(expense: Expense) = dao.deleteExpense(expense)

    override fun getAllCountdowns(): Flow<List<Countdown>> = dao.getAllCountdowns()
    override suspend fun addCountdown(title: String, targetDate: String, category: String): Long =
        dao.insertCountdown(Countdown(title = title, targetDate = targetDate, category = category))
    override suspend fun deleteCountdown(countdown: Countdown) = dao.deleteCountdown(countdown)

    override fun getAllTimetableBlocks(): Flow<List<TimetableBlock>> = dao.getAllTimetableBlocks()
    override fun getBlocksForDay(dayOfWeek: Int): Flow<List<TimetableBlock>> = dao.getBlocksForDay(dayOfWeek)
    override suspend fun addTimetableBlock(block: TimetableBlock): Long = dao.insertTimetableBlock(block)
    override suspend fun deleteTimetableBlock(block: TimetableBlock) = dao.deleteTimetableBlock(block)

    override fun getAllChecklists(): Flow<List<Checklist>> = dao.getAllChecklists()
    override suspend fun saveChecklist(checklist: Checklist): Long {
        return if (checklist.id == 0L) {
            dao.insertChecklist(checklist)
        } else {
            dao.updateChecklist(checklist)
            checklist.id
        }
    }
    override suspend fun deleteChecklist(checklist: Checklist) = dao.deleteChecklist(checklist)

    override fun getAllFocusSessions(): Flow<List<FocusSession>> = dao.getAllFocusSessions()
    override suspend fun recordFocusSession(durationMinutes: Int, tag: String): Long =
        dao.insertFocusSession(FocusSession(durationMinutes = durationMinutes, tag = tag))

    override fun getAllAppLimits(): Flow<List<AppLimit>> = dao.getAllAppLimits()
    override suspend fun saveAppLimit(limit: AppLimit) = dao.upsertAppLimit(limit)
    override suspend fun deleteAppLimit(packageName: String) = dao.deleteAppLimit(packageName)
}
