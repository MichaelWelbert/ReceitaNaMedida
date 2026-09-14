package br.com.receitanamedida.core.domain.model

data class UserPreferences(
    val languageTag: String = "pt-BR",
    val measureProfileId: String = "culinary_240_15_5",
    val preferredMassUnit: CulinaryUnit = CulinaryUnit.Gram,
    val preferredVolumeUnit: CulinaryUnit = CulinaryUnit.Milliliter,
    val preferredTemperatureUnit: CulinaryUnit = CulinaryUnit.Celsius,
    val lastMode: ConversionMode = ConversionMode.IngredientList,
)

enum class ConversionMode {
    Quick,
    IngredientList,
}

data class DraftState(
    val inputText: String = "",
    val targetMode: ConversionMode = ConversionMode.IngredientList,
    val scaleFactor: Double = 1.0,
    val correctionsJson: String = "{}",
)
