package com.example.terrariumcare.data.mappers

import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.domain.model.Animal

fun AnimalEntity.toDomainModel(): Animal = Animal(
    id = id,
    terrariumId = terrariumId,
    name = name,
    species = species,
    scientificName = scientificName,
    birthDate = birthDate,
    sex = sex,
    currentWeight = currentWeight,
    joinedDate = joinedDate,
    notes = notes,
    photoUri = photoUri
)
