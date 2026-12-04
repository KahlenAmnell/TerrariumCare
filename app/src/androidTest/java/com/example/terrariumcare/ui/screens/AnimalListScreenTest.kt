package com.example.terrariumcare.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AnimalListItem
import com.example.terrariumcare.ui.viewmodel.AnimalListUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AnimalListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun item(id: Long, name: String, terrarium: String?, weight: Double) = AnimalListItem(
        animal = Animal(
            id = id, terrariumId = id, name = name, species = "Gekon orzęsiony",
            scientificName = "Correlophus ciliatus", birthDate = "2023-03-14", sex = "FEMALE",
            currentWeight = weight, joinedDate = "2023-06-01"
        ),
        terrariumName = terrarium
    )

    private fun show(
        state: AnimalListUiState,
        onAnimalClick: (Long) -> Unit = {},
        onAddAnimalClick: () -> Unit = {}
    ) {
        composeRule.setContent {
            TerrariumCareTheme {
                AnimalListContent(
                    uiState = state,
                    onAnimalClick = onAnimalClick,
                    onAddAnimalClick = onAddAnimalClick
                )
            }
        }
    }

    @Test
    fun showsAnimalsWithSummary() {
        show(
            AnimalListUiState(
                items = listOf(
                    item(1L, "Fern", "Verdant canopy", 42.0),
                    item(2L, "Ochre", "Desert nook", 61.0)
                ),
                terrariumCount = 2
            )
        )

        composeRule.onNodeWithText("Twoje zwierzęta").assertIsDisplayed()
        composeRule.onNodeWithText("2 zwierzęta • 2 terraria").assertIsDisplayed()
        composeRule.onNodeWithText("Fern").assertIsDisplayed()
        composeRule.onNodeWithText("Verdant canopy").assertIsDisplayed()
        composeRule.onNodeWithText("Ochre").assertIsDisplayed()
    }

    @Test
    fun animalWithoutTerrarium_showsMissingTerrariumLabel() {
        show(AnimalListUiState(items = listOf(item(1L, "Fern", null, 42.0))))

        composeRule.onNodeWithText("Brak terrarium").assertIsDisplayed()
    }

    @Test
    fun showsEmptyStateWhenThereAreNoAnimals() {
        show(AnimalListUiState())

        composeRule.onNodeWithText("Nie masz jeszcze żadnych zwierząt.", substring = true).assertIsDisplayed()
    }

    @Test
    fun clickingAnimal_passesItsId() {
        var clickedId: Long? = null
        show(
            AnimalListUiState(items = listOf(item(7L, "Fern", "Verdant canopy", 42.0)), terrariumCount = 1),
            onAnimalClick = { clickedId = it }
        )

        composeRule.onNodeWithText("Fern").performClick()

        assertEquals(7L, clickedId)
    }

    @Test
    fun clickingAddAnimal_invokesCallback() {
        var clicked = false
        show(AnimalListUiState(), onAddAnimalClick = { clicked = true })

        composeRule.onNodeWithText("+ Dodaj zwierzę").performClick()

        assertTrue(clicked)
    }
}
