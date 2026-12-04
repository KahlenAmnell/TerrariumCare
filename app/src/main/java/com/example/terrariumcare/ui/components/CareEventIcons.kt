package com.example.terrariumcare.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.terrariumcare.data.local.enums.CareEventType

fun CareEventType.icon(): ImageVector = when (this) {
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
