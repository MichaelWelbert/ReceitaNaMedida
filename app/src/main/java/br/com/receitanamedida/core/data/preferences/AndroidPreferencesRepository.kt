package br.com.receitanamedida.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import br.com.receitanamedida.core.domain.model.ConversionMode
import br.com.receitanamedida.core.domain.model.MeasurementProfileId
import br.com.receitanamedida.core.domain.model.ThemeMode
import br.com.receitanamedida.core.domain.model.UserMeasurementPreference
import br.com.receitanamedida.core.domain.model.UserPreferences
import br.com.receitanamedida.core.domain.repository.MeasurementProfileRepository
import br.com.receitanamedida.core.domain.repository.PreferencesRepository
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AndroidPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
    private val measurementProfiles: MeasurementProfileRepository,
) : PreferencesRepository {
    override val preferences: Flow<UserPreferences> = dataStore.data.map { preferences ->
        val defaultLanguageTag = defaultLanguageTag()
        val measurementPreference = resolveMeasurementPreference(preferences)
        UserPreferences(
            languageTag = preferences[Keys.LanguageTag] ?: defaultLanguageTag,
            measurementPreference = measurementPreference,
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
            stored[Keys.MeasurementProfileId] = preferences.measurementPreference.profileId.name
            stored[Keys.MeasurementProfileManuallySelected] = preferences.measurementPreference.explicitlySelectedByUser
            stored[Keys.MeasurementProfileSelectionSemanticsVersion] = 2
            stored.remove(Keys.MeasurementPreference)
            stored.remove(Keys.PreferredMassUnit)
            stored.remove(Keys.PreferredVolumeUnit)
            stored.remove(Keys.PreferredTemperatureUnit)
            stored.remove(Keys.UseKitchenScale)
            stored[Keys.LastMode] = preferences.lastMode.name
            stored[Keys.ThemeMode] = preferences.themeMode.name
            stored[Keys.OnboardingCompleted] = preferences.onboardingCompleted
            stored[Keys.KitchenSetupCompleted] = preferences.kitchenSetupCompleted
        }
    }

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

    private fun resolveMeasurementPreference(preferences: Preferences): UserMeasurementPreference {
        val suggested = measurementProfiles.suggestedProfileIdForCurrentDevice()
        val savedProfile = preferences[Keys.MeasurementProfileId]
            ?.let(::measurementProfileIdOrNull)
        val isCurrentManualSelection =
            preferences[Keys.MeasurementProfileSelectionSemanticsVersion] == 2
                && preferences[Keys.MeasurementProfileManuallySelected] == true
        if (savedProfile != null && isCurrentManualSelection) {
            return UserMeasurementPreference(
                profileId = savedProfile,
                explicitlySelectedByUser = true,
            )
        }

        // Nao ha base instalada em producao para preservar selecoes anteriores. Uma versao
        // antiga pode ter marcado a simples confirmacao do setup como escolha manual; nesse
        // caso voltamos a sugestao da regiao atual.
        return UserMeasurementPreference(suggested, false)
    }

    private fun measurementProfileIdOrNull(value: String): MeasurementProfileId? =
        runCatching { MeasurementProfileId.valueOf(value) }.getOrNull()

    private object Keys {
        val LanguageTag = stringPreferencesKey("language_tag")
        val MeasurementPreference = stringPreferencesKey("measurement_preference")
        val MeasurementProfileId = stringPreferencesKey("measurement_profile_id")
        val MeasurementProfileManuallySelected = booleanPreferencesKey("measurement_profile_manually_selected")
        val MeasurementProfileSelectionSemanticsVersion =
            intPreferencesKey("measurement_profile_selection_semantics_version")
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
