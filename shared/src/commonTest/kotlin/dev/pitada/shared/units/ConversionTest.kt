package dev.pitada.shared.units

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame

private const val EPSILON = 1e-9

class ConversionTest {

    @Test
    fun convertsMass() {
        assertEquals(1500.0, convert(1.5, MassUnit.KILOGRAM, MassUnit.GRAM), EPSILON)
        assertEquals(250.0, convert(0.25, MassUnit.GRAM, MassUnit.MILLIGRAM), EPSILON)
        assertEquals(16.0, convert(1.0, MassUnit.POUND, MassUnit.OUNCE), EPSILON)
        assertEquals(453.59237, convert(1.0, MassUnit.POUND, MassUnit.GRAM), EPSILON)
    }

    @Test
    fun convertsVolume() {
        assertEquals(0.75, convert(750.0, VolumeUnit.MILLILITRE, VolumeUnit.LITRE), EPSILON)
        assertEquals(3.0, convert(1.0, VolumeUnit.US_TABLESPOON, VolumeUnit.US_TEASPOON), EPSILON)
        assertEquals(16.0, convert(1.0, VolumeUnit.US_CUP, VolumeUnit.US_TABLESPOON), EPSILON)
        assertEquals(8.0, convert(1.0, VolumeUnit.US_CUP, VolumeUnit.US_FLUID_OUNCE), EPSILON)
        assertEquals(236.5882365, convert(1.0, VolumeUnit.US_CUP, VolumeUnit.MILLILITRE), EPSILON)
    }

    @Test
    fun convertsCount() {
        assertEquals(30.0, convert(2.5, CountUnit.DOZEN, CountUnit.PIECE), EPSILON)
        assertEquals(0.5, convert(6.0, CountUnit.PIECE, CountUnit.DOZEN), EPSILON)
    }

    @Test
    fun convertsTemperature() {
        assertEquals(356.0, convert(180.0, TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT), EPSILON)
        assertEquals(200.0, convert(392.0, TemperatureUnit.FAHRENHEIT, TemperatureUnit.CELSIUS), EPSILON)
        assertEquals(-40.0, convert(-40.0, TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT), EPSILON)
        assertEquals(32.0, convert(0.0, TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT), EPSILON)
    }

    @Test
    fun sameUnitReturnsAmountUnchanged() {
        MeasureUnit.all.forEach { unit ->
            assertEquals(42.5, convert(42.5, unit, unit), EPSILON, unit.id)
        }
    }

    @Test
    fun roundTripsEveryPairInsideADimension() {
        MeasureUnit.all.groupBy { it.dimension }.values.forEach { units ->
            for (from in units) for (to in units) {
                val back = convert(convert(123.4, from, to), to, from)
                assertEquals(123.4, back, 1e-9, "${from.id} -> ${to.id}")
            }
        }
    }

    @Test
    fun refusesToCrossDimensions() {
        assertFailsWith<IncompatibleUnitsException> {
            convert(1.0, VolumeUnit.US_CUP, MassUnit.GRAM)
        }
        assertFailsWith<IncompatibleUnitsException> {
            convert(1.0, CountUnit.PIECE, MassUnit.GRAM)
        }
        assertFailsWith<IncompatibleUnitsException> {
            convert(1.0, TemperatureUnit.CELSIUS, VolumeUnit.MILLILITRE)
        }
    }

    @Test
    fun quantityConvertsToTargetUnit() {
        val quantity = Quantity(2.0, VolumeUnit.LITRE).convertTo(VolumeUnit.MILLILITRE)

        assertEquals(Quantity(2000.0, VolumeUnit.MILLILITRE), quantity)
    }

    @Test
    fun quantityRefusesToCrossDimensions() {
        assertFailsWith<IncompatibleUnitsException> {
            Quantity(1.0, MassUnit.GRAM).convertTo(TemperatureUnit.CELSIUS)
        }
    }
}

class MeasureUnitTest {

    @Test
    fun idsAreUnique() {
        val ids = MeasureUnit.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "duplicate ids: ${ids.groupBy { it }.filter { it.value.size > 1 }.keys}")
    }

    @Test
    fun looksUpUnitsById() {
        MeasureUnit.all.forEach { assertSame(it, MeasureUnit.fromId(it.id)) }
        assertNull(MeasureUnit.fromId("furlong"))
    }

    @Test
    fun everyUnitHasADimensionMatchingItsKind() {
        MassUnit.entries.forEach { assertEquals(Dimension.MASS, it.dimension) }
        VolumeUnit.entries.forEach { assertEquals(Dimension.VOLUME, it.dimension) }
        CountUnit.entries.forEach { assertEquals(Dimension.COUNT, it.dimension) }
        TemperatureUnit.entries.forEach { assertEquals(Dimension.TEMPERATURE, it.dimension) }
    }
}
