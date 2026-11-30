package dev.pitada.shared.units

import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Formats an amount for display: fewer decimals for larger numbers, trailing zeros removed, and
 * the decimal separator of [language] (comma in pt-BR, point in English).
 */
fun formatAmount(value: Double, language: Language): String {
    val magnitude = abs(value)
    val decimals = when {
        magnitude >= 100 -> 0
        magnitude >= 10 -> 1
        magnitude >= 1 -> 2
        else -> 3
    }
    var scale = 1L
    repeat(decimals) { scale *= 10 }

    val scaled = (magnitude * scale).roundToLong()
    val whole = scaled / scale
    val fraction = (scaled % scale).toString().padStart(decimals, '0').trimEnd('0')
    val separator = if (language == Language.PT_BR) "," else "."
    val sign = if (value < 0 && scaled != 0L) "-" else ""

    return if (fraction.isEmpty()) "$sign$whole" else "$sign$whole$separator$fraction"
}

/**
 * Parses a typed amount, accepting either a comma or a point as decimal separator.
 * Returns null for anything that is not a finite, non-negative number.
 */
fun parseAmount(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
