package br.com.receitanamedida.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import br.com.receitanamedida.core.domain.model.ConversionMode
import br.com.receitanamedida.core.domain.model.DraftState
import br.com.receitanamedida.core.domain.repository.DraftRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreDraftRepository(
    private val dataStore: DataStore<Preferences>,
) : DraftRepository {
    override val draft: Flow<DraftState> = dataStore.data.map { preferences ->
        DraftState(
            inputText = preferences[Keys.InputText].orEmpty(),
            targetMode = preferences[Keys.TargetMode].toModeOrDefault(ConversionMode.IngredientList),
            scaleFactor = preferences[Keys.ScaleFactor] ?: 1.0,
            correctionsJson = preferences[Keys.CorrectionsJson] ?: "{}",
        )
    }

    override suspend fun save(draft: DraftState) {
        dataStore.edit { stored ->
            stored[Keys.InputText] = draft.inputText
            stored[Keys.TargetMode] = draft.targetMode.name
            stored[Keys.ScaleFactor] = draft.scaleFactor
            stored[Keys.CorrectionsJson] = draft.correctionsJson
        }
    }

    override suspend fun clear() {
        dataStore.edit { stored ->
            stored.remove(Keys.InputText)
            stored.remove(Keys.TargetMode)
            stored.remove(Keys.ScaleFactor)
            stored.remove(Keys.CorrectionsJson)
        }
    }

    private fun String?.toModeOrDefault(default: ConversionMode): ConversionMode =
        this?.let { runCatching { ConversionMode.valueOf(it) }.getOrNull() } ?: default

    private object Keys {
        val InputText = stringPreferencesKey("draft_input_text")
        val TargetMode = stringPreferencesKey("draft_target_mode")
        val ScaleFactor = doublePreferencesKey("draft_scale_factor")
        val CorrectionsJson = stringPreferencesKey("draft_corrections_json")
    }
}
