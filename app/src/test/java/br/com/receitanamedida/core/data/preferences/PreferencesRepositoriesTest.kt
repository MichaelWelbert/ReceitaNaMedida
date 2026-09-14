package br.com.receitanamedida.core.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import br.com.receitanamedida.core.domain.model.ConversionMode
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.DraftState
import br.com.receitanamedida.core.domain.model.UserPreferences
import com.google.common.truth.Truth.assertThat
import java.io.File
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
                measurementPreference = "UsWithScale",
                preferredMassUnit = CulinaryUnit.Kilogram,
                preferredVolumeUnit = CulinaryUnit.Liter,
                preferredTemperatureUnit = CulinaryUnit.Fahrenheit,
                lastMode = ConversionMode.Quick,
                kitchenSetupCompleted = true,
            ),
        )

        val preferences = repository.preferences.first()

        assertThat(preferences.languageTag).isEqualTo("es")
        assertThat(preferences.measurementPreference).isEqualTo("UsWithScale")
        assertThat(preferences.preferredMassUnit).isEqualTo(CulinaryUnit.Kilogram)
        assertThat(preferences.preferredVolumeUnit).isEqualTo(CulinaryUnit.Liter)
        assertThat(preferences.preferredTemperatureUnit).isEqualTo(CulinaryUnit.Fahrenheit)
        assertThat(preferences.lastMode).isEqualTo(ConversionMode.Quick)
        assertThat(preferences.kitchenSetupCompleted).isTrue()
    }

    @Test
    fun `persists and clears draft without rounded result`() = runBlocking {
        val repository = DataStoreDraftRepository(dataStore("draft.preferences_pb"))

        repository.save(
            DraftState(
                inputText = "4 colheres de acucar",
                targetMode = ConversionMode.AdaptRecipe,
                scaleFactor = 2.0,
                correctionsJson = """{"0":{"ingredientId":"white_sugar"}}""",
            ),
        )

        val draft = repository.draft.first()

        assertThat(draft.inputText).isEqualTo("4 colheres de acucar")
        assertThat(draft.scaleFactor).isEqualTo(2.0)
        assertThat(draft.correctionsJson).contains("white_sugar")

        repository.clear()

        assertThat(repository.draft.first()).isEqualTo(DraftState())
    }

    private fun dataStore(fileName: String) = PreferenceDataStoreFactory.create {
        File(temporaryFolder.root, fileName)
    }
}
