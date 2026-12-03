package com.example.mypetapp

import android.app.Application
import com.example.mypetapp.data.database.AppDatabase
import com.example.mypetapp.data.repository.PetRepository
import com.example.mypetapp.data.repository.ReminderRepository
import com.example.mypetapp.data.repository.VaccinationRepository

class MyPetApplication : Application() {
    private val database by lazy { AppDatabase.getInstance(this) }

    val petRepository by lazy { PetRepository(database.petDao()) }
    val reminderRepository by lazy { ReminderRepository(database.reminderDao()) }
    val vaccinationRepository by lazy { VaccinationRepository(database.vaccinationDao()) }
}
