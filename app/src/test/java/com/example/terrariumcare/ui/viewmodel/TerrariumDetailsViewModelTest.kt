package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.repository.AnimalRepository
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

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = FakeTerrariumDao()
        animalDao = FakeAnimalDao()
        images = FakeImageStorageManager()
        repository = TerrariumRepository(dao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(id: Long) =
        TerrariumDetailsViewModel(
            repository,
            AnimalRepository(animalDao, FakeLogEntryDao()),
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
}
