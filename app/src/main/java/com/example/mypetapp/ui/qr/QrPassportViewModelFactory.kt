package com.example.mypetapp.ui.qr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mypetapp.data.repository.PetRepository
import com.example.mypetapp.data.repository.VaccinationRepository

class QrPassportViewModelFactory(
    private val petRepository: PetRepository,
    private val vaccinationRepository: VaccinationRepository,
    private val petId: Long,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(QrPassportViewModel::class.java))
        return QrPassportViewModel(petRepository, vaccinationRepository, petId) as T
    }
}
