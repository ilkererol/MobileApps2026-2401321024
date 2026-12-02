package com.example.mypetapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mypetapp.data.entity.Pet

@Dao
interface PetDao {
    @Query("SELECT * FROM pets ORDER BY name COLLATE NOCASE")
    fun getAll(): LiveData<List<Pet>>

    @Query("SELECT * FROM pets WHERE id = :id")
    fun getById(id: Long): LiveData<Pet?>

    @Query("SELECT COUNT(*) FROM pets")
    suspend fun count(): Int

    @Insert
    suspend fun insert(pet: Pet): Long

    @Update
    suspend fun update(pet: Pet)

    @Delete
    suspend fun delete(pet: Pet)
}
