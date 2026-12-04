package com.example.terrariumcare.data.repository

import com.example.terrariumcare.data.local.dao.AnimalDao
import com.example.terrariumcare.data.local.dao.LogEntryDao
import com.example.terrariumcare.data.local.entities.LogEntryEntity
import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.data.local.enums.LogParentType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class LogRepository @Inject constructor(
    private val logEntryDao: LogEntryDao,
    private val animalDao: AnimalDao
) {
    fun observeLogsForAnimal(animalId: Long): Flow<List<LogEntryEntity>> =
        logEntryDao.getLogsForParent(animalId, LogParentType.ANIMAL.name)

    fun observeLogsForTerrarium(terrariumId: Long): Flow<List<LogEntryEntity>> =
        logEntryDao.getLogsForParent(terrariumId, LogParentType.TERRARIUM.name)

    fun observeTerrariumMeasurements(): Flow<List<LogEntryEntity>> =
        logEntryDao.getTerrariumMeasurements()

    suspend fun getLatestMeasurement(terrariumId: Long): LogEntryEntity? =
        logEntryDao.getLatestMeasurement(terrariumId, LogParentType.TERRARIUM.name)

    suspend fun addEntry(entry: LogEntryEntity): Long {
        val id = logEntryDao.insertLogEntry(entry)
        if (entry.isAnimalWeighing()) updateCurrentWeightIfNewest(entry.parentId, id)
        return id
    }

    private suspend fun updateCurrentWeightIfNewest(animalId: Long, insertedId: Long) {
        val newest = logEntryDao.getLogsForAnimal(animalId).first()
            .filter { it.isAnimalWeighing() }
            .maxWithOrNull(compareBy({ it.date }, { it.time }, { it.id }))
        val weight = newest?.measuredWeight ?: return
        if (newest.id != insertedId) return
        val animal = animalDao.getAnimalById(animalId) ?: return
        animalDao.updateAnimal(animal.copy(currentWeight = weight))
    }

    private fun LogEntryEntity.isAnimalWeighing() =
        parentType == LogParentType.ANIMAL.name &&
            eventType == CareEventType.WEIGHT.name &&
            measuredWeight != null
}
