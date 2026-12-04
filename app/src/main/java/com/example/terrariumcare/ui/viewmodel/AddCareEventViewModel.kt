package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.LogEntryEntity
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.data.local.enums.LogParentType
import com.example.terrariumcare.data.repository.AnimalRepository
import com.example.terrariumcare.data.repository.LogRepository
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.domain.model.Appetite
import com.example.terrariumcare.domain.model.allowedTargets
import com.example.terrariumcare.domain.model.reminderIntervalDays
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
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class AddCareEventErrors(
    val target: String? = null,
    val date: String? = null,
    val weight: String? = null,
    val amount: String? = null
) {
    val hasAny: Boolean
        get() = listOf(target, date, weight, amount).any { it != null }
}

@HiltViewModel
class AddCareEventViewModel @Inject constructor(
    private val logRepository: LogRepository,
    animalRepository: AnimalRepository,
    terrariumRepository: TerrariumRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val presetAnimalId = savedStateHandle.get<Long>("animalId")?.takeIf { it > 0 }
    private val presetTerrariumId = savedStateHandle.get<Long>("terrariumId")?.takeIf { it > 0 }
    private val presetType = savedStateHandle.get<String>("eventType")
        ?.let { name -> CareEventType.entries.firstOrNull { it.name == name } }

    val eventType = MutableStateFlow(presetType ?: CareEventType.FEEDING)
    val target = MutableStateFlow(
        if (presetAnimalId == null && presetTerrariumId != null) LogParentType.TERRARIUM else LogParentType.ANIMAL
    )
    val selectedAnimalId = MutableStateFlow(presetAnimalId)
    val selectedTerrariumId = MutableStateFlow(presetTerrariumId)

    val date = MutableStateFlow(LocalDate.now())
    val time = MutableStateFlow(LocalTime.now().truncatedTo(ChronoUnit.MINUTES))

    val foodType = MutableStateFlow("")
    val amount = MutableStateFlow("")
    val appetite = MutableStateFlow<Appetite?>(null)
    val weight = MutableStateFlow("")
    val notes = MutableStateFlow("")
    val reminderEnabled = MutableStateFlow(false)

    val animals: StateFlow<List<AnimalEntity>> = animalRepository.allAnimals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val terrariums: StateFlow<List<TerrariumEntity>> = terrariumRepository.allTerrariums
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminderAt: StateFlow<LocalDateTime?> = combine(eventType, date, time) { type, day, hour ->
        type.reminderIntervalDays()?.let { LocalDateTime.of(day.plusDays(it), hour) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _errors = MutableStateFlow(AddCareEventErrors())
    val errors: StateFlow<AddCareEventErrors> = _errors.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private fun currentSnapshot(): List<Any?> = listOf(
        eventType.value, target.value, selectedAnimalId.value, selectedTerrariumId.value,
        date.value, time.value, foodType.value, amount.value, appetite.value, weight.value,
        notes.value, reminderEnabled.value
    )

    private val initialSnapshot = currentSnapshot()

    fun hasUnsavedChanges(): Boolean = currentSnapshot() != initialSnapshot

    fun onEventTypeSelected(type: CareEventType) {
        eventType.value = type
        if (target.value !in type.allowedTargets()) target.value = type.allowedTargets().first()
        clearError { it.copy(target = null, weight = null, amount = null) }
    }

    fun onTargetSelected(value: LogParentType) {
        if (value !in eventType.value.allowedTargets()) return
        target.value = value
        clearError { it.copy(target = null) }
    }

    fun onAnimalSelected(id: Long) {
        selectedAnimalId.value = id
        clearError { it.copy(target = null) }
    }

    fun onTerrariumSelected(id: Long) {
        selectedTerrariumId.value = id
        clearError { it.copy(target = null) }
    }

    fun onDateChange(value: LocalDate) {
        date.value = value
        clearError { it.copy(date = null) }
    }

    fun onTimeChange(value: LocalTime) {
        time.value = value.truncatedTo(ChronoUnit.MINUTES)
        clearError { it.copy(date = null) }
    }

    fun onFoodTypeChange(value: String) {
        foodType.value = value
    }

    fun onAmountChange(value: String) {
        amount.value = value
        clearError { it.copy(amount = null) }
    }

    fun onAppetiteChange(value: Appetite?) {
        appetite.value = value
    }

    fun onWeightChange(value: String) {
        weight.value = value
        clearError { it.copy(weight = null) }
    }

    fun onNotesChange(value: String) {
        notes.value = value
    }

    fun onReminderChange(value: Boolean) {
        reminderEnabled.value = value
    }

    fun saveEvent(onSuccess: () -> Unit) {
        if (_isSaving.value || !validate()) return
        _isSaving.value = true

        viewModelScope.launch {
            try {
                val type = eventType.value
                val isFeeding = type == CareEventType.FEEDING
                val parentId = if (target.value == LogParentType.ANIMAL) selectedAnimalId.value else selectedTerrariumId.value
                val reminder = reminderAt.value.takeIf { reminderEnabled.value }

                logRepository.addEntry(
                    LogEntryEntity(
                        parentId = checkNotNull(parentId),
                        parentType = target.value.name,
                        eventType = type.name,
                        date = date.value.toString(),
                        time = time.value.format(TIME_FORMAT),
                        foodType = foodType.value.trim().takeIf { isFeeding && it.isNotEmpty() },
                        amountOffered = amount.value.toDecimalOrNull().takeIf { isFeeding },
                        appetite = appetite.value?.label.takeIf { isFeeding },
                        notes = notes.value.trim().ifBlank { null },
                        reminderEnabled = reminder != null,
                        reminderDate = reminder?.toString(),
                        measuredWeight = weight.value.toDecimalOrNull().takeIf { type == CareEventType.WEIGHT }
                    )
                )
                onSuccess()
            } finally {
                _isSaving.value = false
            }
        }
    }

    private fun clearError(transform: (AddCareEventErrors) -> AddCareEventErrors) = _errors.update(transform)

    private fun validate(): Boolean {
        val type = eventType.value
        val weightValue = weight.value.toDecimalOrNull()
        val amountValue = amount.value.toDecimalOrNull()

        val errors = AddCareEventErrors(
            target = when {
                target.value == LogParentType.ANIMAL && selectedAnimalId.value == null -> "Wybierz zwierzę"
                target.value == LogParentType.TERRARIUM && selectedTerrariumId.value == null -> "Wybierz terrarium"
                else -> null
            },
            date = if (LocalDateTime.of(date.value, time.value).isAfter(LocalDateTime.now())) {
                "Termin zdarzenia nie może być z przyszłości"
            } else null,
            weight = if (type == CareEventType.WEIGHT && (weightValue == null || weightValue <= 0)) {
                "Podaj wagę większą od zera"
            } else null,
            amount = if (type == CareEventType.FEEDING && amount.value.isNotBlank() &&
                (amountValue == null || amountValue <= 0)
            ) {
                "Ilość musi być dodatnią liczbą"
            } else null
        )
        _errors.value = errors
        return !errors.hasAny
    }

    private companion object {
        val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    }
}

private fun String.toDecimalOrNull(): Double? = trim().replace(',', '.').toDoubleOrNull()
