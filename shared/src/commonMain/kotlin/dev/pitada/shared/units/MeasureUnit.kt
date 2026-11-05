package dev.pitada.shared.units

/** What a unit measures. Conversion is only possible inside one dimension. */
enum class Dimension { MASS, VOLUME, COUNT, TEMPERATURE }

sealed interface MeasureUnit {
    /** Stable identifier, used in datasets and persisted recipes. */
    val id: String
    val dimension: Dimension

    companion object {
        val all: List<MeasureUnit> =
            MassUnit.entries + VolumeUnit.entries + CountUnit.entries + TemperatureUnit.entries

        private val byId = all.associateBy { it.id }

        fun fromId(id: String): MeasureUnit? = byId[id]
    }
}

/** A unit that is a fixed multiple of its dimension's base unit (gram, millilitre, piece). */
sealed interface LinearUnit : MeasureUnit {
    /** How many base units one of this unit is. */
    val baseFactor: Double
}

enum class MassUnit(override val id: String, override val baseFactor: Double) : LinearUnit {
    MILLIGRAM("mg", 0.001),
    GRAM("g", 1.0),
    KILOGRAM("kg", 1000.0),
    OUNCE("oz", 28.349523125),
    POUND("lb", 453.59237);

    override val dimension get() = Dimension.MASS
}

enum class VolumeUnit(override val id: String, override val baseFactor: Double) : LinearUnit {
    MILLILITRE("ml", 1.0),
    LITRE("l", 1000.0),

    // Brazilian kitchen measures.
    XICARA("xicara", 240.0),
    COLHER_DE_SOPA("colher_sopa", 15.0),
    COLHER_DE_CHA("colher_cha", 5.0),
    COLHER_DE_CAFE("colher_cafe", 2.5),
    COPO_AMERICANO("copo_americano", 190.0),

    // US customary measures.
    US_TEASPOON("us_tsp", 4.92892159375),
    US_TABLESPOON("us_tbsp", 14.78676478125),
    US_FLUID_OUNCE("us_fl_oz", 29.5735295625),
    US_CUP("us_cup", 236.5882365);

    override val dimension get() = Dimension.VOLUME
}

enum class CountUnit(override val id: String, override val baseFactor: Double) : LinearUnit {
    PIECE("piece", 1.0),
    DOZEN("dozen", 12.0);

    override val dimension get() = Dimension.COUNT
}

enum class TemperatureUnit(override val id: String) : MeasureUnit {
    CELSIUS("celsius"),
    FAHRENHEIT("fahrenheit");

    override val dimension get() = Dimension.TEMPERATURE

    internal fun toCelsius(value: Double): Double = when (this) {
        CELSIUS -> value
        FAHRENHEIT -> (value - 32.0) * 5.0 / 9.0
    }

    internal fun fromCelsius(celsius: Double): Double = when (this) {
        CELSIUS -> celsius
        FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
    }
}
