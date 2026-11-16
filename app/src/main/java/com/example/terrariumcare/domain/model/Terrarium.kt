package com.example.terrariumcare.domain.model

data class Terrarium(
    val id: Long,
    val name: String,
    val habitatType: String,
    val location: String,
    val width: Int,
    val depth: Int,
    val height: Int,
    val photoUri: String? = null
) {
    val formattedDimensions: String
        get() = "$width × $depth × $height cm"
}
