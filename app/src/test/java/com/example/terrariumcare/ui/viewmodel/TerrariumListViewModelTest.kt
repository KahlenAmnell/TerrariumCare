package com.example.terrariumcare.ui.viewmodel

import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.LogRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.data.local.entities.LogEntryEntity
import com.example.terrariumcare.testing.FakeAnimalDao
import com.example.terrariumcare.testing.FakeLogEntryDao
import com.example.terrariumcare.testing.FakeTerrariumDao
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TerrariumListViewModelTest {

    private lateinit var dao: FakeTerrariumDao
    private lateinit var animalDao: FakeAnimalDao
    private lateinit var logDao: FakeLogEntryDao
    private lateinit var viewModel: TerrariumListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = FakeTerrariumDao()
        animalDao = FakeAnimalDao()
        logDao = FakeLogEntryDao()
        viewModel = TerrariumListViewModel(
            TerrariumRepository(dao),
            AnimalRepository(animalDao, logDao),
            LogRepository(logDao, animalDao)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun entity(id: Long, name: String) = TerrariumEntity(
        id = id, name = name, habitatType = "T", location = "L", width = 1, depth = 1, height = 1
    )

    private fun animal(id: Long, terrariumId: Long?) = AnimalEntity(
        id = id, terrariumId = terrariumId, name = "A$id", species = "Gekon", scientificName = "C. ciliatus",
        birthDate = "2023-03-01", sex = "FEMALE", currentWeight = 42.0, joinedDate = "2023-06-01"
    )

    @Test
    fun residentCounts_countsAnimalsPerTerrariumAndIgnoresUnassigned() {
        val job = viewModel.residentCounts.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))

        animalDao.animals.value = listOf(animal(1, 1), animal(2, 1), animal(3, 2), animal(4, null))

        assertEquals(mapOf(1L to 2, 2L to 1), viewModel.residentCounts.value)
        job.cancel()
    }

    @Test
    fun residentCounts_updatesWhenAnimalIsAdded() {
        val job = viewModel.residentCounts.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))
        animalDao.animals.value = listOf(animal(1, 1))

        animalDao.animals.value = animalDao.animals.value + animal(2, 1)

        assertEquals(2, viewModel.residentCounts.value[1L])
        job.cancel()
    }

    @Test
    fun terrariums_startsEmpty() {
        val job = viewModel.terrariums.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))

        assertTrue(viewModel.terrariums.value.isEmpty())
        job.cancel()
    }

    @Test
    fun terrariums_reflectsRepositoryChanges() {
        val job = viewModel.terrariums.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))

        dao.terrariums.value = listOf(entity(1, "A"), entity(2, "B"))

        assertEquals(listOf("A", "B"), viewModel.terrariums.value.map { it.name })
        job.cancel()
    }

    @Test
    fun deleteTerrarium_removesItFromList() {
        val job = viewModel.terrariums.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))
        dao.terrariums.value = listOf(entity(1, "A"), entity(2, "B"))

        viewModel.deleteTerrarium(entity(1, "A"))

        assertEquals(listOf("B"), viewModel.terrariums.value.map { it.name })
        job.cancel()
    }

    private fun measurement(id: Long, terrariumId: Long, date: String, temp: Double? = null, humidity: Int? = null) =
        LogEntryEntity(
            id = id, parentId = terrariumId, parentType = "TERRARIUM", eventType = "MEASUREMENT",
            date = date, time = "08:00", measuredTemperature = temp, measuredHumidity = humidity
        )

    @Test
    fun climate_groupsLatestReadingsPerTerrarium() {
        val job = viewModel.climate.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))

        logDao.logs.value = listOf(
            measurement(1, 1, "2026-10-30", temp = 24.0),
            measurement(2, 1, "2026-10-31", temp = 25.5, humidity = 70),
            measurement(3, 2, "2026-10-31", humidity = 80)
        )

        assertEquals(25.5, viewModel.climate.value.getValue(1).temperature!!, 0.0)
        assertEquals(70, viewModel.climate.value.getValue(1).humidity)
        assertEquals(80, viewModel.climate.value.getValue(2).humidity)
        assertEquals(null, viewModel.climate.value.getValue(2).temperature)
        job.cancel()
    }

    @Test
    fun climate_isEmptyWithoutMeasurements() {
        val job = viewModel.climate.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))

        assertTrue(viewModel.climate.value.isEmpty())
        job.cancel()
    }
}
