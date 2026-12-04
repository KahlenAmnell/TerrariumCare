package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.terrariumcare.data.mappers.toDomainModel
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.domain.model.Animal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AnimalListItem(
    val animal: Animal,
    val terrariumName: String?
)

data class AnimalListUiState(
    val items: List<AnimalListItem> = emptyList(),
    val terrariumCount: Int = 0
) {
    val animalCount: Int get() = items.size
}

@HiltViewModel
class AnimalListViewModel @Inject constructor(
    animalRepository: AnimalRepository,
    terrariumRepository: TerrariumRepository
) : ViewModel() {

    val uiState: StateFlow<AnimalListUiState> = combine(
        animalRepository.allAnimals,
        terrariumRepository.allTerrariums
    ) { animals, terrariums ->
        val namesById = terrariums.associate { it.id to it.name }
        AnimalListUiState(
            items = animals
                .sortedBy { it.name.lowercase() }
                .map { AnimalListItem(it.toDomainModel(), it.terrariumId?.let(namesById::get)) },
            terrariumCount = animals.mapNotNull { it.terrariumId }.distinct().size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnimalListUiState())
}
