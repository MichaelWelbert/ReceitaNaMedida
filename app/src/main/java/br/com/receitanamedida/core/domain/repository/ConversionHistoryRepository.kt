package br.com.receitanamedida.core.domain.repository

import br.com.receitanamedida.core.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.core.domain.model.NewConversionHistoryEntry
import kotlinx.coroutines.flow.Flow

interface ConversionHistoryRepository {
    fun observeRecent(limit: Int = DEFAULT_LIMIT): Flow<List<ConversionHistoryEntry>>

    suspend fun recent(limit: Int = DEFAULT_LIMIT): List<ConversionHistoryEntry>

    suspend fun count(entryType: ConversionHistoryEntryType): Int

    suspend fun save(entry: NewConversionHistoryEntry): Long

    suspend fun delete(id: Long)

    suspend fun clear()

    companion object {
        const val DEFAULT_LIMIT = 20
        const val QUICK_RECENT_LIMIT = 5
    }
}
