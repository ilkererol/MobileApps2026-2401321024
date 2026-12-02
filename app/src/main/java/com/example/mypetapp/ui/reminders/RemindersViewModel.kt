package com.example.mypetapp.ui.reminders

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypetapp.data.entity.ReminderType
import com.example.mypetapp.data.entity.ReminderWithPet
import com.example.mypetapp.data.repository.ReminderRepository
import com.example.mypetapp.util.ReminderFilter
import kotlinx.coroutines.launch

class RemindersViewModel(
    private val repository: ReminderRepository,
) : ViewModel() {
    private val typeFilter = MutableLiveData<ReminderType?>(null)
    private val _reminders = MediatorLiveData<List<ReminderWithPet>>()
    val reminders: LiveData<List<ReminderWithPet>> = _reminders

    val currentFilter: ReminderType? get() = typeFilter.value

    init {
        val all = repository.reminders
        _reminders.addSource(all) { items ->
            _reminders.value = ReminderFilter.filterByType(items, typeFilter.value)
        }
        _reminders.addSource(typeFilter) { type ->
            _reminders.value = ReminderFilter.filterByType(all.value.orEmpty(), type)
        }
    }

    fun setFilter(type: ReminderType?) {
        typeFilter.value = type
    }

    fun setDone(
        item: ReminderWithPet,
        done: Boolean,
    ) {
        viewModelScope.launch { repository.updateReminder(item.reminder.copy(isDone = done)) }
    }
}
