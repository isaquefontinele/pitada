package dev.pitada.shared.ingredients

import dev.pitada.shared.units.Language

/** An ingredient from the bundled datasets. */
data class Ingredient(
    val id: String,
    val namePt: String,
    val nameEn: String,
    /** Grams per millilitre, or null when no sourced density is known. */
    val gramsPerMl: Double?,
    val densitySources: List<DensitySource> = emptyList(),
) {
    fun nameIn(language: Language): String = when (language) {
        Language.PT_BR -> namePt
        Language.EN -> nameEn
    }
}

data class DensitySource(val name: String, val url: String, val detail: String?)
