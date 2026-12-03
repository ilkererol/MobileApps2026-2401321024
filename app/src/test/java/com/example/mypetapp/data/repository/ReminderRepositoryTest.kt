package com.example.mypetapp.data.repository

import com.example.mypetapp.data.entity.Reminder
import com.example.mypetapp.data.entity.ReminderType
import com.example.mypetapp.ui.reminders.FakeReminderDao
import com.example.mypetapp.util.InstantTaskExecutorExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(InstantTaskExecutorExtension::class)
class ReminderRepositoryTest {
    private val dao = FakeReminderDao()
    private val repository = ReminderRepository(dao)

    private fun reminder(title: String) = Reminder(petId = 1, type = ReminderType.FEEDING, title = title, remindAt = 1L)

    @Test
    fun addReminderStoresItAndReturnsId() =
        runTest {
            val id = repository.addReminder(reminder("Храна"))
            assertEquals(1L, id)
            assertEquals(listOf("Храна"), dao.stored.map { it.title })
        }

    @Test
    fun updateReminderReplacesIt() =
        runTest {
            val id = repository.addReminder(reminder("Old"))
            repository.updateReminder(reminder("New").copy(id = id))
            assertEquals(listOf("New"), dao.stored.map { it.title })
        }

    @Test
    fun deleteReminderRemovesIt() =
        runTest {
            val id = repository.addReminder(reminder("Храна"))
            repository.deleteReminder(reminder("Храна").copy(id = id))
            assertTrue(dao.stored.isEmpty())
        }

    @Test
    fun getReminderReturnsStoredReminder() =
        runTest {
            val id = repository.addReminder(reminder("Храна"))
            assertEquals("Храна", repository.getReminder(id).value?.title)
        }
}
