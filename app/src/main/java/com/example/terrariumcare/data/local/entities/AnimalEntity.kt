package com.example.terrariumcare.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "animals",
    foreignKeys = [
        ForeignKey(
            entity = TerrariumEntity::class,
            parentColumns = ["id"],
            childColumns = ["terrariumId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("terrariumId")]
)
data class AnimalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val terrariumId: Long?,
    val name: String,
    val species: String,
    val scientificName: String,
    val birthDate: String,
    val sex: String,
    val currentWeight: Double,
    val joinedDate: String,
    val notes: String? = null,
    val photoUri: String? = null,

    val baskingTemp: Double? = null,
    val warmSideTemp: Double? = null,
    val coolSideTemp: Double? = null,
    val nightTemp: Double? = null,
    val minHumidity: Int? = null,
    val maxHumidity: Int? = null
)