package com.example.mypetapp.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mypetapp.data.repository.PetRepository
import com.example.mypetapp.data.repository.ReminderRepository

class ReminderFormViewModelFactory(
    private val repository: ReminderRepository,
    private val petRepository: PetRepository,
    private val reminderId: Long,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ReminderFormViewModel::class.java))
        return ReminderFormViewModel(repository, petRepository, reminderId) as T
    }
}
