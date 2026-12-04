package com.example.terrariumcare.data.mappers

import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.LogEntryEntity
import com.example.terrariumcare.data.local.enums.CareEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class CareJournalMapperTest {

    private fun log(
        eventType: String = "FEEDING",
        date: String = "2026-10-29",
        foodType: String? = null,
        amount: Double? = null,
        notes: String? = null
    ) = LogEntryEntity(
        id = 5L, parentId = 1L, parentType = "ANIMAL", eventType = eventType,
        date = date, time = "18:00", foodType = foodType, amountOffered = amount, notes = notes
    )

    @Test
    fun feedingEntry_buildsTitleAndSubtitle() {
        val item = log(foodType = "Dieta dla gekonów", amount = 2.0).toCareJournalItem()!!

        assertEquals(CareEventType.FEEDING, item.type)
        assertEquals("Karmienie", item.title)
        assertEquals("Dieta dla gekonów · 2 g", item.subtitle)
        assertEquals(LocalDate.of(2026, 10, 29), item.date)
        assertEquals("29 paź", item.formattedDate)
        assertEquals("PAŹDZIERNIK 2026", item.monthHeader)
    }

    @Test
    fun newEventTypes_haveTitles() {
        assertEquals("Zraszanie", log(eventType = "MISTING").toCareJournalItem()!!.title)
        assertEquals("Zdrowie", log(eventType = "HEALTH").toCareJournalItem()!!.title)
        assertEquals("Pomiar", log(eventType = "MEASUREMENT").toCareJournalItem()!!.title)
    }

    @Test
    fun weightEntry_showsWeightInSubtitle() {
        val item = log(eventType = "WEIGHT").copy(measuredWeight = 42.5).toCareJournalItem()!!

        assertEquals("42,5 g", item.subtitle)
    }

    @Test
    fun measurementEntry_showsTemperatureAndHumidity() {
        val item = log(eventType = "MEASUREMENT")
            .copy(measuredTemperature = 24.6, measuredHumidity = 76).toCareJournalItem()!!

        assertEquals("24,6 °C · 76%", item.subtitle)
    }

    @Test
    fun entryWithoutDetails_hasEmptySubtitle() {
        assertEquals("", log(eventType = "SHEDDING").toCareJournalItem()!!.subtitle)
    }

    @Test
    fun unknownEventType_fallsBackToOther() {
        val item = log(eventType = "SOMETHING_NEW", notes = "Uwaga").toCareJournalItem()!!

        assertEquals(CareEventType.OTHER, item.type)
        assertEquals("Wpis", item.title)
        assertEquals("Uwaga", item.subtitle)
    }

    @Test
    fun invalidDate_isSkipped() {
        assertNull(log(date = "wczoraj").toCareJournalItem())
    }

    @Test
    fun animalEntityMapsToDomain() {
        val entity = AnimalEntity(
            id = 2L, terrariumId = 3L, name = "Fern", species = "Gekon", scientificName = "C. ciliatus",
            birthDate = "2023-03-14", sex = "FEMALE", currentWeight = 42.0, joinedDate = "2023-06-01",
            notes = "n", photoUri = "/p.jpg",
            baskingTemp = 0.0, warmSideTemp = 0.0, coolSideTemp = 0.0, nightTemp = 0.0,
            minHumidity = 0, maxHumidity = 0
        )

        val domain = entity.toDomainModel()

        assertEquals(2L, domain.id)
        assertEquals(3L, domain.terrariumId)
        assertEquals("Fern", domain.name)
        assertEquals("/p.jpg", domain.photoUri)
        assertEquals("n", domain.notes)
    }
}
