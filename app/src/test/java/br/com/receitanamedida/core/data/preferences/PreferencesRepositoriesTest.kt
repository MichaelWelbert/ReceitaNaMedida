package br.com.receitanamedida.core.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import br.com.receitanamedida.core.domain.model.ConversionMode
import br.com.receitanamedida.core.domain.TestMeasurementProfileRepository
import br.com.receitanamedida.core.domain.model.MeasurementProfileId
import br.com.receitanamedida.core.domain.model.ThemeMode
import br.com.receitanamedida.core.domain.model.UserMeasurementPreference
import br.com.receitanamedida.core.domain.model.UserPreferences
import br.com.receitanamedida.core.domain.repository.MeasurementProfileRepository
import com.google.common.truth.Truth.assertThat
import java.io.File
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PreferencesRepositoriesTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `persists user preferences`() = runBlocking {
        val repository = AndroidPreferencesRepository(dataStore("preferences.preferences_pb"), TestMeasurementProfileRepository())

        repository.save(
            UserPreferences(
                languageTag = "es",
                measurementPreference = UserMeasurementPreference(MeasurementProfileId.US_CUSTOMARY, true),
                lastMode = ConversionMode.Quick,
                themeMode = ThemeMode.Dark,
                onboardingCompleted = true,
                kitchenSetupCompleted = true,
            ),
        )

        val preferences = repository.preferences.first()

        assertThat(preferences.languageTag).isEqualTo("es")
        assertThat(preferences.measurementPreference.profileId).isEqualTo(MeasurementProfileId.US_CUSTOMARY)
        assertThat(preferences.measurementPreference.explicitlySelectedByUser).isTrue()
        assertThat(preferences.lastMode).isEqualTo(ConversionMode.Quick)
        assertThat(preferences.themeMode).isEqualTo(ThemeMode.Dark)
        assertThat(preferences.onboardingCompleted).isTrue()
        assertThat(preferences.kitchenSetupCompleted).isTrue()
    }

    @Test
    fun `empty preferences follow supported device locale and default to light theme`() = runBlocking {
        val previousLocale = Locale.getDefault()
        Locale.setDefault(Locale.Builder().setLanguage("es").setRegion("ES").build())
        try {
            val repository = AndroidPreferencesRepository(dataStore("default_preferences.preferences_pb"), TestMeasurementProfileRepository())

            val preferences = repository.preferences.first()

            assertThat(preferences.languageTag).isEqualTo("es")
            assertThat(preferences.measurementPreference.profileId).isEqualTo(MeasurementProfileId.METRIC_INTL)
            assertThat(preferences.themeMode).isEqualTo(ThemeMode.Light)
            assertThat(preferences.onboardingCompleted).isFalse()
        } finally {
            Locale.setDefault(previousLocale)
        }
    }

    @Test
    fun `existing completed setup skips the new onboarding`() = runBlocking {
        val dataStore = dataStore("existing_preferences.preferences_pb")
        dataStore.edit { preferences ->
            preferences[booleanPreferencesKey("kitchen_setup_completed")] = true
        }
        val repository = AndroidPreferencesRepository(dataStore, TestMeasurementProfileRepository())

        assertThat(repository.preferences.first().onboardingCompleted).isTrue()
    }

    @Test
    fun `legacy confirmation falls back to the current device region`() = runBlocking {
        val dataStore = dataStore("legacy_profile.preferences_pb")
        dataStore.edit { preferences ->
            preferences[stringPreferencesKey("measurement_profile_id")] = "US_CUSTOMARY"
            preferences[booleanPreferencesKey("measurement_profile_manually_selected")] = true
        }
        val repository = AndroidPreferencesRepository(dataStore, japanSuggestionRepository())

        val preference = repository.preferences.first().measurementPreference

        assertThat(preference.profileId).isEqualTo(MeasurementProfileId.JP_METRIC)
        assertThat(preference.explicitlySelectedByUser).isFalse()
    }

    private fun dataStore(fileName: String) = PreferenceDataStoreFactory.create {
        File(temporaryFolder.root, fileName)
    }

    private fun japanSuggestionRepository(): MeasurementProfileRepository =
        object : MeasurementProfileRepository by TestMeasurementProfileRepository() {
            override fun suggestedProfileIdForCurrentDevice(): MeasurementProfileId =
                MeasurementProfileId.JP_METRIC
        }
}
