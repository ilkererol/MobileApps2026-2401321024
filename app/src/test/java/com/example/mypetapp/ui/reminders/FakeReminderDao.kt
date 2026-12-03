package com.example.mypetapp.ui.reminders

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.mypetapp.data.dao.ReminderDao
import com.example.mypetapp.data.entity.Reminder
import com.example.mypetapp.data.entity.ReminderWithPet

class FakeReminderDao : ReminderDao {
    val stored = mutableListOf<Reminder>()
    private val all = MutableLiveData<List<ReminderWithPet>>(emptyList())

    private fun publish() {
        all.value = stored.map { ReminderWithPet(it, "Rex") }
    }

    override fun getAllWithPet(): LiveData<List<ReminderWithPet>> = all

    override fun getById(id: Long): LiveData<Reminder?> = MutableLiveData(stored.firstOrNull { it.id == id })

    override suspend fun insert(reminder: Reminder): Long {
        val id = (stored.maxOfOrNull { it.id } ?: 0L) + 1
        stored += reminder.copy(id = id)
        publish()
        return id
    }

    override suspend fun update(reminder: Reminder) {
        val index = stored.indexOfFirst { it.id == reminder.id }
        if (index >= 0) stored[index] = reminder
        publish()
    }

    override suspend fun delete(reminder: Reminder) {
        stored.removeAll { it.id == reminder.id }
        publish()
    }
}
