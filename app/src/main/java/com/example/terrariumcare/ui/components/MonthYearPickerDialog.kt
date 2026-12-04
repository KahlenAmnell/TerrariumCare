package com.example.terrariumcare.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val POLISH = Locale.forLanguageTag("pl-PL")

private fun monthLabel(month: Month): String =
    month.getDisplayName(TextStyle.FULL_STANDALONE, POLISH).replaceFirstChar { it.uppercase() }

@Composable
fun MonthYearPickerDialog(
    initial: YearMonth?,
    onConfirm: (YearMonth?) -> Unit,
    onDismiss: () -> Unit,
    maxYear: Int = YearMonth.now().year,
    yearsBack: Int = 50
) {
    val start = initial ?: YearMonth.now()
    var month by remember { mutableStateOf(start.month) }
    var year by remember { mutableIntStateOf(start.year) }

    AlertDialog(
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = { Text("Data urodzenia") },
        text = {
            MonthYearPickerFields(
                month = month,
                year = year,
                onMonthChange = { month = it },
                onYearChange = { year = it },
                maxYear = maxYear,
                yearsBack = yearsBack
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(YearMonth.of(year, month)) }) { Text("Zatwierdź") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onConfirm(null) }) { Text("Wyczyść") }
                TextButton(onClick = onDismiss) { Text("Anuluj") }
            }
        }
    )
}

/** Zawartość dialogu; wydzielona, bo sam [AlertDialog] nie renderuje się w @Preview. */
@Composable
internal fun MonthYearPickerFields(
    month: Month,
    year: Int,
    onMonthChange: (Month) -> Unit,
    onYearChange: (Int) -> Unit,
    maxYear: Int,
    yearsBack: Int
) {
    val monthOptions = remember { Month.entries.map(::monthLabel) }
    val yearOptions = remember(maxYear, yearsBack) {
        (maxYear downTo maxYear - yearsBack).map { it.toString() }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(modifier = Modifier.weight(1f)) {
            AppDropdownField(
                selectedValue = monthLabel(month),
                options = monthOptions,
                label = "Miesiąc",
                onValueChanged = { selected ->
                    onMonthChange(Month.entries.first { monthLabel(it) == selected })
                }
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            AppDropdownField(
                selectedValue = year.toString(),
                options = yearOptions,
                label = "Rok",
                onValueChanged = { onYearChange(it.toInt()) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MonthYearPickerFieldsPreview() {
    TerrariumCareTheme {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Data urodzenia", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))
            MonthYearPickerFields(
                month = Month.MAY,
                year = 2025,
                onMonthChange = {},
                onYearChange = {},
                maxYear = 2026,
                yearsBack = 50
            )
        }
    }
}
