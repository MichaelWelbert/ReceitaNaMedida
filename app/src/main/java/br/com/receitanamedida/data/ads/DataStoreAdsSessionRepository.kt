package br.com.receitanamedida.data.ads

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import br.com.receitanamedida.domain.ads.AdsSession
import br.com.receitanamedida.domain.repository.AdsSessionRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class DataStoreAdsSessionRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : AdsSessionRepository {
    override suspend fun lastBackgroundAt() = dataStore.data.first()[Keys.lastBackgroundAt]

    override suspend fun recordBackground(time: Long) {
        dataStore.edit { it[Keys.lastBackgroundAt] = time }
    }

    override suspend fun recordAppOpen(time: Long) {
        dataStore.edit { it[Keys.lastAppOpenShownAt] = time }
    }

    override suspend fun startSession(now: Long): AdsSessionRepository.SessionStart {
        val saved = dataStore.edit {
            it[Keys.totalSessionCount] = (it[Keys.totalSessionCount] ?: 0) + 1
            it[Keys.lastSessionStartedAt] = now
            it.remove(Keys.lastBackgroundAt)
        }
        return AdsSessionRepository.SessionStart(
            AdsSession(id = now, number = checkNotNull(saved[Keys.totalSessionCount])),
            saved[Keys.lastAppOpenShownAt],
        )
    }

    private object Keys {
        val totalSessionCount = intPreferencesKey("ads_total_session_count")
        val lastSessionStartedAt = longPreferencesKey("ads_last_session_started_at")
        val lastBackgroundAt = longPreferencesKey("ads_last_background_at")
        val lastAppOpenShownAt = longPreferencesKey("ads_last_app_open_shown_at")
    }

}
