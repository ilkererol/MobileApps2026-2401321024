package com.example.mypetapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mypetapp.data.entity.Vaccination

@Dao
interface VaccinationDao {
    @Query("SELECT * FROM vaccinations WHERE petId = :petId ORDER BY vaccinationDate DESC")
    fun getForPet(petId: Long): LiveData<List<Vaccination>>

    @Insert
    suspend fun insert(vaccination: Vaccination): Long

    @Update
    suspend fun update(vaccination: Vaccination)

    @Delete
    suspend fun delete(vaccination: Vaccination)
}
