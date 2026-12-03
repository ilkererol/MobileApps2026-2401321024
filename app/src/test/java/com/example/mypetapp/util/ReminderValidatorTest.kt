package com.example.mypetapp.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReminderValidatorTest {
    @Test
    fun emptyFormReportsAllErrors() {
        val errors = ReminderValidator.validate("", null, null)
        assertEquals(
            setOf(
                ReminderFormError.TITLE_EMPTY,
                ReminderFormError.PET_MISSING,
                ReminderFormError.TIME_MISSING,
            ),
            errors,
        )
    }

    @Test
    fun completeFormIsValid() {
        assertTrue(ReminderValidator.validate("Храна", 1L, 1000L).isEmpty())
    }
}
