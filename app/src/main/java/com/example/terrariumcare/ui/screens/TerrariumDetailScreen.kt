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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.terrariumcare.domain.model.CareJournalItem
import com.example.terrariumcare.ui.components.CareJournalRow
import com.example.terrariumcare.domain.compatibility.CompatibilityIssue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.domain.model.ClimateReadings
import com.example.terrariumcare.domain.model.lastMeasurementLabel
import com.example.terrariumcare.domain.model.parseReading
import com.example.terrariumcare.domain.model.readingErrorMessage
import java.time.LocalDateTime
import com.example.terrariumcare.domain.model.Terrarium
import com.example.terrariumcare.ui.components.AppButton
import com.example.terrariumcare.ui.components.AppTextField
import com.example.terrariumcare.ui.components.ResidentCard
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AssignableAnimal
import com.example.terrariumcare.ui.viewmodel.TerrariumDetailsViewModel
import com.example.terrariumcare.utils.pluralPl
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerrariumDetailsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToEditTerrarium: (Long) -> Unit,
    onNavigateToAddAnimal: (Long) -> Unit,
    onAnimalClick: (Long) -> Unit,
    onAddCareEventClick: (Long) -> Unit = {},
    viewModel: TerrariumDetailsViewModel = hiltViewModel()
) {
    val terrarium by viewModel.terrarium.collectAsState()
    val residents by viewModel.residents.collectAsState()
    val journal by viewModel.careJournal.collectAsState()
    val climate by viewModel.climate.collectAsState()
    val assignable by viewModel.assignableAnimals.collectAsState()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showAddChoice by rememberSaveable { mutableStateOf(false) }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var pendingAssignment by remember { mutableStateOf<Pair<AssignableAnimal, List<CompatibilityIssue>>?>(null) }
    val scope = rememberCoroutineScope()

    if (showAddChoice) {
        AddAnimalChoiceDialog(
            onNewAnimal = {
                showAddChoice = false
                terrarium?.let { onNavigateToAddAnimal(it.id) }
            },
            onExistingAnimal = {
                showAddChoice = false
                showPicker = true
            },
            onDismiss = { showAddChoice = false }
        )
    }

    if (showPicker) {
        AssignAnimalDialog(
            animals = assignable,
            onSelect = { selected ->
                showPicker = false
                scope.launch {
                    val issues = viewModel.getAssignmentIssues(selected.animal.id)
                    if (issues.isEmpty()) {
                        viewModel.assignAnimal(selected.animal.id)
                    } else {
                        pendingAssignment = selected to issues
                    }
                }
            },
            onDismiss = { showPicker = false }
        )
    }

    pendingAssignment?.let { (selected, issues) ->
        AssignmentWarningDialog(
            animalName = selected.animal.name,
            issues = issues,
            onConfirm = {
                pendingAssignment = null
                viewModel.assignAnimal(selected.animal.id)
            },
            onDismiss = { pendingAssignment = null }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Usunąć terrarium?") },
            text = { Text(deleteTerrariumMessage(residents.size)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteTerrarium(onNavigateBack)
                }) {
                    Text("Usuń", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Anuluj")
                }
            }
        )
    }

    terrarium?.let { current ->
        TerrariumDetailsContent(
            terrarium = current,
            residents = residents,
            journal = journal,
            climate = climate,
            onNavigateBack = onNavigateBack,
            onNavigateToEditTerrarium = { onNavigateToEditTerrarium(current.id) },
            onDeleteTerrariumClick = { showDeleteDialog = true },
            onNavigateToAddAnimal = {
                if (assignable.isEmpty()) onNavigateToAddAnimal(current.id) else showAddChoice = true
            },
            onAnimalClick = onAnimalClick,
            onAddCareEventClick = { onAddCareEventClick(current.id) },
            onSaveMeasurement = viewModel::saveMeasurement
        )
    }
}

internal fun deleteTerrariumMessage(animalCount: Int): String {
    val base = "To trwale usunie to terrarium."
    if (animalCount == 0) return base
    val animals = pluralPl(animalCount, "zwierzę zostanie", "zwierzęta zostaną", "zwierząt zostanie")
    return "$base Zwierzęta nie zostaną usunięte: $animalCount $animals bez przypisanego terrarium."
}

private const val RECENT_JOURNAL_LIMIT = 10

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerrariumDetailsContent(
    terrarium: Terrarium,
    residents: List<Animal>,
    journal: List<CareJournalItem>,
    onNavigateBack: () -> Unit,
    onNavigateToEditTerrarium: () -> Unit,
    onDeleteTerrariumClick: () -> Unit,
    onNavigateToAddAnimal: () -> Unit,
    onAnimalClick: (Long) -> Unit,
    onSaveMeasurement: (Boolean, String) -> Unit,
    onAddCareEventClick: () -> Unit = {},
    climate: ClimateReadings = ClimateReadings()
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var readingValue by rememberSaveable { mutableStateOf("") }
    var readingError by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedReadingType by rememberSaveable { mutableStateOf("Temperatura") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Wstecz",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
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
                                text = { Text("Edytuj terrarium") },
                                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateToEditTerrarium()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Usuń terrarium", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteTerrariumClick()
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
                        text = "TWOJE TERRARIA / ${terrarium.habitatType.uppercase()}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = terrarium.name,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            item {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!terrarium.photoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = terrarium.photoUri,
                                contentDescription = "Zdjęcie terrarium ${terrarium.name}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Home,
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
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "W równowadze",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = terrarium.formattedDimensions,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = terrarium.location,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mieszkańcy",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(onClick = onNavigateToAddAnimal) {
                            Text("+ Dodaj zwierzę", color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    if (residents.isEmpty()) {
                        Text(
                            text = "Brak zwierząt w tym terrarium.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            residents.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    pair.forEach { animal ->
                                        ResidentCard(
                                            name = animal.name,
                                            species = animal.species,
                                            weight = animal.formattedWeight,
                                            photoUri = animal.photoUri,
                                            onClick = { onAnimalClick(animal.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Klimat i warunki",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(modifier = Modifier.padding(2.dp)) {
                                Text(
                                    text = "24h",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "7d",
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "30d",
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Thermostat,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Temperatura",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = climate.temperatureLabel,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = terrarium.formattedTargetTemp,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.WaterDrop,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Wilgotność",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = climate.humidityLabel,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = terrarium.formattedTargetHumidity,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = lastMeasurementLabel(climate.measuredAt, LocalDateTime.now()),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Dodaj pomiar",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selectedReadingType == "Temperatura") MaterialTheme.colorScheme.surface
                                        else MaterialTheme.colorScheme.secondaryContainer
                                    )
                                    .clickable { selectedReadingType = "Temperatura" }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Temperatura",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selectedReadingType == "Temperatura") MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selectedReadingType == "Wilgotność") MaterialTheme.colorScheme.surface
                                        else MaterialTheme.colorScheme.secondaryContainer
                                    )
                                    .clickable { selectedReadingType = "Wilgotność" }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Wilgotność",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selectedReadingType == "Wilgotność") MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            AppTextField(
                                value = readingValue,
                                onValueChange = {
                                    readingValue = it
                                    readingError = null
                                },
                                label = "Zmierzona wartość",
                                trailingText = if (selectedReadingType == "Temperatura") "°C" else "%",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = readingError != null,
                                errorMessage = readingError,
                                singleLine = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    AppButton(
                        text = "Zapisz pomiar",
                        onClick = {
                            val isTemperature = selectedReadingType == "Temperatura"
                            if (parseReading(isTemperature, readingValue) == null) {
                                readingError = readingErrorMessage(isTemperature)
                            } else {
                                onSaveMeasurement(isTemperature, readingValue)
                                readingValue = ""
                                readingError = null
                            }
                        }
                    )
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
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (journal.isEmpty()) {
                item {
                    Text(
                        text = "Brak wpisów w dzienniku.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                journal.take(RECENT_JOURNAL_LIMIT).forEach { entry ->
                    item(key = "log_${entry.id}") {
                        CareJournalRow(entry)
                    }
                }
                if (journal.size > RECENT_JOURNAL_LIMIT) {
                    item {
                        Text(
                            text = "Pokazano $RECENT_JOURNAL_LIMIT ostatnich wpisów.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TerrariumDetailsScreenPreview() {
    val sampleTerrarium = Terrarium(
        id = 1L,
        name = "Zielony zakątek",
        habitatType = "Tropikalne",
        location = "Salon",
        width = 60,
        depth = 45,
        height = 60,
        photoUri = null,
        targetTempMin = 22.0,
        targetTempMax = 26.0,
        targetHumidityMin = 65,
        targetHumidityMax = 80
    )

    TerrariumCareTheme {
        TerrariumDetailsContent(
            terrarium = sampleTerrarium,
            residents = listOf(
                Animal(
                    id = 1L, terrariumId = 1L, name = "Fern", species = "Gekon orzęsiony",
                    scientificName = "Correlophus ciliatus", birthDate = "2023-03-01", sex = "FEMALE",
                    currentWeight = 42.0, joinedDate = "2023-06-01"
                ),
                Animal(
                    id = 2L, terrariumId = 1L, name = "Moss", species = "Gekon orzęsiony",
                    scientificName = "Correlophus ciliatus", birthDate = "2023-05-01", sex = "MALE",
                    currentWeight = 38.0, joinedDate = "2023-06-01"
                )
            ),
            journal = emptyList(),
            onNavigateBack = {},
            onNavigateToEditTerrarium = {},
            onDeleteTerrariumClick = {},
            onNavigateToAddAnimal = {},
            onAnimalClick = {},
            onSaveMeasurement = { _, _ -> }
        )
    }
}
