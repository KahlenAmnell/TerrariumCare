package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.terrariumcare.data.local.entities.LogEntryEntity
import com.example.terrariumcare.data.mappers.toCareJournalItem
import com.example.terrariumcare.data.mappers.toDomainModel
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.LogRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.domain.compatibility.AnimalRequirements
import com.example.terrariumcare.domain.compatibility.CompatibilityIssue
import com.example.terrariumcare.domain.compatibility.checkCompatibility
import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.data.local.enums.LogParentType
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.domain.model.CareJournalItem
import com.example.terrariumcare.domain.model.ClimateReadings
import com.example.terrariumcare.domain.model.latestClimate
import com.example.terrariumcare.domain.model.parseReading
import com.example.terrariumcare.domain.model.Terrarium
import com.example.terrariumcare.utils.ImageStorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

data class AssignableAnimal(
    val animal: Animal,
    val currentTerrariumName: String?
)

@HiltViewModel
class TerrariumDetailsViewModel @Inject constructor(
    private val repository: TerrariumRepository,
    private val animalRepository: AnimalRepository,
    private val logRepository: LogRepository,
    private val imageStorageManager: ImageStorageManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val terrariumId: Long = checkNotNull(savedStateHandle["terrariumId"])

    val terrarium: StateFlow<Terrarium?> = repository.observeTerrariumById(terrariumId)
        .map { it?.toDomainModel() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val assignableAnimals: StateFlow<List<AssignableAnimal>> = combine(
        animalRepository.allAnimals,
        repository.allTerrariums
    ) { animals, terrariums ->
        val namesById = terrariums.associate { it.id to it.name }
        animals
            .filter { it.terrariumId != terrariumId }
            .sortedBy { it.name.lowercase() }
            .map { AssignableAnimal(it.toDomainModel(), it.terrariumId?.let(namesById::get)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val residents: StateFlow<List<Animal>> = animalRepository.observeAnimalsForTerrarium(terrariumId)
        .map { animals -> animals.sortedBy { it.name.lowercase() }.map { it.toDomainModel() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentLogs: StateFlow<List<LogEntryEntity>> = logRepository.observeLogsForTerrarium(terrariumId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val careJournal: StateFlow<List<CareJournalItem>> = recentLogs
        .map { logs -> logs.mapNotNull { it.toCareJournalItem() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val climate: StateFlow<ClimateReadings> = recentLogs
        .map { latestClimate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ClimateReadings())

    fun saveMeasurement(isTemperature: Boolean, text: String) {
        val value = parseReading(isTemperature, text) ?: return
        viewModelScope.launch {
            logRepository.addEntry(
                LogEntryEntity(
                    parentId = terrariumId,
                    parentType = LogParentType.TERRARIUM.name,
                    eventType = CareEventType.MEASUREMENT.name,
                    date = LocalDate.now().toString(),
                    time = LocalTime.now().toString().take(5),
                    measuredTemperature = if (isTemperature) value else null,
                    measuredHumidity = if (isTemperature) null else value.toInt()
                )
            )
        }
    }

    suspend fun getAssignmentIssues(animalId: Long): List<CompatibilityIssue> {
        val animal = findAnimal(animalId) ?: return emptyList()
        val terrarium = repository.getTerrariumById(terrariumId) ?: return emptyList()
        return checkCompatibility(
            AnimalRequirements(
                nightTemp = animal.nightTemp,
                baskingTemp = animal.baskingTemp,
                minHumidity = animal.minHumidity,
                maxHumidity = animal.maxHumidity
            ),
            terrarium
        )
    }

    fun assignAnimal(animalId: Long) {
        viewModelScope.launch {
            val animal = findAnimal(animalId) ?: return@launch
            animalRepository.assignToTerrarium(animal, terrariumId)
        }
    }

    private suspend fun findAnimal(animalId: Long) =
        animalRepository.allAnimals.first().firstOrNull { it.id == animalId }

    fun deleteTerrarium(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val photoPath = repository.getTerrariumById(terrariumId)?.photoUri
            repository.deleteTerrariumById(terrariumId)
            imageStorageManager.deleteImageFromInternalStorage(photoPath)
            onDeleted()
        }
    }
}
