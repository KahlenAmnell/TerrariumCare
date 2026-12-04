package com.example.terrariumcare.domain.model

import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.data.local.enums.LogParentType

enum class Appetite(val label: String) {
    ATE_WELL("Zjadło chętnie"),
    ATE_SOME("Zjadło część"),
    REFUSED("Odmówiło")
}

val SELECTABLE_CARE_EVENT_TYPES = listOf(
    CareEventType.FEEDING,
    CareEventType.WEIGHT,
    CareEventType.MISTING,
    CareEventType.CLEANING,
    CareEventType.SHEDDING,
    CareEventType.HEALTH
)

fun CareEventType.title(): String = when (this) {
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

fun CareEventType.allowedTargets(): List<LogParentType> = when (this) {
    CareEventType.WEIGHT,
    CareEventType.SHEDDING,
    CareEventType.HEALTH -> listOf(LogParentType.ANIMAL)
    CareEventType.MEASUREMENT -> listOf(LogParentType.TERRARIUM)
    else -> listOf(LogParentType.ANIMAL, LogParentType.TERRARIUM)
}

fun CareEventType.reminderIntervalDays(): Long? = when (this) {
    CareEventType.FEEDING -> 2L
    CareEventType.WEIGHT -> 14L
    CareEventType.MISTING -> 1L
    CareEventType.CLEANING -> 7L
    else -> null
}
