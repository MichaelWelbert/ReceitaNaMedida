package br.com.receitanamedida.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import br.com.receitanamedida.core.database.dao.ConversionHistoryDao
import br.com.receitanamedida.core.database.entity.ConversionHistoryEntity

@Database(
    entities = [
        ConversionHistoryEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class ReceitaNaMedidaDatabase : RoomDatabase() {
    abstract fun conversionHistoryDao(): ConversionHistoryDao
}
