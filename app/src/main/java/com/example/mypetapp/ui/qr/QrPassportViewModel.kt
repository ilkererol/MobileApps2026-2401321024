package com.example.mypetapp.ui.qr

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.repository.PetRepository
import com.example.mypetapp.data.repository.VaccinationRepository
import com.example.mypetapp.util.QrPayloadBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class QrPassportViewModel(
    petRepository: PetRepository,
    vaccinationRepository: VaccinationRepository,
    private val petId: Long,
) : ViewModel() {
    val pet: LiveData<Pet?> = petRepository.getPet(petId)
    private val vaccinations = vaccinationRepository.getForPet(petId)

    private val _payload = MediatorLiveData<String>()
    val payload: LiveData<String> = _payload

    private val _qrBitmap = MutableLiveData<Bitmap?>()
    val qrBitmap: LiveData<Bitmap?> = _qrBitmap

    private val _shareFile = MutableLiveData<File?>()
    val shareFile: LiveData<File?> = _shareFile

    private var generationJob: Job? = null

    init {
        _payload.addSource(pet) { rebuild() }
        _payload.addSource(vaccinations) { rebuild() }
    }

    private fun rebuild() {
        val currentPet = pet.value ?: return
        val text = QrPayloadBuilder.build(currentPet, vaccinations.value.orEmpty())
        _payload.value = text
        generationJob?.cancel()
        generationJob =
            viewModelScope.launch {
                val bitmap =
                    withContext(Dispatchers.Default) { QrGenerator.generate(text, QR_SIZE) }
                _qrBitmap.value = bitmap
            }
    }

    fun prepareShare(dir: File) {
        val bitmap = qrBitmap.value ?: return
        viewModelScope.launch {
            val file =
                withContext(Dispatchers.IO) {
                    QrGenerator.saveAsPng(bitmap, dir, "pet_passport_$petId.png")
                }
            _shareFile.value = file
        }
    }

    fun onShareHandled() {
        _shareFile.value = null
    }

    companion object {
        private const val QR_SIZE = 640
    }
}
