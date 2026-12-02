package com.example.terrariumcare.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AddAnimalErrors
import com.example.terrariumcare.ui.viewmodel.SpeciesLoadState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class AddAnimalScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun show(
        form: AddAnimalFormState = AddAnimalFormState(joinedDate = LocalDate.of(2026, 10, 31)),
        actions: AddAnimalActions = AddAnimalActions()
    ) {
        composeRule.setContent {
            TerrariumCareTheme {
                AddAnimalContent(form = form, actions = actions, onNavigateBack = {})
            }
        }
    }

    @Test
    fun showsTitleAndMainFields() {
        show()

        composeRule.onNodeWithText("DODAJ ZWIERZĘ").assertIsDisplayed()
        composeRule.onNodeWithText("Dodaj portret").assertIsDisplayed()
        composeRule.onNodeWithText("Imię zwierzęcia").assertIsDisplayed()
        composeRule.onNodeWithText("Gatunek").assertIsDisplayed()
        composeRule.onNodeWithText("Data urodzenia").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Płeć").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("WYMAGANIA KLIMATYCZNE").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun showsBirthMonthAndJoinedDateInPolish() {
        show(
            AddAnimalFormState(
                birthMonth = YearMonth.of(2025, 5),
                joinedDate = LocalDate.of(2026, 10, 31)
            )
        )

        composeRule.onNodeWithText("maj 2025").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("31 października 2026").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun customSpecies_showsNameAndScientificNameFields() {
        show(AddAnimalFormState(isCustomSpecies = true))

        composeRule.onNodeWithText("Nazwa gatunku").assertIsDisplayed()
        composeRule.onNodeWithText("Nazwa łacińska · opcjonalnie").assertIsDisplayed()
    }

    @Test
    fun showsValidationErrors() {
        show(
            AddAnimalFormState(
                errors = AddAnimalErrors(name = "Podaj imię zwierzęcia", species = "Wybierz gatunek")
            )
        )

        composeRule.onNodeWithText("Podaj imię zwierzęcia").assertIsDisplayed()
        composeRule.onAllNodesWithText("Wybierz gatunek").assertCountEquals(2)
    }

    @Test
    fun speciesLoadError_offersRetry() {
        var retried = false
        show(
            AddAnimalFormState(speciesState = SpeciesLoadState.Error),
            AddAnimalActions(onRetryLoadSpecies = { retried = true })
        )

        composeRule.onNodeWithText("Nie udało się pobrać listy gatunków.").assertIsDisplayed()
        composeRule.onNodeWithText("Spróbuj ponownie").performClick()

        assertTrue(retried)
    }

    @Test
    fun typingName_invokesCallback() {
        var typed = ""
        show(actions = AddAnimalActions(onNameChange = { typed = it }))

        composeRule.onAllNodes(hasSetTextAction())[0].performTextInput("Olive")

        assertEquals("Olive", typed)
    }
}
