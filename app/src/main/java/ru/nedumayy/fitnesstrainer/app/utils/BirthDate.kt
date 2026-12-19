package ru.nedumayy.fitnesstrainer.app.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

private val birthDateFormats = listOf(
    DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT),
    DateTimeFormatter.ofPattern("MM/dd/uuuu").withResolverStyle(ResolverStyle.STRICT),
    DateTimeFormatter.ofPattern("MM.dd.uuuu").withResolverStyle(ResolverStyle.STRICT),
    DateTimeFormatter.ofPattern("MM-dd-uuuu").withResolverStyle(ResolverStyle.STRICT),
)
private val birthDateDisplayFormat = DateTimeFormatter.ofPattern("dd.MM.uuuu")

fun normalizeBirthDate(value: String): String = birthDateFormats.firstNotNullOfOrNull { format ->
    runCatching { LocalDate.parse(value.trim(), format).format(birthDateDisplayFormat) }.getOrNull()
} ?: value

fun isValidBirthDate(value: String): Boolean = birthDateFormats.any { format ->
    runCatching { LocalDate.parse(value.trim(), format) }.isSuccess
}
