package com.example.mypetapp.ui.pets

import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.repository.PetRepository
import com.example.mypetapp.util.InstantTaskExecutorExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(InstantTaskExecutorExtension::class)
class PetsViewModelTest {
    private val dao = FakePetDao()
    private val viewModel = PetsViewModel(PetRepository(dao))

    @Test
    fun exposesPetsFromTheRepository() =
        runTest {
            dao.insert(Pet(name = "Rex", species = "Куче"))
            assertEquals(
                listOf("Rex"),
                viewModel.pets.value
                    .orEmpty()
                    .map { it.name },
            )
        }
}
