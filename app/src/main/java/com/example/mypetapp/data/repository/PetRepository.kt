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

    // Временно: тестови данни за Етап 2. Изтрива се в Етап 3.
    suspend fun seedSamplePets() {
        if (petDao.count() == 0) {
            petDao.insert(Pet(name = "Рекс", species = "Куче", breed = "Немска овчарка"))
            petDao.insert(Pet(name = "Мису", species = "Котка", breed = "Персийска"))
            petDao.insert(Pet(name = "Кеша", species = "Папагал"))
        }
    }
}
