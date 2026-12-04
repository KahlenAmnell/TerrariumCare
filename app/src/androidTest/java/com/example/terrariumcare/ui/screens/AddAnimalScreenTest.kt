package com.example.terrariumcare.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.domain.compatibility.CompatibilityIssue
import com.example.terrariumcare.domain.compatibility.CompatibilityIssueType
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AddAnimalErrors
import com.example.terrariumcare.ui.viewmodel.SpeciesLoadState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        actions: AddAnimalActions = AddAnimalActions(),
        hasUnsavedChanges: Boolean = false,
        onSaveClick: () -> Unit = {},
        onAddTerrariumClick: () -> Unit = {},
        onNavigateBack: () -> Unit = {}
    ) {
        composeRule.setContent {
            TerrariumCareTheme {
                AddAnimalContent(
                    form = form,
                    actions = actions,
                    onNavigateBack = onNavigateBack,
                    hasUnsavedChanges = { hasUnsavedChanges },
                    onSaveClick = onSaveClick,
                    onAddTerrariumClick = onAddTerrariumClick
                )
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
    fun backWithoutChanges_leavesImmediately() {
        var left = false
        show(onNavigateBack = { left = true })

        composeRule.onNodeWithContentDescription("Wstecz").performClick()

        assertTrue(left)
    }

    @Test
    fun backWithUnsavedChanges_asksForConfirmation() {
        var left = false
        show(hasUnsavedChanges = true, onNavigateBack = { left = true })

        composeRule.onNodeWithContentDescription("Wstecz").performClick()

        composeRule.onNodeWithText("Niezapisane zmiany").assertIsDisplayed()
        assertFalse(left)
    }

    @Test
    fun exitDialog_discardLeaves() {
        var left = false
        show(hasUnsavedChanges = true, onNavigateBack = { left = true })

        composeRule.onNodeWithContentDescription("Zamknij").performClick()
        composeRule.onNodeWithText("Odrzuć zmiany").performClick()

        assertTrue(left)
    }

    @Test
    fun exitDialog_stayKeepsForm() {
        var left = false
        show(hasUnsavedChanges = true, onNavigateBack = { left = true })

        composeRule.onNodeWithContentDescription("Wstecz").performClick()
        composeRule.onNodeWithText("Zostań").performClick()

        composeRule.onNodeWithText("Niezapisane zmiany").assertDoesNotExist()
        assertFalse(left)
    }

    @Test
    fun exitDialog_saveInvokesSave() {
        var saved = false
        show(hasUnsavedChanges = true, onSaveClick = { saved = true })

        composeRule.onNodeWithContentDescription("Wstecz").performClick()
        composeRule.onNodeWithText("Zapisz").performClick()

        assertTrue(saved)
    }

    private val terrarium = TerrariumEntity(
        id = 7, name = "Terrarium Olive", habitatType = "Tropikalne", location = "Salon",
        width = 60, depth = 45, height = 60
    )

    @Test
    fun noTerrariums_showsHintInsteadOfDropdown() {
        show()

        composeRule.onNodeWithText("Nie masz jeszcze żadnego terrarium", substring = true)
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun selectingTerrarium_invokesCallbackWithId() {
        var selectedId: Long? = null
        show(
            form = AddAnimalFormState(terrariums = listOf(terrarium)),
            actions = AddAnimalActions(onTerrariumSelected = { selectedId = it })
        )

        composeRule.onNodeWithText("Wybierz terrarium").performScrollTo().performClick()
        composeRule.onNodeWithText("Terrarium Olive").performClick()

        assertEquals(7L, selectedId)
    }

    @Test
    fun compatibilityIssues_areShownAsWarnings() {
        show(
            form = AddAnimalFormState(
                terrariums = listOf(terrarium),
                selectedTerrariumId = 7,
                compatibilityIssues = listOf(
                    CompatibilityIssue(CompatibilityIssueType.SIZE, "Terrarium jest za małe.")
                )
            )
        )

        composeRule.onNodeWithText("To terrarium może nie być odpowiednie").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("• Terrarium jest za małe.").assertIsDisplayed()
    }

    @Test
    fun noTerrariums_addTerrariumButtonInvokesCallback() {
        var clicked = false
        show(onAddTerrariumClick = { clicked = true })

        composeRule.onNodeWithText("Dodaj terrarium").performScrollTo().performClick()

        assertTrue(clicked)
    }

    @Test
    fun withTerrariums_addNewTerrariumLinkInvokesCallback() {
        var clicked = false
        show(
            form = AddAnimalFormState(terrariums = listOf(terrarium)),
            onAddTerrariumClick = { clicked = true }
        )

        composeRule.onNodeWithText("+ Dodaj nowe terrarium").performScrollTo().performClick()

        assertTrue(clicked)
    }

    @Test
    fun editMode_showsEditTitleAndSaveChangesButton() {
        show(form = AddAnimalFormState(isEditing = true))

        composeRule.onNodeWithText("EDYTUJ ZWIERZĘ").assertIsDisplayed()
        composeRule.onNodeWithText("Zapisz zmiany").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun saveButton_invokesSave() {
        var saved = false
        show(onSaveClick = { saved = true })

        composeRule.onNodeWithText("Dodaj zwierzę").performScrollTo().performClick()

        assertTrue(saved)
    }

    @Test
    fun typingName_invokesCallback() {
        var typed = ""
        show(actions = AddAnimalActions(onNameChange = { typed = it }))

        composeRule.onAllNodes(hasSetTextAction())[0].performTextInput("Olive")

        assertEquals("Olive", typed)
    }
}
