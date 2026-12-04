package com.example.terrariumcare.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class TabRoutesTest {

    @Test
    fun terrariumScreens_highlightTerrariumsTab() {
        listOf(
            Screen.Dashboard.route,
            Screen.AddTerrarium.route,
            Screen.TerrariumDetails.route,
            Screen.EditTerrarium.route
        ).forEach { assertEquals(Screen.Dashboard.route, tabRouteFor(it)) }
    }

    @Test
    fun animalScreens_highlightAnimalsTab() {
        listOf(
            Screen.Animals.route,
            Screen.Animal.route,
            Screen.AddAnimal.route,
            Screen.EditAnimal.route
        ).forEach { assertEquals(Screen.Animals.route, tabRouteFor(it)) }
    }

    @Test
    fun settings_highlightsSettingsTab() {
        assertEquals(Screen.Settings.route, tabRouteFor(Screen.Settings.route))
    }

    @Test
    fun careEvent_followsItsOrigin() {
        assertEquals(Screen.Animals.route, tabRouteFor(Screen.AddCareEvent.route, hasAnimalArgument = true))
        assertEquals(Screen.Dashboard.route, tabRouteFor(Screen.AddCareEvent.route, hasAnimalArgument = false))
    }

    @Test
    fun unknownRoute_fallsBackToTerrariumsTab() {
        assertEquals(Screen.Dashboard.route, tabRouteFor(null))
    }
}
