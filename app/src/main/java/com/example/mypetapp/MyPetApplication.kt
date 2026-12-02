package com.example.mypetapp

import android.app.Application
import com.example.mypetapp.data.database.AppDatabase
import com.example.mypetapp.data.repository.PetRepository

class MyPetApplication : Application() {
    private val database by lazy { AppDatabase.getInstance(this) }

    val petRepository by lazy { PetRepository(database.petDao()) }
}
