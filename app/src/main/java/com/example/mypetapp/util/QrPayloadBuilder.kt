package com.example.mypetapp.util

import com.example.mypetapp.data.entity.Pet
import com.example.mypetapp.data.entity.Vaccination

object QrPayloadBuilder {
    const val HEADER = "MYPET"
    private const val MAX_VACCINATIONS = 3

    fun build(
        pet: Pet,
        vaccinations: List<Vaccination> = emptyList(),
    ): String {
        val lines = mutableListOf(HEADER, "Име: ${pet.name}")
        if (pet.species.isNotBlank()) lines += "Вид: ${pet.species}"
        if (pet.breed.isNotBlank()) lines += "Порода: ${pet.breed}"
        pet.birthDate?.let { lines += "Роден: ${DateFormatter.format(it)}" }
        if (pet.gender.isNotBlank()) lines += "Пол: ${pet.gender}"
        if (pet.chipNumber.isNotBlank()) lines += "Чип: ${pet.chipNumber}"
        val latest =
            vaccinations
                .sortedByDescending { it.vaccinationDate }
                .take(MAX_VACCINATIONS)
        if (latest.isNotEmpty()) {
            lines += "Ваксини: " +
                latest.joinToString("; ") {
                    "${it.vaccineName} ${DateFormatter.format(it.vaccinationDate)}"
                }
        }
        return lines.joinToString("\n")
    }
}
