package com.example.terrariumcare.data.mappers

import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.domain.model.Terrarium
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TerrariumMapperTest {

    @Test
    fun terrariumEntityToDomain_mapsAllFieldsCorrectly() {
        val entity = TerrariumEntity(
            id = 1L,
            name = "Rainforest retreat",
            habitatType = "Tropical",
            location = "Study",
            width = 60,
            depth = 45,
            height = 60,
            photoUri = "/data/user/0/images/img_123.jpg",
            targetTempMin = 22.0,
            targetTempMax = 26.0,
            targetHumidityMin = 65,
            targetHumidityMax = 80
        )

        val domain = entity.toDomainModel()

        assertEquals(1L, domain.id)
        assertEquals("Rainforest retreat", domain.name)
        assertEquals("Tropical", domain.habitatType)
        assertEquals("Study", domain.location)
        assertEquals(60, domain.width)
        assertEquals(45, domain.depth)
        assertEquals(60, domain.height)
        assertEquals("/data/user/0/images/img_123.jpg", domain.photoUri)
        assertEquals("60 × 45 × 60 cm", domain.formattedDimensions)
        assertEquals("Docelowo 22–26 °C", domain.formattedTargetTemp)
        assertEquals("Docelowo 65–80%", domain.formattedTargetHumidity)
    }

    @Test
    fun terrariumDomainToEntity_mapsAllFieldsCorrectly() {
        val domain = Terrarium(
            id = 2L,
            name = "Desert nook",
            habitatType = "Arid",
            location = "Living room",
            width = 90,
            depth = 45,
            height = 45,
            photoUri = "/data/user/0/images/img_456.jpg",
            targetTempMin = 28.0,
            targetTempMax = 34.0,
            targetHumidityMin = 30,
            targetHumidityMax = 45
        )

        val entity = domain.toEntity()

        assertEquals(2L, entity.id)
        assertEquals("Desert nook", entity.name)
        assertEquals("Arid", entity.habitatType)
        assertEquals("Living room", entity.location)
        assertEquals(90, entity.width)
        assertEquals(45, entity.depth)
        assertEquals(45, entity.height)
        assertEquals("/data/user/0/images/img_456.jpg", entity.photoUri)
        assertEquals(28.0, entity.targetTempMin!!, 0.01)
        assertEquals(34.0, entity.targetTempMax!!, 0.01)
        assertEquals(30, entity.targetHumidityMin)
        assertEquals(45, entity.targetHumidityMax)
    }

    @Test
    fun nullableFields_staysNullInBothDirections() {
        val entity = TerrariumEntity(
            id = 3L, name = "Minimal", habitatType = "Inne", location = "",
            width = 0, depth = 0, height = 0
        )

        val domain = entity.toDomainModel()

        assertNull(domain.photoUri)
        assertNull(domain.targetTempMin)
        assertNull(domain.targetTempMax)
        assertNull(domain.targetHumidityMin)
        assertNull(domain.targetHumidityMax)
        assertEquals("Brak określonego celu", domain.formattedTargetTemp)
        assertEquals(entity, domain.toEntity())
    }

    @Test
    fun roundTrip_preservesEntity() {
        val entity = TerrariumEntity(
            id = 4L, name = "Pełne", habitatType = "Paludarium", location = "Gabinet",
            width = 80, depth = 40, height = 50, photoUri = "/img.jpg",
            targetTempMin = 20.5, targetTempMax = 25.0,
            targetHumidityMin = 50, targetHumidityMax = 70
        )

        assertEquals(entity, entity.toDomainModel().toEntity())
    }
}
