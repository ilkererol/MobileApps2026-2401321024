package com.example.mypetapp.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateFormatter {
    private const val PATTERN = "dd.MM.yyyy"

    // Date picker-ът на Material връща полунощ по UTC, затова форматираме в UTC.
    fun format(millis: Long): String {
        val formatter = SimpleDateFormat(PATTERN, Locale.getDefault())
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(Date(millis))
    }
}
