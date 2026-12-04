package com.example.terrariumcare.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.terrariumcare.data.local.AppDatabase
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AnimalDaoTest {

    private lateinit var database: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() {
        database.close()
    }

    private fun terrarium() = TerrariumEntity(
        name = "Leśna oaza", habitatType = "Tropikalne", location = "Salon",
        width = 60, depth = 45, height = 90
    )

    private fun animal(terrariumId: Long?) = AnimalEntity(
        terrariumId = terrariumId, name = "Fern", species = "Gekon orzęsiony",
        scientificName = "Correlophus ciliatus", birthDate = "2023-03-01", sex = "FEMALE",
        currentWeight = 42.0, joinedDate = "2023-06-01"
    )

    @Test
    fun deletingTerrarium_keepsAnimalWithoutTerrarium() = runTest {
        val terrariumId = database.terrariumDao().insertTerrarium(terrarium())
        database.animalDao().insertAnimal(animal(terrariumId))

        database.terrariumDao().deleteTerrarium(database.terrariumDao().getTerrariumById(terrariumId)!!)

        val animals = database.animalDao().getAllAnimals().first()
        assertEquals(1, animals.size)
        assertNull(animals.single().terrariumId)
    }
}
