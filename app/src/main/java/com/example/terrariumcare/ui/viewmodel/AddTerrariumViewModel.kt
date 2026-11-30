package com.example.terrariumcare.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.repository.TerrariumRepository
import com.example.terrariumcare.utils.ImageStorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddTerrariumViewModel @Inject constructor(
    private val repository: TerrariumRepository,
    private val imageStorageManager: ImageStorageManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val editTerrariumId: Long? = savedStateHandle.get<Long>("terrariumId")?.takeIf { it > 0 }
    val isEditMode: Boolean = editTerrariumId != null

    private var storedPhotoPath: String? = null

    val name = MutableStateFlow("")
    val habitatType = MutableStateFlow("Tropikalne")
    val location = MutableStateFlow("")
    val width = MutableStateFlow("")
    val depth = MutableStateFlow("")
    val height = MutableStateFlow("")
    val photoUri = MutableStateFlow<String?>(null)

    val targetTempMin = MutableStateFlow("")
    val targetTempMax = MutableStateFlow("")
    val targetHumidityMin = MutableStateFlow("")
    val targetHumidityMax = MutableStateFlow("")

    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError.asStateFlow()

    private val _dimensionsError = MutableStateFlow<String?>(null)
    val dimensionsError: StateFlow<String?> = _dimensionsError.asStateFlow()

    private val _temperatureError = MutableStateFlow<String?>(null)
    val temperatureError: StateFlow<String?> = _temperatureError.asStateFlow()

    private val _humidityError = MutableStateFlow<String?>(null)
    val humidityError: StateFlow<String?> = _humidityError.asStateFlow()

    init {
        if (editTerrariumId != null) {
            viewModelScope.launch {
                val entity = repository.getTerrariumById(editTerrariumId)
                entity?.let {
                    name.value = it.name
                    habitatType.value = it.habitatType
                    location.value = it.location
                    width.value = if (it.width > 0) it.width.toString() else ""
                    depth.value = if (it.depth > 0) it.depth.toString() else ""
                    height.value = if (it.height > 0) it.height.toString() else ""
                    photoUri.value = it.photoUri
                    storedPhotoPath = it.photoUri

                    targetTempMin.value = it.targetTempMin?.toInt()?.toString() ?: ""
                    targetTempMax.value = it.targetTempMax?.toInt()?.toString() ?: ""
                    targetHumidityMin.value = it.targetHumidityMin?.toString() ?: ""
                    targetHumidityMax.value = it.targetHumidityMax?.toString() ?: ""
                }
                initialSnapshot = currentSnapshot()
            }
        }
    }

    private fun currentSnapshot(): List<String?> = listOf(
        name.value, habitatType.value, location.value, width.value, depth.value,
        height.value, photoUri.value, targetTempMin.value, targetTempMax.value,
        targetHumidityMin.value, targetHumidityMax.value
    )

    private var initialSnapshot: List<String?> = currentSnapshot()

    /** True, jeśli użytkownik zmienił cokolwiek względem stanu początkowego formularza. */
    fun hasUnsavedChanges(): Boolean = currentSnapshot() != initialSnapshot

    /** Czyści formularz (ViewModel dodawania jest współdzielony w obrębie Activity). */
    fun resetForm() {
        if (isEditMode) return
        name.value = ""
        habitatType.value = "Tropikalne"
        location.value = ""
        width.value = ""
        depth.value = ""
        height.value = ""
        photoUri.value = null
        targetTempMin.value = ""
        targetTempMax.value = ""
        targetHumidityMin.value = ""
        targetHumidityMax.value = ""
        _isError.value = false
        _dimensionsError.value = null
        _temperatureError.value = null
        _humidityError.value = null
        initialSnapshot = currentSnapshot()
    }

    fun onNameChange(newValue: String) {
        name.value = newValue
        if (_isError.value && newValue.isNotBlank()) {
            _isError.value = false
        }
    }

    fun onHabitatTypeChange(newValue: String) {
        habitatType.value = newValue
    }

    fun onLocationChange(newValue: String) {
        location.value = newValue
    }

    fun onWidthChange(newValue: String) {
        width.value = newValue
        _dimensionsError.value = null
    }

    fun onDepthChange(newValue: String) {
        depth.value = newValue
        _dimensionsError.value = null
    }

    fun onHeightChange(newValue: String) {
        height.value = newValue
        _dimensionsError.value = null
    }

    fun onPhotoUriChange(newValue: String?) {
        photoUri.value = newValue
    }

    fun onTargetTempMinChange(newValue: String) {
        targetTempMin.value = newValue
        _temperatureError.value = null
    }

    fun onTargetTempMaxChange(newValue: String) {
        targetTempMax.value = newValue
        _temperatureError.value = null
    }

    fun onTargetHumidityMinChange(newValue: String) {
        targetHumidityMin.value = newValue
        _humidityError.value = null
    }

    fun onTargetHumidityMaxChange(newValue: String) {
        targetHumidityMax.value = newValue
        _humidityError.value = null
    }

    /** Waliduje formularz i ustawia komunikaty błędów. Zwraca true, gdy dane są poprawne. */
    private fun validate(): Boolean {
        _isError.value = name.value.isBlank()

        val dimensions = listOf(width.value, depth.value, height.value)
        _dimensionsError.value = if (dimensions.any { it.isNotBlank() && (it.toIntOrNull() ?: 0) <= 0 }) {
            "Wymiary muszą być dodatnimi liczbami całkowitymi"
        } else null

        val tempMin = targetTempMin.value.toDoubleOrNull()
        val tempMax = targetTempMax.value.toDoubleOrNull()
        _temperatureError.value = when {
            targetTempMin.value.isNotBlank() && tempMin == null ||
                targetTempMax.value.isNotBlank() && tempMax == null ->
                "Temperatura musi być liczbą"
            tempMin != null && tempMax != null && tempMin > tempMax ->
                "Temperatura minimalna nie może być większa od maksymalnej"
            else -> null
        }

        val humMin = targetHumidityMin.value.toIntOrNull()
        val humMax = targetHumidityMax.value.toIntOrNull()
        _humidityError.value = when {
            targetHumidityMin.value.isNotBlank() && humMin == null ||
                targetHumidityMax.value.isNotBlank() && humMax == null ->
                "Wilgotność musi być liczbą całkowitą"
            (humMin != null && humMin !in 0..100) || (humMax != null && humMax !in 0..100) ->
                "Wilgotność musi mieścić się w zakresie 0–100%"
            humMin != null && humMax != null && humMin > humMax ->
                "Wilgotność minimalna nie może być większa od maksymalnej"
            else -> null
        }

        return !_isError.value && _dimensionsError.value == null &&
            _temperatureError.value == null && _humidityError.value == null
    }

    fun saveTerrarium(onSuccess: () -> Unit) {
        if (!validate()) return

        viewModelScope.launch {
            val selectedPhoto = photoUri.value
            val photoChanged = selectedPhoto != storedPhotoPath
            val internalPhotoPath = if (photoChanged) {
                selectedPhoto?.let { rawUri ->
                    imageStorageManager.saveImageToInternalStorage(rawUri) ?: rawUri
                }
            } else {
                selectedPhoto
            }

            val entity = TerrariumEntity(
                id = editTerrariumId ?: 0L,
                name = name.value.trim(),
                habitatType = habitatType.value,
                location = location.value.trim(),
                width = width.value.toIntOrNull() ?: 0,
                depth = depth.value.toIntOrNull() ?: 0,
                height = height.value.toIntOrNull() ?: 0,
                photoUri = internalPhotoPath,
                targetTempMin = targetTempMin.value.toDoubleOrNull(),
                targetTempMax = targetTempMax.value.toDoubleOrNull(),
                targetHumidityMin = targetHumidityMin.value.toIntOrNull(),
                targetHumidityMax = targetHumidityMax.value.toIntOrNull()
            )

            if (editTerrariumId != null) {
                repository.updateTerrarium(entity)
                if (photoChanged) {
                    imageStorageManager.deleteImageFromInternalStorage(storedPhotoPath)
                    storedPhotoPath = internalPhotoPath
                }
            } else {
                repository.insertTerrarium(entity)
            }
            resetForm()
            onSuccess()
        }
    }
}
