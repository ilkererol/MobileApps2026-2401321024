package com.example.mypetapp.util

import com.example.mypetapp.data.entity.ReminderType
import com.example.mypetapp.data.entity.ReminderWithPet

object ReminderFilter {
    fun filterByType(
        items: List<ReminderWithPet>,
        type: ReminderType?,
    ): List<ReminderWithPet> = if (type == null) items else items.filter { it.reminder.type == type }
}
