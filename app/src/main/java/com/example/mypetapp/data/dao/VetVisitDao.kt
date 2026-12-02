package com.example.mypetapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mypetapp.data.entity.VetVisit

@Dao
interface VetVisitDao {
    @Query("SELECT * FROM vet_visits WHERE petId = :petId ORDER BY visitDate DESC")
    fun getForPet(petId: Long): LiveData<List<VetVisit>>

    @Insert
    suspend fun insert(visit: VetVisit): Long

    @Update
    suspend fun update(visit: VetVisit)

    @Delete
    suspend fun delete(visit: VetVisit)
}
