package br.com.receitanamedida.core.domain.model

data class UserPreferences(
    val languageTag: String = "pt-BR",
    val measurementPreference: String = "grams_and_ml",
    val preferredMassUnit: CulinaryUnit = CulinaryUnit.Gram,
    val preferredVolumeUnit: CulinaryUnit = CulinaryUnit.Milliliter,
    val preferredTemperatureUnit: CulinaryUnit = CulinaryUnit.Celsius,
    val lastMode: ConversionMode = ConversionMode.AdaptRecipe,
)

enum class ConversionMode {
    Quick,
    AdaptRecipe,
}

data class DraftState(
    val inputText: String = "",
    val targetMode: ConversionMode = ConversionMode.AdaptRecipe,
    val scaleFactor: Double = 1.0,
    val correctionsJson: String = "{}",
)
