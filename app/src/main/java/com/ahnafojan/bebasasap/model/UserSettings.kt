package com.ahnafojan.bebasasap.model

data class UserSettings(
    val startDate: String = "",
    val targetQuitDate: String = "",
    val baselineCigarettesPerDay: Int = 0,
    val defaultCigaretteBrand: String = "Sampoerna",
    val defaultPackPrice: Double = 0.0,
    val defaultCigarettesPerPack: Int = 12
)