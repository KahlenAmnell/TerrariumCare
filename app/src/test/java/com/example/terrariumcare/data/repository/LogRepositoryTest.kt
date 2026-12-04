package com.example.terrariumcare.data.repository

import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.LogEntryEntity
import com.example.terrariumcare.testing.FakeAnimalDao
import com.example.terrariumcare.testing.FakeLogEntryDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LogRepositoryTest {

    private lateinit var logDao: FakeLogEntryDao
    private lateinit var animalDao: FakeAnimalDao
    private lateinit var repository: LogRepository

    @Before
    fun setUp() {
        logDao = FakeLogEntryDao()
        animalDao = FakeAnimalDao()
        repository = LogRepository(logDao, animalDao)
        animalDao.animals.value = listOf(
            AnimalEntity(
                id = 1L, terrariumId = 1L, name = "Fern", species = "Gekon", scientificName = "C. ciliatus",
                birthDate = "2023-03-01", sex = "FEMALE", currentWeight = 40.0, joinedDate = "2023-06-01"
            )
        )
    }

    private fun entry(
        id: Long,
        type: String,
        date: String = "2026-10-30",
        parentId: Long = 1L,
        parentType: String = "ANIMAL",
        weight: Double? = null
    ) = LogEntryEntity(
        id = id, parentId = parentId, parentType = parentType, eventType = type,
        date = date, time = "12:00", measuredWeight = weight
    )

    @Test
    fun addEntry_storesEntryAndReturnsId() = runBlocking {
        val id = repository.addEntry(entry(5L, "FEEDING"))

        assertEquals(5L, id)
        assertEquals(listOf(5L), repository.observeLogsForAnimal(1L).first().map { it.id })
    }

    @Test
    fun observeLogs_separatesAnimalsAndTerrariums() = runBlocking {
        repository.addEntry(entry(1L, "FEEDING"))
        repository.addEntry(entry(2L, "MISTING", parentType = "TERRARIUM"))

        assertEquals(listOf(1L), repository.observeLogsForAnimal(1L).first().map { it.id })
        assertEquals(listOf(2L), repository.observeLogsForTerrarium(1L).first().map { it.id })
    }

    @Test
    fun weighing_updatesCurrentWeightOfAnimal() = runBlocking {
        repository.addEntry(entry(1L, "WEIGHT", weight = 44.0))

        assertEquals(44.0, animalDao.animals.value.single().currentWeight, 0.0)
    }

    @Test
    fun olderWeighing_doesNotOverwriteNewerWeight() = runBlocking {
        repository.addEntry(entry(1L, "WEIGHT", date = "2026-10-30", weight = 44.0))

        repository.addEntry(entry(2L, "WEIGHT", date = "2026-10-01", weight = 39.0))

        assertEquals(44.0, animalDao.animals.value.single().currentWeight, 0.0)
    }

    @Test
    fun otherEvents_doNotChangeWeight() = runBlocking {
        repository.addEntry(entry(1L, "FEEDING", weight = 99.0))

        assertEquals(40.0, animalDao.animals.value.single().currentWeight, 0.0)
    }

    @Test
    fun getLatestMeasurement_returnsNewestMeasurementOfTerrarium() = runBlocking {
        repository.addEntry(
            entry(1L, "MEASUREMENT", parentType = "TERRARIUM").copy(measuredTemperature = 24.0)
        )

        assertEquals(24.0, repository.getLatestMeasurement(1L)?.measuredTemperature)
    }
}
