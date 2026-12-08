package com.example.edu_kt_hw_13.data

/**
 * планета. Солнца здесь нет, т.к. оно фиксировано в верхней части списка
 */
data class Planet(
    val id: String,
    val name: String,
    val diameterKm: Int,
    val distanceMillionKm: Double,
    val isPlanet: Boolean,
    val art: PlanetArt,
)

data class PlanetDraft(
    val name: String,
    val diameterKm: Int,
    val distanceMillionKm: Double,
    val isPlanet: Boolean,
    val art: PlanetArt,
)
