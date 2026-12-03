package com.example.mypetapp.ui.reminders

import com.example.mypetapp.data.entity.Reminder
import com.example.mypetapp.data.entity.ReminderType
import com.example.mypetapp.data.repository.ReminderRepository
import com.example.mypetapp.util.InstantTaskExecutorExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(InstantTaskExecutorExtension::class)
class RemindersViewModelTest {
    private lateinit var dao: FakeReminderDao
    private lateinit var viewModel: RemindersViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = FakeReminderDao()
        viewModel = RemindersViewModel(ReminderRepository(dao))
        viewModel.reminders.observeForever { }
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun reminder(
        title: String,
        type: ReminderType,
    ) = Reminder(petId = 1, type = type, title = title, remindAt = 1L)

    @Test
    fun showsAllRemindersByDefault() =
        runTest {
            dao.insert(reminder("Храна", ReminderType.FEEDING))
            dao.insert(reminder("Ваксина", ReminderType.VACCINATION))
            assertEquals(
                2,
                viewModel.reminders.value
                    .orEmpty()
                    .size,
            )
            assertNull(viewModel.currentFilter)
        }

    @Test
    fun setFilterShowsOnlyMatchingType() =
        runTest {
            dao.insert(reminder("Храна", ReminderType.FEEDING))
            dao.insert(reminder("Ваксина", ReminderType.VACCINATION))
            viewModel.setFilter(ReminderType.VACCINATION)
            assertEquals(
                listOf("Ваксина"),
                viewModel.reminders.value
                    .orEmpty()
                    .map { it.reminder.title },
            )
            assertEquals(ReminderType.VACCINATION, viewModel.currentFilter)
        }

    @Test
    fun clearingFilterShowsEverythingAgain() =
        runTest {
            dao.insert(reminder("Храна", ReminderType.FEEDING))
            dao.insert(reminder("Ваксина", ReminderType.VACCINATION))
            viewModel.setFilter(ReminderType.FEEDING)
            viewModel.setFilter(null)
            assertEquals(
                2,
                viewModel.reminders.value
                    .orEmpty()
                    .size,
            )
        }

    @Test
    fun newReminderAppearsRespectingTheFilter() =
        runTest {
            viewModel.setFilter(ReminderType.FEEDING)
            dao.insert(reminder("Храна", ReminderType.FEEDING))
            dao.insert(reminder("Ваксина", ReminderType.VACCINATION))
            assertEquals(
                listOf("Храна"),
                viewModel.reminders.value
                    .orEmpty()
                    .map { it.reminder.title },
            )
        }

    @Test
    fun setDoneUpdatesTheReminder() =
        runTest {
            dao.insert(reminder("Храна", ReminderType.FEEDING))
            val item =
                viewModel.reminders.value
                    .orEmpty()
                    .single()
            viewModel.setDone(item, true)
            assertTrue(dao.stored.single().isDone)
        }
}
