package com.gowth.myhub.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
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

@Dao
interface LifeHubDao {

    // --- Water Logs ---
    @Query("SELECT * FROM water_logs WHERE date = :date ORDER BY timestamp DESC")
    fun getTodayWaterLogs(date: String): Flow<List<WaterLog>>

    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC")
    fun getAllWaterLogs(): Flow<List<WaterLog>>

    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC")
    suspend fun getAllWaterLogsSync(): List<WaterLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLog): Long

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteWaterLog(id: Long)

    @Query("DELETE FROM water_logs WHERE id = (SELECT id FROM water_logs WHERE date = :date ORDER BY timestamp DESC LIMIT 1)")
    suspend fun removeLatestWaterEntry(date: String)

    // --- Mood Logs ---
    @Query("SELECT * FROM mood_logs ORDER BY timestamp DESC")
    fun getAllMoodLogs(): Flow<List<MoodLog>>

    @Query("SELECT * FROM mood_logs WHERE date = :date ORDER BY timestamp DESC LIMIT 1")
    fun getTodayMood(date: String): Flow<MoodLog?>

    @Query("SELECT * FROM mood_logs ORDER BY timestamp DESC")
    suspend fun getAllMoodLogsSync(): List<MoodLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodLog(log: MoodLog): Long

    // --- Journal Entries ---
    @Query("SELECT * FROM journal_entries ORDER BY date DESC, createdAt DESC")
    fun getAllJournalEntries(): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchJournalEntries(query: String): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries ORDER BY date DESC")
    suspend fun getAllJournalEntriesSync(): List<JournalEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntry): Long

    @Update
    suspend fun updateJournalEntry(entry: JournalEntry)

    @Delete
    suspend fun deleteJournalEntry(entry: JournalEntry)

    // --- Expenses ---
    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE date LIKE :monthPrefix || '%' ORDER BY date DESC, createdAt DESC")
    fun getExpensesByMonth(monthPrefix: String): Flow<List<Expense>>

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    suspend fun getAllExpensesSync(): List<Expense>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Delete
    suspend fun deleteExpense(expense: Expense)

    // --- Countdowns ---
    @Query("SELECT * FROM countdowns ORDER BY targetDate ASC")
    fun getAllCountdowns(): Flow<List<Countdown>>

    @Query("SELECT * FROM countdowns ORDER BY targetDate ASC")
    suspend fun getAllCountdownsSync(): List<Countdown>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountdown(countdown: Countdown): Long

    @Delete
    suspend fun deleteCountdown(countdown: Countdown)

    // --- Timetable ---
    @Query("SELECT * FROM timetable_blocks ORDER BY dayOfWeek ASC, startTime ASC")
    fun getAllTimetableBlocks(): Flow<List<TimetableBlock>>

    @Query("SELECT * FROM timetable_blocks WHERE dayOfWeek = :dayOfWeek ORDER BY startTime ASC")
    fun getBlocksForDay(dayOfWeek: Int): Flow<List<TimetableBlock>>

    @Query("SELECT * FROM timetable_blocks ORDER BY dayOfWeek ASC, startTime ASC")
    suspend fun getAllTimetableBlocksSync(): List<TimetableBlock>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableBlock(block: TimetableBlock): Long

    @Delete
    suspend fun deleteTimetableBlock(block: TimetableBlock)

    // --- Checklists ---
    @Query("SELECT * FROM checklists ORDER BY createdAt DESC")
    fun getAllChecklists(): Flow<List<Checklist>>

    @Query("SELECT * FROM checklists ORDER BY createdAt DESC")
    suspend fun getAllChecklistsSync(): List<Checklist>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklist(checklist: Checklist): Long

    @Update
    suspend fun updateChecklist(checklist: Checklist)

    @Delete
    suspend fun deleteChecklist(checklist: Checklist)

    // --- Focus Sessions ---
    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC")
    fun getAllFocusSessions(): Flow<List<FocusSession>>

    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC")
    suspend fun getAllFocusSessionsSync(): List<FocusSession>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSession): Long

    // --- App Limits ---
    @Query("SELECT * FROM app_limits")
    fun getAllAppLimits(): Flow<List<AppLimit>>

    @Query("SELECT * FROM app_limits")
    suspend fun getAllAppLimitsSync(): List<AppLimit>

    @Upsert
    suspend fun upsertAppLimit(limit: AppLimit)

    @Query("DELETE FROM app_limits WHERE packageName = :packageName")
    suspend fun deleteAppLimit(packageName: String)
}
