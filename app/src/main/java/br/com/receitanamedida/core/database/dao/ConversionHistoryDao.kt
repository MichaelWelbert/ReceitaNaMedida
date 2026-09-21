package br.com.receitanamedida.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.com.receitanamedida.core.database.entity.ConversionHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversionHistoryDao {
    @Query("SELECT * FROM conversion_history ORDER BY createdAtEpochMillis DESC, id DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<ConversionHistoryEntity>>

    @Query("SELECT * FROM conversion_history ORDER BY createdAtEpochMillis DESC, id DESC LIMIT :limit")
    suspend fun recent(limit: Int): List<ConversionHistoryEntity>

    @Query("SELECT COUNT(*) FROM conversion_history WHERE entryType = :entryType")
    suspend fun count(entryType: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: ConversionHistoryEntity): Long

    @Query(
        """
        DELETE FROM conversion_history
        WHERE id NOT IN (
            SELECT id FROM conversion_history
            WHERE entryType = :entryType
            ORDER BY createdAtEpochMillis DESC, id DESC
            LIMIT :limit
        )
        AND entryType = :entryType
        """,
    )
    suspend fun trimTo(entryType: String, limit: Int)

    @Query("DELETE FROM conversion_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM conversion_history")
    suspend fun clear()
}
