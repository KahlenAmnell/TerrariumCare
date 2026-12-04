package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.SpeciesRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.domain.compatibility.AnimalRequirements
import com.example.terrariumcare.domain.compatibility.CompatibilityIssue
import com.example.terrariumcare.domain.compatibility.checkCompatibility
import com.example.terrariumcare.domain.model.AnimalSex
import com.example.terrariumcare.domain.model.Species
import com.example.terrariumcare.utils.ImageStorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

sealed interface SpeciesLoadState {
    data object Loading : SpeciesLoadState
    data class Loaded(val species: List<Species>) : SpeciesLoadState
    data object Error : SpeciesLoadState
}

data class AddAnimalErrors(
    val name: String? = null,
    val species: String? = null,
    val terrarium: String? = null,
    val birthDate: String? = null,
    val weight: String? = null,
    val temperature: String? = null,
    val humidity: String? = null
) {
    val hasAny: Boolean
        get() = listOf(name, species, terrarium, birthDate, weight, temperature, humidity).any { it != null }
}

@HiltViewModel
class AddAnimalViewModel @Inject constructor(
    private val animalRepository: AnimalRepository,
    private val speciesRepository: SpeciesRepository,
    terrariumRepository: TerrariumRepository,
    private val imageStorageManager: ImageStorageManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val name = MutableStateFlow("")
    val photoUri = MutableStateFlow<String?>(null)
    val birthMonth = MutableStateFlow<YearMonth?>(null)
    val sex = MutableStateFlow(AnimalSex.UNKNOWN)
    val weight = MutableStateFlow("")
    val joinedDate = MutableStateFlow(LocalDate.now())
    val notes = MutableStateFlow("")

    private val _speciesState = MutableStateFlow<SpeciesLoadState>(SpeciesLoadState.Loading)
    val speciesState: StateFlow<SpeciesLoadState> = _speciesState.asStateFlow()

    val selectedSpecies = MutableStateFlow<Species?>(null)
    val isCustomSpecies = MutableStateFlow(false)
    val customSpeciesName = MutableStateFlow("")
    val customScientificName = MutableStateFlow("")

    val baskingTemp = MutableStateFlow("")
    val warmSideTemp = MutableStateFlow("")
    val coolSideTemp = MutableStateFlow("")
    val nightTemp = MutableStateFlow("")
    val minHumidity = MutableStateFlow("")
    val maxHumidity = MutableStateFlow("")

    val selectedTerrariumId = MutableStateFlow(savedStateHandle.get<Long>("terrariumId")?.takeIf { it > 0 })

    private val editAnimalId: Long? = savedStateHandle.get<Long>("animalId")?.takeIf { it > 0 }
    val isEditMode: Boolean = editAnimalId != null
    private var editedAnimal: AnimalEntity? = null

    val terrariums: StateFlow<List<TerrariumEntity>> = terrariumRepository.allTerrariums
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val requirements = combine(selectedSpecies, nightTemp, baskingTemp, minHumidity, maxHumidity) {
            species, night, basking, minHum, maxHum ->
        AnimalRequirements(
            minEnclosure = species?.minEnclosure,
            nightTemp = night.toDecimalOrNull(),
            baskingTemp = basking.toDecimalOrNull(),
            minHumidity = minHum.trim().toIntOrNull(),
            maxHumidity = maxHum.trim().toIntOrNull()
        )
    }

    val compatibilityIssues: StateFlow<List<CompatibilityIssue>> = combine(
        requirements, selectedTerrariumId, terrariums
    ) { req, terrariumId, list ->
        val terrarium = list.firstOrNull { it.id == terrariumId }
        if (terrarium == null) emptyList() else checkCompatibility(req, terrarium)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _errors = MutableStateFlow(AddAnimalErrors())
    val errors: StateFlow<AddAnimalErrors> = _errors.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private var terrariumTouched = false

    private fun currentSnapshot(): List<Any?> = listOf(
        name.value, photoUri.value, birthMonth.value, sex.value, weight.value, joinedDate.value,
        notes.value, selectedSpecies.value?.id, isCustomSpecies.value, customSpeciesName.value,
        customScientificName.value, baskingTemp.value, warmSideTemp.value, coolSideTemp.value,
        nightTemp.value, minHumidity.value, maxHumidity.value,
        selectedTerrariumId.value.takeIf { terrariumTouched }
    )

    private var initialSnapshot = currentSnapshot()

    fun hasUnsavedChanges(): Boolean = currentSnapshot() != initialSnapshot

    init {
        loadSpecies()
        if (editAnimalId == null) autoSelectOnlyTerrarium() else loadAnimalForEdit(editAnimalId)
    }

    private fun markPristine() {
        initialSnapshot = currentSnapshot()
    }

    private fun loadAnimalForEdit(id: Long) {
        viewModelScope.launch {
            val animal = animalRepository.getAnimalById(id) ?: return@launch
            editedAnimal = animal
            name.value = animal.name
            photoUri.value = animal.photoUri
            birthMonth.value = animal.birthDate.toYearMonthOrNull()
            sex.value = AnimalSex.entries.firstOrNull { it.value == animal.sex } ?: AnimalSex.UNKNOWN
            weight.value = animal.currentWeight.takeIf { it > 0 }?.toInput().orEmpty()
            joinedDate.value = runCatching { LocalDate.parse(animal.joinedDate) }.getOrDefault(LocalDate.now())
            notes.value = animal.notes.orEmpty()
            isCustomSpecies.value = true
            customSpeciesName.value = animal.species
            customScientificName.value = animal.scientificName
            baskingTemp.value = animal.baskingTemp?.toInput().orEmpty()
            warmSideTemp.value = animal.warmSideTemp?.toInput().orEmpty()
            coolSideTemp.value = animal.coolSideTemp?.toInput().orEmpty()
            nightTemp.value = animal.nightTemp?.toInput().orEmpty()
            minHumidity.value = animal.minHumidity?.toString().orEmpty()
            maxHumidity.value = animal.maxHumidity?.toString().orEmpty()
            terrariumTouched = true
            selectedTerrariumId.value = animal.terrariumId
            markPristine()
            matchEditedSpecies()
        }
    }

    private fun matchEditedSpecies() {
        val animal = editedAnimal ?: return
        val list = (_speciesState.value as? SpeciesLoadState.Loaded)?.species ?: return
        if (!isCustomSpecies.value || customSpeciesName.value != animal.species) return
        val match = list.firstOrNull { it.name == animal.species } ?: return
        val wasPristine = !hasUnsavedChanges()
        selectedSpecies.value = match
        isCustomSpecies.value = false
        customSpeciesName.value = ""
        customScientificName.value = ""
        if (wasPristine) markPristine()
    }

    private fun autoSelectOnlyTerrarium() {
        viewModelScope.launch {
            terrariums.collect { list ->
                if (selectedTerrariumId.value == null && list.size == 1) {
                    selectedTerrariumId.value = list.single().id
                }
            }
        }
    }

    fun loadSpecies() {
        _speciesState.value = SpeciesLoadState.Loading
        viewModelScope.launch {
            _speciesState.value = speciesRepository.getSpecies().fold(
                onSuccess = { SpeciesLoadState.Loaded(it) },
                onFailure = { SpeciesLoadState.Error }
            )
            matchEditedSpecies()
        }
    }

    fun onNameChange(value: String) {
        name.value = value
        clearError { it.copy(name = null) }
    }

    fun onPhotoUriChange(value: String?) {
        photoUri.value = value
    }

    fun onBirthMonthChange(value: YearMonth?) {
        birthMonth.value = value
        clearError { it.copy(birthDate = null) }
    }

    fun onSexChange(value: AnimalSex) {
        sex.value = value
    }

    fun onWeightChange(value: String) {
        weight.value = value
        clearError { it.copy(weight = null) }
    }

    fun onJoinedDateChange(value: LocalDate) {
        joinedDate.value = value
    }

    fun onNotesChange(value: String) {
        notes.value = value
    }

    fun onSpeciesSelected(species: Species) {
        selectedSpecies.value = species
        isCustomSpecies.value = false
        baskingTemp.value = species.baskingTemp.toInput()
        warmSideTemp.value = species.warmSideTemp.toInput()
        coolSideTemp.value = species.coolSideTemp.toInput()
        nightTemp.value = species.nightTemp.toInput()
        minHumidity.value = species.humidityMin.toString()
        maxHumidity.value = species.humidityMax.toString()
        clearError { it.copy(species = null, temperature = null, humidity = null) }
    }

    fun onCustomSpeciesSelected() {
        selectedSpecies.value = null
        isCustomSpecies.value = true
        listOf(baskingTemp, warmSideTemp, coolSideTemp, nightTemp, minHumidity, maxHumidity)
            .forEach { it.value = "" }
        clearError { it.copy(species = null, temperature = null, humidity = null) }
    }

    fun onCustomSpeciesNameChange(value: String) {
        customSpeciesName.value = value
        clearError { it.copy(species = null) }
    }

    fun onCustomScientificNameChange(value: String) {
        customScientificName.value = value
    }

    fun onBaskingTempChange(value: String) = onTemperatureChange(baskingTemp, value)
    fun onWarmSideTempChange(value: String) = onTemperatureChange(warmSideTemp, value)
    fun onCoolSideTempChange(value: String) = onTemperatureChange(coolSideTemp, value)
    fun onNightTempChange(value: String) = onTemperatureChange(nightTemp, value)
    fun onMinHumidityChange(value: String) = onHumidityChange(minHumidity, value)
    fun onMaxHumidityChange(value: String) = onHumidityChange(maxHumidity, value)

    fun onTerrariumSelected(terrariumId: Long) {
        terrariumTouched = true
        selectedTerrariumId.value = terrariumId
        clearError { it.copy(terrarium = null) }
    }

    fun saveAnimal(onSuccess: () -> Unit) {
        if (_isSaving.value || (isEditMode && editedAnimal == null) || !validate()) return
        _isSaving.value = true

        viewModelScope.launch {
            try {
                val species = selectedSpecies.value
                val original = editedAnimal
                val rawPhoto = photoUri.value
                val storedPhoto = when {
                    rawPhoto == null -> null
                    rawPhoto == original?.photoUri -> rawPhoto
                    else -> imageStorageManager.saveImageToInternalStorage(rawPhoto) ?: rawPhoto
                }

                val entity = AnimalEntity(
                    id = original?.id ?: 0L,
                    terrariumId = selectedTerrariumId.value,
                    name = name.value.trim(),
                    species = species?.name ?: customSpeciesName.value.trim(),
                    scientificName = species?.scientificName ?: customScientificName.value.trim(),
                    birthDate = birthMonth.value?.atDay(1)?.toString() ?: "",
                    sex = sex.value.value,
                    currentWeight = weight.value.toDecimalOrNull() ?: 0.0,
                    joinedDate = joinedDate.value.toString(),
                    notes = notes.value.trim().ifBlank { null },
                    photoUri = storedPhoto,
                    baskingTemp = baskingTemp.value.toDecimalOrNull(),
                    warmSideTemp = warmSideTemp.value.toDecimalOrNull(),
                    coolSideTemp = coolSideTemp.value.toDecimalOrNull(),
                    nightTemp = nightTemp.value.toDecimalOrNull(),
                    minHumidity = minHumidity.value.trim().toIntOrNull(),
                    maxHumidity = maxHumidity.value.trim().toIntOrNull()
                )

                if (original == null) {
                    animalRepository.addAnimal(entity)
                } else {
                    animalRepository.updateAnimal(entity)
                    if (original.photoUri != null && original.photoUri != storedPhoto) {
                        imageStorageManager.deleteImageFromInternalStorage(original.photoUri)
                    }
                }
                onSuccess()
            } finally {
                _isSaving.value = false
            }
        }
    }

    private fun onTemperatureChange(field: MutableStateFlow<String>, value: String) {
        field.value = value
        clearError { it.copy(temperature = null) }
    }

    private fun onHumidityChange(field: MutableStateFlow<String>, value: String) {
        field.value = value
        clearError { it.copy(humidity = null) }
    }

    private fun clearError(transform: (AddAnimalErrors) -> AddAnimalErrors) = _errors.update(transform)

    private fun validate(): Boolean {
        val temperatures = listOf(baskingTemp, warmSideTemp, coolSideTemp, nightTemp).map { it.value }
        val humidityMin = minHumidity.value.trim()
        val humidityMax = maxHumidity.value.trim()
        val humMin = humidityMin.toIntOrNull()
        val humMax = humidityMax.toIntOrNull()
        val weightValue = weight.value.toDecimalOrNull()

        val errors = AddAnimalErrors(
            name = if (name.value.isBlank()) "Podaj imię zwierzęcia" else null,
            species = when {
                isCustomSpecies.value && customSpeciesName.value.isBlank() -> "Podaj nazwę gatunku"
                !isCustomSpecies.value && selectedSpecies.value == null -> "Wybierz gatunek"
                else -> null
            },
            terrarium = if (!isEditMode && selectedTerrariumId.value == null) "Wybierz terrarium" else null,
            birthDate = birthMonth.value?.takeIf { it.isAfter(YearMonth.now()) }
                ?.let { "Data urodzenia nie może być z przyszłości" },
            weight = if (weight.value.isNotBlank() && (weightValue == null || weightValue <= 0)) {
                "Waga musi być dodatnią liczbą"
            } else null,
            temperature = if (temperatures.any { it.isNotBlank() && it.toDecimalOrNull() == null }) {
                "Temperatura musi być liczbą"
            } else null,
            humidity = when {
                humidityMin.isNotBlank() && humMin == null || humidityMax.isNotBlank() && humMax == null ->
                    "Wilgotność musi być liczbą całkowitą"
                (humMin != null && humMin !in 0..100) || (humMax != null && humMax !in 0..100) ->
                    "Wilgotność musi mieścić się w zakresie 0–100%"
                humMin != null && humMax != null && humMin > humMax ->
                    "Wilgotność minimalna nie może być większa od maksymalnej"
                else -> null
            }
        )
        _errors.value = errors
        return !errors.hasAny
    }
}

private fun String.toYearMonthOrNull(): YearMonth? =
    runCatching { YearMonth.from(LocalDate.parse(this)) }.getOrNull()

private fun String.toDecimalOrNull(): Double? = trim().replace(',', '.').toDoubleOrNull()

private fun Double.toInput(): String = if (this % 1.0 == 0.0) toInt().toString() else toString()
