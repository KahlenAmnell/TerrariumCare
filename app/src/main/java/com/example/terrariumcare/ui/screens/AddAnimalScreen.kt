package com.example.terrariumcare.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.KeyboardType.Companion.Decimal
import androidx.compose.ui.text.input.KeyboardType.Companion.Number
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.terrariumcare.domain.model.AnimalSex
import com.example.terrariumcare.domain.model.EnclosureSize
import com.example.terrariumcare.domain.model.Species
import com.example.terrariumcare.ui.components.AppDropdownField
import com.example.terrariumcare.ui.components.AppPickerField
import com.example.terrariumcare.ui.components.AppTextField
import com.example.terrariumcare.ui.components.MonthYearPickerDialog
import com.example.terrariumcare.ui.components.PhotoPickerCard
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AddAnimalErrors
import com.example.terrariumcare.ui.viewmodel.AddAnimalViewModel
import com.example.terrariumcare.ui.viewmodel.SpeciesLoadState
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val POLISH = Locale("pl", "PL")
private val MONTH_YEAR_FORMAT = DateTimeFormatter.ofPattern("LLLL yyyy", POLISH)
private val FULL_DATE_FORMAT = DateTimeFormatter.ofPattern("d MMMM yyyy", POLISH)

const val CUSTOM_SPECIES_OPTION = "Inny gatunek (wpisz własny)"

data class AddAnimalFormState(
    val name: String = "",
    val photoUri: String? = null,
    val speciesState: SpeciesLoadState = SpeciesLoadState.Loaded(emptyList()),
    val selectedSpecies: Species? = null,
    val isCustomSpecies: Boolean = false,
    val customSpeciesName: String = "",
    val customScientificName: String = "",
    val birthMonth: YearMonth? = null,
    val sex: AnimalSex = AnimalSex.UNKNOWN,
    val weight: String = "",
    val joinedDate: LocalDate = LocalDate.now(),
    val notes: String = "",
    val baskingTemp: String = "",
    val warmSideTemp: String = "",
    val coolSideTemp: String = "",
    val nightTemp: String = "",
    val minHumidity: String = "",
    val maxHumidity: String = "",
    val errors: AddAnimalErrors = AddAnimalErrors()
)

data class AddAnimalActions(
    val onNameChange: (String) -> Unit = {},
    val onPhotoChange: (String?) -> Unit = {},
    val onSpeciesSelected: (Species) -> Unit = {},
    val onCustomSpeciesSelected: () -> Unit = {},
    val onRetryLoadSpecies: () -> Unit = {},
    val onCustomSpeciesNameChange: (String) -> Unit = {},
    val onCustomScientificNameChange: (String) -> Unit = {},
    val onBirthMonthChange: (YearMonth?) -> Unit = {},
    val onSexChange: (AnimalSex) -> Unit = {},
    val onWeightChange: (String) -> Unit = {},
    val onJoinedDateChange: (LocalDate) -> Unit = {},
    val onNotesChange: (String) -> Unit = {},
    val onBaskingTempChange: (String) -> Unit = {},
    val onWarmSideTempChange: (String) -> Unit = {},
    val onCoolSideTempChange: (String) -> Unit = {},
    val onNightTempChange: (String) -> Unit = {},
    val onMinHumidityChange: (String) -> Unit = {},
    val onMaxHumidityChange: (String) -> Unit = {}
)

@Composable
fun AddAnimalScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddAnimalViewModel = hiltViewModel()
) {
    val name by viewModel.name.collectAsState()
    val photoUri by viewModel.photoUri.collectAsState()
    val speciesState by viewModel.speciesState.collectAsState()
    val selectedSpecies by viewModel.selectedSpecies.collectAsState()
    val isCustomSpecies by viewModel.isCustomSpecies.collectAsState()
    val customSpeciesName by viewModel.customSpeciesName.collectAsState()
    val customScientificName by viewModel.customScientificName.collectAsState()
    val birthMonth by viewModel.birthMonth.collectAsState()
    val sex by viewModel.sex.collectAsState()
    val weight by viewModel.weight.collectAsState()
    val joinedDate by viewModel.joinedDate.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val baskingTemp by viewModel.baskingTemp.collectAsState()
    val warmSideTemp by viewModel.warmSideTemp.collectAsState()
    val coolSideTemp by viewModel.coolSideTemp.collectAsState()
    val nightTemp by viewModel.nightTemp.collectAsState()
    val minHumidity by viewModel.minHumidity.collectAsState()
    val maxHumidity by viewModel.maxHumidity.collectAsState()
    val errors by viewModel.errors.collectAsState()

    AddAnimalContent(
        form = AddAnimalFormState(
            name = name,
            photoUri = photoUri,
            speciesState = speciesState,
            selectedSpecies = selectedSpecies,
            isCustomSpecies = isCustomSpecies,
            customSpeciesName = customSpeciesName,
            customScientificName = customScientificName,
            birthMonth = birthMonth,
            sex = sex,
            weight = weight,
            joinedDate = joinedDate,
            notes = notes,
            baskingTemp = baskingTemp,
            warmSideTemp = warmSideTemp,
            coolSideTemp = coolSideTemp,
            nightTemp = nightTemp,
            minHumidity = minHumidity,
            maxHumidity = maxHumidity,
            errors = errors
        ),
        actions = AddAnimalActions(
            onNameChange = viewModel::onNameChange,
            onPhotoChange = viewModel::onPhotoUriChange,
            onSpeciesSelected = viewModel::onSpeciesSelected,
            onCustomSpeciesSelected = viewModel::onCustomSpeciesSelected,
            onRetryLoadSpecies = viewModel::loadSpecies,
            onCustomSpeciesNameChange = viewModel::onCustomSpeciesNameChange,
            onCustomScientificNameChange = viewModel::onCustomScientificNameChange,
            onBirthMonthChange = viewModel::onBirthMonthChange,
            onSexChange = viewModel::onSexChange,
            onWeightChange = viewModel::onWeightChange,
            onJoinedDateChange = viewModel::onJoinedDateChange,
            onNotesChange = viewModel::onNotesChange,
            onBaskingTempChange = viewModel::onBaskingTempChange,
            onWarmSideTempChange = viewModel::onWarmSideTempChange,
            onCoolSideTempChange = viewModel::onCoolSideTempChange,
            onNightTempChange = viewModel::onNightTempChange,
            onMinHumidityChange = viewModel::onMinHumidityChange,
            onMaxHumidityChange = viewModel::onMaxHumidityChange
        ),
        hasUnsavedChanges = viewModel::hasUnsavedChanges,
        onSaveClick = { viewModel.saveAnimal(onNavigateBack) },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAnimalContent(
    form: AddAnimalFormState,
    actions: AddAnimalActions,
    onNavigateBack: () -> Unit,
    hasUnsavedChanges: () -> Boolean = { false },
    onSaveClick: () -> Unit = {}
) {
    var showBirthPicker by remember { mutableStateOf(false) }
    var showJoinedPicker by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    val requestBack = {
        if (hasUnsavedChanges()) showExitDialog = true else onNavigateBack()
    }
    BackHandler(onBack = requestBack)

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Niezapisane zmiany") },
            text = { Text("Czy na pewno chcesz wyjść bez zapisania zmian?") },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onSaveClick()
                }) { Text("Zapisz") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showExitDialog = false }) { Text("Zostań") }
                    TextButton(onClick = {
                        showExitDialog = false
                        onNavigateBack()
                    }) { Text("Odrzuć zmiany") }
                }
            }
        )
    }

    if (showBirthPicker) {
        MonthYearPickerDialog(
            initial = form.birthMonth,
            onConfirm = {
                showBirthPicker = false
                actions.onBirthMonthChange(it)
            },
            onDismiss = { showBirthPicker = false }
        )
    }

    if (showJoinedPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = form.joinedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showJoinedPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        actions.onJoinedDateChange(
                            Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        )
                    }
                    showJoinedPicker = false
                }) { Text("Zatwierdź") }
            },
            dismissButton = {
                TextButton(onClick = { showJoinedPicker = false }) { Text("Anuluj") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = requestBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Wstecz",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                    IconButton(onClick = requestBack) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Zamknij",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = "DODAJ ZWIERZĘ",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            PhotoPickerCard(
                photoUri = form.photoUri,
                onPhotoChange = actions.onPhotoChange,
                title = "Dodaj portret",
                subtitle = "Wybierz zdjęcie · Opcjonalnie",
                dialogTitle = "Zdjęcie zwierzęcia"
            )

            AppTextField(
                value = form.name,
                onValueChange = actions.onNameChange,
                label = "Imię zwierzęcia",
                placeholder = "Olive",
                isError = form.errors.name != null,
                errorMessage = form.errors.name
            )

            SpeciesSection(form = form, actions = actions)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    AppPickerField(
                        value = form.birthMonth?.format(MONTH_YEAR_FORMAT).orEmpty(),
                        label = "Data urodzenia",
                        placeholder = "Miesiąc i rok",
                        onClick = { showBirthPicker = true },
                        isError = form.errors.birthDate != null,
                        errorMessage = form.errors.birthDate
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    AppDropdownField(
                        selectedValue = form.sex.label,
                        options = AnimalSex.values().map { it.label },
                        label = "Płeć",
                        onValueChanged = { label ->
                            actions.onSexChange(AnimalSex.values().first { it.label == label })
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    AppTextField(
                        value = form.weight,
                        onValueChange = actions.onWeightChange,
                        label = "Aktualna waga",
                        trailingText = "g",
                        keyboardOptions = KeyboardOptions(keyboardType = Decimal),
                        isError = form.errors.weight != null,
                        errorMessage = form.errors.weight
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    AppPickerField(
                        value = form.joinedDate.format(FULL_DATE_FORMAT),
                        label = "Data dołączenia",
                        onClick = { showJoinedPicker = true }
                    )
                }
            }

            AppTextField(
                value = form.notes,
                onValueChange = actions.onNotesChange,
                label = "Notatki · opcjonalnie",
                placeholder = "Np. zwyczaje, karmienie, uwagi",
                singleLine = false
            )

            ClimateSection(form = form, actions = actions)

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SpeciesSection(form: AddAnimalFormState, actions: AddAnimalActions) {
    val loaded = (form.speciesState as? SpeciesLoadState.Loaded)?.species.orEmpty()
    val options = loaded.map { it.name } + CUSTOM_SPECIES_OPTION

    val selectedLabel = when {
        form.isCustomSpecies -> CUSTOM_SPECIES_OPTION
        form.selectedSpecies != null -> form.selectedSpecies.name
        form.speciesState is SpeciesLoadState.Loading -> "Ładowanie gatunków…"
        else -> "Wybierz gatunek"
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AppDropdownField(
            selectedValue = selectedLabel,
            options = options,
            label = "Gatunek",
            onValueChanged = { label ->
                if (label == CUSTOM_SPECIES_OPTION) {
                    actions.onCustomSpeciesSelected()
                } else {
                    loaded.firstOrNull { it.name == label }?.let(actions.onSpeciesSelected)
                }
            }
        )

        form.errors.species?.let { FormErrorText(it) }

        if (form.speciesState is SpeciesLoadState.Error) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Nie udało się pobrać listy gatunków.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = actions.onRetryLoadSpecies) { Text("Spróbuj ponownie") }
            }
        }

        form.selectedSpecies?.let { species ->
            Text(
                text = species.scientificName,
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (form.isCustomSpecies) {
            Spacer(modifier = Modifier.height(6.dp))
            AppTextField(
                value = form.customSpeciesName,
                onValueChange = actions.onCustomSpeciesNameChange,
                label = "Nazwa gatunku",
                placeholder = "Np. Gekon liściogoniasty",
                isError = form.errors.species != null,
                errorMessage = null
            )
            Spacer(modifier = Modifier.height(6.dp))
            AppTextField(
                value = form.customScientificName,
                onValueChange = actions.onCustomScientificNameChange,
                label = "Nazwa łacińska · opcjonalnie"
            )
        }
    }
}

@Composable
private fun ClimateSection(form: AddAnimalFormState, actions: AddAnimalActions) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "WYMAGANIA KLIMATYCZNE",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Te wartości posłużą do sprawdzenia, czy terrarium jest odpowiednie. Pola są opcjonalne.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        ClimateField(form.baskingTemp, actions.onBaskingTempChange, "Temperatura basking", "°C", Decimal)
        ClimateField(form.warmSideTemp, actions.onWarmSideTempChange, "Temperatura ciepłej strony", "°C", Decimal)
        ClimateField(form.coolSideTemp, actions.onCoolSideTempChange, "Temperatura chłodnej strony", "°C", Decimal)
        ClimateField(form.nightTemp, actions.onNightTempChange, "Temperatura nocna", "°C", Decimal)
        form.errors.temperature?.let { FormErrorText(it) }

        ClimateField(form.minHumidity, actions.onMinHumidityChange, "Min. wilgotność", "%", Number)
        ClimateField(form.maxHumidity, actions.onMaxHumidityChange, "Maks. wilgotność", "%", Number)
        form.errors.humidity?.let { FormErrorText(it) }
    }
}

@Composable
private fun ClimateField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    unit: String,
    keyboardType: KeyboardType
) {
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        trailingText = unit,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Composable
private fun FormErrorText(message: String) {
    Text(
        text = message,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.error
    )
}

private val previewSpecies = Species(
    id = 2,
    name = "Gekon orzęsiony",
    scientificName = "Correlophus ciliatus",
    minEnclosure = EnclosureSize(45, 45, 90),
    baskingTemp = 26.0,
    warmSideTemp = 24.0,
    coolSideTemp = 21.0,
    nightTemp = 18.0,
    humidityMin = 60,
    humidityMax = 80
)

@Preview(showBackground = true, heightDp = 1800)
@Composable
fun AddAnimalScreenPreview() {
    TerrariumCareTheme {
        AddAnimalContent(
            form = AddAnimalFormState(
                name = "Olive",
                speciesState = SpeciesLoadState.Loaded(listOf(previewSpecies)),
                selectedSpecies = previewSpecies,
                birthMonth = YearMonth.of(2025, 5),
                weight = "18",
                joinedDate = LocalDate.of(2026, 10, 31),
                baskingTemp = "26",
                warmSideTemp = "24",
                coolSideTemp = "21",
                nightTemp = "18",
                minHumidity = "60",
                maxHumidity = "80"
            ),
            actions = AddAnimalActions(),
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 1800)
@Composable
fun AddAnimalScreenCustomSpeciesPreview() {
    TerrariumCareTheme {
        AddAnimalContent(
            form = AddAnimalFormState(
                isCustomSpecies = true,
                speciesState = SpeciesLoadState.Error,
                joinedDate = LocalDate.of(2026, 10, 31),
                errors = AddAnimalErrors(name = "Podaj imię zwierzęcia", species = "Podaj nazwę gatunku")
            ),
            actions = AddAnimalActions(),
            onNavigateBack = {}
        )
    }
}
