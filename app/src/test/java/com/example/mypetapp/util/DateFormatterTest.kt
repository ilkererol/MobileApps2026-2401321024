package com.example.mypetapp.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.Calendar
import java.util.TimeZone

class DateFormatterTest {
    @Test
    fun formatsPickerDateAsDayMonthYear() {
        val utc = TimeZone.getTimeZone("UTC")
        val millis =
            Calendar
                .getInstance(utc)
                .apply {
                    clear()
                    set(2026, Calendar.MARCH, 15)
                }.timeInMillis
        assertEquals("15.03.2026", DateFormatter.format(millis))
    }
}
