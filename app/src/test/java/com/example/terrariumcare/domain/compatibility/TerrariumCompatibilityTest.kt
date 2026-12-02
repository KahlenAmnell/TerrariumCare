package com.example.terrariumcare.domain.compatibility

import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.domain.model.EnclosureSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TerrariumCompatibilityTest {

    // Gekon orzęsiony: 45x45x90, 18–26 °C, wilgotność 60–80%
    private val crestedGecko = AnimalRequirements(
        minEnclosure = EnclosureSize(45, 45, 90),
        nightTemp = 18.0,
        baskingTemp = 26.0,
        minHumidity = 60,
        maxHumidity = 80
    )

    private fun terrarium(
        width: Int = 45,
        depth: Int = 45,
        height: Int = 90,
        tempMin: Double? = 20.0,
        tempMax: Double? = 25.0,
        humidityMin: Int? = 65,
        humidityMax: Int? = 75
    ) = TerrariumEntity(
        id = 1L, name = "Rainforest retreat", habitatType = "Tropikalne", location = "Pracownia",
        width = width, depth = depth, height = height,
        targetTempMin = tempMin, targetTempMax = tempMax,
        targetHumidityMin = humidityMin, targetHumidityMax = humidityMax
    )

    private fun issues(req: AnimalRequirements, terrarium: TerrariumEntity) =
        checkCompatibility(req, terrarium)

    @Test
    fun matchingTerrarium_hasNoIssues() {
        assertTrue(issues(crestedGecko, terrarium()).isEmpty())
    }

    @Test
    fun terrariumLowerThanRequired_reportsSizeIssue() {
        val result = issues(crestedGecko, terrarium(width = 60, depth = 45, height = 60))

        assertEquals(listOf(CompatibilityIssueType.SIZE), result.map { it.type })
        assertTrue(result.single().message.contains("60 × 45 × 60 cm"))
        assertTrue(result.single().message.contains("45 × 45 × 90 cm"))
    }

    @Test
    fun widthAndDepth_areComparedRegardlessOfOrder() {
        val species = crestedGecko.copy(minEnclosure = EnclosureSize(120, 60, 60))

        assertTrue(issues(species, terrarium(width = 60, depth = 120, height = 60)).isEmpty())
    }

    @Test
    fun tooShortSide_reportsSizeIssue() {
        val species = crestedGecko.copy(minEnclosure = EnclosureSize(120, 60, 60))

        val result = issues(species, terrarium(width = 90, depth = 60, height = 60))

        assertEquals(listOf(CompatibilityIssueType.SIZE), result.map { it.type })
    }

    @Test
    fun unknownTerrariumDimensions_areSkipped() {
        assertTrue(issues(crestedGecko, terrarium(width = 0, depth = 0, height = 0)).isEmpty())
    }

    @Test
    fun tooHotTerrarium_reportsTemperatureIssue() {
        val result = issues(crestedGecko, terrarium(tempMin = 22.0, tempMax = 28.0))

        assertEquals(listOf(CompatibilityIssueType.TEMPERATURE), result.map { it.type })
        assertEquals(
            "Temperatura w terrarium sięga 28 °C, a zwierzę potrzebuje maksymalnie 26 °C.",
            result.single().message
        )
    }

    @Test
    fun tooColdTerrarium_reportsTemperatureIssue() {
        val result = issues(crestedGecko, terrarium(tempMin = 15.5, tempMax = 24.0))

        assertEquals(
            "Temperatura w terrarium spada do 15,5 °C, a zwierzę potrzebuje minimum 18 °C.",
            result.single().message
        )
    }

    @Test
    fun tooDryTerrarium_reportsHumidityIssue() {
        val result = issues(crestedGecko, terrarium(humidityMin = 40, humidityMax = 70))

        assertEquals(listOf(CompatibilityIssueType.HUMIDITY), result.map { it.type })
        assertEquals(
            "Wilgotność w terrarium spada do 40%, a zwierzę potrzebuje minimum 60%.",
            result.single().message
        )
    }

    @Test
    fun tooWetTerrarium_reportsHumidityIssue() {
        val result = issues(crestedGecko, terrarium(humidityMin = 70, humidityMax = 90))

        assertEquals(
            "Wilgotność w terrarium sięga 90%, a zwierzę potrzebuje maksymalnie 80%.",
            result.single().message
        )
    }

    @Test
    fun terrariumWithoutClimateTargets_skipsClimateChecks() {
        val result = issues(
            crestedGecko,
            terrarium(tempMin = null, tempMax = null, humidityMin = null, humidityMax = null)
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun animalWithoutRequirements_hasNoIssues() {
        val result = issues(AnimalRequirements(), terrarium(width = 10, depth = 10, height = 10, tempMax = 50.0))

        assertTrue(result.isEmpty())
    }

    @Test
    fun partialRequirements_areCheckedIndependently() {
        val onlyMaxHumidity = AnimalRequirements(maxHumidity = 50)

        val result = issues(onlyMaxHumidity, terrarium(humidityMax = 75))

        assertEquals(listOf(CompatibilityIssueType.HUMIDITY), result.map { it.type })
    }

    @Test
    fun multipleProblems_areAllReportedInOrder() {
        val result = issues(
            crestedGecko,
            terrarium(width = 30, tempMax = 30.0, humidityMin = 30)
        )

        assertEquals(
            listOf(CompatibilityIssueType.SIZE, CompatibilityIssueType.TEMPERATURE, CompatibilityIssueType.HUMIDITY),
            result.map { it.type }
        )
    }
}
