package com.example.terrariumcare.data.repository

import com.example.terrariumcare.data.mappers.toDomainModel
import com.example.terrariumcare.data.remote.api.SpeciesApi
import com.example.terrariumcare.domain.model.Species
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class SpeciesRepository @Inject constructor(
    private val speciesApi: SpeciesApi
) {
    suspend fun getSpecies(): Result<List<Species>> = try {
        Result.success(speciesApi.getSpecies().map { it.toDomainModel() })
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
