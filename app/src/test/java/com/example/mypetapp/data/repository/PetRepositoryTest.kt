package com.example.mypetapp.data.repository

import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.ui.pets.FakePetDao
import com.example.mypetapp.util.InstantTaskExecutorExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(InstantTaskExecutorExtension::class)
class PetRepositoryTest {
    private val dao = FakePetDao()
    private val repository = PetRepository(dao)

    @Test
    fun addPetStoresItAndReturnsId() =
        runTest {
            val id = repository.addPet(Pet(name = "Rex", species = "Куче"))
            assertEquals(1L, id)
            assertEquals(listOf("Rex"), dao.stored.map { it.name })
        }

    @Test
    fun updatePetReplacesIt() =
        runTest {
            val id = repository.addPet(Pet(name = "Rex", species = "Куче"))
            repository.updatePet(Pet(id = id, name = "Max", species = "Куче"))
            assertEquals(listOf("Max"), dao.stored.map { it.name })
        }

    @Test
    fun deletePetRemovesIt() =
        runTest {
            val id = repository.addPet(Pet(name = "Rex", species = "Куче"))
            repository.deletePet(Pet(id = id, name = "Rex", species = "Куче"))
            assertTrue(dao.stored.isEmpty())
        }

    @Test
    fun getPetReturnsStoredPet() =
        runTest {
            val id = repository.addPet(Pet(name = "Rex", species = "Куче"))
            assertEquals("Rex", repository.getPet(id).value?.name)
        }
}
