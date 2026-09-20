package br.com.receitanamedida.core.domain.model

data class UserPreferences(
    val languageTag: String = "pt-BR",
    val measurementPreference: UserMeasurementPreference = UserMeasurementPreference(),
    val lastMode: ConversionMode = ConversionMode.AdaptRecipe,
    val themeMode: ThemeMode = ThemeMode.Light,
    val onboardingCompleted: Boolean = false,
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
