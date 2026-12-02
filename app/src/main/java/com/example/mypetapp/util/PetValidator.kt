package com.example.mypetapp.util

object PetValidator {
    fun validate(
        name: String,
        birthDate: Long?,
        now: Long = System.currentTimeMillis(),
    ): Set<PetFormError> {
        val errors = mutableSetOf<PetFormError>()
        if (name.isBlank()) errors += PetFormError.NAME_EMPTY
        if (birthDate != null && birthDate > now) errors += PetFormError.BIRTH_DATE_IN_FUTURE
        return errors
    }
}
