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
        "", "kg", "kgs", "кг", "килограмм", "килограмма", "килограммов" -> number
        "lb", "lbs", "pound", "pounds", "фунт", "фунта", "фунты", "фунтов" -> number / 2.2046226218
        else -> return value
    }
    return formatMeasurement(kg)
}

fun normalizeHeightValue(value: String): String {
    val (number, unit) = parseMeasurement(value) ?: return value
    val cm = when (unit) {
        "", "cm", "сm", "см", "сантиметр", "сантиметра", "сантиметров" -> number
        "ft", "feet", "foot", "фут", "фута", "футов" -> number * 30.48
        "in", "inch", "inches", "дюйм", "дюйма", "дюймов" -> number * 2.54
        else -> return value
    }
    return formatMeasurement(cm)
}

fun normalizeWeight(value: String): String = normalizeWeightValue(value)
    .takeIf(String::isNotBlank)?.let { "$it кг" }.orEmpty()

fun normalizeHeight(value: String): String = normalizeHeightValue(value)
    .takeIf(String::isNotBlank)?.let { "$it см" }.orEmpty()

private fun formatMeasurement(value: Double): String {
    val rounded = (value * 100).roundToInt() / 100.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
