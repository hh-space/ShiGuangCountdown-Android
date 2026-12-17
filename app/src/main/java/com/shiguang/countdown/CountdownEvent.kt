package com.shiguang.countdown

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class CountdownEvent(
    val id: String,
    val title: String,
    val date: String, // yyyy-MM-dd
    val emoji: String = "🎉",
    val theme: String = "indigo" // indigo, sunset, emerald, obsidian
) {
    /** 返回相对于今天 00:00 的天数差（未来为正，过去为负，今天为 0） */
    fun diffDaysFromToday(): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val targetDate = sdf.parse(date) ?: Date()
            val todayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val targetCal = Calendar.getInstance().apply {
                time = targetDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            (targetCal.timeInMillis - todayCal.timeInMillis) / 86_400_000L
        } catch (_: Exception) {
            0L
        }
    }

    fun statusLabel(): String {
        val diff = diffDaysFromToday()
        return when {
            diff == 0L -> "就是今天"
            diff > 0L -> "还有"
            else -> "已过"
        }
    }

    fun absDays(): Long = abs(diffDaysFromToday())

    fun backgroundRes(): Int = when (theme) {
        "sunset" -> R.drawable.widget_bg_sunset
        "emerald" -> R.drawable.widget_bg_emerald
        "obsidian" -> R.drawable.widget_bg_obsidian
        else -> R.drawable.widget_bg_indigo
    }
}
