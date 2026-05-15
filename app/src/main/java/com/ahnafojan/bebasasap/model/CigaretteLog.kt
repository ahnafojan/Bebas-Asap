package com.ahnafojan.bebasasap.model

data class CigaretteLog(
    val id: Long,
    val date: String,
    val cigaretteBrand: String,
    val cigaretteCount: Int,
    val packPrice: Double,
    val cigarettesPerPack: Int,
    val note: String = ""
)