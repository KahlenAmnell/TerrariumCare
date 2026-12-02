package com.example.terrariumcare.data.repository

import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.testing.FakeAnimalDao
import com.example.terrariumcare.testing.FakeLogEntryDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AnimalRepositoryTest {

    private lateinit var animalDao: FakeAnimalDao
    private lateinit var repository: AnimalRepository

    @Before
    fun setUp() {
        animalDao = FakeAnimalDao()
        repository = AnimalRepository(animalDao, FakeLogEntryDao())
    }

    @Test
    fun allAnimals_isEmptyWhenNoAnimalsExist() = runBlocking {
        assertTrue(repository.allAnimals.first().isEmpty())
    }

    @Test
    fun allAnimals_returnsAnimalsFromAllTerrariums() = runBlocking {
        animalDao.insertAnimal(animal(id = 1L, terrariumId = 1L, name = "Fern"))
        animalDao.insertAnimal(animal(id = 2L, terrariumId = 2L, name = "Ochre"))

        val result = repository.allAnimals.first()

        assertEquals(listOf("Fern", "Ochre"), result.map { it.name })
    }

    @Test
    fun addAnimal_makesAnimalVisibleInAllAnimals() = runBlocking {
        repository.addAnimal(animal(id = 5L, terrariumId = 1L, name = "Olive"))

        assertEquals(listOf("Olive"), repository.allAnimals.first().map { it.name })
    }

    @Test
    fun allAnimals_returnsAnimalWithoutClimateRequirements() = runBlocking {
        animalDao.insertAnimal(
            AnimalEntity(
                id = 1L, terrariumId = 1L, name = "Olive", species = "Własny gatunek",
                scientificName = "", birthDate = "2025-05-01", sex = "UNKNOWN",
                currentWeight = 18.0, joinedDate = "2026-10-31"
            )
        )

        val saved = repository.allAnimals.first().single()

        assertNull(saved.baskingTemp)
        assertNull(saved.nightTemp)
        assertNull(saved.minHumidity)
        assertNull(saved.maxHumidity)
    }

    private fun animal(id: Long, terrariumId: Long, name: String) = AnimalEntity(
        id = id,
        terrariumId = terrariumId,
        name = name,
        species = "Gekon orzęsiony",
        scientificName = "Correlophus ciliatus",
        birthDate = "2023-01-01",
        sex = "FEMALE",
        currentWeight = 42.0,
        joinedDate = "2023-03-01",
        baskingTemp = 28.0,
        warmSideTemp = 26.0,
        coolSideTemp = 22.0,
        nightTemp = 20.0,
        minHumidity = 60,
        maxHumidity = 80
    )
}
