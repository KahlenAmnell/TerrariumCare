package com.example.terrariumcare.data.mappers

import com.example.terrariumcare.data.remote.dto.SpeciesDto
import com.example.terrariumcare.domain.model.EnclosureSize
import com.example.terrariumcare.domain.model.Species

private val ENCLOSURE_REGEX = Regex("""(\d+)\s*[x×]\s*(\d+)\s*[x×]\s*(\d+)""")

fun parseEnclosureSize(text: String): EnclosureSize? {
    val match = ENCLOSURE_REGEX.find(text) ?: return null
    val (width, depth, height) = match.destructured
    return EnclosureSize(width.toInt(), depth.toInt(), height.toInt())
}

fun SpeciesDto.toDomainModel(): Species = Species(
    id = id,
    name = namePl,
    scientificName = scientificName,
    minEnclosure = parseEnclosureSize(minEnclosureSize),
    baskingTemp = baskingTempC,
    warmSideTemp = warmSideTempC,
    coolSideTemp = coolSideTempC,
    nightTemp = nightTempC,
    humidityMin = humidityMinPercent,
    humidityMax = humidityMaxPercent
)
