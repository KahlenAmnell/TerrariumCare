package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.LogEntryEntity
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.testing.FakeAnimalDao
import com.example.terrariumcare.testing.FakeLogEntryDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnimalProfileViewModelTest {

    private lateinit var animalDao: FakeAnimalDao
    private lateinit var logDao: FakeLogEntryDao
    private lateinit var repository: AnimalRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        animalDao = FakeAnimalDao()
        logDao = FakeLogEntryDao()
        repository = AnimalRepository(animalDao, logDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun animal(id: Long = 1L) = AnimalEntity(
        id = id, terrariumId = 1L, name = "Fern", species = "Gekon", scientificName = "C. ciliatus",
        birthDate = "2023-03-14", sex = "FEMALE", currentWeight = 42.0, joinedDate = "2023-06-01",
        baskingTemp = 0.0, warmSideTemp = 0.0, coolSideTemp = 0.0, nightTemp = 0.0,
        minHumidity = 0, maxHumidity = 0
    )

    private fun log(id: Long, type: String, date: String, parentId: Long = 1L, parentType: String = "ANIMAL") =
        LogEntryEntity(id = id, parentId = parentId, parentType = parentType, eventType = type, date = date, time = "12:00")

    private fun viewModel(id: Long): AnimalProfileViewModel {
        val vm = AnimalProfileViewModel(repository, SavedStateHandle(mapOf("animalId" to id)))
        vm.animal.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))
        vm.careJournal.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))
        return vm
    }

    @Test
    fun animal_emitsMappedDomainModel() {
        animalDao.animals.value = listOf(animal())

        assertEquals("Fern", viewModel(1L).animal.value?.name)
    }

    @Test
    fun animal_isNullForMissingId() {
        assertNull(viewModel(99L).animal.value)
    }

    @Test
    fun careJournal_isEmptyWithoutLogs() {
        assertTrue(viewModel(1L).careJournal.value.isEmpty())
    }

    @Test
    fun careJournal_containsOnlyThisAnimalsLogsNewestFirstAndSkipsBadDates() {
        logDao.logs.value = listOf(
            log(1, "FEEDING", "2026-10-24"),
            log(2, "WEIGHT", "2026-10-28"),
            log(3, "SHEDDING", "2026-10-25"),
            log(4, "FEEDING", "2026-10-30", parentId = 2L),
            log(5, "FEEDING", "2026-10-30", parentType = "TERRARIUM"),
            log(6, "FEEDING", "zła-data")
        )

        val ids = viewModel(1L).careJournal.value.map { it.id }

        assertEquals(listOf(2L, 3L, 1L), ids)
    }
}
