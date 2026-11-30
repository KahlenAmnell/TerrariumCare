package com.example.terrariumcare.domain.model

import com.example.terrariumcare.data.local.enums.CareEventType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class CareJournalItem(
    val id: Long,
    val type: CareEventType,
    val title: String,
    val subtitle: String,
    val date: LocalDate
) {
    val formattedDate: String
        get() = date.format(SHORT_DATE)

    val monthHeader: String
        get() = date.format(MONTH_HEADER).uppercase(PL)

    companion object {
        private val PL = Locale("pl", "PL")
        private val SHORT_DATE = DateTimeFormatter.ofPattern("d MMM", PL)
        private val MONTH_HEADER = DateTimeFormatter.ofPattern("LLLL yyyy", PL)
    }
}
