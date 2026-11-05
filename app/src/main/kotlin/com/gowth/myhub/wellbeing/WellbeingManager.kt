package com.gowth.myhub.wellbeing

import android.app.AppOpsManager
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Process
import android.provider.Settings
import java.util.Calendar

data class AppUsageItem(
    val packageName: String,
    val appName: String,
    val timeSpentMs: Long,
    val icon: Drawable? = null
)

data class DailyScreenTime(
    val dayName: String,
    val totalMs: Long
)

data class WellbeingSummary(
    val totalScreenTimeTodayMs: Long,
    val topApps: List<AppUsageItem>,
    val past7Days: List<DailyScreenTime>
)

object WellbeingManager {

    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openUsageAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun getWellbeingSummary(context: Context): WellbeingSummary {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return WellbeingSummary(0L, emptyList(), emptyList())

        val pm = context.packageManager
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = cal.timeInMillis
        val now = System.currentTimeMillis()

        // Today's stats
        val todayStats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startOfDay,
            now
        ) ?: emptyList()

        var totalMs = 0L
        val appList = mutableListOf<AppUsageItem>()

        todayStats.forEach { stat ->
            val time = stat.totalTimeInForeground
            if (time > 60_000L && stat.packageName != context.packageName) {
                totalMs += time
                val appName = try {
                    val appInfo = pm.getApplicationInfo(stat.packageName, 0)
                    pm.getApplicationLabel(appInfo).toString()
                } catch (_: PackageManager.NameNotFoundException) {
                    stat.packageName.substringAfterLast('.')
                }
                val icon = try {
                    pm.getApplicationIcon(stat.packageName)
                } catch (_: Exception) {
                    null
                }
                appList.add(AppUsageItem(stat.packageName, appName, time, icon))
            }
        }

        val sortedApps = appList.sortedByDescending { it.timeSpentMs }.take(10)

        // 7-day stats
        val past7Days = mutableListOf<DailyScreenTime>()
        val dayNames = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        for (i in 6 downTo 0) {
            val dayCal = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, -i)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val dayStart = dayCal.timeInMillis
            val dayEnd = dayStart + 24 * 3600 * 1000L
            val dayStats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                dayStart,
                dayEnd
            ) ?: emptyList()

            var dayTotal = 0L
            dayStats.forEach {
                if (it.packageName != context.packageName) {
                    dayTotal += it.totalTimeInForeground
                }
            }
            val dayName = dayNames[dayCal.get(Calendar.DAY_OF_WEEK) - 1]
            past7Days.add(DailyScreenTime(dayName, dayTotal))
        }

        return WellbeingSummary(totalMs, sortedApps, past7Days)
    }
}
