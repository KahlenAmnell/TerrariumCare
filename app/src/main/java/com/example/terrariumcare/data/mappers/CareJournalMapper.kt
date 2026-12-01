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
        CareEventType.OTHER -> "Wpis"
    }

    val details = buildList {
        foodType?.takeIf { it.isNotBlank() }?.let { add(it) }
        amountOffered?.let { add(if (it % 1.0 == 0.0) "${it.toInt()} g" else "$it g") }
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
