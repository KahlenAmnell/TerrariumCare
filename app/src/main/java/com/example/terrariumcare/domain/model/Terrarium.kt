package com.example.terrariumcare.domain.model

data class Terrarium(
    val id: Long,
    val name: String,
    val habitatType: String,
    val location: String,
    val width: Int,
    val depth: Int,
    val height: Int,
    val photoUri: String? = null,
    val targetTempMin: Double? = null,
    val targetTempMax: Double? = null,
    val targetHumidityMin: Int? = null,
    val targetHumidityMax: Int? = null
) {
    val formattedDimensions: String
        get() = "$width × $depth × $height cm"

    val formattedTargetTemp: String
        get() = when {
            targetTempMin != null && targetTempMax != null -> "Docelowo ${targetTempMin.toInt()}–${targetTempMax.toInt()} °C"
            targetTempMin != null -> "Docelowo > ${targetTempMin.toInt()} °C"
            targetTempMax != null -> "Docelowo < ${targetTempMax.toInt()} °C"
            else -> "Brak określonego celu"
        }

    val formattedTargetHumidity: String
        get() = when {
            targetHumidityMin != null && targetHumidityMax != null -> "Docelowo $targetHumidityMin–$targetHumidityMax%"
            targetHumidityMin != null -> "Docelowo > $targetHumidityMin%"
            targetHumidityMax != null -> "Docelowo < $targetHumidityMax%"
            else -> "Brak określonego celu"
        }
}
