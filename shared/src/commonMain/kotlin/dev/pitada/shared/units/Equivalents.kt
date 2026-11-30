package dev.pitada.shared.units

import dev.pitada.shared.ingredients.Ingredient

/**
 * Every unit [amount] of [unit] can be expressed in, except [unit] itself.
 *
 * Units of the same dimension always come first. Mass and volume are also converted into each other
 * when [ingredient] has a known density; without one, only same-dimension equivalents are returned.
 */
fun equivalents(amount: Double, unit: MeasureUnit, ingredient: Ingredient? = null): List<Quantity> {
    val sameDimension = MeasureUnit.all
        .filter { it.dimension == unit.dimension && it != unit }
        .map { Quantity(convert(amount, unit, it), it) }

    val density = ingredient?.gramsPerMl ?: return sameDimension
    val crossDimension = when (unit.dimension) {
        Dimension.VOLUME -> {
            val grams = convert(amount, unit, VolumeUnit.MILLILITRE) * density
            MassUnit.entries.map { Quantity(convert(grams, MassUnit.GRAM, it), it) }
        }
        Dimension.MASS -> {
            val millilitres = convert(amount, unit, MassUnit.GRAM) / density
            VolumeUnit.entries.map { Quantity(convert(millilitres, VolumeUnit.MILLILITRE, it), it) }
        }
        Dimension.COUNT, Dimension.TEMPERATURE -> emptyList()
    }
    return sameDimension + crossDimension
}
