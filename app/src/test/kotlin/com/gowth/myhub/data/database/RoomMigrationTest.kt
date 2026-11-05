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
    fun testMigrationFrom1To4PreservesTasks() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "test_migration_1_4.db"
        context.deleteDatabase(dbName)

        // 1. Create v1 database manually with v1 schema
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

        // 2. Open with Room at version 4, running migrations 1->2, 2->3, 3->4
        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4
            )
            .build()

        // Access taskDao and verify data survived
        val task = roomDb.taskDao().getTaskById(insertedId)
        assertNotNull("Task must survive migration from v1 to v4", task)
        assertEquals("Existing Task from v1", task?.title)
        assertEquals("Task notes to preserve", task?.notes)
        assertEquals(123456789L, task?.dueTime)
        assertEquals(false, task?.isDone)

        // Verify other tables exist and are queryable
        val noteCursor = roomDb.openHelper.writableDatabase.query("SELECT COUNT(*) FROM notes")
        noteCursor.moveToFirst()
        assertEquals(0, noteCursor.getInt(0))
        noteCursor.close()

        val habitCursor = roomDb.openHelper.writableDatabase.query("SELECT COUNT(*) FROM habits")
        habitCursor.moveToFirst()
        assertEquals(0, habitCursor.getInt(0))
        habitCursor.close()

        val exerciseCursor = roomDb.openHelper.writableDatabase.query("SELECT COUNT(*) FROM exercises")
        exerciseCursor.moveToFirst()
        assertEquals(0, exerciseCursor.getInt(0))
        exerciseCursor.close()

        roomDb.close()
    }

    @Test
    fun testMigrationFrom2To4PreservesNotes() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "test_migration_2_4.db"
        context.deleteDatabase(dbName)

        val dbHelper = object : android.database.sqlite.SQLiteOpenHelper(context, dbName, null, 2) {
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
            }

            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
        }

        val v2Db = dbHelper.writableDatabase
        val noteCv = ContentValues().apply {
            put("title", "Existing Note from v2")
            put("body", "Note body")
            put("colorTag", 1)
            put("isPinned", 1)
            put("createdAt", 1000L)
            put("updatedAt", 2000L)
        }
        val noteId = v2Db.insert("notes", null, noteCv)
        assertTrue(noteId > 0)
        v2Db.close()

        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4
            )
            .build()

        val note = roomDb.noteDao().getNoteById(noteId)
        assertNotNull(note)
        assertEquals("Existing Note from v2", note?.title)
        assertEquals("Note body", note?.body)
        assertEquals(true, note?.isPinned)

        roomDb.close()
    }

    @Test
    fun testMigrationFrom3To4PreservesHabits() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "test_migration_3_4.db"
        context.deleteDatabase(dbName)

        val dbHelper = object : android.database.sqlite.SQLiteOpenHelper(context, dbName, null, 3) {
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
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_habit_check_ins_habitId_date`
                    ON `habit_check_ins` (`habitId`, `date`)
                    """.trimIndent()
                )
            }

            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
        }

        val v3Db = dbHelper.writableDatabase
        val habitCv = ContentValues().apply {
            put("name", "Daily Reading")
            put("icon", "book")
            put("color", 2)
            put("scheduleDays", 127)
            put("reminderHour", 21)
            put("reminderMinute", 30)
            put("createdAt", 5000L)
        }
        val habitId = v3Db.insert("habits", null, habitCv)
        assertTrue(habitId > 0)
        v3Db.close()

        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4
            )
            .build()

        val habit = roomDb.habitDao().getHabitByIdSync(habitId)
        assertNotNull(habit)
        assertEquals("Daily Reading", habit?.name)
        assertEquals(21, habit?.reminderHour)
        assertEquals(30, habit?.reminderMinute)

        roomDb.close()
    }
}
