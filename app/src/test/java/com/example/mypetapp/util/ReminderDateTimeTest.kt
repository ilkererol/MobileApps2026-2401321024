package com.example.mypetapp.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderDateTimeTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private val sofia = TimeZone.getTimeZone("Europe/Sofia")

    private fun pickerDate(
        year: Int,
        month: Int,
        day: Int,
    ): Long =
        Calendar
            .getInstance(utc)
            .apply {
                clear()
                set(year, month, day)
            }.timeInMillis

    @Test
    fun combineKeepsPickedDayAndChosenTime() {
        val picked = pickerDate(2026, Calendar.MARCH, 15)
        val millis = ReminderDateTime.combine(picked, 9, 30, utc)
        assertEquals("15.03.2026 09:30", ReminderDateTime.format(millis, utc))
    }

    @Test
    fun combineUsesLocalZoneForHourAndMinute() {
        val picked = pickerDate(2026, Calendar.JULY, 1)
        val millis = ReminderDateTime.combine(picked, 18, 45, sofia)
        assertEquals(18, ReminderDateTime.hourOf(millis, sofia))
        assertEquals(45, ReminderDateTime.minuteOf(millis, sofia))
    }

    @Test
    fun toPickerDateRoundTripsTheSameDay() {
        val picked = pickerDate(2026, Calendar.DECEMBER, 24)
        val millis = ReminderDateTime.combine(picked, 23, 59, sofia)
        assertEquals(picked, ReminderDateTime.toPickerDate(millis, sofia))
    }
}
