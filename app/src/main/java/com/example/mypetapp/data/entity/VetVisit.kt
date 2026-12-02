package com.example.mypetapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vet_visits",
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
data class VetVisit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Long,
    val visitDate: Long,
    val clinic: String = "",
    val reason: String = "",
    val notes: String = "",
    val price: Double = 0.0,
)
