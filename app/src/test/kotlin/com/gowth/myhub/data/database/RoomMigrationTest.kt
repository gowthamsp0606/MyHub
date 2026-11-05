package com.gowth.myhub.data.database

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoomMigrationTest {

    @Test
    fun testMigrationFrom1To5PreservesTasks() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "test_migration_1_5.db"
        context.deleteDatabase(dbName)

        val dbHelper = object : android.database.sqlite.SQLiteOpenHelper(context, dbName, null, 1) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tasks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `dueTime` INTEGER,
                        `isDone` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }

            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
        }

        val v1Db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("title", "Existing Task from v1")
            put("notes", "Task notes to preserve")
            put("dueTime", 123456789L)
            put("isDone", 0)
            put("createdAt", 100000000L)
        }
        val insertedId = v1Db.insert("tasks", null, cv)
        assertTrue("Task should be inserted in v1", insertedId > 0)
        v1Db.close()

        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5
            )
            .build()

        val task = roomDb.taskDao().getTaskById(insertedId)
        assertNotNull("Task must survive migration from v1 to v5", task)
        assertEquals("Existing Task from v1", task?.title)
        assertEquals("Task notes to preserve", task?.notes)
        assertEquals(123456789L, task?.dueTime)
        assertEquals(false, task?.isDone)
        assertEquals(1, task?.priority) // default priority
        assertEquals("General", task?.category) // default category

        roomDb.close()
    }

    @Test
    fun testMigrationFrom4To5PreservesGymAndAddsNewTables() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "test_migration_4_5.db"
        context.deleteDatabase(dbName)

        // Set up version 4 database
        val dbHelper = object : android.database.sqlite.SQLiteOpenHelper(context, dbName, null, 4) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tasks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `dueTime` INTEGER,
                        `isDone` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `body` TEXT NOT NULL,
                        `colorTag` INTEGER NOT NULL,
                        `isPinned` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habits` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `icon` TEXT NOT NULL,
                        `color` INTEGER NOT NULL,
                        `scheduleDays` INTEGER NOT NULL,
                        `reminderHour` INTEGER,
                        `reminderMinute` INTEGER,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habit_check_ins` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `habitId` INTEGER NOT NULL,
                        `date` TEXT NOT NULL,
                        `done` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exercises` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `muscleGroup` TEXT NOT NULL,
                        `equipment` TEXT NOT NULL,
                        `isCustom` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `routines` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `routine_exercises` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `routineId` INTEGER NOT NULL,
                        `exerciseId` INTEGER NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `targetSets` INTEGER NOT NULL,
                        `targetReps` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workouts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `routineId` INTEGER,
                        `title` TEXT NOT NULL,
                        `startTime` INTEGER NOT NULL,
                        `endTime` INTEGER,
                        `notes` TEXT NOT NULL,
                        `durationSeconds` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workout_sets` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `workoutId` INTEGER NOT NULL,
                        `exerciseId` INTEGER NOT NULL,
                        `setNumber` INTEGER NOT NULL,
                        `weightKg` REAL NOT NULL,
                        `reps` INTEGER NOT NULL,
                        `isWarmup` INTEGER NOT NULL,
                        `rpe` REAL,
                        `isCompleted` INTEGER NOT NULL,
                        `supersetId` TEXT,
                        `completedAt` INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `body_metrics` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `date` TEXT NOT NULL,
                        `weightKg` REAL NOT NULL,
                        `bodyFatPercent` REAL,
                        `notes` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }

            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
        }

        val v4Db = dbHelper.writableDatabase
        val taskCv = ContentValues().apply {
            put("title", "Task before v5")
            put("notes", "Notes")
            put("dueTime", 12345L)
            put("isDone", 1)
            put("createdAt", 54321L)
        }
        val tId = v4Db.insert("tasks", null, taskCv)
        assertTrue(tId > 0)
        v4Db.close()

        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_4_5)
            .build()

        val task = roomDb.taskDao().getTaskById(tId)
        assertNotNull(task)
        assertEquals("Task before v5", task?.title)
        assertEquals(true, task?.isDone)
        assertEquals(1, task?.priority)
        assertEquals("General", task?.category)

        // Verify new tables are queryable
        val waterCount = roomDb.openHelper.writableDatabase.query("SELECT COUNT(*) FROM water_logs")
        waterCount.moveToFirst()
        assertEquals(0, waterCount.getInt(0))
        waterCount.close()

        val expenseCount = roomDb.openHelper.writableDatabase.query("SELECT COUNT(*) FROM expenses")
        expenseCount.moveToFirst()
        assertEquals(0, expenseCount.getInt(0))
        expenseCount.close()

        val countdownCount = roomDb.openHelper.writableDatabase.query("SELECT COUNT(*) FROM countdowns")
        countdownCount.moveToFirst()
        assertEquals(0, countdownCount.getInt(0))
        countdownCount.close()

        roomDb.close()
    }
}
