package com.example.terrariumcare.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TerrariumTest {

    private fun terrarium(
        tempMin: Double? = null,
        tempMax: Double? = null,
        humMin: Int? = null,
        humMax: Int? = null
    ) = Terrarium(
        id = 1L, name = "T", habitatType = "Tropikalne", location = "Salon",
        width = 60, depth = 45, height = 90,
        targetTempMin = tempMin, targetTempMax = tempMax,
        targetHumidityMin = humMin, targetHumidityMax = humMax
    )

    @Test
    fun formattedDimensions_joinsAllDimensions() {
        assertEquals("60 × 45 × 90 cm", terrarium().formattedDimensions)
    }

    @Test
    fun formattedTargetTemp_bothValues() {
        assertEquals("Docelowo 22–26 °C", terrarium(tempMin = 22.0, tempMax = 26.0).formattedTargetTemp)
    }

    @Test
    fun formattedTargetTemp_onlyMin() {
        assertEquals("Docelowo > 22 °C", terrarium(tempMin = 22.0).formattedTargetTemp)
    }

    @Test
    fun formattedTargetTemp_onlyMax() {
        assertEquals("Docelowo < 26 °C", terrarium(tempMax = 26.0).formattedTargetTemp)
    }

    @Test
    fun formattedTargetTemp_none() {
        assertEquals("Brak określonego celu", terrarium().formattedTargetTemp)
    }

    @Test
    fun formattedTargetHumidity_bothValues() {
        assertEquals("Docelowo 65–80%", terrarium(humMin = 65, humMax = 80).formattedTargetHumidity)
    }

    @Test
    fun formattedTargetHumidity_onlyMin() {
        assertEquals("Docelowo > 65%", terrarium(humMin = 65).formattedTargetHumidity)
    }

    @Test
    fun formattedTargetHumidity_onlyMax() {
        assertEquals("Docelowo < 80%", terrarium(humMax = 80).formattedTargetHumidity)
    }

    @Test
    fun formattedTargetHumidity_none() {
        assertEquals("Brak określonego celu", terrarium().formattedTargetHumidity)
    }
}
