package br.com.receitanamedida.data.repository

import br.com.receitanamedida.data.database.dao.ConversionHistoryDao
import br.com.receitanamedida.data.history.toDomain
import br.com.receitanamedida.data.history.toEntity
import br.com.receitanamedida.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.domain.model.HistoryPolicy
import br.com.receitanamedida.domain.model.HistorySnapshot
import br.com.receitanamedida.domain.repository.ConversionHistoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomConversionHistoryRepository(
    private val dao: ConversionHistoryDao,
) : ConversionHistoryRepository {
    override fun observeRecent(limit: Int): Flow<List<ConversionHistoryEntry>> =
        dao.observeRecent(limit)
            .map { entries -> entries.map { it.toDomain() } }
            .flowOn(Dispatchers.Default)

    override suspend fun recent(limit: Int): List<ConversionHistoryEntry> =
        withContext(Dispatchers.Default) { dao.recent(limit).map { it.toDomain() } }

    override suspend fun recordConversion(snapshot: HistorySnapshot) {
        require(snapshot.type == ConversionHistoryEntryType.QuickConversion)
        dao.insertAndTrim(snapshot.encode(), HistoryPolicy.QUICK_RECENT_LIMIT)
    }

    override suspend fun saveRecipe(snapshot: HistorySnapshot, limit: Int?): Boolean {
        require(snapshot.type == ConversionHistoryEntryType.SavedRecipe)
        return dao.insertWithinLimit(snapshot.encode(), limit) != null
    }

    private suspend fun HistorySnapshot.encode() = withContext(Dispatchers.Default) { toEntity() }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun clear() {
        dao.clear()
    }
}
