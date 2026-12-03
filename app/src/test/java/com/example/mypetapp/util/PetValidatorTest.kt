package com.example.mypetapp.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PetValidatorTest {
    private val now = 1000L

    @Test
    fun blankNameIsInvalid() {
        val errors = PetValidator.validate("   ", null, now)
        assertTrue(PetFormError.NAME_EMPTY in errors)
    }

    @Test
    fun futureBirthDateIsInvalid() {
        val errors = PetValidator.validate("Rex", now + 1, now)
        assertEquals(setOf(PetFormError.BIRTH_DATE_IN_FUTURE), errors)
    }

    @Test
    fun missingBirthDateIsAllowed() {
        assertTrue(PetValidator.validate("Rex", null, now).isEmpty())
    }

    @Test
    fun validPetHasNoErrors() {
        assertTrue(PetValidator.validate("Rex", now - 1, now).isEmpty())
    }
}
