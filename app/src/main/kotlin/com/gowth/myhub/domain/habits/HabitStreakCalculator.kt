package com.gowth.myhub.domain.habits

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class StreakResult(
    val currentStreak: Int,
    val bestStreak: Int,
    val isCompletedToday: Boolean,
    val isScheduledToday: Boolean
)

object HabitStreakCalculator {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun formatDate(millis: Long): String {
        return dateFormat.format(Date(millis))
    }

    fun isScheduled(calendarDayOfWeek: Int, scheduleDays: Int): Boolean {
        val bit = when (calendarDayOfWeek) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 8
            Calendar.FRIDAY -> 16
            Calendar.SATURDAY -> 32
            Calendar.SUNDAY -> 64
            else -> 0
        }
        return (scheduleDays and bit) != 0
    }

    fun calculate(
        scheduleDays: Int,
        checkInDates: Set<String>,
        referenceMillis: Long = System.currentTimeMillis()
    ): StreakResult {
        val todayCal = Calendar.getInstance().apply {
            timeInMillis = referenceMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val todayStr = dateFormat.format(todayCal.time)
        val isCompletedToday = checkInDates.contains(todayStr)
        val isScheduledToday = isScheduled(todayCal.get(Calendar.DAY_OF_WEEK), scheduleDays)

        // Calculate Current Streak
        var currentStreak = 0
        val usedFreezeWeeks = mutableSetOf<String>()

        val cursor = todayCal.clone() as Calendar

        // If today is completed, count it
        if (isCompletedToday) {
            currentStreak++
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        } else {
            // Today not completed yet - streak is evaluated from yesterday
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Walk backwards up to 365 days
        for (i in 0..365) {
            val dateStr = dateFormat.format(cursor.time)
            val dayOfWeek = cursor.get(Calendar.DAY_OF_WEEK)
            val weekKey = "${cursor.get(Calendar.YEAR)}_${cursor.get(Calendar.WEEK_OF_YEAR)}"

            if (isScheduled(dayOfWeek, scheduleDays)) {
                if (checkInDates.contains(dateStr)) {
                    currentStreak++
                } else if (!usedFreezeWeeks.contains(weekKey)) {
                    // Use weekly freeze day
                    usedFreezeWeeks.add(weekKey)
                } else {
                    // Streak broken
                    break
                }
            }
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Calculate Best Streak across all check-ins
        var bestStreak = currentStreak
        var runningStreak = 0
        val bestFreezeWeeks = mutableSetOf<String>()

        if (checkInDates.isNotEmpty()) {
            val sortedDates = checkInDates.sorted()
            val earliestDate = dateFormat.parse(sortedDates.first())
            if (earliestDate != null) {
                val fwdCursor = Calendar.getInstance().apply {
                    time = earliestDate
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                val endCal = if (isCompletedToday) todayCal else {
                    (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
                }

                while (!fwdCursor.after(endCal)) {
                    val dateStr = dateFormat.format(fwdCursor.time)
                    val dayOfWeek = fwdCursor.get(Calendar.DAY_OF_WEEK)
                    val weekKey = "${fwdCursor.get(Calendar.YEAR)}_${fwdCursor.get(Calendar.WEEK_OF_YEAR)}"

                    if (isScheduled(dayOfWeek, scheduleDays)) {
                        if (checkInDates.contains(dateStr)) {
                            runningStreak++
                            if (runningStreak > bestStreak) {
                                bestStreak = runningStreak
                            }
                        } else if (!bestFreezeWeeks.contains(weekKey)) {
                            bestFreezeWeeks.add(weekKey)
                        } else {
                            runningStreak = 0
                        }
                    }
                    fwdCursor.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        }

        return StreakResult(
            currentStreak = currentStreak,
            bestStreak = maxOf(currentStreak, bestStreak),
            isCompletedToday = isCompletedToday,
            isScheduledToday = isScheduledToday
        )
    }
}
