package dev.pitada.app

import androidx.compose.ui.text.intl.Locale
import dev.pitada.shared.units.Dimension
import dev.pitada.shared.units.Language

/** The UI language: Portuguese for any pt locale, English otherwise. */
fun currentLanguage(): Language =
    if (Locale.current.language == "pt") Language.PT_BR else Language.EN

/** UI strings in pt-BR and English. */
class Strings(val language: Language) {
    private fun pick(pt: String, en: String) = if (language == Language.PT_BR) pt else en

    val converterTitle = pick("Conversor", "Converter")
    val ingredient = pick("Ingrediente", "Ingredient")
    val noIngredient = pick("Nenhum (só mesma grandeza)", "None (same dimension only)")
    val amount = pick("Quantidade", "Amount")
    val unit = pick("Unidade", "Unit")
    val invalidAmount = pick("Digite um número, como 1,5", "Enter a number, such as 1.5")
    val noDensityHint = pick(
        "Escolha um ingrediente com densidade para converter entre volume e peso.",
        "Pick an ingredient with a density to convert between volume and weight.",
    )

    fun densityNote(gramsPerMl: String, source: String) =
        pick("Densidade: $gramsPerMl g/ml · Fonte: $source", "Density: $gramsPerMl g/ml · Source: $source")

    fun dimension(dimension: Dimension) = when (dimension) {
        Dimension.MASS -> pick("Peso", "Weight")
        Dimension.VOLUME -> pick("Volume", "Volume")
        Dimension.COUNT -> pick("Contagem", "Count")
        Dimension.TEMPERATURE -> pick("Temperatura", "Temperature")
    }
}
