package com.example.mypetapp.ui.pets

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.mypetapp.data.dao.PetDao
import com.example.mypetapp.data.entity.Pet

class FakePetDao : PetDao {
    val stored = mutableListOf<Pet>()
    private val all = MutableLiveData<List<Pet>>(emptyList())

    override fun getAll(): LiveData<List<Pet>> = all

    override fun getById(id: Long): LiveData<Pet?> = MutableLiveData(stored.firstOrNull { it.id == id })

    override suspend fun count(): Int = stored.size

    override suspend fun insert(pet: Pet): Long {
        val id = (stored.maxOfOrNull { it.id } ?: 0L) + 1
        stored += pet.copy(id = id)
        all.value = stored.toList()
        return id
    }

    override suspend fun update(pet: Pet) {
        val index = stored.indexOfFirst { it.id == pet.id }
        if (index >= 0) stored[index] = pet
        all.value = stored.toList()
    }

    override suspend fun delete(pet: Pet) {
        stored.removeAll { it.id == pet.id }
        all.value = stored.toList()
    }
}
