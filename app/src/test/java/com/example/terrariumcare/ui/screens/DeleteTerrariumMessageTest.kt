package com.example.terrariumcare.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteTerrariumMessageTest {

    @Test
    fun withoutAnimals_hasOnlyBaseMessage() {
        assertEquals("To trwale usunie to terrarium.", deleteTerrariumMessage(0))
    }

    @Test
    fun withAnimals_saysTheyAreKeptWithoutTerrarium() {
        assertEquals(
            "To trwale usunie to terrarium. Zwierzęta nie zostaną usunięte: 1 zwierzę zostanie bez przypisanego terrarium.",
            deleteTerrariumMessage(1)
        )
        assertEquals(
            "To trwale usunie to terrarium. Zwierzęta nie zostaną usunięte: 3 zwierzęta zostaną bez przypisanego terrarium.",
            deleteTerrariumMessage(3)
        )
        assertEquals(
            "To trwale usunie to terrarium. Zwierzęta nie zostaną usunięte: 5 zwierząt zostanie bez przypisanego terrarium.",
            deleteTerrariumMessage(5)
        )
    }
}
