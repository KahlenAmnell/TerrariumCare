package com.example.terrariumcare.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.domain.model.CareJournalItem
import com.example.terrariumcare.domain.model.ClimateReadings
import com.example.terrariumcare.domain.model.Terrarium
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class TerrariumDetailsResidentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val terrarium = Terrarium(
        id = 1L, name = "Zielony zakątek", habitatType = "Tropikalne", location = "Salon",
        width = 60, depth = 45, height = 60, photoUri = null,
        targetTempMin = 22.0, targetTempMax = 26.0, targetHumidityMin = 65, targetHumidityMax = 80
    )

    private fun animal(id: Long, name: String) = Animal(
        id = id, terrariumId = 1L, name = name, species = "Gekon orzęsiony",
        scientificName = "Correlophus ciliatus", birthDate = "2023-03-01", sex = "FEMALE",
        currentWeight = 42.0, joinedDate = "2023-06-01"
    )

    private fun show(
        residents: List<Animal>,
        onAnimalClick: (Long) -> Unit = {},
        onAddCareEventClick: () -> Unit = {},
        onSaveMeasurement: (Boolean, String) -> Unit = { _, _ -> },
        climate: ClimateReadings = ClimateReadings(),
        journal: List<CareJournalItem> = emptyList()
    ) {
        composeRule.setContent {
            TerrariumCareTheme {
                TerrariumDetailsContent(
                    terrarium = terrarium,
                    residents = residents,
                    journal = journal,
                    onNavigateBack = {},
                    onNavigateToEditTerrarium = {},
                    onDeleteTerrariumClick = {},
                    onNavigateToAddAnimal = {},
                    onAnimalClick = onAnimalClick,
                    onSaveMeasurement = onSaveMeasurement,
                    climate = climate,
                    onAddCareEventClick = onAddCareEventClick
                )
            }
        }
    }

    @Test
    fun showsResidentTiles() {
        show(listOf(animal(1L, "Fern"), animal(2L, "Moss"), animal(3L, "Ochre")))

        composeRule.onNodeWithText("Fern").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Moss").assertIsDisplayed()
        composeRule.onNodeWithText("Ochre").assertIsDisplayed()
        composeRule.onNodeWithText("Brak zwierząt w tym terrarium.").assertDoesNotExist()
    }

    @Test
    fun clickingResident_opensItsProfile() {
        var clickedId: Long? = null
        show(listOf(animal(7L, "Fern")), onAnimalClick = { clickedId = it })

        composeRule.onNodeWithText("Fern").performScrollTo().performClick()

        assertEquals(7L, clickedId)
    }

    @Test
    fun withoutResidents_showsPlaceholder() {
        show(emptyList())

        composeRule.onNodeWithText("Brak zwierząt w tym terrarium.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun addCareEventButton_invokesCallback() {
        var clicked = false
        show(emptyList(), onAddCareEventClick = { clicked = true })

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("+ Dodaj wpis opieki"))
        composeRule.onNodeWithText("+ Dodaj wpis opieki").performClick()

        assertTrue(clicked)
    }

    @Test
    fun climateCards_showLatestReadings() {
        show(
            emptyList(),
            climate = ClimateReadings(
                temperature = 24.6,
                humidity = 76,
                measuredAt = java.time.LocalDateTime.now()
            )
        )

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("24,6°"))
        composeRule.onNodeWithText("24,6°").assertIsDisplayed()
        composeRule.onNodeWithText("76%").assertIsDisplayed()
    }

    @Test
    fun saveMeasurement_withValidValue_invokesCallback() {
        var saved: Pair<Boolean, String>? = null
        show(emptyList(), onSaveMeasurement = { isTemperature, value -> saved = isTemperature to value })

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Zapisz pomiar"))
        composeRule.onNode(hasSetTextAction()).performTextInput("24,5")
        composeRule.onNodeWithText("Zapisz pomiar").performClick()

        assertEquals(true to "24,5", saved)
    }

    @Test
    fun saveMeasurement_withInvalidValue_showsErrorAndSkipsCallback() {
        var called = false
        show(emptyList(), onSaveMeasurement = { _, _ -> called = true })

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Zapisz pomiar"))
        composeRule.onNode(hasSetTextAction()).performTextInput("abc")
        composeRule.onNodeWithText("Zapisz pomiar").performClick()

        composeRule.onNodeWithText("Podaj temperaturę od -30 do 80 °C").assertIsDisplayed()
        assertFalse(called)
    }

    @Test
    fun journal_withoutEntries_showsPlaceholder() {
        show(emptyList())

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Brak wpisów w dzienniku."))
        composeRule.onNodeWithText("Dziennik opieki").assertIsDisplayed()
        composeRule.onNodeWithText("Brak wpisów w dzienniku.").assertIsDisplayed()
    }

    @Test
    fun journal_showsEntries() {
        show(
            emptyList(),
            journal = listOf(
                CareJournalItem(1, CareEventType.MISTING, "Zraszanie", "Rano", LocalDate.of(2026, 10, 29)),
                CareJournalItem(2, CareEventType.MEASUREMENT, "Pomiar", "24 °C · 70%", LocalDate.of(2026, 10, 28))
            )
        )

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Pomiar"))
        composeRule.onNodeWithText("Zraszanie").assertIsDisplayed()
        composeRule.onNodeWithText("24 °C · 70%").assertIsDisplayed()
    }
}
