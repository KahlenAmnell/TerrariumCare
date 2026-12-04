package com.example.terrariumcare.domain.model

data class EnclosureSize(
    val width: Int,
    val depth: Int,
    val height: Int
)

data class Species(
    val id: Int,
    val name: String,
    val scientificName: String,
    val minEnclosure: EnclosureSize?,
    val baskingTemp: Double,
    val warmSideTemp: Double,
    val coolSideTemp: Double,
    val nightTemp: Double,
    val humidityMin: Int,
    val humidityMax: Int
)
