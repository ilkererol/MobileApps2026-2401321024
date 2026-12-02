package com.example.mypetapp.util

object ReminderValidator {
    fun validate(
        title: String,
        petId: Long?,
        remindAt: Long?,
    ): Set<ReminderFormError> {
        val errors = mutableSetOf<ReminderFormError>()
        if (title.isBlank()) errors += ReminderFormError.TITLE_EMPTY
        if (petId == null) errors += ReminderFormError.PET_MISSING
        if (remindAt == null) errors += ReminderFormError.TIME_MISSING
        return errors
    }
}
