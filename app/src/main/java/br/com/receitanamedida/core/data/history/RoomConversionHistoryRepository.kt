package br.com.receitanamedida.core.data.history

import br.com.receitanamedida.core.database.dao.ConversionHistoryDao
import br.com.receitanamedida.core.database.entity.ConversionHistoryEntity
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.core.domain.model.NewConversionHistoryEntry
import br.com.receitanamedida.core.domain.repository.ConversionHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomConversionHistoryRepository(
    private val dao: ConversionHistoryDao,
) : ConversionHistoryRepository {
    override fun observeRecent(limit: Int): Flow<List<ConversionHistoryEntry>> =
        dao.observeRecent(limit).map { entries -> entries.map { it.toDomain() } }

    override suspend fun recent(limit: Int): List<ConversionHistoryEntry> =
        dao.recent(limit).map { it.toDomain() }

    override suspend fun save(entry: NewConversionHistoryEntry): Long {
        val id = dao.insert(entry.toEntity())
        val limit = when (entry.entryType) {
            ConversionHistoryEntryType.QuickConversion -> ConversionHistoryRepository.QUICK_RECENT_LIMIT
            ConversionHistoryEntryType.SavedRecipe -> ConversionHistoryRepository.DEFAULT_LIMIT
        }
        dao.trimTo(entry.entryType.storedValue, limit)
        return id
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun clear() {
        dao.clear()
    }

    private fun NewConversionHistoryEntry.toEntity(): ConversionHistoryEntity =
        ConversionHistoryEntity(
            createdAtEpochMillis = createdAtEpochMillis,
            inputText = inputText,
            resultText = resultText,
            schemaVersion = schemaVersion,
            hasApproximation = hasApproximation,
            entryType = entryType.storedValue,
        )

    private fun ConversionHistoryEntity.toDomain(): ConversionHistoryEntry =
        ConversionHistoryEntry(
            id = id,
            createdAtEpochMillis = createdAtEpochMillis,
            inputText = inputText,
            resultText = resultText,
            schemaVersion = schemaVersion,
            hasApproximation = hasApproximation,
            entryType = ConversionHistoryEntryType.fromStoredValue(entryType),
        )
}
