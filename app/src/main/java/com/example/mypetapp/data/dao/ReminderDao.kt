package com.example.mypetapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mypetapp.data.entity.Reminder

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY remindAt")
    fun getAll(): LiveData<List<Reminder>>

    @Insert
    suspend fun insert(reminder: Reminder): Long

    @Update
    suspend fun update(reminder: Reminder)

    @Delete
    suspend fun delete(reminder: Reminder)
}
