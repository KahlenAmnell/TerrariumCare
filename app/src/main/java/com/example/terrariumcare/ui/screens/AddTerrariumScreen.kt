package com.example.terrariumcare.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import com.example.terrariumcare.utils.createGalleryImageUri
import com.example.terrariumcare.utils.deleteEmptyGalleryEntry
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.terrariumcare.ui.components.AppButton
import com.example.terrariumcare.ui.components.AppDropdownField
import com.example.terrariumcare.ui.components.AppTextField
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AddTerrariumViewModel

@Composable
fun AddTerrariumScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddTerrariumViewModel = hiltViewModel()
) {
    val name by viewModel.name.collectAsState()
    val habitatType by viewModel.habitatType.collectAsState()
    val location by viewModel.location.collectAsState()
    val width by viewModel.width.collectAsState()
    val depth by viewModel.depth.collectAsState()
    val height by viewModel.height.collectAsState()
    val isError by viewModel.isError.collectAsState()
    val dimensionsError by viewModel.dimensionsError.collectAsState()
    val temperatureError by viewModel.temperatureError.collectAsState()
    val humidityError by viewModel.humidityError.collectAsState()
    val photoUri by viewModel.photoUri.collectAsState()

    val targetTempMin by viewModel.targetTempMin.collectAsState()
    val targetTempMax by viewModel.targetTempMax.collectAsState()
    val targetHumidityMin by viewModel.targetHumidityMin.collectAsState()
    val targetHumidityMax by viewModel.targetHumidityMax.collectAsState()

    AddTerrariumContent(
        isEditMode = viewModel.isEditMode,
        name = name,
        habitatType = habitatType,
        location = location,
        width = width,
        depth = depth,
        height = height,
        photoUri = photoUri,
        targetTempMin = targetTempMin,
        targetTempMax = targetTempMax,
        targetHumidityMin = targetHumidityMin,
        targetHumidityMax = targetHumidityMax,
        isError = isError,
        dimensionsError = dimensionsError,
        temperatureError = temperatureError,
        humidityError = humidityError,
        onNameChange = viewModel::onNameChange,
        onHabitatTypeChange = viewModel::onHabitatTypeChange,
        onLocationChange = viewModel::onLocationChange,
        onWidthChange = viewModel::onWidthChange,
        onDepthChange = viewModel::onDepthChange,
        onHeightChange = viewModel::onHeightChange,
        onPhotoUriChange = viewModel::onPhotoUriChange,
        onTargetTempMinChange = viewModel::onTargetTempMinChange,
        onTargetTempMaxChange = viewModel::onTargetTempMaxChange,
        onTargetHumidityMinChange = viewModel::onTargetHumidityMinChange,
        onTargetHumidityMaxChange = viewModel::onTargetHumidityMaxChange,
        hasUnsavedChanges = viewModel::hasUnsavedChanges,
        onSaveClick = {
            viewModel.saveTerrarium {
                onNavigateBack()
            }
        },
        onDiscard = {
            viewModel.resetForm()
            onNavigateBack()
        }
    )
}

@Composable
fun AddTerrariumContent(
    name: String,
    habitatType: String,
    location: String,
    width: String,
    depth: String,
    height: String,
    photoUri: String?,
    targetTempMin: String = "",
    targetTempMax: String = "",
    targetHumidityMin: String = "",
    targetHumidityMax: String = "",
    isError: Boolean,
    dimensionsError: String? = null,
    temperatureError: String? = null,
    humidityError: String? = null,
    onNameChange: (String) -> Unit,
    onHabitatTypeChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onWidthChange: (String) -> Unit,
    onDepthChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onPhotoUriChange: (String?) -> Unit,
    onTargetTempMinChange: (String) -> Unit = {},
    onTargetTempMaxChange: (String) -> Unit = {},
    onTargetHumidityMinChange: (String) -> Unit = {},
    onTargetHumidityMaxChange: (String) -> Unit = {},
    onSaveClick: () -> Unit,
    isEditMode: Boolean = false,
    hasUnsavedChanges: () -> Boolean = { false },
    onDiscard: () -> Unit = {}
) {
    var showExitDialog by remember { mutableStateOf(false) }
    val requestBack = {
        if (hasUnsavedChanges()) showExitDialog = true else onDiscard()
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
                        onDiscard()
                    }) { Text("Odrzuć zmiany") }
                }
            }
        )
    }

    val context = LocalContext.current
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) onPhotoUriChange(uri.toString())
        }
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            val captured = pendingCameraUri
            if (success) {
                onPhotoUriChange(captured)
            } else if (captured != null) {
                deleteEmptyGalleryEntry(context, android.net.Uri.parse(captured))
            }
            pendingCameraUri = null
        }
    )

    val launchCamera = {
        val uri = createGalleryImageUri(context)
        if (uri != null) {
            pendingCameraUri = uri.toString()
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Nie udało się przygotować zdjęcia", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { results ->
            if (results.values.all { it }) {
                launchCamera()
            } else {
                Toast.makeText(
                    context,
                    "Brak zgody na użycie aparatu",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    )

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            title = { Text("Zdjęcie terrarium") },
            text = {
                Column {
                    TextButton(onClick = {
                        showPhotoSourceDialog = false
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) { Text("Wybierz z galerii") }
                    TextButton(onClick = {
                        showPhotoSourceDialog = false
                        cameraPermissionLauncher.launch(requiredCameraPermissions())
                    }) { Text("Zrób zdjęcie") }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoSourceDialog = false }) { Text("Anuluj") }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = requestBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Wstecz",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isEditMode) "EDYTUJ TERRARIUM" else "DODAJ TERRARIUM",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .clickable { showPhotoSourceDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    if (!photoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Zdjęcie terrarium",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Dodaj zdjęcie",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Dodaj zdjęcie terrarium",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    if (!photoUri.isNullOrBlank()) Button(
                        onClick = { showPhotoSourceDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Zmień zdjęcie",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            item {
                AppTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = "Nazwa terrarium",
                    placeholder = "Leśna oaza",
                    isError = isError,
                    errorMessage = if (isError) "Nazwa nie może być pusta" else null
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        AppDropdownField(
                            selectedValue = habitatType,
                            options = listOf("Tropikalne", "Pustynne", "Umiarkowane", "Paludarium", "Inne"),
                            label = "Typ środowiska",
                            onValueChanged = onHabitatTypeChange
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        AppTextField(
                            value = location,
                            onValueChange = onLocationChange,
                            label = "Lokalizacja",
                            placeholder = "Gabinet / Salon",
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Wymiary",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            AppTextField(
                                value = width,
                                onValueChange = onWidthChange,
                                label = "Szerokość",
                                trailingText = "cm",
                                singleLine = true,
                                isError = dimensionsError != null
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            AppTextField(
                                value = depth,
                                onValueChange = onDepthChange,
                                label = "Głębokość",
                                trailingText = "cm",
                                singleLine = true,
                                isError = dimensionsError != null
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            AppTextField(
                                value = height,
                                onValueChange = onHeightChange,
                                label = "Wysokość",
                                trailingText = "cm",
                                singleLine = true,
                                isError = dimensionsError != null
                            )
                        }
                    }
                    FormErrorText(dimensionsError)
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Docelowy klimat (Wymagania)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            AppTextField(
                                value = targetTempMin,
                                onValueChange = onTargetTempMinChange,
                                label = "Temp. min",
                                trailingText = "°C",
                                singleLine = true,
                                isError = temperatureError != null
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            AppTextField(
                                value = targetTempMax,
                                onValueChange = onTargetTempMaxChange,
                                label = "Temp. max",
                                trailingText = "°C",
                                singleLine = true,
                                isError = temperatureError != null
                            )
                        }
                    }
                    FormErrorText(temperatureError)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            AppTextField(
                                value = targetHumidityMin,
                                onValueChange = onTargetHumidityMinChange,
                                label = "Wilgotność min",
                                trailingText = "%",
                                singleLine = true,
                                isError = humidityError != null
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            AppTextField(
                                value = targetHumidityMax,
                                onValueChange = onTargetHumidityMaxChange,
                                label = "Wilgotność max",
                                trailingText = "%",
                                singleLine = true,
                                isError = humidityError != null
                            )
                        }
                    }
                    FormErrorText(humidityError)
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                AppButton(
                    text = if (isEditMode) "Zapisz zmiany" else "Stwórz terrarium",
                    onClick = onSaveClick
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddTerrariumScreenPreview() {
    TerrariumCareTheme {
        AddTerrariumContent(
            name = "Leśna oaza 60x45",
            habitatType = "Tropikalne",
            location = "Salon",
            width = "60",
            depth = "45",
            height = "60",
            photoUri = null,
            targetTempMin = "22",
            targetTempMax = "26",
            targetHumidityMin = "65",
            targetHumidityMax = "80",
            isError = false,
            onNameChange = {},
            onHabitatTypeChange = {},
            onLocationChange = {},
            onWidthChange = {},
            onDepthChange = {},
            onHeightChange = {},
            onPhotoUriChange = {},
            onSaveClick = {}
        )
    }
}

private fun requiredCameraPermissions(): Array<String> =
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        arrayOf(Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE)
    } else {
        arrayOf(Manifest.permission.CAMERA)
    }

@Composable
private fun FormErrorText(message: String?) {
    if (message != null) {
        Text(
            text = message,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.error
        )
    }
}
