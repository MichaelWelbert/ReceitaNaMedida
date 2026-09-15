package br.com.receitanamedida.core.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import br.com.receitanamedida.core.domain.model.ConversionMode
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.ThemeMode
import br.com.receitanamedida.core.domain.model.UserPreferences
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
        val repository = AndroidPreferencesRepository(dataStore("preferences.preferences_pb"))

        repository.save(
            UserPreferences(
                languageTag = "es",
                measurementPreference = "UsCulinary",
                preferredMassUnit = CulinaryUnit.Kilogram,
                preferredVolumeUnit = CulinaryUnit.Liter,
                preferredTemperatureUnit = CulinaryUnit.Fahrenheit,
                useKitchenScale = true,
                lastMode = ConversionMode.Quick,
                themeMode = ThemeMode.Dark,
                kitchenSetupCompleted = true,
            ),
        )

        val preferences = repository.preferences.first()

        assertThat(preferences.languageTag).isEqualTo("es")
        assertThat(preferences.measurementPreference).isEqualTo("UsCulinary")
        assertThat(preferences.preferredMassUnit).isEqualTo(CulinaryUnit.Kilogram)
        assertThat(preferences.preferredVolumeUnit).isEqualTo(CulinaryUnit.Liter)
        assertThat(preferences.preferredTemperatureUnit).isEqualTo(CulinaryUnit.Fahrenheit)
        assertThat(preferences.useKitchenScale).isTrue()
        assertThat(preferences.lastMode).isEqualTo(ConversionMode.Quick)
        assertThat(preferences.themeMode).isEqualTo(ThemeMode.Dark)
        assertThat(preferences.kitchenSetupCompleted).isTrue()
    }

    @Test
    fun `empty preferences follow supported device locale and default to light theme`() = runBlocking {
        val previousLocale = Locale.getDefault()
        Locale.setDefault(Locale.Builder().setLanguage("es").setRegion("ES").build())
        try {
            val repository = AndroidPreferencesRepository(dataStore("default_preferences.preferences_pb"))

            val preferences = repository.preferences.first()

            assertThat(preferences.languageTag).isEqualTo("es")
            assertThat(preferences.measurementPreference).isEqualTo("EsMetric")
            assertThat(preferences.themeMode).isEqualTo(ThemeMode.Light)
        } finally {
            Locale.setDefault(previousLocale)
        }
    }

    private fun dataStore(fileName: String) = PreferenceDataStoreFactory.create {
        File(temporaryFolder.root, fileName)
    }
}
