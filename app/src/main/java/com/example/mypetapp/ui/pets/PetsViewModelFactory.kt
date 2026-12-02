package com.example.mypetapp.ui.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mypetapp.data.repository.PetRepository

class PetsViewModelFactory(
    private val repository: PetRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(PetsViewModel::class.java))
        return PetsViewModel(repository) as T
    }
}
