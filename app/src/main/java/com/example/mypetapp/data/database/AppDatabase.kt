package com.example.mypetapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mypetapp.data.dao.PetDao
import com.example.mypetapp.data.dao.ReminderDao
import com.example.mypetapp.data.dao.VaccinationDao
import com.example.mypetapp.data.dao.VetVisitDao
import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.entity.Reminder
import com.example.mypetapp.data.entity.Vaccination
import com.example.mypetapp.data.entity.VetVisit

@Database(
    entities = [Pet::class, Vaccination::class, VetVisit::class, Reminder::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao

    abstract fun vaccinationDao(): VaccinationDao

    abstract fun vetVisitDao(): VetVisitDao

    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room
                    .databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "mypet.db",
                    ).build()
                    .also { instance = it }
            }
    }
}
