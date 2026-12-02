package com.example.mypetapp.data.repository

import androidx.lifecycle.LiveData
import com.example.mypetapp.data.dao.PetDao
import com.example.mypetapp.data.entity.Pet

class PetRepository(
    private val petDao: PetDao,
) {
    val pets: LiveData<List<Pet>> = petDao.getAll()

    fun getPet(id: Long): LiveData<Pet?> = petDao.getById(id)

    suspend fun addPet(pet: Pet): Long = petDao.insert(pet)

    suspend fun updatePet(pet: Pet) = petDao.update(pet)

    suspend fun deletePet(pet: Pet) = petDao.delete(pet)
}
