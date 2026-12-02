package com.example.mypetapp.ui.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mypetapp.data.repository.PetRepository

class PetFormViewModelFactory(
    private val repository: PetRepository,
    private val petId: Long,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(PetFormViewModel::class.java))
        return PetFormViewModel(repository, petId) as T
    }
}
