package com.example.terrariumcare.domain.model

import com.example.terrariumcare.data.local.entities.LogEntryEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

class ClimateReadingsTest {

    private fun log(id: Long, date: String, time: String, temp: Double? = null, humidity: Int? = null) =
        LogEntryEntity(
            id = id, parentId = 1, parentType = "TERRARIUM", eventType = "MEASUREMENT",
            date = date, time = time, measuredTemperature = temp, measuredHumidity = humidity
        )

    @Test
    fun latestClimate_withoutLogs_isEmpty() {
        val climate = latestClimate(emptyList())

        assertNull(climate.temperature)
        assertNull(climate.humidity)
        assertNull(climate.measuredAt)
        assertEquals("—", climate.temperatureLabel)
        assertEquals("—", climate.cardHumidity)
    }

    @Test
    fun latestClimate_takesNewestValuePerQuantity() {
        val climate = latestClimate(
            listOf(
                log(1, "2026-10-30", "08:00", temp = 22.0, humidity = 60),
                log(2, "2026-10-31", "09:15", temp = 24.6),
                log(3, "2026-10-31", "07:00", humidity = 75)
            )
        )

        assertEquals(24.6, climate.temperature!!, 0.0)
        assertEquals(75, climate.humidity)
        assertEquals(LocalDateTime.of(2026, 10, 31, 9, 15), climate.measuredAt)
    }

    @Test
    fun labels_useCommaAndUnits() {
        val climate = ClimateReadings(temperature = 24.6, humidity = 76)

        assertEquals("24,6°", climate.temperatureLabel)
        assertEquals("24,6 °C", climate.cardTemperature)
        assertEquals("76%", climate.humidityLabel)
    }

    @Test
    fun labels_dropZeroDecimals() {
        assertEquals("25°", ClimateReadings(temperature = 25.0).temperatureLabel)
    }

    @Test
    fun parseReading_acceptsCommaAndRejectsOutOfRange() {
        assertEquals(24.5, parseReading(true, " 24,5 ")!!, 0.0)
        assertNull(parseReading(true, "abc"))
        assertNull(parseReading(true, "120"))
        assertNull(parseReading(false, "-1"))
        assertNull(parseReading(false, "101"))
        assertEquals(100.0, parseReading(false, "100")!!, 0.0)
    }

    @Test
    fun lastMeasurementLabel_describesDay() {
        val now = LocalDateTime.of(2026, 10, 31, 12, 0)

        assertEquals("Brak pomiarów", lastMeasurementLabel(null, now))
        assertEquals(
            "Ostatni pomiar dzisiaj o 08:30",
            lastMeasurementLabel(LocalDateTime.of(2026, 10, 31, 8, 30), now)
        )
        assertEquals(
            "Ostatni pomiar wczoraj o 19:00",
            lastMeasurementLabel(LocalDateTime.of(2026, 10, 30, 19, 0), now)
        )
        assertEquals(
            "Ostatni pomiar 12 paź o 07:05",
            lastMeasurementLabel(LocalDateTime.of(2026, 10, 12, 7, 5), now).replace("paź.", "paź")
        )
    }
}
