package com.ahnafojan.bebasasap.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

fun formatRupiah(value: Double): String {
    val symbols = DecimalFormatSymbols(Locale("id", "ID")).apply {
        groupingSeparator = '.'
    }

    val formatter = DecimalFormat("#,###", symbols)
    val roundedValue = value.roundToLong()
    val prefix = if (roundedValue < 0) "-Rp" else "Rp"

    return prefix + formatter.format(abs(roundedValue))
}

fun parseRupiahInput(value: String): Double? {
    val cleaned = value
        .trim()
        .replace("Rp", "", ignoreCase = true)
        .replace(" ", "")
        .replace(".", "")
        .replace(",", ".")

    return cleaned.toDoubleOrNull()
}