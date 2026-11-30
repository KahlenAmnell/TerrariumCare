package com.example.terrariumcare.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.terrariumcare.data.local.AppDatabase
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TerrariumDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: TerrariumDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.terrariumDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    private fun terrarium(name: String = "Leśna oaza") = TerrariumEntity(
        name = name, habitatType = "Tropikalne", location = "Salon",
        width = 60, depth = 45, height = 90,
        targetTempMin = 22.0, targetTempMax = 26.0,
        targetHumidityMin = 65, targetHumidityMax = 80
    )

    @Test
    fun insert_generatesIdAndPersistsAllFields() = runTest {
        val id = dao.insertTerrarium(terrarium())

        assertNotEquals(0L, id)
        assertEquals(terrarium().copy(id = id), dao.getTerrariumById(id))
    }

    @Test
    fun getTerrariumById_returnsNullForMissingId() = runTest {
        assertNull(dao.getTerrariumById(999L))
    }

    @Test
    fun update_changesExistingRow() = runTest {
        val id = dao.insertTerrarium(terrarium())

        dao.updateTerrarium(terrarium("Nowa nazwa").copy(id = id, photoUri = "/img.jpg"))

        val result = dao.getTerrariumById(id)
        assertEquals("Nowa nazwa", result?.name)
        assertEquals("/img.jpg", result?.photoUri)
        assertEquals(1, dao.getAllTerrariums().first().size)
    }

    @Test
    fun getAllTerrariums_emitsAllInsertedRows() = runTest {
        dao.insertTerrarium(terrarium("A"))
        dao.insertTerrarium(terrarium("B"))

        assertEquals(listOf("A", "B"), dao.getAllTerrariums().first().map { it.name })
    }

    @Test
    fun observeTerrariumById_emitsNullAfterDelete() = runTest {
        val id = dao.insertTerrarium(terrarium())
        assertEquals("Leśna oaza", dao.observeTerrariumById(id).first()?.name)

        dao.deleteTerrariumById(id)

        assertNull(dao.observeTerrariumById(id).first())
    }

    @Test
    fun deleteTerrarium_removesOnlyThatRow() = runTest {
        val keepId = dao.insertTerrarium(terrarium("Zostaje"))
        val removeId = dao.insertTerrarium(terrarium("Znika"))

        dao.deleteTerrarium(terrarium("Znika").copy(id = removeId))

        assertEquals(listOf(keepId), dao.getAllTerrariums().first().map { it.id })
    }
}
