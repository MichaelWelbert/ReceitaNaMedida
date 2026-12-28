package br.com.receitanamedida.data.database

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import br.com.receitanamedida.data.repository.RoomConversionHistoryRepository
import br.com.receitanamedida.di.PersistenceModule
import br.com.receitanamedida.domain.model.ConversionHistoryEntryType
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class RecipeDatabaseMigrationTest {
    @Test
    fun opensPreviousHistoryAsQuickConversion() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "receita-upgrade-test.db"
        context.deleteDatabase(name)
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { previous ->
            previous.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `conversion_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `createdAtEpochMillis` INTEGER NOT NULL,
                `inputText` TEXT NOT NULL,
                `resultText` TEXT NOT NULL,
                `schemaVersion` TEXT NOT NULL,
                `hasApproximation` INTEGER NOT NULL)
                """.trimIndent(),
            )
            previous.execSQL("INSERT INTO conversion_history VALUES (7, 10, 'sal', '2 g de sal', 'v1', 0)")
            previous.version = 1
        }

        val database = Room.databaseBuilder(context, ReceitaNaMedidaDatabase::class.java, name)
            .addMigrations(PersistenceModule.Migration1To2)
            .build()
        try {
            val history = RoomConversionHistoryRepository(database.conversionHistoryDao())
            val entry = history.recent().single()
            assertThat(entry.id).isEqualTo(7L)
            assertThat(entry.resultText).isEqualTo("2 g de sal")
            assertThat(entry.entryType).isEqualTo(ConversionHistoryEntryType.QuickConversion)
        } finally {
            database.close()
            context.deleteDatabase(name)
        }
    }
}
