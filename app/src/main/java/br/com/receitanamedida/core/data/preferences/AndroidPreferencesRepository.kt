package br.com.receitanamedida.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import br.com.receitanamedida.core.domain.model.ConversionMode
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.UserPreferences
import br.com.receitanamedida.core.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AndroidPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {
    override val preferences: Flow<UserPreferences> = dataStore.data.map { preferences ->
        UserPreferences(
            languageTag = preferences[Keys.LanguageTag] ?: "pt-BR",
            measurementPreference = preferences[Keys.MeasurementPreference] ?: "BrMetric",
            preferredMassUnit = preferences[Keys.PreferredMassUnit].toUnitOrDefault(CulinaryUnit.Gram),
            preferredVolumeUnit = preferences[Keys.PreferredVolumeUnit].toUnitOrDefault(CulinaryUnit.Milliliter),
            preferredTemperatureUnit = preferences[Keys.PreferredTemperatureUnit].toUnitOrDefault(CulinaryUnit.Celsius),
            lastMode = preferences[Keys.LastMode].toModeOrDefault(ConversionMode.AdaptRecipe),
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
            stored[Keys.LastMode] = preferences.lastMode.name
            stored[Keys.KitchenSetupCompleted] = preferences.kitchenSetupCompleted
        }
    }

    private fun String?.toUnitOrDefault(default: CulinaryUnit): CulinaryUnit =
        this?.let { runCatching { CulinaryUnit.valueOf(it) }.getOrNull() } ?: default

    private fun String?.toModeOrDefault(default: ConversionMode): ConversionMode =
        this?.let { runCatching { ConversionMode.valueOf(it) }.getOrNull() } ?: default

    private object Keys {
        val LanguageTag = stringPreferencesKey("language_tag")
        val MeasurementPreference = stringPreferencesKey("measurement_preference")
        val PreferredMassUnit = stringPreferencesKey("preferred_mass_unit")
        val PreferredVolumeUnit = stringPreferencesKey("preferred_volume_unit")
        val PreferredTemperatureUnit = stringPreferencesKey("preferred_temperature_unit")
        val LastMode = stringPreferencesKey("last_mode")
        val KitchenSetupCompleted = booleanPreferencesKey("kitchen_setup_completed")
    }
}
