package com.example.terrariumcare.ui.viewmodel

import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnimalListViewModelTest {

    private lateinit var animalDao: FakeAnimalDao
    private lateinit var terrariumDao: FakeTerrariumDao
    private lateinit var viewModel: AnimalListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        animalDao = FakeAnimalDao()
        terrariumDao = FakeTerrariumDao()
        viewModel = AnimalListViewModel(
            AnimalRepository(animalDao, FakeLogEntryDao()),
            TerrariumRepository(terrariumDao)
        )
        viewModel.uiState.onEach { }.launchIn(CoroutineScope(Dispatchers.Main))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun terrarium(id: Long, name: String) = TerrariumEntity(
        id = id, name = name, habitatType = "Tropikalne", location = "Salon",
        width = 40, depth = 40, height = 60
    )

    private fun animal(id: Long, terrariumId: Long?, name: String) = AnimalEntity(
        id = id, terrariumId = terrariumId, name = name, species = "Gekon", scientificName = "C. ciliatus",
        birthDate = "2023-03-14", sex = "FEMALE", currentWeight = 42.0, joinedDate = "2023-06-01",
        baskingTemp = 0.0, warmSideTemp = 0.0, coolSideTemp = 0.0, nightTemp = 0.0,
        minHumidity = 0, maxHumidity = 0
    )

    @Test
    fun uiState_isEmptyWhenThereAreNoAnimals() {
        val state = viewModel.uiState.value

        assertTrue(state.items.isEmpty())
        assertEquals(0, state.animalCount)
        assertEquals(0, state.terrariumCount)
    }

    @Test
    fun uiState_attachesTerrariumNameToEachAnimal() {
        terrariumDao.terrariums.value = listOf(terrarium(1L, "Verdant canopy"), terrarium(2L, "Desert nook"))
        animalDao.animals.value = listOf(animal(1L, 1L, "Fern"), animal(2L, 2L, "Ochre"))

        val items = viewModel.uiState.value.items

        assertEquals("Verdant canopy", items.first { it.animal.name == "Fern" }.terrariumName)
        assertEquals("Desert nook", items.first { it.animal.name == "Ochre" }.terrariumName)
    }

    @Test
    fun uiState_terrariumNameIsNullWhenTerrariumIsMissing() {
        animalDao.animals.value = listOf(animal(1L, 99L, "Fern"))

        assertNull(viewModel.uiState.value.items.single().terrariumName)
    }

    @Test
    fun uiState_animalWithoutTerrariumHasNoNameAndIsNotCounted() {
        terrariumDao.terrariums.value = listOf(terrarium(1L, "A"))
        animalDao.animals.value = listOf(animal(1L, 1L, "Fern"), animal(2L, null, "Moss"))

        val state = viewModel.uiState.value

        assertNull(state.items.first { it.animal.name == "Moss" }.terrariumName)
        assertEquals(1, state.terrariumCount)
    }

    @Test
    fun uiState_sortsAnimalsByNameIgnoringCase() {
        terrariumDao.terrariums.value = listOf(terrarium(1L, "A"))
        animalDao.animals.value = listOf(animal(1L, 1L, "moss"), animal(2L, 1L, "Fern"), animal(3L, 1L, "Clover"))

        assertEquals(listOf("Clover", "Fern", "moss"), viewModel.uiState.value.items.map { it.animal.name })
    }

    @Test
    fun uiState_countsAnimalsAndTerrariumsThatHaveAnimals() {
        terrariumDao.terrariums.value = listOf(terrarium(1L, "A"), terrarium(2L, "B"), terrarium(3L, "Pusty"))
        animalDao.animals.value = listOf(animal(1L, 1L, "Fern"), animal(2L, 1L, "Moss"), animal(3L, 2L, "Ochre"))

        val state = viewModel.uiState.value

        assertEquals(3, state.animalCount)
        assertEquals(2, state.terrariumCount)
    }
}
