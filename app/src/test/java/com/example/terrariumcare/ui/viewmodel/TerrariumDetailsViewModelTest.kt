package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.LogRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.testing.FakeAnimalDao
import com.example.terrariumcare.testing.FakeLogEntryDao
import com.example.terrariumcare.testing.FakeImageStorageManager
import com.example.terrariumcare.testing.FakeTerrariumDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking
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
class TerrariumDetailsViewModelTest {

    private lateinit var dao: FakeTerrariumDao
    private lateinit var animalDao: FakeAnimalDao
    private lateinit var images: FakeImageStorageManager
    private lateinit var repository: TerrariumRepository
    private lateinit var logDao: FakeLogEntryDao

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = FakeTerrariumDao()
        animalDao = FakeAnimalDao()
        images = FakeImageStorageManager()
        repository = TerrariumRepository(dao)
        logDao = FakeLogEntryDao()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(id: Long) =
        TerrariumDetailsViewModel(
            repository,
            AnimalRepository(animalDao, logDao),
            LogRepository(logDao, animalDao),
            images,
            SavedStateHandle(mapOf("terrariumId" to id))
        )

    private suspend fun seed(photo: String? = null): Long = repository.insertTerrarium(
        TerrariumEntity(
            name = "Leśna oaza", habitatType = "Tropikalne", location = "Salon",
            width = 60, depth = 45, height = 90, photoUri = photo
        )
    )

    @Test
    fun terrarium_emitsMappedDomainModel() = runBlocking {
        val id = seed()
        val vm = viewModel(id)
        // stateIn(WhileSubscribed) potrzebuje subskrybenta
        val job = vm.terrarium.onEach { }.launchIn(kotlinx.coroutines.CoroutineScope(Dispatchers.Main))

        val terrarium = vm.terrarium.first { it != null }

        assertEquals("Leśna oaza", terrarium?.name)
        assertEquals("60 × 45 × 90 cm", terrarium?.formattedDimensions)
        job.cancel()
    }

    @Test
    fun terrarium_emitsNullForMissingId() = runBlocking {
        val vm = viewModel(999L)
        val job = vm.terrarium.onEach { }.launchIn(kotlinx.coroutines.CoroutineScope(Dispatchers.Main))

        assertNull(vm.terrarium.value)
        job.cancel()
    }

    @Test
    fun deleteTerrarium_removesRowDeletesPhotoCopyAndCallsBack() = runBlocking {
        val id = seed(photo = "/files/images/a.jpg")
        var called = false

        viewModel(id).deleteTerrarium { called = true }

        assertTrue(called)
        assertNull(repository.getTerrariumById(id))
        assertEquals(listOf<String?>("/files/images/a.jpg"), images.deleted)
    }

    @Test
    fun residents_containsOnlyAnimalsOfThisTerrariumSortedByName() = runBlocking {
        val id = seed()
        animalDao.animals.value = listOf(
            animal(1L, id, "Moss"), animal(2L, id, "Fern"), animal(3L, id + 1, "Ochre"), animal(4L, null, "Rex")
        )
        val vm = viewModel(id)
        val job = vm.residents.onEach { }.launchIn(kotlinx.coroutines.CoroutineScope(Dispatchers.Main))

        assertEquals(listOf("Fern", "Moss"), vm.residents.value.map { it.name })
        job.cancel()
    }

    @Test
    fun assignableAnimals_areAnimalsOutsideThisTerrariumWithTheirCurrentTerrariumName() = runBlocking {
        val id = seed()
        val otherId = repository.insertTerrarium(
            TerrariumEntity(name = "Pustynia", habitatType = "Suche", location = "Pokój", width = 40, depth = 40, height = 40)
        )
        animalDao.animals.value = listOf(
            animal(1L, id, "Fern"), animal(2L, otherId, "Ochre"), animal(3L, null, "Moss")
        )
        val vm = viewModel(id)
        val job = vm.assignableAnimals.onEach { }.launchIn(kotlinx.coroutines.CoroutineScope(Dispatchers.Main))

        val items = vm.assignableAnimals.value

        assertEquals(listOf("Moss", "Ochre"), items.map { it.animal.name })
        assertNull(items.first { it.animal.name == "Moss" }.currentTerrariumName)
        assertEquals("Pustynia", items.first { it.animal.name == "Ochre" }.currentTerrariumName)
        job.cancel()
    }

    @Test
    fun assignAnimal_movesAnimalToThisTerrarium() = runBlocking {
        val id = seed()
        animalDao.animals.value = listOf(animal(1L, null, "Moss"))

        viewModel(id).assignAnimal(1L)

        assertEquals(id, animalDao.animals.value.single().terrariumId)
    }

    @Test
    fun getAssignmentIssues_reportsClimateMismatch() = runBlocking {
        val id = repository.insertTerrarium(
            TerrariumEntity(
                name = "Chłodne", habitatType = "Suche", location = "Pokój", width = 60, depth = 45, height = 90,
                targetTempMin = 18.0, targetTempMax = 32.0
            )
        )
        animalDao.animals.value = listOf(animal(1L, null, "Moss").copy(baskingTemp = 26.0))

        val issues = viewModel(id).getAssignmentIssues(1L)

        assertEquals(1, issues.size)
    }

    @Test
    fun getAssignmentIssues_isEmptyWhenAnimalHasNoRequirements() = runBlocking {
        val id = seed()
        animalDao.animals.value = listOf(animal(1L, null, "Moss"))

        assertTrue(viewModel(id).getAssignmentIssues(1L).isEmpty())
    }

    private fun animal(id: Long, terrariumId: Long?, name: String) = AnimalEntity(
        id = id, terrariumId = terrariumId, name = name, species = "Gekon", scientificName = "C. ciliatus",
        birthDate = "2023-03-01", sex = "FEMALE", currentWeight = 42.0, joinedDate = "2023-06-01"
    )

    @Test
    fun deleteTerrarium_withoutPhoto_stillDeletesRow() = runBlocking {
        val id = seed(photo = null)

        viewModel(id).deleteTerrarium {}

        assertNull(repository.getTerrariumById(id))
    }

    @Test
    fun saveMeasurement_storesTemperatureForThisTerrarium() = runBlocking {
        val id = seed()

        viewModel(id).saveMeasurement(true, "24,6")

        val saved = logDao.logs.value.single()
        assertEquals(id, saved.parentId)
        assertEquals("TERRARIUM", saved.parentType)
        assertEquals("MEASUREMENT", saved.eventType)
        assertEquals(24.6, saved.measuredTemperature!!, 0.0)
        assertNull(saved.measuredHumidity)
    }

    @Test
    fun saveMeasurement_storesHumidity() = runBlocking {
        val id = seed()

        viewModel(id).saveMeasurement(false, "76")

        val saved = logDao.logs.value.single()
        assertEquals(76, saved.measuredHumidity)
        assertNull(saved.measuredTemperature)
    }

    @Test
    fun saveMeasurement_ignoresInvalidValue() = runBlocking {
        val id = seed()
        val vm = viewModel(id)

        vm.saveMeasurement(true, "abc")
        vm.saveMeasurement(false, "150")

        assertTrue(logDao.logs.value.isEmpty())
    }

    @Test
    fun climate_showsLatestSavedMeasurement() = runBlocking {
        val id = seed()
        val vm = viewModel(id)
        val job = vm.climate.onEach { }.launchIn(kotlinx.coroutines.CoroutineScope(Dispatchers.Main))

        vm.saveMeasurement(true, "25")
        vm.saveMeasurement(false, "70")

        assertEquals(25.0, vm.climate.value.temperature!!, 0.0)
        assertEquals(70, vm.climate.value.humidity)
        job.cancel()
    }

    @Test
    fun careJournal_listsOnlyThisTerrariumsEntries() = runBlocking {
        val id = seed()
        val vm = viewModel(id)
        val job = vm.careJournal.onEach { }.launchIn(kotlinx.coroutines.CoroutineScope(Dispatchers.Main))

        vm.saveMeasurement(true, "24")
        logDao.logs.value = logDao.logs.value + com.example.terrariumcare.data.local.entities.LogEntryEntity(
            id = 99, parentId = id + 1, parentType = "TERRARIUM", eventType = "MISTING",
            date = "2026-10-31", time = "08:00"
        )

        assertEquals(1, vm.careJournal.value.size)
        assertEquals("Pomiar", vm.careJournal.value.single().title)
        job.cancel()
    }
}
