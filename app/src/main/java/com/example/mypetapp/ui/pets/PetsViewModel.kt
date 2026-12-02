package com.example.mypetapp.ui.pets

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.repository.PetRepository
import kotlinx.coroutines.launch

class PetsViewModel(
    repository: PetRepository,
) : ViewModel() {
    val pets: LiveData<List<Pet>> = repository.pets

    init {
        viewModelScope.launch { repository.seedSamplePets() }
    }
}
