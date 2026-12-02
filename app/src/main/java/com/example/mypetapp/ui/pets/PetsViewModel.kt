package com.example.mypetapp.ui.pets

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.repository.PetRepository

class PetsViewModel(
    repository: PetRepository,
) : ViewModel() {
    val pets: LiveData<List<Pet>> = repository.pets
}
