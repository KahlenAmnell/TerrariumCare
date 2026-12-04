package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.terrariumcare.data.mappers.toCareJournalItem
import com.example.terrariumcare.data.mappers.toDomainModel
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.domain.model.CareJournalItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AnimalProfileViewModel @Inject constructor(
    repository: AnimalRepository,
    terrariumRepository: TerrariumRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val animalId: Long = checkNotNull(savedStateHandle["animalId"])

    val animal: StateFlow<Animal?> = repository.observeAnimalById(animalId)
        .map { it?.toDomainModel() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val terrariumName: StateFlow<String?> = animal
        .map { it?.terrariumId }
        .distinctUntilChanged()
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else terrariumRepository.observeTerrariumById(id).map { it?.name }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val careJournal: StateFlow<List<CareJournalItem>> = repository.observeLogsForAnimal(animalId)
        .map { logs ->
            logs.mapNotNull { it.toCareJournalItem() }
                .sortedByDescending { it.date }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
