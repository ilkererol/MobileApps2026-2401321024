package com.example.mypetapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pets")
data class Pet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val species: String,
    val breed: String = "",
    val birthDate: Long? = null,
    val gender: String = "",
    val chipNumber: String = "",
    val photoUri: String? = null,
    val notes: String = "",
)
