package com.example.mypetapp.ui.pets

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.repository.PetRepository
import com.example.mypetapp.util.PetFormError
import com.example.mypetapp.util.PetValidator
import com.example.mypetapp.util.PhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PetFormViewModel(
    private val repository: PetRepository,
    val petId: Long,
) : ViewModel() {
    val pet: LiveData<Pet?> = repository.getPet(petId)

    private val _birthDate = MutableLiveData<Long?>()
    val birthDate: LiveData<Long?> = _birthDate

    private val _photoPath = MutableLiveData<String?>()
    val photoPath: LiveData<String?> = _photoPath

    private val _errors = MutableLiveData<Set<PetFormError>>(emptySet())
    val errors: LiveData<Set<PetFormError>> = _errors

    private val _finished = MutableLiveData(false)
    val finished: LiveData<Boolean> = _finished

    // Пази се тук, за да не презапишем написаното при завъртане на екрана.
    var formFilled = false

    fun setBirthDate(millis: Long?) {
        _birthDate.value = millis
    }

    fun setPhotoPath(path: String?) {
        _photoPath.value = path
    }

    fun onPhotoPicked(
        resolver: ContentResolver,
        dir: File,
        uri: Uri,
    ) {
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) { PhotoStorage.saveScaled(resolver, dir, uri) }
            if (saved != null) _photoPath.value = saved
        }
    }

    fun save(pet: Pet) {
        val validationErrors = PetValidator.validate(pet.name, pet.birthDate)
        _errors.value = validationErrors
        if (validationErrors.isEmpty()) {
            viewModelScope.launch {
                if (pet.id == NEW_PET_ID) repository.addPet(pet) else repository.updatePet(pet)
                _finished.value = true
            }
        }
    }

    fun delete() {
        val current = pet.value ?: return
        viewModelScope.launch {
            repository.deletePet(current)
            _finished.value = true
        }
    }

    companion object {
        const val NEW_PET_ID = 0L
    }
}
