package dev.pitada.shared.units

import dev.pitada.shared.ingredients.Ingredient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val EPSILON = 1e-9

class EquivalentsTest {

    private val flour = Ingredient("flour", "farinha de trigo", "flour", gramsPerMl = 0.5)
    private val unknownDensity = Ingredient("mystery", "mistério", "mystery", gramsPerMl = null)

    private fun List<Quantity>.amountIn(unit: MeasureUnit): Double = single { it.unit == unit }.amount

    @Test
    fun withoutIngredientListsOnlyTheSameDimension() {
        val result = equivalents(1.0, VolumeUnit.XICARA)

        assertTrue(result.all { it.unit.dimension == Dimension.VOLUME })
        assertEquals(VolumeUnit.entries.size - 1, result.size)
        assertEquals(240.0, result.amountIn(VolumeUnit.MILLILITRE), EPSILON)
        assertEquals(16.0, result.amountIn(VolumeUnit.COLHER_DE_SOPA), EPSILON)
    }

    @Test
    fun excludesTheInputUnit() {
        assertTrue(equivalents(1.0, VolumeUnit.XICARA, flour).none { it.unit == VolumeUnit.XICARA })
        assertTrue(equivalents(100.0, MassUnit.GRAM, flour).none { it.unit == MassUnit.GRAM })
    }

    @Test
    fun ingredientWithoutDensityListsOnlyTheSameDimension() {
        val result = equivalents(1.0, VolumeUnit.XICARA, unknownDensity)

        assertTrue(result.all { it.unit.dimension == Dimension.VOLUME })
    }

    @Test
    fun convertsVolumeToMassWithTheDensity() {
        val result = equivalents(1.0, VolumeUnit.XICARA, flour)

        assertEquals(120.0, result.amountIn(MassUnit.GRAM), EPSILON)
        assertEquals(0.12, result.amountIn(MassUnit.KILOGRAM), EPSILON)
        assertEquals(MassUnit.entries.size, result.count { it.unit.dimension == Dimension.MASS })
    }

    @Test
    fun convertsMassToVolumeWithTheDensity() {
        val result = equivalents(120.0, MassUnit.GRAM, flour)

        assertEquals(240.0, result.amountIn(VolumeUnit.MILLILITRE), EPSILON)
        assertEquals(1.0, result.amountIn(VolumeUnit.XICARA), EPSILON)
        assertEquals(16.0, result.amountIn(VolumeUnit.COLHER_DE_SOPA), EPSILON)
    }

    @Test
    fun listsTheSameDimensionFirst() {
        val result = equivalents(1.0, VolumeUnit.XICARA, flour)
        val firstMass = result.indexOfFirst { it.unit.dimension == Dimension.MASS }

        assertTrue(result.take(firstMass).all { it.unit.dimension == Dimension.VOLUME })
        assertTrue(result.drop(firstMass).all { it.unit.dimension == Dimension.MASS })
    }

    @Test
    fun neverCrossesIntoCountOrTemperature() {
        assertTrue(equivalents(6.0, CountUnit.PIECE, flour).all { it.unit.dimension == Dimension.COUNT })
        assertTrue(
            equivalents(180.0, TemperatureUnit.CELSIUS, flour).all { it.unit.dimension == Dimension.TEMPERATURE },
        )
    }
}
