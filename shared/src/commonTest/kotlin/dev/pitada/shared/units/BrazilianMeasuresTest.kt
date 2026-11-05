package dev.pitada.shared.units

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

private const val EPSILON = 1e-9

class BrazilianMeasuresTest {

    @Test
    fun haveTheStandardVolumes() {
        assertEquals(240.0, convert(1.0, VolumeUnit.XICARA, VolumeUnit.MILLILITRE), EPSILON)
        assertEquals(15.0, convert(1.0, VolumeUnit.COLHER_DE_SOPA, VolumeUnit.MILLILITRE), EPSILON)
        assertEquals(5.0, convert(1.0, VolumeUnit.COLHER_DE_CHA, VolumeUnit.MILLILITRE), EPSILON)
        assertEquals(2.5, convert(1.0, VolumeUnit.COLHER_DE_CAFE, VolumeUnit.MILLILITRE), EPSILON)
        assertEquals(190.0, convert(1.0, VolumeUnit.COPO_AMERICANO, VolumeUnit.MILLILITRE), EPSILON)
    }

    @Test
    fun convertBetweenEachOther() {
        assertEquals(16.0, convert(1.0, VolumeUnit.XICARA, VolumeUnit.COLHER_DE_SOPA), EPSILON)
        assertEquals(3.0, convert(1.0, VolumeUnit.COLHER_DE_SOPA, VolumeUnit.COLHER_DE_CHA), EPSILON)
        assertEquals(2.0, convert(1.0, VolumeUnit.COLHER_DE_CHA, VolumeUnit.COLHER_DE_CAFE), EPSILON)
        assertEquals(0.5, convert(120.0, VolumeUnit.MILLILITRE, VolumeUnit.XICARA), EPSILON)
        assertEquals(1.2, convert(228.0, VolumeUnit.MILLILITRE, VolumeUnit.COPO_AMERICANO), EPSILON)
    }

    @Test
    fun differFromUsMeasures() {
        assertNotEquals(
            convert(1.0, VolumeUnit.XICARA, VolumeUnit.MILLILITRE),
            convert(1.0, VolumeUnit.US_CUP, VolumeUnit.MILLILITRE),
        )
        assertEquals(1.0144, convert(1.0, VolumeUnit.XICARA, VolumeUnit.US_CUP), 1e-4)
    }

    @Test
    fun canBeLookedUpById() {
        assertSame(VolumeUnit.XICARA, MeasureUnit.fromId("xicara"))
        assertSame(VolumeUnit.COLHER_DE_SOPA, MeasureUnit.fromId("colher_sopa"))
        assertSame(VolumeUnit.COLHER_DE_CHA, MeasureUnit.fromId("colher_cha"))
        assertSame(VolumeUnit.COLHER_DE_CAFE, MeasureUnit.fromId("colher_cafe"))
        assertSame(VolumeUnit.COPO_AMERICANO, MeasureUnit.fromId("copo_americano"))
    }

    @Test
    fun haveNamesInPortugueseAndEnglish() {
        assertEquals(
            UnitName("xícara", "xícaras", "xíc."),
            VolumeUnit.XICARA.nameIn(Language.PT_BR),
        )
        assertEquals("colheres de sopa", VolumeUnit.COLHER_DE_SOPA.nameIn(Language.PT_BR).plural)
        assertEquals("colher de café", VolumeUnit.COLHER_DE_CAFE.nameIn(Language.PT_BR).singular)
        assertEquals("copos americanos", VolumeUnit.COPO_AMERICANO.nameIn(Language.PT_BR).plural)
        assertEquals("teaspoon (5 ml)", VolumeUnit.COLHER_DE_CHA.nameIn(Language.EN).singular)
        assertEquals("cups (240 ml)", VolumeUnit.XICARA.nameIn(Language.EN).plural)
    }
}

class UnitNamesTest {

    @Test
    fun everyUnitHasNonBlankNamesInEveryLanguage() {
        for (unit in MeasureUnit.all) for (language in Language.entries) {
            val name = unit.nameIn(language)
            assertTrue(
                name.singular.isNotBlank() && name.plural.isNotBlank() && name.symbol.isNotBlank(),
                "${unit.id} in $language: $name",
            )
        }
    }

    @Test
    fun picksSingularUpToOneAndPluralAbove() {
        val name = VolumeUnit.XICARA.nameIn(Language.PT_BR)

        assertEquals("xícara", name.forAmount(0.5))
        assertEquals("xícara", name.forAmount(1.0))
        assertEquals("xícaras", name.forAmount(1.5))
    }
}
