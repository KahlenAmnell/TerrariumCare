package com.example.terrariumcare.domain.model

import com.example.terrariumcare.data.local.entities.LogEntryEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ClimateReadings(
    val temperature: Double? = null,
    val humidity: Int? = null,
    val measuredAt: LocalDateTime? = null
) {
    val temperatureLabel: String
        get() = temperature?.let { "${formatReading(it)}°" } ?: "—"

    val humidityLabel: String
        get() = humidity?.let { "$it%" } ?: "—"

    val cardTemperature: String
        get() = temperature?.let { "${formatReading(it)} °C" } ?: "—"

    val cardHumidity: String
        get() = humidity?.let { "$it%" } ?: "—"
}

fun latestClimate(logs: List<LogEntryEntity>): ClimateReadings {
    val order = compareBy<LogEntryEntity>({ it.date }, { it.time }, { it.id })
    val temperature = logs.filter { it.measuredTemperature != null }.maxWithOrNull(order)
    val humidity = logs.filter { it.measuredHumidity != null }.maxWithOrNull(order)
    val newest = listOfNotNull(temperature, humidity).maxWithOrNull(order)
    return ClimateReadings(
        temperature = temperature?.measuredTemperature,
        humidity = humidity?.measuredHumidity,
        measuredAt = newest?.let { entry ->
            runCatching { LocalDateTime.of(LocalDate.parse(entry.date), LocalTime.parse(entry.time)) }.getOrNull()
        }
    )
}

fun parseReading(isTemperature: Boolean, text: String): Double? {
    val value = text.trim().replace(',', '.').toDoubleOrNull() ?: return null
    val range = if (isTemperature) -30.0..80.0 else 0.0..100.0
    return value.takeIf { it in range }
}

fun readingErrorMessage(isTemperature: Boolean): String =
    if (isTemperature) "Podaj temperaturę od -30 do 80 °C" else "Podaj wilgotność od 0 do 100%"

fun lastMeasurementLabel(measuredAt: LocalDateTime?, now: LocalDateTime): String {
    if (measuredAt == null) return "Brak pomiarów"
    val time = measuredAt.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
    val day = measuredAt.toLocalDate()
    val today = now.toLocalDate()
    val dayLabel = when (day) {
        today -> "dzisiaj"
        today.minusDays(1) -> "wczoraj"
        else -> day.format(DateTimeFormatter.ofPattern("d MMM", Locale("pl", "PL")))
    }
    return "Ostatni pomiar $dayLabel o $time"
}

private fun formatReading(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString().replace('.', ',')
