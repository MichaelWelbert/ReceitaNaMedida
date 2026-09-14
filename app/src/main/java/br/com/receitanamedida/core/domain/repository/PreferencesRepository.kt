package br.com.receitanamedida.core.domain.repository

import br.com.receitanamedida.core.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun save(preferences: UserPreferences)
}
