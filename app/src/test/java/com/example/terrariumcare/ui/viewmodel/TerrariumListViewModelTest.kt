package com.example.terrariumcare.ui.viewmodel

import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.repository.TerrariumRepository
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
    private lateinit var viewModel: TerrariumListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = FakeTerrariumDao()
        viewModel = TerrariumListViewModel(TerrariumRepository(dao))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun entity(id: Long, name: String) = TerrariumEntity(
        id = id, name = name, habitatType = "T", location = "L", width = 1, depth = 1, height = 1
    )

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
}
