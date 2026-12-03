package com.example.mypetapp.ui.reminders

import com.example.mypetapp.data.entity.Reminder
import com.example.mypetapp.data.entity.ReminderType
import com.example.mypetapp.data.repository.PetRepository
import com.example.mypetapp.data.repository.ReminderRepository
import com.example.mypetapp.ui.pets.FakePetDao
import com.example.mypetapp.util.InstantTaskExecutorExtension
import com.example.mypetapp.util.ReminderFormError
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
class ReminderFormViewModelTest {
    private lateinit var dao: FakeReminderDao
    private lateinit var reminderRepository: ReminderRepository
    private lateinit var petRepository: PetRepository

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = FakeReminderDao()
        reminderRepository = ReminderRepository(dao)
        petRepository = PetRepository(FakePetDao())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newViewModel(id: Long = ReminderFormViewModel.NEW_REMINDER_ID) =
        ReminderFormViewModel(reminderRepository, petRepository, id)

    @Test
    fun emptyFormReportsErrorsAndDoesNotInsert() {
        val viewModel = newViewModel()
        viewModel.save("")
        assertEquals(
            setOf(
                ReminderFormError.TITLE_EMPTY,
                ReminderFormError.PET_MISSING,
                ReminderFormError.TIME_MISSING,
            ),
            viewModel.errors.value,
        )
        assertTrue(dao.stored.isEmpty())
        assertEquals(false, viewModel.finished.value)
    }

    @Test
    fun savingValidReminderInsertsItAndFinishes() {
        val viewModel = newViewModel()
        viewModel.setPetId(1L)
        viewModel.setRemindAt(1000L)
        viewModel.save("Храна")
        assertEquals(listOf("Храна"), dao.stored.map { it.title })
        assertEquals(ReminderType.FEEDING, dao.stored.single().type)
        assertEquals(true, viewModel.finished.value)
    }

    @Test
    fun selectedTypeIsSaved() {
        val viewModel = newViewModel()
        viewModel.setPetId(1L)
        viewModel.setRemindAt(1000L)
        viewModel.setType(ReminderType.VACCINATION)
        viewModel.save("Ваксина")
        assertEquals(ReminderType.VACCINATION, dao.stored.single().type)
    }

    @Test
    fun savingExistingReminderUpdatesItAndKeepsDoneFlag() {
        dao.stored +=
            Reminder(
                id = 1,
                petId = 1,
                type = ReminderType.FEEDING,
                title = "Old",
                remindAt = 1L,
                isDone = true,
            )
        val viewModel = newViewModel(1L)
        viewModel.setPetId(1L)
        viewModel.setRemindAt(2000L)
        viewModel.save("New")
        assertEquals(listOf("New"), dao.stored.map { it.title })
        assertTrue(dao.stored.single().isDone)
    }

    @Test
    fun deleteRemovesTheLoadedReminder() {
        dao.stored +=
            Reminder(id = 1, petId = 1, type = ReminderType.FEEDING, title = "t", remindAt = 1L)
        val viewModel = newViewModel(1L)
        viewModel.delete()
        assertTrue(dao.stored.isEmpty())
        assertEquals(true, viewModel.finished.value)
    }

    @Test
    fun deleteDoesNothingWhenNoReminderIsLoaded() {
        val viewModel = newViewModel(99L)
        viewModel.delete()
        assertEquals(false, viewModel.finished.value)
    }
}
