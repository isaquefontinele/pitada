package dev.pitada.shared.ingredients

import dev.pitada.shared.units.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IngredientCatalogTest {

    private val catalog = IngredientCatalog.bundled()

    @Test
    fun loadsTheBundledDensities() {
        val flour = assertNotNull(catalog.byId("wheat-flour-all-purpose"))

        assertEquals(0.528, flour.gramsPerMl)
        assertEquals("farinha de trigo", flour.nameIn(Language.PT_BR))
        assertEquals("all-purpose wheat flour", flour.nameIn(Language.EN))
    }

    @Test
    fun everyBundledIngredientHasAPositiveDensityAndASource() {
        assertTrue(catalog.ingredients.isNotEmpty())
        catalog.ingredients.forEach { ingredient ->
            assertTrue((ingredient.gramsPerMl ?: 0.0) > 0.0, ingredient.id)
            assertTrue(ingredient.densitySources.isNotEmpty(), ingredient.id)
        }
    }

    @Test
    fun returnsNullForUnknownIds() {
        assertNull(catalog.byId("unobtainium"))
    }

    @Test
    fun parsesSourcesWithOptionalDetail() {
        val catalog = IngredientCatalog.fromDensitiesJson(
            """
            {
              "${'$'}schema": "./schema/densities.schema.json",
              "version": 1,
              "entries": [
                {
                  "id": "water",
                  "name": { "pt": "água", "en": "water" },
                  "gramsPerMl": 1.0,
                  "sources": [{ "name": "Test", "url": "https://example.org" }]
                }
              ]
            }
            """,
        )

        val water = assertNotNull(catalog.byId("water"))
        assertEquals(listOf(DensitySource("Test", "https://example.org", null)), water.densitySources)
    }
}
