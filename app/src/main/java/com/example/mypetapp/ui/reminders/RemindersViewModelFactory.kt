package com.example.mypetapp.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mypetapp.data.repository.ReminderRepository

class RemindersViewModelFactory(
    private val repository: ReminderRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(RemindersViewModel::class.java))
        return RemindersViewModel(repository) as T
    }
}
