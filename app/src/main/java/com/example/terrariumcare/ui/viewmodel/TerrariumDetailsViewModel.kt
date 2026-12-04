package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.terrariumcare.data.local.entities.LogEntryEntity
import com.example.terrariumcare.data.mappers.toDomainModel
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.domain.model.Terrarium
import com.example.terrariumcare.utils.ImageStorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class TerrariumDetailsViewModel @Inject constructor(
    private val repository: TerrariumRepository,
    animalRepository: AnimalRepository,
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

    val residents: StateFlow<List<Animal>> = animalRepository.observeAnimalsForTerrarium(terrariumId)
        .map { animals -> animals.sortedBy { it.name.lowercase() }.map { it.toDomainModel() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentLogs: StateFlow<List<LogEntryEntity>> = MutableStateFlow(emptyList())

    fun logQuickAction(eventType: String, notes: String = "") {
        viewModelScope.launch {
            val logEntry = LogEntryEntity(
                parentId = terrariumId,
                parentType = "TERRARIUM",
                eventType = eventType,
                date = LocalDate.now().toString(),
                time = LocalTime.now().toString().take(5),
                notes = notes
            )
        }
    }

    fun deleteTerrarium(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val photoPath = repository.getTerrariumById(terrariumId)?.photoUri
            repository.deleteTerrariumById(terrariumId)
            imageStorageManager.deleteImageFromInternalStorage(photoPath)
            onDeleted()
        }
    }
}
