package com.example.terrariumcare.data.mappers

import com.example.terrariumcare.data.local.entities.LogEntryEntity
import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.domain.model.CareJournalItem
import java.time.LocalDate

fun LogEntryEntity.toCareJournalItem(): CareJournalItem? {
    val parsedDate = try { LocalDate.parse(date) } catch (e: Exception) { return null }
    val type = CareEventType.entries.firstOrNull { it.name.equals(eventType, ignoreCase = true) }
        ?: CareEventType.OTHER

    val title = when (type) {
        CareEventType.FEEDING -> "Karmienie"
        CareEventType.SHEDDING -> "Wylinka"
        CareEventType.WEIGHT -> "Ważenie"
        CareEventType.SUPPLEMENT -> "Suplementacja"
        CareEventType.CLEANING -> "Czyszczenie"
        CareEventType.MISTING -> "Zraszanie"
        CareEventType.HEALTH -> "Zdrowie"
        CareEventType.MEASUREMENT -> "Pomiar"
        CareEventType.OTHER -> "Wpis"
    }

    val details = buildList {
        foodType?.takeIf { it.isNotBlank() }?.let { add(it) }
        amountOffered?.let { add("${formatNumber(it)} g") }
        measuredWeight?.let { add("${formatNumber(it)} g") }
        measuredTemperature?.let { add("${formatNumber(it)} °C") }
        measuredHumidity?.let { add("$it%") }
        appetite?.takeIf { it.isNotBlank() }?.let { add(it) }
        notes?.takeIf { it.isNotBlank() }?.let { add(it) }
    }

    return CareJournalItem(
        id = id,
        type = type,
        title = title,
        subtitle = details.joinToString(" · "),
        date = parsedDate
    )
}

private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString().replace('.', ',')
