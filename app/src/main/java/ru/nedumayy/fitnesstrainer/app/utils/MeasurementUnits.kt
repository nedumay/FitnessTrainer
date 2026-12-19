package ru.nedumayy.fitnesstrainer.app.utils

import java.util.Locale
import kotlin.math.roundToInt

private fun parseMeasurement(value: String): Pair<Double, String>? {
    val match = Regex("^\\s*([0-9]+(?:[.,][0-9]+)?)\\s*([^0-9]*)\\s*$").matchEntire(value) ?: return null
    val number = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
    return number to match.groupValues[2].trim().lowercase(Locale.ROOT)
}

fun normalizeWeightValue(value: String): String {
    val (number, unit) = parseMeasurement(value) ?: return value
    val kg = when (unit) {
        "lb", "lbs", "pound", "pounds" -> number / 2.2046226218
        else -> number
    }
    return formatMeasurement(kg)
}

fun normalizeHeightValue(value: String): String {
    val (number, unit) = parseMeasurement(value) ?: return value
    val cm = when (unit) {
        "ft", "feet", "foot" -> number * 30.48
        "in", "inch", "inches" -> number * 2.54
        else -> number
    }
    return formatMeasurement(cm)
}

fun normalizeWeight(value: String): String = "${normalizeWeightValue(value)} кг"

fun normalizeHeight(value: String): String = "${normalizeHeightValue(value)} см"

private fun formatMeasurement(value: Double): String {
    val rounded = (value * 100).roundToInt() / 100.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
