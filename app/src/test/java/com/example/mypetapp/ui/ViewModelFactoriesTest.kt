package com.example.mypetapp.ui

import com.example.mypetapp.data.repository.FakeVaccinationDao
import com.example.mypetapp.data.repository.PetRepository
import com.example.mypetapp.data.repository.ReminderRepository
import com.example.mypetapp.data.repository.VaccinationRepository
import com.example.mypetapp.ui.pets.FakePetDao
import com.example.mypetapp.ui.pets.PetFormViewModel
import com.example.mypetapp.ui.pets.PetFormViewModelFactory
import com.example.mypetapp.ui.pets.PetsViewModel
import com.example.mypetapp.ui.pets.PetsViewModelFactory
import com.example.mypetapp.ui.qr.QrPassportViewModel
import com.example.mypetapp.ui.qr.QrPassportViewModelFactory
import com.example.mypetapp.ui.reminders.FakeReminderDao
import com.example.mypetapp.ui.reminders.ReminderFormViewModel
import com.example.mypetapp.ui.reminders.ReminderFormViewModelFactory
import com.example.mypetapp.ui.reminders.RemindersViewModel
import com.example.mypetapp.ui.reminders.RemindersViewModelFactory
import com.example.mypetapp.util.InstantTaskExecutorExtension
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(InstantTaskExecutorExtension::class)
class ViewModelFactoriesTest {
    private val petRepository = PetRepository(FakePetDao())
    private val reminderRepository = ReminderRepository(FakeReminderDao())
    private val vaccinationRepository = VaccinationRepository(FakeVaccinationDao())

    @Test
    fun petsFactoryCreatesPetsViewModel() {
        val vm = PetsViewModelFactory(petRepository).create(PetsViewModel::class.java)
        assertInstanceOf(PetsViewModel::class.java, vm)
    }

    @Test
    fun petFormFactoryCreatesPetFormViewModel() {
        val vm = PetFormViewModelFactory(petRepository, 1L).create(PetFormViewModel::class.java)
        assertInstanceOf(PetFormViewModel::class.java, vm)
    }

    @Test
    fun remindersFactoryCreatesRemindersViewModel() {
        val vm = RemindersViewModelFactory(reminderRepository).create(RemindersViewModel::class.java)
        assertInstanceOf(RemindersViewModel::class.java, vm)
    }

    @Test
    fun reminderFormFactoryCreatesReminderFormViewModel() {
        val vm =
            ReminderFormViewModelFactory(reminderRepository, petRepository, 1L)
                .create(ReminderFormViewModel::class.java)
        assertInstanceOf(ReminderFormViewModel::class.java, vm)
    }

    @Test
    fun qrFactoryCreatesQrPassportViewModel() {
        val vm =
            QrPassportViewModelFactory(petRepository, vaccinationRepository, 1L)
                .create(QrPassportViewModel::class.java)
        assertInstanceOf(QrPassportViewModel::class.java, vm)
    }

    @Test
    fun factoryRejectsWrongViewModelClass() {
        assertThrows(IllegalArgumentException::class.java) {
            PetsViewModelFactory(petRepository).create(RemindersViewModel::class.java)
        }
    }
}
