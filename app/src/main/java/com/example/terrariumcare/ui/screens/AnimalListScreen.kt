package com.example.terrariumcare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.ui.components.AnimalCard
import com.example.terrariumcare.ui.components.AppButton
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AnimalListItem
import com.example.terrariumcare.ui.viewmodel.AnimalListUiState
import com.example.terrariumcare.ui.viewmodel.AnimalListViewModel
import com.example.terrariumcare.utils.pluralPl

@Composable
fun AnimalListScreen(
    onAnimalClick: (Long) -> Unit,
    onAddAnimalClick: () -> Unit,
    viewModel: AnimalListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    AnimalListContent(
        uiState = uiState,
        onAnimalClick = onAnimalClick,
        onAddAnimalClick = onAddAnimalClick
    )
}

@Composable
fun AnimalListContent(
    uiState: AnimalListUiState,
    onAnimalClick: (Long) -> Unit,
    onAddAnimalClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Twoje zwierzęta",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (uiState.items.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = summaryText(uiState),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (uiState.items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nie masz jeszcze żadnych zwierząt.\nDodaj pierwsze, aby zacząć.",
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(uiState.items, key = { it.animal.id }) { item ->
                        AnimalCard(
                            name = item.animal.name,
                            species = item.animal.species,
                            scientificName = item.animal.scientificName,
                            terrariumName = item.terrariumName,
                            weight = item.animal.formattedWeight,
                            photoUri = item.animal.photoUri,
                            onClick = { onAnimalClick(item.animal.id) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AppButton(
                text = "+ Dodaj zwierzę",
                onClick = onAddAnimalClick
            )
        }
    }
}

private fun summaryText(uiState: AnimalListUiState): String {
    val animals = "${uiState.animalCount} " +
        pluralPl(uiState.animalCount, "zwierzę", "zwierzęta", "zwierząt")
    val terrariums = "${uiState.terrariumCount} " +
        pluralPl(uiState.terrariumCount, "terrarium", "terraria", "terrariów")
    return "$animals • $terrariums"
}

@Preview(showBackground = true)
@Composable
fun AnimalListScreenPreview() {
    fun item(id: Long, name: String, species: String, latin: String, terrarium: String, weight: Double) =
        AnimalListItem(
            animal = Animal(
                id = id, terrariumId = id, name = name, species = species, scientificName = latin,
                birthDate = "2023-03-14", sex = "FEMALE", currentWeight = weight, joinedDate = "2023-06-01"
            ),
            terrariumName = terrarium
        )

    TerrariumCareTheme {
        AnimalListContent(
            uiState = AnimalListUiState(
                items = listOf(
                    item(1, "Fern", "Gekon orzęsiony", "Correlophus ciliatus", "Verdant canopy", 42.0),
                    item(2, "Moss", "Gekon orzęsiony", "Correlophus ciliatus", "Verdant canopy", 38.0),
                    item(3, "Ochre", "Gekon lamparci", "Eublepharis macularius", "Desert nook", 61.0),
                    item(4, "Clover", "Rzekotka drzewna", "Litoria caerulea", "Little understory", 24.0)
                ),
                terrariumCount = 3
            ),
            onAnimalClick = {},
            onAddAnimalClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AnimalListEmptyPreview() {
    TerrariumCareTheme {
        AnimalListContent(
            uiState = AnimalListUiState(),
            onAnimalClick = {},
            onAddAnimalClick = {}
        )
    }
}
