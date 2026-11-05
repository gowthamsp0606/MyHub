package com.gowth.myhub.ui.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gowth.myhub.domain.habits.HabitStreakCalculator
import java.util.Calendar

import androidx.compose.runtime.remember

@Composable
fun CalendarHeatmap(
    checkInCounts: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    // Generate past 28 days (4 weeks) leading up to today
    val todayMillis = System.currentTimeMillis()
    val todayStr = remember { HabitStreakCalculator.formatDate(todayMillis) }

    val days = remember(checkInCounts, todayStr) {
        (27 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = todayMillis
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val dateStr = HabitStreakCalculator.formatDate(cal.timeInMillis)
            val dayNum = cal.get(Calendar.DAY_OF_MONTH)
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            val count = checkInCounts[dateStr] ?: 0
            HeatmapDay(
                dateStr = dateStr,
                dayNum = dayNum,
                dayOfWeek = dayOfWeek,
                count = count,
                isToday = (dateStr == todayStr)
            )
        }
    }

    // Group into 4 weeks (7 days each)
    val weeks = days.chunked(7)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Last 4 Weeks Activity",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Legend
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Less",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                HeatmapCell(count = 0, isToday = false, size = 10)
                HeatmapCell(count = 1, isToday = false, size = 10)
                HeatmapCell(count = 2, isToday = false, size = 10)
                HeatmapCell(count = 3, isToday = false, size = 10)
                Text(
                    text = "More",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Grid of 4 weeks
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    week.forEach { day ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HeatmapCell(
                                count = day.count,
                                isToday = day.isToday,
                                size = 26
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${day.dayNum}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (day.isToday) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                },
                                fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class HeatmapDay(
    val dateStr: String,
    val dayNum: Int,
    val dayOfWeek: Int,
    val count: Int,
    val isToday: Boolean
)

@Composable
private fun HeatmapCell(
    count: Int,
    isToday: Boolean,
    size: Int
) {
    val primary = MaterialTheme.colorScheme.primary
    val cellColor = when {
        count >= 3 -> primary
        count == 2 -> primary.copy(alpha = 0.65f)
        count == 1 -> primary.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(cellColor),
        contentAlignment = Alignment.Center
    ) {
        if (isToday) {
            Box(
                modifier = Modifier
                    .size((size - 4).coerceAtLeast(4).dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.35f))
            )
        }
    }
}
