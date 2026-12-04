package com.example.terrariumcare.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.terrariumcare.data.local.entities.AnimalEntity
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.data.local.enums.CareEventType
import com.example.terrariumcare.data.local.enums.LogParentType
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import com.example.terrariumcare.ui.viewmodel.AddCareEventErrors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class AddCareEventScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val animal = AnimalEntity(
        id = 4L, terrariumId = 1L, name = "Fern", species = "Gekon orzęsiony", scientificName = "C. ciliatus",
        birthDate = "2023-03-01", sex = "FEMALE", currentWeight = 42.0, joinedDate = "2023-06-01"
    )
    private val terrarium = TerrariumEntity(
        id = 7L, name = "Leśna oaza", habitatType = "Tropikalne", location = "Salon",
        width = 60, depth = 45, height = 90
    )

    private fun show(
        form: AddCareEventFormState = AddCareEventFormState(
            date = LocalDate.of(2026, 10, 31),
            time = LocalTime.of(19, 0)
        ),
        actions: AddCareEventActions = AddCareEventActions(),
        onNavigateBack: () -> Unit = {}
    ) {
        composeRule.setContent {
            TerrariumCareTheme {
                AddCareEventContent(form = form, actions = actions, onNavigateBack = onNavigateBack)
            }
        }
    }

    @Test
    fun showsTitleAndAllEventTypes() {
        show()

        composeRule.onNodeWithText("DODAJ WPIS OPIEKI").assertIsDisplayed()
        listOf("Karmienie", "Ważenie", "Zraszanie", "Czyszczenie", "Wylinka", "Zdrowie").forEach {
            composeRule.onNodeWithText(it).assertIsDisplayed()
        }
    }

    @Test
    fun clickingEventType_invokesCallback() {
        var selected: CareEventType? = null
        show(actions = AddCareEventActions(onEventTypeSelected = { selected = it }))

        composeRule.onNodeWithText("Zraszanie").performClick()

        assertEquals(CareEventType.MISTING, selected)
    }

    @Test
    fun targetToggle_isShownForFeedingAndSwitchesTarget() {
        var target: LogParentType? = null
        show(actions = AddCareEventActions(onTargetSelected = { target = it }))

        composeRule.onNodeWithText("Terrarium").performClick()

        assertEquals(LogParentType.TERRARIUM, target)
    }

    @Test
    fun weight_hidesTargetToggleAndExplainsAnimalOnly() {
        show(form = AddCareEventFormState(eventType = CareEventType.WEIGHT))

        composeRule.onNodeWithText("Ten rodzaj opieki dotyczy konkretnego zwierzęcia.").assertIsDisplayed()
        composeRule.onNodeWithText("Terrarium").assertDoesNotExist()
    }

    @Test
    fun selectingAnimal_invokesCallbackWithId() {
        var selectedId: Long? = null
        show(
            form = AddCareEventFormState(animals = listOf(animal)),
            actions = AddCareEventActions(onAnimalSelected = { selectedId = it })
        )

        composeRule.onNodeWithText("Wybierz zwierzę").performClick()
        composeRule.onNodeWithText("Fern · Gekon orzęsiony").performClick()

        assertEquals(4L, selectedId)
    }

    @Test
    fun selectingTerrarium_invokesCallbackWithId() {
        var selectedId: Long? = null
        show(
            form = AddCareEventFormState(
                eventType = CareEventType.MISTING,
                target = LogParentType.TERRARIUM,
                terrariums = listOf(terrarium)
            ),
            actions = AddCareEventActions(onTerrariumSelected = { selectedId = it })
        )

        composeRule.onNodeWithText("Wybierz terrarium").performClick()
        composeRule.onNodeWithText("Leśna oaza").performClick()

        assertEquals(7L, selectedId)
    }

    @Test
    fun noAnimals_showsHint() {
        show()

        composeRule.onNodeWithText("Nie masz jeszcze żadnych zwierząt.").assertIsDisplayed()
    }

    @Test
    fun showsDateTimeAndError() {
        show(
            form = AddCareEventFormState(
                date = LocalDate.of(2026, 10, 31),
                time = LocalTime.of(19, 0),
                errors = AddCareEventErrors(date = "Termin zdarzenia nie może być z przyszłości")
            )
        )

        composeRule.onNodeWithText("31 października 2026").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("19:00").assertIsDisplayed()
        composeRule.onNodeWithText("Termin zdarzenia nie może być z przyszłości").assertIsDisplayed()
    }

    @Test
    fun showsTargetError() {
        show(form = AddCareEventFormState(errors = AddCareEventErrors(target = "Wybierz zwierzę")))

        composeRule.onNodeWithText("Wybierz zwierzę").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun backArrow_invokesCallback() {
        var left = false
        show(onNavigateBack = { left = true })

        composeRule.onNodeWithContentDescription("Wstecz").performClick()

        assertTrue(left)
    }
}
