package com.example.terrariumcare.domain.model

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Locale

data class Animal(
    val id: Long,
    val terrariumId: Long?,
    val name: String,
    val species: String,
    val scientificName: String,
    val birthDate: String,
    val sex: String,
    val currentWeight: Double,
    val joinedDate: String,
    val notes: String? = null,
    val photoUri: String? = null
) {
    val formattedSex: String
        get() = when (sex.trim().uppercase()) {
            "FEMALE", "F", "SAMICA" -> "Samica"
            "MALE", "M", "SAMIEC" -> "Samiec"
            else -> "Płeć nieznana"
        }

    val formattedWeight: String
        get() = formatWeight(currentWeight)

    val formattedBirthDate: String
        get() = parseDate(birthDate)?.format(MONTH_YEAR) ?: "Brak danych"

    fun formattedAge(today: LocalDate = LocalDate.now()): String {
        val birth = parseDate(birthDate) ?: return "Brak danych"
        if (birth.isAfter(today)) return "Brak danych"
        val period = Period.between(birth, today)
        val years = period.years
        val months = period.months
        return when {
            years > 0 && months > 0 -> "${yearsLabel(years)}, ${monthsLabel(months)}"
            years > 0 -> yearsLabel(years)
            months > 0 -> monthsLabel(months)
            else -> "Mniej niż miesiąc"
        }
    }

    companion object {
        private val MONTH_YEAR = DateTimeFormatter.ofPattern("LLLL yyyy", Locale("pl", "PL"))

        fun parseDate(value: String): LocalDate? =
            try { LocalDate.parse(value) } catch (e: Exception) { null }

        fun formatWeight(weight: Double): String =
            if (weight % 1.0 == 0.0) "${weight.toInt()} g" else "%.1f g".format(Locale("pl", "PL"), weight)

        private fun yearsLabel(years: Int): String {
            val word = when {
                years == 1 -> "rok"
                years % 10 in 2..4 && years % 100 !in 12..14 -> "lata"
                else -> "lat"
            }
            return "$years $word"
        }

        private fun monthsLabel(months: Int): String {
            val word = when {
                months == 1 -> "miesiąc"
                months in 2..4 -> "miesiące"
                else -> "miesięcy"
            }
            return "$months $word"
        }
    }
}
