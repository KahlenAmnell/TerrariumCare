package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TerrariumListViewModel @Inject constructor(
    private val repository: TerrariumRepository,
    animalRepository: AnimalRepository
) : ViewModel() {

    val terrariums: StateFlow<List<TerrariumEntity>> = repository.allTerrariums
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val residentCounts: StateFlow<Map<Long, Int>> = animalRepository.allAnimals
        .map { animals -> animals.mapNotNull { it.terrariumId }.groupingBy { it }.eachCount() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    fun deleteTerrarium(terrarium: TerrariumEntity) {
        viewModelScope.launch {
            repository.deleteTerrarium(terrarium)
        }
    }
}
