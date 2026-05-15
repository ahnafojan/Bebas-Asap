package com.ahnafojan.bebasasap.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val DATE_PATTERN = "yyyy-MM-dd"

private fun dateFormatter(): SimpleDateFormat {
    return SimpleDateFormat(DATE_PATTERN, Locale("id", "ID")).apply {
        isLenient = false
    }
}

fun getTodayDate(): String {
    return dateFormatter().format(Date())
}

fun isValidDate(value: String): Boolean {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(value)) return false

    return try {
        dateFormatter().parse(value) != null
    } catch (exception: Exception) {
        false
    }
}

fun calculateDaysBetween(startDate: String, endDate: String): Long {
    val start = parseDateOrNull(startDate) ?: return 0L
    val end = parseDateOrNull(endDate) ?: return 0L
    val diff = end.time - start.time

    return TimeUnit.MILLISECONDS.toDays(diff)
}

fun calculateDaysSince(startDate: String): Int {
    val start = parseDateOrNull(startDate) ?: return 0
    val today = parseDateOrNull(getTodayDate()) ?: return 0
    val diff = today.time - start.time
    val days = TimeUnit.MILLISECONDS.toDays(diff).toInt() + 1

    return days.coerceAtLeast(0)
}

fun calculateDaysUntil(targetDate: String): Int {
    val target = parseDateOrNull(targetDate) ?: return 0
    val today = parseDateOrNull(getTodayDate()) ?: return 0
    val diff = target.time - today.time

    return TimeUnit.MILLISECONDS.toDays(diff).toInt()
}

private fun parseDateOrNull(value: String): Date? {
    return try {
        dateFormatter().parse(value)
    } catch (exception: Exception) {
        null
    }
}