package br.com.receitanamedida.domain.repository

import br.com.receitanamedida.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun save(preferences: UserPreferences)
}
