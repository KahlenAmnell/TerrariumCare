package com.example.terrariumcare.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenTest {

    @Test
    fun addCareEventRoute_withoutArguments_isPlain() {
        assertEquals("add_care_event", Screen.AddCareEvent.createRoute())
    }

    @Test
    fun addCareEventRoute_withAnimal() {
        assertEquals("add_care_event?animalId=3", Screen.AddCareEvent.createRoute(animalId = 3))
    }

    @Test
    fun addCareEventRoute_withTerrariumAndType() {
        assertEquals(
            "add_care_event?terrariumId=5&eventType=MEASUREMENT",
            Screen.AddCareEvent.createRoute(terrariumId = 5, eventType = "MEASUREMENT")
        )
    }
}
