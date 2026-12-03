package com.example.mypetapp.ui.pets

import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.repository.PetRepository
import com.example.mypetapp.util.InstantTaskExecutorExtension
import com.example.mypetapp.util.PetFormError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(InstantTaskExecutorExtension::class)
class PetFormViewModelTest {
    private lateinit var dao: FakePetDao
    private lateinit var repository: PetRepository

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = FakePetDao()
        repository = PetRepository(dao)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun savingBlankNameReportsErrorAndDoesNotInsert() {
        val viewModel = PetFormViewModel(repository, PetFormViewModel.NEW_PET_ID)
        viewModel.save(Pet(name = " ", species = "Куче"))
        assertTrue(PetFormError.NAME_EMPTY in viewModel.errors.value.orEmpty())
        assertTrue(dao.stored.isEmpty())
        assertEquals(false, viewModel.finished.value)
    }

    @Test
    fun savingValidPetInsertsItAndFinishes() {
        val viewModel = PetFormViewModel(repository, PetFormViewModel.NEW_PET_ID)
        viewModel.save(Pet(name = "Rex", species = "Куче"))
        assertEquals(listOf("Rex"), dao.stored.map { it.name })
        assertEquals(true, viewModel.finished.value)
    }

    @Test
    fun savingExistingPetUpdatesIt() {
        dao.stored += Pet(id = 1, name = "Rex", species = "Куче")
        val viewModel = PetFormViewModel(repository, 1L)
        viewModel.save(Pet(id = 1, name = "Max", species = "Куче"))
        assertEquals(listOf("Max"), dao.stored.map { it.name })
    }

    @Test
    fun deleteRemovesTheLoadedPet() {
        dao.stored += Pet(id = 1, name = "Rex", species = "Куче")
        val viewModel = PetFormViewModel(repository, 1L)
        viewModel.delete()
        assertTrue(dao.stored.isEmpty())
        assertEquals(true, viewModel.finished.value)
    }
}
