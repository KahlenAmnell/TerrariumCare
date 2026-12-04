package com.example.terrariumcare.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.terrariumcare.domain.compatibility.CompatibilityIssue
import com.example.terrariumcare.domain.compatibility.CompatibilityIssueType
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AssignableAnimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AssignAnimalDialogsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun assignable(id: Long, name: String, terrarium: String?) = AssignableAnimal(
        animal = Animal(
            id = id, terrariumId = null, name = name, species = "Gekon orzęsiony",
            scientificName = "Correlophus ciliatus", birthDate = "2023-03-01", sex = "FEMALE",
            currentWeight = 42.0, joinedDate = "2023-06-01"
        ),
        currentTerrariumName = terrarium
    )

    @Test
    fun choiceDialog_offersNewAndExistingAnimal() {
        var newClicked = false
        var existingClicked = false
        composeRule.setContent {
            TerrariumCareTheme {
                AddAnimalChoiceDialog(
                    onNewAnimal = { newClicked = true },
                    onExistingAnimal = { existingClicked = true },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("Dodaj nowe zwierzę").performClick()
        composeRule.onNodeWithText("Wybierz z istniejących").performClick()

        assertTrue(newClicked)
        assertTrue(existingClicked)
    }

    @Test
    fun pickerDialog_showsCurrentTerrariumAndReturnsSelection() {
        var selectedId: Long? = null
        composeRule.setContent {
            TerrariumCareTheme {
                AssignAnimalDialog(
                    animals = listOf(assignable(1L, "Fern", null), assignable(2L, "Ochre", "Pustynia")),
                    onSelect = { selectedId = it.animal.id },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("Brak terrarium").assertIsDisplayed()
        composeRule.onNodeWithText("Obecnie: Pustynia").assertIsDisplayed()
        composeRule.onNodeWithText("Ochre").performClick()

        assertEquals(2L, selectedId)
    }

    @Test
    fun warningDialog_listsIssuesAndConfirms() {
        var confirmed = false
        composeRule.setContent {
            TerrariumCareTheme {
                AssignmentWarningDialog(
                    animalName = "Fern",
                    issues = listOf(CompatibilityIssue(CompatibilityIssueType.TEMPERATURE, "Za gorąco.")),
                    onConfirm = { confirmed = true },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("• Za gorąco.").assertIsDisplayed()
        composeRule.onNodeWithText("Przypisz mimo to").performClick()

        assertTrue(confirmed)
    }
}
