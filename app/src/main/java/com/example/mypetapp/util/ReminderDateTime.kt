package com.example.mypetapp.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object ReminderDateTime {
    private const val PATTERN = "dd.MM.yyyy HH:mm"
    private val utcZone: TimeZone = TimeZone.getTimeZone("UTC")

    // Календарът на Material връща полунощ по UTC за избраната дата.
    fun combine(
        pickerDateMillis: Long,
        hour: Int,
        minute: Int,
        zone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val picked = Calendar.getInstance(utcZone).apply { timeInMillis = pickerDateMillis }
        return Calendar
            .getInstance(zone)
            .apply {
                clear()
                set(
                    picked.get(Calendar.YEAR),
                    picked.get(Calendar.MONTH),
                    picked.get(Calendar.DAY_OF_MONTH),
                    hour,
                    minute,
                )
            }.timeInMillis
    }

    fun toPickerDate(
        millis: Long,
        zone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val local = Calendar.getInstance(zone).apply { timeInMillis = millis }
        return Calendar
            .getInstance(utcZone)
            .apply {
                clear()
                set(
                    local.get(Calendar.YEAR),
                    local.get(Calendar.MONTH),
                    local.get(Calendar.DAY_OF_MONTH),
                )
            }.timeInMillis
    }

    fun hourOf(
        millis: Long,
        zone: TimeZone = TimeZone.getDefault(),
    ): Int = Calendar.getInstance(zone).apply { timeInMillis = millis }.get(Calendar.HOUR_OF_DAY)

    fun minuteOf(
        millis: Long,
        zone: TimeZone = TimeZone.getDefault(),
    ): Int = Calendar.getInstance(zone).apply { timeInMillis = millis }.get(Calendar.MINUTE)

    fun format(
        millis: Long,
        zone: TimeZone = TimeZone.getDefault(),
    ): String {
        val formatter = SimpleDateFormat(PATTERN, Locale.getDefault())
        formatter.timeZone = zone
        return formatter.format(Date(millis))
    }
}
