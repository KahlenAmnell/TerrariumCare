package com.example.terrariumcare.data.repository

import com.example.terrariumcare.data.remote.api.SpeciesApi
import com.example.terrariumcare.data.remote.dto.SpeciesDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SpeciesRepositoryTest {

    private class FakeSpeciesApi(
        private val result: () -> List<SpeciesDto>
    ) : SpeciesApi {
        override suspend fun getSpecies(): List<SpeciesDto> = result()
    }

    private fun dto(id: Int, namePl: String) = SpeciesDto(
        id = id, name = "Name $id", namePl = namePl, scientificName = "Species $id",
        sourceUrl = "", minEnclosureSize = "60x45x45 cm",
        baskingTempC = 30.0, warmSideTempC = 28.0, coolSideTempC = 24.0, nightTempC = 20.0,
        humidityMinPercent = 40, humidityMaxPercent = 60,
        fergusonZoneUvb = "", dietType = "", description = ""
    )

    @Test
    fun getSpecies_mapsDtosToDomainModels() = runBlocking {
        val repository = SpeciesRepository(FakeSpeciesApi { listOf(dto(1, "Agama brodata"), dto(2, "Gekon lamparci")) })

        val result = repository.getSpecies()

        assertTrue(result.isSuccess)
        assertEquals(listOf("Agama brodata", "Gekon lamparci"), result.getOrThrow().map { it.name })
    }

    @Test
    fun getSpecies_returnsFailureWhenNetworkFails() = runBlocking {
        val repository = SpeciesRepository(FakeSpeciesApi { throw IOException("brak sieci") })

        val result = repository.getSpecies()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
    }
}
