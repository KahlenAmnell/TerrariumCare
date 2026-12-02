package com.example.terrariumcare.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class AnimalTest {

    private fun animal(
        birthDate: String = "2023-03-14",
        sex: String = "FEMALE",
        weight: Double = 42.0
    ) = Animal(
        id = 1L, terrariumId = 1L, name = "Fern", species = "Gekon orzęsiony",
        scientificName = "Correlophus ciliatus", birthDate = birthDate, sex = sex,
        currentWeight = weight, joinedDate = "2023-06-01"
    )

    @Test
    fun formattedAge_yearsAndMonths() {
        assertEquals("3 lata, 7 miesięcy", animal().formattedAge(LocalDate.of(2026, 10, 30)))
    }

    @Test
    fun formattedAge_polishPlurals() {
        val today = LocalDate.of(2026, 10, 30)
        assertEquals("1 rok", animal("2025-10-30").formattedAge(today))
        assertEquals("5 lat", animal("2021-10-30").formattedAge(today))
        assertEquals("12 lat", animal("2014-10-30").formattedAge(today))
        assertEquals("22 lata", animal("2004-10-30").formattedAge(today))
        assertEquals("1 miesiąc", animal("2026-09-30").formattedAge(today))
        assertEquals("2 miesiące", animal("2026-08-30").formattedAge(today))
        assertEquals("5 miesięcy", animal("2026-05-30").formattedAge(today))
    }

    @Test
    fun formattedAge_lessThanMonth() {
        assertEquals("Mniej niż miesiąc", animal("2026-10-15").formattedAge(LocalDate.of(2026, 10, 30)))
    }

    @Test
    fun formattedAge_invalidOrFutureDate() {
        val today = LocalDate.of(2026, 10, 30)
        assertEquals("Brak danych", animal("nie-data").formattedAge(today))
        assertEquals("Brak danych", animal("2030-01-01").formattedAge(today))
    }

    @Test
    fun formattedBirthDate_showsPolishMonthAndYearOnly() {
        assertEquals("marzec 2023", animal().formattedBirthDate)
        assertEquals("maj 2025", animal("2025-05-01").formattedBirthDate)
        assertEquals("Brak danych", animal("").formattedBirthDate)
    }

    @Test
    fun formattedSex_mapsKnownValues() {
        assertEquals("Samica", animal(sex = "FEMALE").formattedSex)
        assertEquals("Samica", animal(sex = "female").formattedSex)
        assertEquals("Samiec", animal(sex = "MALE").formattedSex)
        assertEquals("Płeć nieznana", animal(sex = "UNKNOWN").formattedSex)
    }

    @Test
    fun formattedWeight_wholeAndFractional() {
        assertEquals("42 g", animal(weight = 42.0).formattedWeight)
        assertEquals("42,5 g", animal(weight = 42.5).formattedWeight)
    }
}
