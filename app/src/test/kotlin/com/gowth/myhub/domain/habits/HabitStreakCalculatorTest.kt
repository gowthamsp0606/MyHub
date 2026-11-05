package com.gowth.myhub.domain.habits

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HabitStreakCalculatorTest {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun getCal(year: Int, month: Int, day: Int): Calendar {
        return Calendar.getInstance().apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    private fun dateString(cal: Calendar, offsetDays: Int = 0): String {
        val c = cal.clone() as Calendar
        c.add(Calendar.DAY_OF_YEAR, offsetDays)
        return dateFormat.format(c.time)
    }

    @Test
    fun calculate_emptyCheckIns_returnsZero() {
        val ref = getCal(2026, 11, 5) // Thursday
        val result = HabitStreakCalculator.calculate(
            scheduleDays = 127, // All 7 days
            checkInDates = emptySet(),
            referenceMillis = ref.timeInMillis
        )

        assertEquals(0, result.currentStreak)
        assertEquals(0, result.bestStreak)
        assertFalse(result.isCompletedToday)
        assertTrue(result.isScheduledToday)
    }

    @Test
    fun calculate_consecutiveDays_calculatesCorrectStreak() {
        val ref = getCal(2026, 11, 5) // Thursday
        val dates = setOf(
            dateString(ref, 0),  // Thu (today)
            dateString(ref, -1), // Wed
            dateString(ref, -2), // Tue
            dateString(ref, -3), // Mon
            dateString(ref, -4)  // Sun
        )

        val result = HabitStreakCalculator.calculate(
            scheduleDays = 127,
            checkInDates = dates,
            referenceMillis = ref.timeInMillis
        )

        assertEquals(5, result.currentStreak)
        assertEquals(5, result.bestStreak)
        assertTrue(result.isCompletedToday)
    }

    @Test
    fun calculate_todayNotCompleted_streakPreservedFromYesterday() {
        val ref = getCal(2026, 11, 5) // Thursday
        val dates = setOf(
            dateString(ref, -1), // Wed
            dateString(ref, -2), // Tue
            dateString(ref, -3)  // Mon
        )

        val result = HabitStreakCalculator.calculate(
            scheduleDays = 127,
            checkInDates = dates,
            referenceMillis = ref.timeInMillis
        )

        // Streak is 3, because today is still in progress
        assertEquals(3, result.currentStreak)
        assertEquals(3, result.bestStreak)
        assertFalse(result.isCompletedToday)
    }

    @Test
    fun calculate_oneMissedDayInWeek_usesFreezeDay() {
        // Today is Friday (2026-11-06)
        // Check-ins: Today (Fri), Wed, Tue, Mon. (Missed Thursday!)
        val ref = getCal(2026, 11, 6)
        val dates = setOf(
            dateString(ref, 0),  // Fri
            // -1 (Thu) is missed!
            dateString(ref, -2), // Wed
            dateString(ref, -3), // Tue
            dateString(ref, -4)  // Mon
        )

        val result = HabitStreakCalculator.calculate(
            scheduleDays = 127,
            checkInDates = dates,
            referenceMillis = ref.timeInMillis
        )

        // Thursday used the 1 freeze day for the week. Streak is 4 completed days.
        assertEquals(4, result.currentStreak)
        assertEquals(4, result.bestStreak)
    }

    @Test
    fun calculate_twoMissedDaysInSameWeek_breaksStreak() {
        // Today is Friday (2026-11-06)
        // Check-ins: Today (Fri), Mon. (Missed Thursday AND Wednesday!)
        val ref = getCal(2026, 11, 6)
        val dates = setOf(
            dateString(ref, 0),  // Fri
            // Thu missed (1st freeze used)
            // Wed missed (breaks streak!)
            dateString(ref, -4)  // Mon
        )

        val result = HabitStreakCalculator.calculate(
            scheduleDays = 127,
            checkInDates = dates,
            referenceMillis = ref.timeInMillis
        )

        // Only today counts because Wednesday broke the streak
        assertEquals(1, result.currentStreak)
    }

    @Test
    fun calculate_weekdaysOnly_skipsWeekendsWithoutPenalty() {
        // Mon-Fri schedule: Mon=1, Tue=2, Wed=4, Thu=8, Fri=16 -> mask = 31
        val ref = getCal(2026, 11, 9) // Monday 2026-11-09
        val dates = setOf(
            dateString(ref, 0),  // Mon (today)
            // Sat & Sun were not scheduled
            dateString(ref, -3), // Prev Fri
            dateString(ref, -4), // Prev Thu
            dateString(ref, -5)  // Prev Wed
        )

        val result = HabitStreakCalculator.calculate(
            scheduleDays = 31, // Weekdays only
            checkInDates = dates,
            referenceMillis = ref.timeInMillis
        )

        assertEquals(4, result.currentStreak)
        assertEquals(4, result.bestStreak)
    }

    @Test
    fun calculate_bestStreak_findsHistoricPeak() {
        val ref = getCal(2026, 11, 15) // Sunday
        // Historic streak of 7 days in late October:
        val octRef = getCal(2026, 10, 20)
        val historicDates = (0..6).map { dateString(octRef, it) }.toSet()

        // Current streak of 2 days:
        val currentDates = setOf(
            dateString(ref, 0),
            dateString(ref, -1)
        )

        val allDates = historicDates + currentDates

        val result = HabitStreakCalculator.calculate(
            scheduleDays = 127,
            checkInDates = allDates,
            referenceMillis = ref.timeInMillis
        )

        assertEquals(2, result.currentStreak)
        assertEquals(7, result.bestStreak)
    }
}
