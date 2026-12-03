package com.example.mypetapp.util

import com.example.mypetapp.data.entity.Reminder
import com.example.mypetapp.data.entity.ReminderType
import com.example.mypetapp.data.entity.ReminderWithPet
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ReminderFilterTest {
    private fun item(
        id: Long,
        type: ReminderType,
    ) = ReminderWithPet(
        Reminder(id = id, petId = 1, type = type, title = "t$id", remindAt = 0L),
        "Rex",
    )

    private val items =
        listOf(
            item(1, ReminderType.FEEDING),
            item(2, ReminderType.VACCINATION),
            item(3, ReminderType.FEEDING),
        )

    @Test
    fun nullTypeReturnsEverything() {
        assertEquals(items, ReminderFilter.filterByType(items, null))
    }

    @Test
    fun typeFilterKeepsOnlyMatchingItems() {
        val result = ReminderFilter.filterByType(items, ReminderType.FEEDING)
        assertEquals(listOf(1L, 3L), result.map { it.reminder.id })
    }

    @Test
    fun noMatchesReturnsEmptyList() {
        assertEquals(emptyList<ReminderWithPet>(), ReminderFilter.filterByType(items, ReminderType.VISIT))
    }
}
