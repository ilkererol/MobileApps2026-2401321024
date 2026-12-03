package com.example.mypetapp.data.repository

import com.example.mypetapp.data.entity.Vaccination
import com.example.mypetapp.util.InstantTaskExecutorExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(InstantTaskExecutorExtension::class)
class VaccinationRepositoryTest {
    private val dao = FakeVaccinationDao()
    private val repository = VaccinationRepository(dao)

    private fun vaccination(
        petId: Long,
        name: String,
        date: Long,
    ) = Vaccination(petId = petId, vaccineName = name, vaccinationDate = date)

    @Test
    fun getForPetReturnsOnlyThatPetsVaccinationsNewestFirst() =
        runTest {
            dao.insert(vaccination(1, "Old", 1L))
            dao.insert(vaccination(1, "New", 5L))
            dao.insert(vaccination(2, "Other", 3L))

            val result = repository.getForPet(1L).value
            assertEquals(listOf("New", "Old"), result?.map { it.vaccineName })
        }

    @Test
    fun getForPetReturnsEmptyListWhenNoVaccinations() {
        assertTrue(
            repository
                .getForPet(1L)
                .value
                .orEmpty()
                .isEmpty(),
        )
    }
}
