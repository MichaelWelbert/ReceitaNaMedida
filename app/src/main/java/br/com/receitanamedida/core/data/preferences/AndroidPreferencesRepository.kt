package br.com.receitanamedida.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import br.com.receitanamedida.core.domain.model.ConversionMode
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.ThemeMode
import br.com.receitanamedida.core.domain.model.UserPreferences
import br.com.receitanamedida.core.domain.repository.PreferencesRepository
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AndroidPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {
    override val preferences: Flow<UserPreferences> = dataStore.data.map { preferences ->
        val defaultLanguageTag = defaultLanguageTag()
        UserPreferences(
            languageTag = preferences[Keys.LanguageTag] ?: defaultLanguageTag,
            measurementPreference = preferences[Keys.MeasurementPreference] ?: defaultMeasurementPreference(defaultLanguageTag),
            preferredMassUnit = preferences[Keys.PreferredMassUnit].toUnitOrDefault(CulinaryUnit.Gram),
            preferredVolumeUnit = preferences[Keys.PreferredVolumeUnit].toUnitOrDefault(CulinaryUnit.Milliliter),
            preferredTemperatureUnit = preferences[Keys.PreferredTemperatureUnit].toUnitOrDefault(CulinaryUnit.Celsius),
            useKitchenScale = preferences[Keys.UseKitchenScale] ?: (preferences[Keys.MeasurementPreference] == "UsWithScale"),
            lastMode = preferences[Keys.LastMode].toModeOrDefault(ConversionMode.AdaptRecipe),
            themeMode = preferences[Keys.ThemeMode].toThemeModeOrDefault(ThemeMode.Light),
            // Quem ja concluiu o perfil antes desta versao nao deve rever o onboarding.
            onboardingCompleted = preferences[Keys.OnboardingCompleted]
                ?: (preferences[Keys.KitchenSetupCompleted] ?: false),
            kitchenSetupCompleted = preferences[Keys.KitchenSetupCompleted] ?: false,
        )
    }

    override suspend fun save(preferences: UserPreferences) {
        dataStore.edit { stored ->
            stored[Keys.LanguageTag] = preferences.languageTag
            stored[Keys.MeasurementPreference] = preferences.measurementPreference
            stored[Keys.PreferredMassUnit] = preferences.preferredMassUnit.name
            stored[Keys.PreferredVolumeUnit] = preferences.preferredVolumeUnit.name
            stored[Keys.PreferredTemperatureUnit] = preferences.preferredTemperatureUnit.name
            stored[Keys.UseKitchenScale] = preferences.useKitchenScale
            stored[Keys.LastMode] = preferences.lastMode.name
            stored[Keys.ThemeMode] = preferences.themeMode.name
            stored[Keys.OnboardingCompleted] = preferences.onboardingCompleted
            stored[Keys.KitchenSetupCompleted] = preferences.kitchenSetupCompleted
        }
    }

    private fun String?.toUnitOrDefault(default: CulinaryUnit): CulinaryUnit =
        this?.let { runCatching { CulinaryUnit.valueOf(it) }.getOrNull() } ?: default

    private fun String?.toModeOrDefault(default: ConversionMode): ConversionMode =
        this?.let { runCatching { ConversionMode.valueOf(it) }.getOrNull() } ?: default

    private fun String?.toThemeModeOrDefault(default: ThemeMode): ThemeMode =
        this?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: default

    private fun defaultLanguageTag(locale: Locale = Locale.getDefault()): String =
        when (locale.language.lowercase(Locale.ROOT)) {
            "en" -> "en"
            "es" -> "es"
            "pt" -> "pt-BR"
            else -> "pt-BR"
        }

    private fun defaultMeasurementPreference(languageTag: String): String =
        when (languageTag) {
            "en" -> "UsCulinary"
            "es" -> "EsMetric"
            else -> "BrMetric"
        }

    private object Keys {
        val LanguageTag = stringPreferencesKey("language_tag")
        val MeasurementPreference = stringPreferencesKey("measurement_preference")
        val PreferredMassUnit = stringPreferencesKey("preferred_mass_unit")
        val PreferredVolumeUnit = stringPreferencesKey("preferred_volume_unit")
        val PreferredTemperatureUnit = stringPreferencesKey("preferred_temperature_unit")
        val UseKitchenScale = booleanPreferencesKey("use_kitchen_scale")
        val LastMode = stringPreferencesKey("last_mode")
        val ThemeMode = stringPreferencesKey("theme_mode")
        val OnboardingCompleted = booleanPreferencesKey("onboarding_completed")
        val KitchenSetupCompleted = booleanPreferencesKey("kitchen_setup_completed")
    }
}
