package com.example.terrariumcare.data.mappers

import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.domain.model.Terrarium

fun TerrariumEntity.toDomainModel(): Terrarium = Terrarium(
    id = id,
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
    targetHumidityMax = targetHumidityMax
)

fun Terrarium.toEntity(): TerrariumEntity = TerrariumEntity(
    id = id,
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
    targetHumidityMax = targetHumidityMax
)
