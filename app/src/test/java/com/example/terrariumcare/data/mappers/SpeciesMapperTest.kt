package com.example.terrariumcare.data.mappers

import com.example.terrariumcare.data.remote.dto.SpeciesDto
import com.example.terrariumcare.domain.model.EnclosureSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpeciesMapperTest {

    @Test
    fun parseEnclosureSize_readsPlainDimensions() {
        assertEquals(EnclosureSize(120, 60, 60), parseEnclosureSize("120x60x60 cm"))
    }

    @Test
    fun parseEnclosureSize_ignoresTrailingComment() {
        assertEquals(EnclosureSize(45, 45, 90), parseEnclosureSize("45x45x90 cm (pionowe)"))
        assertEquals(EnclosureSize(60, 60, 120), parseEnclosureSize("60x60x120 cm (pionowe, siatkowe)"))
    }

    @Test
    fun parseEnclosureSize_acceptsMultiplicationSignAndSpaces() {
        assertEquals(EnclosureSize(90, 45, 45), parseEnclosureSize("90 × 45 × 45 cm"))
    }

    @Test
    fun parseEnclosureSize_returnsNullForUnreadableText() {
        assertNull(parseEnclosureSize("brak danych"))
        assertNull(parseEnclosureSize("120x60 cm"))
        assertNull(parseEnclosureSize(""))
    }

    @Test
    fun dtoToDomainModel_mapsPolishNameAndClimate() {
        val dto = SpeciesDto(
            id = 2, name = "Crested Gecko", namePl = "Gekon orzęsiony",
            scientificName = "Correlophus ciliatus", sourceUrl = "https://example.com",
            minEnclosureSize = "45x45x90 cm (pionowe)",
            baskingTempC = 26.0, warmSideTempC = 24.0, coolSideTempC = 21.0, nightTempC = 18.0,
            humidityMinPercent = 60, humidityMaxPercent = 80,
            fergusonZoneUvb = "Zone 1 / Zone 2", dietType = "Frugivore", description = "Opis"
        )

        val species = dto.toDomainModel()

        assertEquals(2, species.id)
        assertEquals("Gekon orzęsiony", species.name)
        assertEquals("Correlophus ciliatus", species.scientificName)
        assertEquals(EnclosureSize(45, 45, 90), species.minEnclosure)
        assertEquals(26.0, species.baskingTemp, 0.0)
        assertEquals(24.0, species.warmSideTemp, 0.0)
        assertEquals(21.0, species.coolSideTemp, 0.0)
        assertEquals(18.0, species.nightTemp, 0.0)
        assertEquals(60, species.humidityMin)
        assertEquals(80, species.humidityMax)
    }
}
