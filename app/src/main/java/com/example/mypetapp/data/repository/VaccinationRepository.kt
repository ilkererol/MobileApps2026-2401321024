package com.example.mypetapp.data.repository

import androidx.lifecycle.LiveData
import com.example.mypetapp.data.dao.VaccinationDao
import com.example.mypetapp.data.entity.Vaccination

class VaccinationRepository(
    private val vaccinationDao: VaccinationDao,
) {
    fun getForPet(petId: Long): LiveData<List<Vaccination>> = vaccinationDao.getForPet(petId)
}
