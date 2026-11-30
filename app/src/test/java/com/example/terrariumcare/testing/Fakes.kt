package com.example.terrariumcare.testing

import com.example.terrariumcare.data.local.dao.TerrariumDao
import com.example.terrariumcare.data.local.entities.TerrariumEntity
import com.example.terrariumcare.utils.ImageStorageManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeTerrariumDao : TerrariumDao {
    val terrariums = MutableStateFlow<List<TerrariumEntity>>(emptyList())
    private var nextId = 1L

    override fun getAllTerrariums(): Flow<List<TerrariumEntity>> = terrariums

    override suspend fun getTerrariumById(terrariumId: Long): TerrariumEntity? =
        terrariums.value.find { it.id == terrariumId }

    override fun observeTerrariumById(terrariumId: Long): Flow<TerrariumEntity?> =
        terrariums.map { list -> list.find { it.id == terrariumId } }

    override suspend fun insertTerrarium(terrarium: TerrariumEntity): Long {
        val idToUse = if (terrarium.id == 0L) nextId++ else terrarium.id
        terrariums.value = terrariums.value.filterNot { it.id == idToUse } + terrarium.copy(id = idToUse)
        return idToUse
    }

    override suspend fun updateTerrarium(terrarium: TerrariumEntity) {
        terrariums.value = terrariums.value.map { if (it.id == terrarium.id) terrarium else it }
    }

    override suspend fun deleteTerrarium(terrarium: TerrariumEntity) {
        terrariums.value = terrariums.value.filterNot { it.id == terrarium.id }
    }

    override suspend fun deleteTerrariumById(terrariumId: Long) {
        terrariums.value = terrariums.value.filterNot { it.id == terrariumId }
    }
}

/** Udaje kopiowanie do pamięci aplikacji: zwraca "internal/<źródło>" i zapamiętuje usunięcia. */
class FakeImageStorageManager : ImageStorageManager {
    val saved = mutableListOf<String>()
    val deleted = mutableListOf<String?>()

    override fun saveImageToInternalStorage(sourceUriString: String): String? {
        saved += sourceUriString
        return "internal/$sourceUriString"
    }

    override fun deleteImageFromInternalStorage(filePath: String?): Boolean {
        deleted += filePath
        return true
    }
}
