package dev.pitada.shared.ingredients

import dev.pitada.shared.datasets.densitiesJson
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Ingredients known to the app, read from the datasets bundled from `data/`. */
class IngredientCatalog internal constructor(val ingredients: List<Ingredient>) {

    private val byId = ingredients.associateBy { it.id }

    fun byId(id: String): Ingredient? = byId[id]

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** Loads the catalog from the bundled `data/densities.json`. */
        fun bundled(): IngredientCatalog = fromDensitiesJson(densitiesJson)

        internal fun fromDensitiesJson(text: String): IngredientCatalog =
            IngredientCatalog(json.decodeFromString<DensitiesFile>(text).entries.map { it.toIngredient() })
    }
}

@Serializable
private class DensitiesFile(val entries: List<DensityEntry>)

@Serializable
private class DensityEntry(
    val id: String,
    val name: LocalizedName,
    val gramsPerMl: Double,
    val sources: List<SourceEntry>,
) {
    fun toIngredient() = Ingredient(
        id = id,
        namePt = name.pt,
        nameEn = name.en,
        gramsPerMl = gramsPerMl,
        densitySources = sources.map { DensitySource(it.name, it.url, it.detail) },
    )
}

@Serializable
private class LocalizedName(val pt: String, val en: String)

@Serializable
private class SourceEntry(val name: String, val url: String, val detail: String? = null)
