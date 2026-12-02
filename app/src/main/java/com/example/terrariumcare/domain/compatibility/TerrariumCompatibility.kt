package com.example.terrariumcare.domain.compatibility

import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.domain.model.EnclosureSize
import com.example.terrariumcare.domain.model.Species
import java.util.Locale

/** Wymagania zwierzęcia; każde pole może być null, gdy nie są znane (np. własny gatunek). */
data class AnimalRequirements(
    val minEnclosure: EnclosureSize? = null,
    val nightTemp: Double? = null,
    val baskingTemp: Double? = null,
    val minHumidity: Int? = null,
    val maxHumidity: Int? = null
)

fun Species.toRequirements(): AnimalRequirements = AnimalRequirements(
    minEnclosure = minEnclosure,
    nightTemp = nightTemp,
    baskingTemp = baskingTemp,
    minHumidity = humidityMin,
    maxHumidity = humidityMax
)

enum class CompatibilityIssueType { SIZE, TEMPERATURE, HUMIDITY }

/** Ostrzeżenie o niedopasowaniu terrarium. Nie blokuje zapisu zwierzęcia. */
data class CompatibilityIssue(
    val type: CompatibilityIssueType,
    val message: String
)

/**
 * Sprawdza, czy [terrarium] odpowiada [requirements] zwierzęcia:
 * - wymiary terrarium nie mogą być mniejsze niż minimalne (szerokość i głębokość
 *   porównywane bez względu na kolejność, wysokość osobno),
 * - zakres temperatur terrarium musi mieścić się w przedziale [temp. nocna, temp. basking],
 * - zakres wilgotności terrarium musi mieścić się w przedziale [min, max] zwierzęcia.
 *
 * Elementy, których brakuje po którejkolwiek stronie (nieznane wymagania albo
 * nieustawione cele terrarium), są pomijane.
 */
fun checkCompatibility(
    requirements: AnimalRequirements,
    terrarium: TerrariumEntity
): List<CompatibilityIssue> = buildList {
    addAll(checkSize(requirements.minEnclosure, terrarium))
    addAll(checkTemperature(requirements, terrarium))
    addAll(checkHumidity(requirements, terrarium))
}

private fun checkSize(min: EnclosureSize?, terrarium: TerrariumEntity): List<CompatibilityIssue> {
    if (min == null) return emptyList()
    if (terrarium.width <= 0 || terrarium.depth <= 0 || terrarium.height <= 0) return emptyList()

    val (haveSmall, haveLarge) = sortedPair(terrarium.width, terrarium.depth)
    val (needSmall, needLarge) = sortedPair(min.width, min.depth)

    val tooSmall = haveSmall < needSmall || haveLarge < needLarge || terrarium.height < min.height
    if (!tooSmall) return emptyList()

    return listOf(
        CompatibilityIssue(
            CompatibilityIssueType.SIZE,
            "Terrarium jest za małe: ma ${terrarium.width} × ${terrarium.depth} × ${terrarium.height} cm, " +
                "a gatunek potrzebuje co najmniej ${min.width} × ${min.depth} × ${min.height} cm."
        )
    )
}

private fun checkTemperature(req: AnimalRequirements, terrarium: TerrariumEntity): List<CompatibilityIssue> = buildList {
    val terrariumMax = terrarium.targetTempMax
    val terrariumMin = terrarium.targetTempMin

    if (terrariumMax != null && req.baskingTemp != null && terrariumMax > req.baskingTemp) {
        add(
            CompatibilityIssue(
                CompatibilityIssueType.TEMPERATURE,
                "Temperatura w terrarium sięga ${formatNumber(terrariumMax)} °C, " +
                    "a zwierzę potrzebuje maksymalnie ${formatNumber(req.baskingTemp)} °C."
            )
        )
    }
    if (terrariumMin != null && req.nightTemp != null && terrariumMin < req.nightTemp) {
        add(
            CompatibilityIssue(
                CompatibilityIssueType.TEMPERATURE,
                "Temperatura w terrarium spada do ${formatNumber(terrariumMin)} °C, " +
                    "a zwierzę potrzebuje minimum ${formatNumber(req.nightTemp)} °C."
            )
        )
    }
}

private fun checkHumidity(req: AnimalRequirements, terrarium: TerrariumEntity): List<CompatibilityIssue> = buildList {
    val terrariumMax = terrarium.targetHumidityMax
    val terrariumMin = terrarium.targetHumidityMin

    if (terrariumMax != null && req.maxHumidity != null && terrariumMax > req.maxHumidity) {
        add(
            CompatibilityIssue(
                CompatibilityIssueType.HUMIDITY,
                "Wilgotność w terrarium sięga $terrariumMax%, a zwierzę potrzebuje maksymalnie ${req.maxHumidity}%."
            )
        )
    }
    if (terrariumMin != null && req.minHumidity != null && terrariumMin < req.minHumidity) {
        add(
            CompatibilityIssue(
                CompatibilityIssueType.HUMIDITY,
                "Wilgotność w terrarium spada do $terrariumMin%, a zwierzę potrzebuje minimum ${req.minHumidity}%."
            )
        )
    }
}

private fun sortedPair(a: Int, b: Int): Pair<Int, Int> = if (a <= b) a to b else b to a

private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString()
    else "%.1f".format(Locale("pl", "PL"), value)
