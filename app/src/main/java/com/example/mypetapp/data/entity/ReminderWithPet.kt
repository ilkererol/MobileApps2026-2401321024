package com.example.mypetapp.data.entity

import androidx.room.Embedded

data class ReminderWithPet(
    @Embedded val reminder: Reminder,
    val petName: String,
)
