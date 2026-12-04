package com.example.terrariumcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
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
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.data.local.enums.LogParentType
import com.example.terrariumcare.domain.model.SELECTABLE_CARE_EVENT_TYPES
import com.example.terrariumcare.domain.model.allowedTargets
import com.example.terrariumcare.domain.model.title
import com.example.terrariumcare.ui.components.AppDropdownField
import com.example.terrariumcare.ui.components.AppPickerField
import com.example.terrariumcare.ui.components.icon
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AddCareEventErrors
import com.example.terrariumcare.ui.viewmodel.AddCareEventViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val POLISH = Locale("pl", "PL")
private val DATE_FORMAT = DateTimeFormatter.ofPattern("d MMMM yyyy", POLISH)
private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")

data class AddCareEventFormState(
    val eventType: CareEventType = CareEventType.FEEDING,
    val target: LogParentType = LogParentType.ANIMAL,
    val animals: List<AnimalEntity> = emptyList(),
    val terrariums: List<TerrariumEntity> = emptyList(),
    val selectedAnimalId: Long? = null,
    val selectedTerrariumId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now(),
    val errors: AddCareEventErrors = AddCareEventErrors()
)

data class AddCareEventActions(
    val onEventTypeSelected: (CareEventType) -> Unit = {},
    val onTargetSelected: (LogParentType) -> Unit = {},
    val onAnimalSelected: (Long) -> Unit = {},
    val onTerrariumSelected: (Long) -> Unit = {},
    val onDateChange: (LocalDate) -> Unit = {},
    val onTimeChange: (LocalTime) -> Unit = {}
)

@Composable
fun AddCareEventScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddCareEventViewModel = hiltViewModel()
) {
    val eventType by viewModel.eventType.collectAsState()
    val target by viewModel.target.collectAsState()
    val animals by viewModel.animals.collectAsState()
    val terrariums by viewModel.terrariums.collectAsState()
    val selectedAnimalId by viewModel.selectedAnimalId.collectAsState()
    val selectedTerrariumId by viewModel.selectedTerrariumId.collectAsState()
    val date by viewModel.date.collectAsState()
    val time by viewModel.time.collectAsState()
    val errors by viewModel.errors.collectAsState()

    AddCareEventContent(
        form = AddCareEventFormState(
            eventType = eventType,
            target = target,
            animals = animals,
            terrariums = terrariums,
            selectedAnimalId = selectedAnimalId,
            selectedTerrariumId = selectedTerrariumId,
            date = date,
            time = time,
            errors = errors
        ),
        actions = AddCareEventActions(
            onEventTypeSelected = viewModel::onEventTypeSelected,
            onTargetSelected = viewModel::onTargetSelected,
            onAnimalSelected = viewModel::onAnimalSelected,
            onTerrariumSelected = viewModel::onTerrariumSelected,
            onDateChange = viewModel::onDateChange,
            onTimeChange = viewModel::onTimeChange
        ),
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCareEventContent(
    form: AddCareEventFormState,
    actions: AddCareEventActions,
    onNavigateBack: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = form.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        actions.onDateChange(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    showDatePicker = false
                }) { Text("Zatwierdź") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Anuluj") } }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = form.time.hour,
            initialMinute = form.time.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Godzina") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    actions.onTimeChange(LocalTime.of(timeState.hour, timeState.minute))
                    showTimePicker = false
                }) { Text("Zatwierdź") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Anuluj") } }
        )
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
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Wstecz",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Zamknij",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = "DODAJ WPIS OPIEKI",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            SectionLabel("Jaki rodzaj opieki?")
            EventTypeGrid(selected = form.eventType, onSelected = actions.onEventTypeSelected)

            SectionLabel("Powiąż wpis z")
            TargetSection(form = form, actions = actions)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    AppPickerField(
                        value = form.date.format(DATE_FORMAT),
                        label = "Data",
                        onClick = { showDatePicker = true },
                        isError = form.errors.date != null
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    AppPickerField(
                        value = form.time.format(TIME_FORMAT),
                        label = "Godzina",
                        onClick = { showTimePicker = true },
                        isError = form.errors.date != null,
                        icon = Icons.Default.AccessTime
                    )
                }
            }
            form.errors.date?.let { ErrorText(it) }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun ErrorText(message: String) {
    Text(text = message, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
}

@Composable
private fun EventTypeGrid(selected: CareEventType, onSelected: (CareEventType) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SELECTABLE_CARE_EVENT_TYPES.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { type ->
                    EventTypeChip(
                        type = type,
                        selected = type == selected,
                        onClick = { onSelected(type) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EventTypeChip(
    type: CareEventType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = type.icon(),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = type.title(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TargetSection(form: AddCareEventFormState, actions: AddCareEventActions) {
    val allowed = form.eventType.allowedTargets()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (allowed.size > 1) {
            TargetToggle(selected = form.target, onSelected = actions.onTargetSelected)
        }

        if (form.target == LogParentType.ANIMAL) {
            if (form.animals.isEmpty()) {
                HintText("Nie masz jeszcze żadnych zwierząt.")
            } else {
                val labels = form.animals.map { animalLabel(it) }
                val selected = form.animals.firstOrNull { it.id == form.selectedAnimalId }
                AppDropdownField(
                    selectedValue = selected?.let { animalLabel(it) } ?: "Wybierz zwierzę",
                    options = labels,
                    label = "Zwierzę",
                    onValueChanged = { label ->
                        form.animals.firstOrNull { animalLabel(it) == label }?.let { actions.onAnimalSelected(it.id) }
                    }
                )
            }
        } else {
            if (form.terrariums.isEmpty()) {
                HintText("Nie masz jeszcze żadnych terrariów.")
            } else {
                val selected = form.terrariums.firstOrNull { it.id == form.selectedTerrariumId }
                AppDropdownField(
                    selectedValue = selected?.name ?: "Wybierz terrarium",
                    options = form.terrariums.map { it.name },
                    label = "Terrarium",
                    onValueChanged = { label ->
                        form.terrariums.firstOrNull { it.name == label }?.let { actions.onTerrariumSelected(it.id) }
                    }
                )
            }
        }

        form.errors.target?.let { ErrorText(it) }

        if (allowed.size > 1) {
            HintText("Wybierz Terrarium, aby zapisać opiekę dla całego habitatu.")
        } else if (allowed == listOf(LogParentType.ANIMAL)) {
            HintText("Ten rodzaj opieki dotyczy konkretnego zwierzęcia.")
        }
    }
}

private fun animalLabel(animal: AnimalEntity) = "${animal.name} · ${animal.species}"

@Composable
private fun HintText(text: String) {
    Text(text = text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun TargetToggle(selected: LogParentType, onSelected: (LogParentType) -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
    ) {
        Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TargetSegment("Zwierzę", selected == LogParentType.ANIMAL, Modifier.weight(1f)) {
                onSelected(LogParentType.ANIMAL)
            }
            TargetSegment("Terrarium", selected == LogParentType.TERRARIUM, Modifier.weight(1f)) {
                onSelected(LogParentType.TERRARIUM)
            }
        }
    }
}

@Composable
private fun TargetSegment(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private val previewAnimal = AnimalEntity(
    id = 1L, terrariumId = 1L, name = "Fern", species = "Gekon orzęsiony", scientificName = "Correlophus ciliatus",
    birthDate = "2023-03-01", sex = "FEMALE", currentWeight = 42.0, joinedDate = "2023-06-01"
)

@Preview(showBackground = true, heightDp = 1000)
@Composable
fun AddCareEventScreenPreview() {
    TerrariumCareTheme {
        AddCareEventContent(
            form = AddCareEventFormState(
                animals = listOf(previewAnimal),
                selectedAnimalId = 1L,
                date = LocalDate.of(2026, 10, 31),
                time = LocalTime.of(19, 0)
            ),
            actions = AddCareEventActions(),
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
fun AddCareEventScreenWeightPreview() {
    TerrariumCareTheme {
        AddCareEventContent(
            form = AddCareEventFormState(
                eventType = CareEventType.WEIGHT,
                date = LocalDate.of(2026, 10, 31),
                time = LocalTime.of(19, 0),
                errors = AddCareEventErrors(target = "Wybierz zwierzę")
            ),
            actions = AddCareEventActions(),
            onNavigateBack = {}
        )
    }
}
