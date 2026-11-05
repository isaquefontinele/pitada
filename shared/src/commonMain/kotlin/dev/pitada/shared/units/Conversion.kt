package dev.pitada.shared.units

class IncompatibleUnitsException(from: MeasureUnit, to: MeasureUnit) : IllegalArgumentException(
    "Cannot convert ${from.id} (${from.dimension}) to ${to.id} (${to.dimension})",
)

/**
 * Converts [amount] from one unit to another of the same dimension.
 *
 * Crossing dimensions (e.g. volume to mass) needs an ingredient density and is not done here.
 *
 * @throws IncompatibleUnitsException if the units measure different dimensions.
 */
fun convert(amount: Double, from: MeasureUnit, to: MeasureUnit): Double {
    if (from.dimension != to.dimension) throw IncompatibleUnitsException(from, to)
    if (from == to) return amount
    return when (from) {
        is LinearUnit -> amount * from.baseFactor / (to as LinearUnit).baseFactor
        is TemperatureUnit -> (to as TemperatureUnit).fromCelsius(from.toCelsius(amount))
    }
}

/** An amount in a [unit]. */
data class Quantity(val amount: Double, val unit: MeasureUnit) {

    /** @throws IncompatibleUnitsException if [target] measures a different dimension. */
    fun convertTo(target: MeasureUnit): Quantity = Quantity(convert(amount, unit, target), target)
}
