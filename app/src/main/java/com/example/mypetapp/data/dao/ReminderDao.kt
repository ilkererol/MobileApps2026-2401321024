package com.example.mypetapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mypetapp.data.entity.Reminder
import com.example.mypetapp.data.entity.ReminderWithPet

@Dao
interface ReminderDao {
    @Query(
        "SELECT reminders.*, pets.name AS petName FROM reminders " +
            "INNER JOIN pets ON pets.id = reminders.petId ORDER BY reminders.remindAt",
    )
    fun getAllWithPet(): LiveData<List<ReminderWithPet>>

    @Query("SELECT * FROM reminders WHERE id = :id")
    fun getById(id: Long): LiveData<Reminder?>

    @Insert
    suspend fun insert(reminder: Reminder): Long

    @Update
    suspend fun update(reminder: Reminder)

    @Delete
    suspend fun delete(reminder: Reminder)
}
