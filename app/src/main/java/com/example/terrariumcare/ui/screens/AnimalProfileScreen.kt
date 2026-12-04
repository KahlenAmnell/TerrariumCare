package com.example.terrariumcare.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.domain.model.CareJournalItem
import com.example.terrariumcare.ui.components.AppButton
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AnimalProfileViewModel
import java.time.LocalDate

@Composable
fun AnimalProfileScreen(
    onNavigateBack: () -> Unit,
    onAddCareEventClick: (Long) -> Unit = {},
    onTerrariumClick: (Long) -> Unit = {},
    onEditAnimalClick: (Long) -> Unit = {},
    viewModel: AnimalProfileViewModel = hiltViewModel()
) {
    val animal by viewModel.animal.collectAsState()
    val journal by viewModel.careJournal.collectAsState()
    val terrariumName by viewModel.terrariumName.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Usunąć zwierzę?") },
            text = { Text("To trwale usunie zwierzę wraz z jego dziennikiem opieki.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteAnimal(onNavigateBack)
                }) {
                    Text("Usuń", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Anuluj") }
            }
        )
    }

    animal?.let { current ->
        AnimalProfileContent(
            animal = current,
            careJournal = journal,
            terrariumName = terrariumName,
            onNavigateBack = onNavigateBack,
            onAddCareEventClick = { onAddCareEventClick(current.id) },
            onTerrariumClick = { current.terrariumId?.let(onTerrariumClick) },
            onEditClick = { onEditAnimalClick(current.id) },
            onDeleteClick = { showDeleteDialog = true }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalProfileContent(
    animal: Animal,
    careJournal: List<CareJournalItem>,
    onNavigateBack: () -> Unit,
    onAddCareEventClick: () -> Unit,
    terrariumName: String? = null,
    onTerrariumClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    today: LocalDate = LocalDate.now()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Wstecz"
                        )
                    }
                },
                actions = {
                    var menuExpanded by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Menu",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edytuj zwierzę") },
                                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onEditClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Usuń zwierzę", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteClick()
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "PROFIL ZWIERZĘCIA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = animal.name,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            item { AnimalPhoto(animal) }

            item {
                Column {
                    Text(
                        text = animal.species,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (animal.scientificName.isNotBlank()) {
                        Text(
                            text = animal.scientificName,
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LabeledValue(
                            label = "DATA URODZENIA",
                            value = animal.formattedBirthDate,
                            horizontalAlignment = Alignment.Start
                        )
                        LabeledValue(
                            label = "WIEK",
                            value = animal.formattedAge(today),
                            horizontalAlignment = Alignment.End
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    TerrariumRow(
                        terrariumName = terrariumName,
                        hasTerrarium = animal.terrariumId != null,
                        onClick = onTerrariumClick
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Aktualna waga",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = animal.formattedWeight,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            item {
                AppButton(
                    text = "+ Dodaj wpis opieki",
                    onClick = onAddCareEventClick
                )
            }

            item {
                Text(
                    text = "Dziennik opieki",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (careJournal.isEmpty()) {
                item {
                    Text(
                        text = "Brak wpisów w dzienniku.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val grouped = careJournal.groupBy { it.monthHeader }
                grouped.forEach { (month, items) ->
                    item(key = "header_$month") {
                        Text(
                            text = month,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items.forEach { entry ->
                        item(key = "log_${entry.id}") {
                            CareJournalRow(entry)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimalPhoto(animal: Animal) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (!animal.photoUri.isNullOrBlank()) {
            AsyncImage(
                model = animal.photoUri,
                contentDescription = "Zdjęcie zwierzęcia",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Default.Pets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(48.dp)
            )
        }

        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            Text(
                text = animal.formattedSex,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun TerrariumRow(terrariumName: String?, hasTerrarium: Boolean, onClick: () -> Unit) {
    val modifier = if (hasTerrarium) Modifier.fillMaxWidth().clickable(onClick = onClick) else Modifier.fillMaxWidth()
    Column(modifier = modifier) {
        Text(
            text = "TERRARIUM",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        if (hasTerrarium) {
            Text(
                text = terrariumName.orEmpty(),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Text(
                text = "Brak przypisanego terrarium",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun LabeledValue(
    label: String,
    value: String,
    horizontalAlignment: Alignment.Horizontal
) {
    Column(horizontalAlignment = horizontalAlignment) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = if (horizontalAlignment == Alignment.End) TextAlign.End else TextAlign.Start
        )
    }
}

@Composable
private fun CareJournalRow(entry: CareJournalItem) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconFor(entry.type),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (entry.subtitle.isNotBlank()) {
                    Text(
                        text = entry.subtitle,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = entry.formattedDate,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

private fun iconFor(type: CareEventType): ImageVector = when (type) {
    CareEventType.FEEDING -> Icons.Default.Restaurant
    CareEventType.WEIGHT -> Icons.Default.Scale
    CareEventType.SHEDDING -> Icons.Default.AutoAwesome
    CareEventType.SUPPLEMENT -> Icons.Default.Medication
    CareEventType.CLEANING -> Icons.Default.CleaningServices
    CareEventType.MISTING -> Icons.Default.WaterDrop
    CareEventType.HEALTH -> Icons.Default.HealthAndSafety
    CareEventType.MEASUREMENT -> Icons.Default.Thermostat
    CareEventType.OTHER -> Icons.Default.Edit
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
fun AnimalProfileScreenPreview() {
    val animal = Animal(
        id = 1L, terrariumId = 1L, name = "Fern", species = "Gekon orzęsiony",
        scientificName = "Correlophus ciliatus", birthDate = "2023-03-14", sex = "FEMALE",
        currentWeight = 42.0, joinedDate = "2023-06-01"
    )
    val journal = listOf(
        CareJournalItem(1, CareEventType.FEEDING, "Karmienie", "Dieta dla gekonów · 2 g", LocalDate.of(2026, 10, 29)),
        CareJournalItem(2, CareEventType.WEIGHT, "Ważenie", "42 g · Stabilny przyrost", LocalDate.of(2026, 10, 28)),
        CareJournalItem(3, CareEventType.SHEDDING, "Wylinka", "Pełna wylinka", LocalDate.of(2026, 10, 25))
    )
    TerrariumCareTheme {
        AnimalProfileContent(
            animal = animal,
            careJournal = journal,
            onNavigateBack = {},
            onAddCareEventClick = {},
            today = LocalDate.of(2026, 10, 30)
        )
    }
}
