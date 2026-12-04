package com.example.terrariumcare.testing

import com.example.terrariumcare.data.local.dao.AnimalDao
import com.example.terrariumcare.data.local.dao.LogEntryDao
import com.example.terrariumcare.data.local.dao.TerrariumDao
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.LogEntryEntity
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.utils.ImageStorageManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeTerrariumDao : TerrariumDao {
    val terrariums = MutableStateFlow<List<TerrariumEntity>>(emptyList())
    private var nextId = 1L

    override fun getAllTerrariums(): Flow<List<TerrariumEntity>> = terrariums

    override suspend fun getTerrariumById(terrariumId: Long): TerrariumEntity? =
        terrariums.value.find { it.id == terrariumId }

    override fun observeTerrariumById(terrariumId: Long): Flow<TerrariumEntity?> =
        terrariums.map { list -> list.find { it.id == terrariumId } }

    override suspend fun insertTerrarium(terrarium: TerrariumEntity): Long {
        val idToUse = if (terrarium.id == 0L) nextId++ else terrarium.id
        terrariums.value = terrariums.value.filterNot { it.id == idToUse } + terrarium.copy(id = idToUse)
        return idToUse
    }

    override suspend fun updateTerrarium(terrarium: TerrariumEntity) {
        terrariums.value = terrariums.value.map { if (it.id == terrarium.id) terrarium else it }
    }

    override suspend fun deleteTerrarium(terrarium: TerrariumEntity) {
        terrariums.value = terrariums.value.filterNot { it.id == terrarium.id }
    }

    override suspend fun deleteTerrariumById(terrariumId: Long) {
        terrariums.value = terrariums.value.filterNot { it.id == terrariumId }
    }
}

class FakeImageStorageManager : ImageStorageManager {
    val saved = mutableListOf<String>()
    val deleted = mutableListOf<String?>()

    override fun saveImageToInternalStorage(sourceUriString: String): String? {
        saved += sourceUriString
        return "internal/$sourceUriString"
    }

    override fun deleteImageFromInternalStorage(filePath: String?): Boolean {
        deleted += filePath
        return true
    }
}

class FakeAnimalDao : AnimalDao {
    val animals = MutableStateFlow<List<AnimalEntity>>(emptyList())

    override fun getAllAnimals(): Flow<List<AnimalEntity>> = animals

    override fun getAnimalsForTerrarium(terrariumId: Long): Flow<List<AnimalEntity>> =
        animals.map { list -> list.filter { it.terrariumId == terrariumId } }

    override suspend fun getAnimalById(animalId: Long): AnimalEntity? =
        animals.value.find { it.id == animalId }

    override fun observeAnimalById(animalId: Long): Flow<AnimalEntity?> =
        animals.map { list -> list.find { it.id == animalId } }

    override suspend fun insertAnimal(animal: AnimalEntity) {
        animals.value = animals.value.filterNot { it.id == animal.id } + animal
    }

    override suspend fun updateAnimal(animal: AnimalEntity) {
        animals.value = animals.value.map { if (it.id == animal.id) animal else it }
    }

    override suspend fun deleteAnimal(animal: AnimalEntity) {
        animals.value = animals.value.filterNot { it.id == animal.id }
    }
}

class FakeLogEntryDao : LogEntryDao {
    val logs = MutableStateFlow<List<LogEntryEntity>>(emptyList())

    override fun getLogsForParent(parentId: Long, parentType: String): Flow<List<LogEntryEntity>> =
        logs.map { list -> list.filter { it.parentId == parentId && it.parentType == parentType } }

    override fun getLogsForAnimal(animalId: Long): Flow<List<LogEntryEntity>> =
        getLogsForParent(animalId, "ANIMAL")

    override fun getLogsByEventType(parentId: Long, parentType: String, eventType: String): Flow<List<LogEntryEntity>> =
        getLogsForParent(parentId, parentType).map { list -> list.filter { it.eventType == eventType } }

    override suspend fun getLogById(logId: Long): LogEntryEntity? = logs.value.find { it.id == logId }

    override suspend fun getLatestMeasurement(parentId: Long, parentType: String): LogEntryEntity? =
        logs.value.firstOrNull {
            it.parentId == parentId && it.parentType == parentType &&
                (it.measuredTemperature != null || it.measuredHumidity != null)
        }

    override fun getTerrariumMeasurements(): Flow<List<LogEntryEntity>> =
        logs.map { list ->
            list.filter {
                it.parentType == "TERRARIUM" && (it.measuredTemperature != null || it.measuredHumidity != null)
            }.sortedWith(compareByDescending<LogEntryEntity> { it.date }.thenByDescending { it.time }.thenByDescending { it.id })
        }

    override suspend fun insertLogEntry(logEntry: LogEntryEntity): Long {
        logs.value = logs.value + logEntry
        return logEntry.id
    }

    override suspend fun updateLogEntry(logEntry: LogEntryEntity) {
        logs.value = logs.value.map { if (it.id == logEntry.id) logEntry else it }
    }

    override suspend fun deleteLogEntry(logEntry: LogEntryEntity) {
        logs.value = logs.value.filterNot { it.id == logEntry.id }
    }

    override suspend fun deleteLogsForParent(parentId: Long, parentType: String) {
        logs.value = logs.value.filterNot { it.parentId == parentId && it.parentType == parentType }
    }

    override suspend fun deleteLogById(logId: Long) {
        logs.value = logs.value.filterNot { it.id == logId }
    }
}

class FakeSettingsRepository(initial: com.example.terrariumcare.data.preferences.ThemeMode = com.example.terrariumcare.data.preferences.ThemeMode.SYSTEM) :
    com.example.terrariumcare.data.preferences.SettingsRepository {
    private val mode = MutableStateFlow(initial)
    override val themeMode: kotlinx.coroutines.flow.StateFlow<com.example.terrariumcare.data.preferences.ThemeMode> = mode

    override fun setThemeMode(mode: com.example.terrariumcare.data.preferences.ThemeMode) {
        this.mode.value = mode
    }
}
