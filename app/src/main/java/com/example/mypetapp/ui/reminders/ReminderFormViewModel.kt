package com.example.mypetapp.ui.reminders

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.entity.Reminder
import com.example.mypetapp.data.entity.ReminderType
import com.example.mypetapp.data.repository.PetRepository
import com.example.mypetapp.data.repository.ReminderRepository
import com.example.mypetapp.util.ReminderFormError
import com.example.mypetapp.util.ReminderValidator
import kotlinx.coroutines.launch

class ReminderFormViewModel(
    private val repository: ReminderRepository,
    petRepository: PetRepository,
    val reminderId: Long,
) : ViewModel() {
    val pets: LiveData<List<Pet>> = petRepository.pets
    val reminder: LiveData<Reminder?> = repository.getReminder(reminderId)

    private val _petId = MutableLiveData<Long?>()
    val petId: LiveData<Long?> = _petId

    private val _type = MutableLiveData(ReminderType.FEEDING)
    val type: LiveData<ReminderType> = _type

    private val _remindAt = MutableLiveData<Long?>()
    val remindAt: LiveData<Long?> = _remindAt

    private val _errors = MutableLiveData<Set<ReminderFormError>>(emptySet())
    val errors: LiveData<Set<ReminderFormError>> = _errors

    private val _finished = MutableLiveData(false)
    val finished: LiveData<Boolean> = _finished

    var formFilled = false

    fun setPetId(id: Long?) {
        _petId.value = id
    }

    fun setType(type: ReminderType) {
        _type.value = type
    }

    fun setRemindAt(millis: Long?) {
        _remindAt.value = millis
    }

    fun save(title: String) {
        val selectedPet = petId.value
        val time = remindAt.value
        val validation = ReminderValidator.validate(title, selectedPet, time)
        _errors.value = validation
        if (validation.isEmpty() && selectedPet != null && time != null) {
            val toSave =
                Reminder(
                    id = reminderId,
                    petId = selectedPet,
                    type = type.value ?: ReminderType.FEEDING,
                    title = title,
                    remindAt = time,
                    isDone = reminder.value?.isDone ?: false,
                )
            viewModelScope.launch {
                if (reminderId == NEW_REMINDER_ID) {
                    repository.addReminder(toSave)
                } else {
                    repository.updateReminder(toSave)
                }
                _finished.value = true
            }
        }
    }

    fun delete() {
        val current = reminder.value
        if (current != null) {
            viewModelScope.launch {
                repository.deleteReminder(current)
                _finished.value = true
            }
        }
    }

    companion object {
        const val NEW_REMINDER_ID = 0L
    }
}
