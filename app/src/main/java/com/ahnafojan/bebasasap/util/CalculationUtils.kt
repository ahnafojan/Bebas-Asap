package com.ahnafojan.bebasasap.util

import com.ahnafojan.bebasasap.model.CigaretteLog
import com.ahnafojan.bebasasap.model.UserSettings

fun calculatePricePerCigarette(
    packPrice: Double,
    cigarettesPerPack: Int
): Double {
    if (packPrice <= 0.0 || cigarettesPerPack <= 0) return 0.0
    return packPrice / cigarettesPerPack
}

fun calculateLogCost(
    cigaretteCount: Int,
    packPrice: Double,
    cigarettesPerPack: Int
): Double {
    val pricePerCigarette = calculatePricePerCigarette(
        packPrice = packPrice,
        cigarettesPerPack = cigarettesPerPack
    )

    return cigaretteCount * pricePerCigarette
}

fun calculateLogCost(log: CigaretteLog): Double {
    return calculateLogCost(
        cigaretteCount = log.cigaretteCount,
        packPrice = log.packPrice,
        cigarettesPerPack = log.cigarettesPerPack
    )
}

fun calculateTotalCost(logs: List<CigaretteLog>): Double {
    return logs.sumOf { calculateLogCost(it) }
}

fun calculateTotalCigarettes(logs: List<CigaretteLog>): Int {
    return logs.sumOf { it.cigaretteCount }
}

fun calculateSavedMoney(
    settings: UserSettings,
    logs: List<CigaretteLog>,
    daysSinceStart: Int
): Double {
    if (settings.baselineCigarettesPerDay <= 0) return 0.0
    if (settings.defaultPackPrice <= 0.0) return 0.0
    if (settings.defaultCigarettesPerPack <= 0) return 0.0
    if (daysSinceStart <= 0) return 0.0

    val defaultPricePerCigarette = calculatePricePerCigarette(
        packPrice = settings.defaultPackPrice,
        cigarettesPerPack = settings.defaultCigarettesPerPack
    )

    val normalCost = settings.baselineCigarettesPerDay * defaultPricePerCigarette * daysSinceStart
    val actualCost = calculateTotalCost(logs)

    return normalCost - actualCost
}