package dev.pitada.shared.units

enum class Language { PT_BR, EN }

/** How a unit is written in one language. */
data class UnitName(val singular: String, val plural: String, val symbol: String) {
    /** The singular form for amounts up to 1 (e.g. "1 xícara", "1/2 xícara"), plural above. */
    fun forAmount(amount: Double): String = if (amount <= 1.0) singular else plural
}

fun MeasureUnit.nameIn(language: Language): UnitName = when (language) {
    Language.PT_BR -> portugueseName()
    Language.EN -> englishName()
}

private fun MeasureUnit.portugueseName(): UnitName = when (this) {
    MassUnit.MILLIGRAM -> UnitName("miligrama", "miligramas", "mg")
    MassUnit.GRAM -> UnitName("grama", "gramas", "g")
    MassUnit.KILOGRAM -> UnitName("quilo", "quilos", "kg")
    MassUnit.OUNCE -> UnitName("onça", "onças", "oz")
    MassUnit.POUND -> UnitName("libra", "libras", "lb")
    VolumeUnit.MILLILITRE -> UnitName("mililitro", "mililitros", "ml")
    VolumeUnit.LITRE -> UnitName("litro", "litros", "l")
    VolumeUnit.XICARA -> UnitName("xícara", "xícaras", "xíc.")
    VolumeUnit.COLHER_DE_SOPA -> UnitName("colher de sopa", "colheres de sopa", "c. sopa")
    VolumeUnit.COLHER_DE_CHA -> UnitName("colher de chá", "colheres de chá", "c. chá")
    VolumeUnit.COLHER_DE_CAFE -> UnitName("colher de café", "colheres de café", "c. café")
    VolumeUnit.COPO_AMERICANO -> UnitName("copo americano", "copos americanos", "copo")
    VolumeUnit.US_TEASPOON -> UnitName("colher de chá americana", "colheres de chá americanas", "tsp")
    VolumeUnit.US_TABLESPOON -> UnitName("colher de sopa americana", "colheres de sopa americanas", "tbsp")
    VolumeUnit.US_FLUID_OUNCE -> UnitName("onça líquida", "onças líquidas", "fl oz")
    VolumeUnit.US_CUP -> UnitName("xícara americana", "xícaras americanas", "cup")
    CountUnit.PIECE -> UnitName("unidade", "unidades", "un.")
    CountUnit.DOZEN -> UnitName("dúzia", "dúzias", "dz")
    TemperatureUnit.CELSIUS -> UnitName("grau Celsius", "graus Celsius", "°C")
    TemperatureUnit.FAHRENHEIT -> UnitName("grau Fahrenheit", "graus Fahrenheit", "°F")
}

private fun MeasureUnit.englishName(): UnitName = when (this) {
    MassUnit.MILLIGRAM -> UnitName("milligram", "milligrams", "mg")
    MassUnit.GRAM -> UnitName("gram", "grams", "g")
    MassUnit.KILOGRAM -> UnitName("kilogram", "kilograms", "kg")
    MassUnit.OUNCE -> UnitName("ounce", "ounces", "oz")
    MassUnit.POUND -> UnitName("pound", "pounds", "lb")
    VolumeUnit.MILLILITRE -> UnitName("millilitre", "millilitres", "ml")
    VolumeUnit.LITRE -> UnitName("litre", "litres", "l")
    VolumeUnit.XICARA -> UnitName("cup (240 ml)", "cups (240 ml)", "cup")
    VolumeUnit.COLHER_DE_SOPA -> UnitName("tablespoon (15 ml)", "tablespoons (15 ml)", "tbsp")
    VolumeUnit.COLHER_DE_CHA -> UnitName("teaspoon (5 ml)", "teaspoons (5 ml)", "tsp")
    VolumeUnit.COLHER_DE_CAFE -> UnitName("coffee spoon (2.5 ml)", "coffee spoons (2.5 ml)", "coffee sp.")
    VolumeUnit.COPO_AMERICANO -> UnitName("copo americano glass (190 ml)", "copo americano glasses (190 ml)", "glass")
    VolumeUnit.US_TEASPOON -> UnitName("US teaspoon", "US teaspoons", "US tsp")
    VolumeUnit.US_TABLESPOON -> UnitName("US tablespoon", "US tablespoons", "US tbsp")
    VolumeUnit.US_FLUID_OUNCE -> UnitName("US fluid ounce", "US fluid ounces", "fl oz")
    VolumeUnit.US_CUP -> UnitName("US cup", "US cups", "US cup")
    CountUnit.PIECE -> UnitName("piece", "pieces", "pc")
    CountUnit.DOZEN -> UnitName("dozen", "dozen", "doz")
    TemperatureUnit.CELSIUS -> UnitName("degree Celsius", "degrees Celsius", "°C")
    TemperatureUnit.FAHRENHEIT -> UnitName("degree Fahrenheit", "degrees Fahrenheit", "°F")
}
