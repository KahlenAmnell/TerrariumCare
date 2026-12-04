package com.example.terrariumcare.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.terrariumcare.data.preferences.ThemeMode
import com.example.terrariumcare.ui.theme.TerrariumCareTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun show(
        themeMode: ThemeMode = ThemeMode.SYSTEM,
        onThemeModeSelected: (ThemeMode) -> Unit = {}
    ) {
        composeRule.setContent {
            TerrariumCareTheme {
                SettingsContent(
                    themeMode = themeMode,
                    appVersion = "1.2.3",
                    onThemeModeSelected = onThemeModeSelected
                )
            }
        }
    }

    @Test
    fun showsThemeOptionsAndAppInfo() {
        show()

        composeRule.onNodeWithText("Ustawienia").assertIsDisplayed()
        composeRule.onNodeWithText("Zgodny z systemem").assertIsDisplayed()
        composeRule.onNodeWithText("Jasny").assertIsDisplayed()
        composeRule.onNodeWithText("Ciemny").assertIsDisplayed()
        composeRule.onNodeWithText("Wersja 1.2.3").assertIsDisplayed()
    }

    @Test
    fun marksCurrentThemeAsSelected() {
        show(themeMode = ThemeMode.DARK)

        composeRule.onNodeWithText("Ciemny").assertIsSelected()
    }

    @Test
    fun clickingOption_reportsSelectedMode() {
        var selected: ThemeMode? = null
        show(onThemeModeSelected = { selected = it })

        composeRule.onNodeWithText("Jasny").performClick()

        assertEquals(ThemeMode.LIGHT, selected)
    }
}
