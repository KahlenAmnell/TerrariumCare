package com.example.terrariumcare.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.domain.model.Terrarium
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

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
        onAddCareEventClick: () -> Unit = {}
    ) {
        composeRule.setContent {
            TerrariumCareTheme {
                TerrariumDetailsContent(
                    terrarium = terrarium,
                    residents = residents,
                    logs = emptyList(),
                    onNavigateBack = {},
                    onNavigateToEditTerrarium = {},
                    onDeleteTerrariumClick = {},
                    onNavigateToAddAnimal = {},
                    onAnimalClick = onAnimalClick,
                    onLogQuickAction = { _, _ -> },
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
}
