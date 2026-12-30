package com.halhaplus.radar.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeUtils {

    fun startOfTodayMillis(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    fun currentDayKey(): Long {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR).toLong()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR).toLong()
        return year * 1000L + dayOfYear
    }

    fun formatTimestamp(timestampMillis: Long): String {
        val formatter = SimpleDateFormat("hh:mm a • dd/MM", Locale("ar"))
        return formatter.format(Date(timestampMillis))
    }
}
