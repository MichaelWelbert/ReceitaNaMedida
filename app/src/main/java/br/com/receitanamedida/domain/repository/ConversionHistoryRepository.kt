package br.com.receitanamedida.domain.repository

import br.com.receitanamedida.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.domain.model.HistorySnapshot
import kotlinx.coroutines.flow.Flow

interface ConversionHistoryRepository {
    fun observeRecent(limit: Int = DEFAULT_LIMIT): Flow<List<ConversionHistoryEntry>>

    suspend fun recent(limit: Int = DEFAULT_LIMIT): List<ConversionHistoryEntry>

    suspend fun recordConversion(snapshot: HistorySnapshot)

    /** Returns false only when the library has reached the current plan limit. */
    suspend fun saveRecipe(snapshot: HistorySnapshot, limit: Int?): Boolean

    suspend fun delete(id: Long)

    suspend fun clear()

    companion object {
        const val DEFAULT_LIMIT = 20
    }
}
