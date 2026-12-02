package com.example.mypetapp.data.repository

import androidx.lifecycle.LiveData
import com.example.mypetapp.data.dao.ReminderDao
import com.example.mypetapp.data.entity.Reminder
import com.example.mypetapp.data.entity.ReminderWithPet

class ReminderRepository(
    private val reminderDao: ReminderDao,
) {
    val reminders: LiveData<List<ReminderWithPet>> = reminderDao.getAllWithPet()

    fun getReminder(id: Long): LiveData<Reminder?> = reminderDao.getById(id)

    suspend fun addReminder(reminder: Reminder): Long = reminderDao.insert(reminder)

    suspend fun updateReminder(reminder: Reminder) = reminderDao.update(reminder)

    suspend fun deleteReminder(reminder: Reminder) = reminderDao.delete(reminder)
}
