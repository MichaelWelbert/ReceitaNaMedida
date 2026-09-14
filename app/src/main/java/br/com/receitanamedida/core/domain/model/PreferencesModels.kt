package br.com.receitanamedida.core.domain.model

data class UserPreferences(
    val languageTag: String = "pt-BR",
    val measurementPreference: String = "BrMetric",
    val preferredMassUnit: CulinaryUnit = CulinaryUnit.Gram,
    val preferredVolumeUnit: CulinaryUnit = CulinaryUnit.Milliliter,
    val preferredTemperatureUnit: CulinaryUnit = CulinaryUnit.Celsius,
    val useKitchenScale: Boolean = false,
    val lastMode: ConversionMode = ConversionMode.AdaptRecipe,
    val themeMode: ThemeMode = ThemeMode.Light,
    val kitchenSetupCompleted: Boolean = false,
)

enum class ConversionMode {
    Quick,
    AdaptRecipe,
}

enum class ThemeMode {
    System,
    Light,
    Dark,
}

data class DraftState(
    val inputText: String = "",
    val targetMode: ConversionMode = ConversionMode.AdaptRecipe,
    val scaleFactor: Double = 1.0,
    val correctionsJson: String = "{}",
)
