package com.example.terrariumcare.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.terrariumcare.domain.compatibility.CompatibilityIssue
import com.example.terrariumcare.ui.viewmodel.AssignableAnimal

@Composable
fun AddAnimalChoiceDialog(
    onNewAnimal: () -> Unit,
    onExistingAnimal: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dodaj zwierzę") },
        text = {
            Column {
                TextButton(onClick = onNewAnimal) { Text("Dodaj nowe zwierzę") }
                TextButton(onClick = onExistingAnimal) { Text("Wybierz z istniejących") }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}

@Composable
fun AssignAnimalDialog(
    animals: List<AssignableAnimal>,
    onSelect: (AssignableAnimal) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Wybierz zwierzę") },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                items(animals, key = { it.animal.id }) { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(item) }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(item.animal.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = item.animal.species,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (item.currentTerrariumName == null) {
                            Text(
                                text = "Brak terrarium",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Text(
                                text = "Obecnie: ${item.currentTerrariumName}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}

@Composable
fun AssignmentWarningDialog(
    animalName: String,
    issues: List<CompatibilityIssue>,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("To terrarium może nie być odpowiednie") },
        text = {
            Column {
                Text("Dla zwierzęcia $animalName:")
                issues.forEach { Text("• ${it.message}", modifier = Modifier.padding(top = 6.dp)) }
                Text(
                    text = "Możesz mimo to przypisać zwierzę i dostosować warunki później.",
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Przypisz mimo to") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}
