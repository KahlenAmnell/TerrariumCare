package com.example.terrariumcare.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.domain.model.Animal
import com.example.terrariumcare.domain.model.CareJournalItem
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class AnimalProfileScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val animal = Animal(
        id = 1L, terrariumId = 1L, name = "Fern", species = "Gekon orzęsiony",
        scientificName = "Correlophus ciliatus", birthDate = "2023-03-14", sex = "FEMALE",
        currentWeight = 42.0, joinedDate = "2023-06-01"
    )

    private fun show(
        journal: List<CareJournalItem>,
        onBack: () -> Unit = {},
        onAdd: () -> Unit = {},
        animal: Animal = this.animal,
        terrariumName: String? = null,
        onTerrariumClick: () -> Unit = {},
        onDeleteClick: () -> Unit = {},
        onEditClick: () -> Unit = {}
    ) {
        composeRule.setContent {
            TerrariumCareTheme {
                AnimalProfileContent(
                    animal = animal,
                    careJournal = journal,
                    onNavigateBack = onBack,
                    onAddCareEventClick = onAdd,
                    terrariumName = terrariumName,
                    onTerrariumClick = onTerrariumClick,
                    onDeleteClick = onDeleteClick,
                    onEditClick = onEditClick,
                    today = LocalDate.of(2026, 10, 30)
                )
            }
        }
    }

    private fun scrollToText(text: String) {
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(text))
    }

    @Test
    fun showsProfileDetails() {
        show(emptyList())

        composeRule.onNodeWithText("Fern").assertIsDisplayed()
        composeRule.onNodeWithText("Gekon orzęsiony").assertIsDisplayed()
        composeRule.onNodeWithText("Samica").assertIsDisplayed()
        composeRule.onNodeWithText("marzec 2023").assertIsDisplayed()
        composeRule.onNodeWithText("3 lata, 7 miesięcy").assertIsDisplayed()
        composeRule.onNodeWithText("42 g").assertIsDisplayed()
    }

    @Test
    fun showsTerrariumNameAndOpensIt() {
        var clicked = false
        show(emptyList(), terrariumName = "Leśna oaza", onTerrariumClick = { clicked = true })

        composeRule.onNodeWithText("Leśna oaza").performClick()

        assertTrue(clicked)
    }

    @Test
    fun animalWithoutTerrarium_showsMissingTerrariumInfo() {
        show(emptyList(), animal = animal.copy(terrariumId = null))

        composeRule.onNodeWithText("Brak przypisanego terrarium").assertIsDisplayed()
    }

    @Test
    fun menu_editInvokesCallback() {
        var editClicked = false
        show(emptyList(), onEditClick = { editClicked = true })

        composeRule.onNodeWithContentDescription("Menu").performClick()
        composeRule.onNodeWithText("Edytuj zwierzę").performClick()

        assertTrue(editClicked)
    }

    @Test
    fun menu_deleteInvokesCallback() {
        var deleteClicked = false
        show(emptyList(), onDeleteClick = { deleteClicked = true })

        composeRule.onNodeWithContentDescription("Menu").performClick()
        composeRule.onNodeWithText("Usuń zwierzę").performClick()

        assertTrue(deleteClicked)
    }

    @Test
    fun emptyJournal_showsPlaceholder() {
        show(emptyList())

        scrollToText("Brak wpisów w dzienniku.")
        composeRule.onNodeWithText("Brak wpisów w dzienniku.").assertIsDisplayed()
    }

    @Test
    fun journal_showsEntryWithMonthHeader() {
        show(listOf(CareJournalItem(1, CareEventType.FEEDING, "Karmienie", "2 g", LocalDate.of(2026, 10, 29))))

        scrollToText("PAŹDZIERNIK 2026")
        composeRule.onNodeWithText("PAŹDZIERNIK 2026").assertIsDisplayed()
        composeRule.onNodeWithText("Karmienie").assertIsDisplayed()
    }

    @Test
    fun addCareEventButton_invokesCallback() {
        var clicked = false
        show(emptyList(), onAdd = { clicked = true })

        composeRule.onNodeWithText("+ Dodaj wpis opieki").performClick()

        assertTrue(clicked)
    }
}
