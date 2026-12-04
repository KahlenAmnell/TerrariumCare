package com.example.terrariumcare.data.repository

import com.example.terrariumcare.data.local.dao.AnimalDao
import com.example.terrariumcare.data.local.dao.LogEntryDao
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.LogEntryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AnimalRepository @Inject constructor(
    private val animalDao: AnimalDao,
    private val logEntryDao: LogEntryDao
) {
    val allAnimals: Flow<List<AnimalEntity>> = animalDao.getAllAnimals()

    suspend fun addAnimal(animal: AnimalEntity) {
        animalDao.insertAnimal(animal)
    }

    suspend fun assignToTerrarium(animal: AnimalEntity, terrariumId: Long) {
        animalDao.updateAnimal(animal.copy(terrariumId = terrariumId))
    }

    suspend fun updateAnimal(animal: AnimalEntity) {
        animalDao.updateAnimal(animal)
    }

    suspend fun getAnimalById(id: Long): AnimalEntity? = animalDao.getAnimalById(id)

    suspend fun deleteAnimal(animal: AnimalEntity) {
        logEntryDao.deleteLogsForParent(animal.id, "ANIMAL")
        animalDao.deleteAnimal(animal)
    }

    fun observeAnimalsForTerrarium(terrariumId: Long): Flow<List<AnimalEntity>> =
        animalDao.getAnimalsForTerrarium(terrariumId)

    fun observeAnimalById(id: Long): Flow<AnimalEntity?> = animalDao.observeAnimalById(id)

    fun observeLogsForAnimal(animalId: Long): Flow<List<LogEntryEntity>> =
        logEntryDao.getLogsForAnimal(animalId)
}
