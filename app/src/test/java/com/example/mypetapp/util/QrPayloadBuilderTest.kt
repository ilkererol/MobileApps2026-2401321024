package com.example.mypetapp.util

import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.entity.Vaccination
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class QrPayloadBuilderTest {
    @Test
    fun startsWithHeaderAndName() {
        val payload = QrPayloadBuilder.build(Pet(name = "Рекс", species = "Куче"))
        val lines = payload.lines()
        assertEquals(QrPayloadBuilder.HEADER, lines[0])
        assertEquals("Име: Рекс", lines[1])
    }

    @Test
    fun skipsBlankFields() {
        val payload = QrPayloadBuilder.build(Pet(name = "Рекс", species = "Куче"))
        assertFalse(payload.contains("Порода"))
        assertFalse(payload.contains("Чип"))
    }

    @Test
    fun keepsOnlyThreeLatestVaccinations() {
        val vaccinations =
            (1..4).map {
                Vaccination(petId = 1, vaccineName = "Vaccine$it", vaccinationDate = it.toLong())
            }
        val payload = QrPayloadBuilder.build(Pet(name = "Рекс", species = "Куче"), vaccinations)
        assertTrue(payload.contains("Vaccine4"))
        assertTrue(payload.contains("Vaccine2"))
        assertFalse(payload.contains("Vaccine1"))
    }
}
