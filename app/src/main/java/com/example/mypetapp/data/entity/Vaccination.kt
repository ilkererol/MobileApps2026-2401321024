package com.example.mypetapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vaccinations",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("petId")],
)
data class Vaccination(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val vaccineName: String,
    val vaccinationDate: Long,
    val intervalMonths: Int = 0,
    val nextDate: Long? = null,
)
