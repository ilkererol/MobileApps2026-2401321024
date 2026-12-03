package com.example.mypetapp.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.mypetapp.data.dao.VaccinationDao
import com.example.mypetapp.data.entity.Vaccination

class FakeVaccinationDao : VaccinationDao {
    val stored = mutableListOf<Vaccination>()

    override fun getForPet(petId: Long): LiveData<List<Vaccination>> =
        MutableLiveData(
            stored
                .filter { it.petId == petId }
                .sortedByDescending { it.vaccinationDate },
        )

    override suspend fun insert(vaccination: Vaccination): Long {
        val id = (stored.maxOfOrNull { it.id } ?: 0L) + 1
        stored += vaccination.copy(id = id)
        return id
    }

    override suspend fun update(vaccination: Vaccination) {
        val index = stored.indexOfFirst { it.id == vaccination.id }
        if (index >= 0) stored[index] = vaccination
    }

    override suspend fun delete(vaccination: Vaccination) {
        stored.removeAll { it.id == vaccination.id }
    }
}
