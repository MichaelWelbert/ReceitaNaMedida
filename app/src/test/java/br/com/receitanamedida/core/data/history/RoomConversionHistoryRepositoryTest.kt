package br.com.receitanamedida.core.data.history

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import br.com.receitanamedida.core.database.ReceitaNaMedidaDatabase
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.core.domain.model.NewConversionHistoryEntry
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RoomConversionHistoryRepositoryTest {
    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(),
        ReceitaNaMedidaDatabase::class.java,
    ).build()
    private val repository = RoomConversionHistoryRepository(database.conversionHistoryDao())

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `saves structured snapshot without recalculating later`() = runBlocking {
        repository.save(
            NewConversionHistoryEntry(
                createdAtEpochMillis = 10L,
                inputText = "4 colheres de acucar",
                resultText = "aprox. 50 g de acucar",
                schemaVersion = "recipe-ai-v1",
                hasApproximation = true,
                entryType = ConversionHistoryEntryType.QuickConversion,
            ),
        )

        val entry = repository.recent().single()

        assertThat(entry.inputText).isEqualTo("4 colheres de acucar")
        assertThat(entry.resultText).isEqualTo("aprox. 50 g de acucar")
        assertThat(entry.schemaVersion).isEqualTo("recipe-ai-v1")
        assertThat(entry.hasApproximation).isTrue()
        assertThat(entry.entryType).isEqualTo(ConversionHistoryEntryType.QuickConversion)
    }

    @Test
    fun `keeps only five quick conversions`() = runBlocking {
        repeat(25) { index ->
            repository.save(
                NewConversionHistoryEntry(
                    createdAtEpochMillis = index.toLong(),
                    inputText = "$index g",
                    resultText = "$index g",
                    schemaVersion = "recipe-ai-v1",
                    hasApproximation = false,
                    entryType = ConversionHistoryEntryType.QuickConversion,
                ),
            )
        }

        val entries = repository.recent(limit = 30)

        assertThat(entries).hasSize(5)
        assertThat(entries.first().createdAtEpochMillis).isEqualTo(24L)
        assertThat(entries.last().createdAtEpochMillis).isEqualTo(20L)
    }

    @Test
    fun `clears history`() = runBlocking {
        repository.save(
            NewConversionHistoryEntry(
                createdAtEpochMillis = 1L,
                inputText = "1 ovo",
                resultText = "1 ovo",
                schemaVersion = "recipe-ai-v1",
                hasApproximation = false,
                entryType = ConversionHistoryEntryType.SavedRecipe,
            ),
        )

        repository.clear()

        assertThat(repository.recent()).isEmpty()
    }

    @Test
    fun `deletes one entry without clearing the rest`() = runBlocking {
        val firstId = repository.save(
            NewConversionHistoryEntry(
                createdAtEpochMillis = 1L,
                inputText = "Bolo",
                resultText = "Bolo adaptado",
                schemaVersion = "recipe-ai-v1",
                hasApproximation = false,
                entryType = ConversionHistoryEntryType.SavedRecipe,
            ),
        )
        repository.save(
            NewConversionHistoryEntry(
                createdAtEpochMillis = 2L,
                inputText = "Pao",
                resultText = "Pao adaptado",
                schemaVersion = "recipe-ai-v1",
                hasApproximation = false,
                entryType = ConversionHistoryEntryType.SavedRecipe,
            ),
        )

        repository.delete(firstId)

        val entries = repository.recent()
        assertThat(entries).hasSize(1)
        assertThat(entries.single().inputText).isEqualTo("Pao")
    }
}
