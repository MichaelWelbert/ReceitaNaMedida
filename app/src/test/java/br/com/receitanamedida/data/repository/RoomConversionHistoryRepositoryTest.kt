package br.com.receitanamedida.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import br.com.receitanamedida.data.database.ReceitaNaMedidaDatabase
import br.com.receitanamedida.data.database.entity.ConversionHistoryEntity
import br.com.receitanamedida.data.history.storedValue
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.domain.model.HistoryPolicy
import br.com.receitanamedida.domain.model.HistorySnapshot
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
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

    private suspend fun insertSnapshot(entry: ConversionHistoryEntity): Long {
        val dao = database.conversionHistoryDao()
        return if (entry.entryType == ConversionHistoryEntryType.QuickConversion.storedValue) {
            dao.insertAndTrim(entry, HistoryPolicy.QUICK_RECENT_LIMIT)
        } else {
            dao.insert(entry)
        }
    }

    @Test
    fun `two writers competing for the last slot save only one recipe`() = runBlocking {
        val recipe = AdaptedRecipe("recipe-ai-v1", "Pão", "br", groups = emptyList(), preparation = null, metadata = null)
        val snapshot = HistorySnapshot("Pão", recipe, ConversionHistoryEntryType.SavedRecipe)
        val results = List(2) {
            async(Dispatchers.IO) { repository.saveRecipe(snapshot, limit = 1) }
        }.awaitAll()
        assertThat(results).containsExactly(true, false)
        assertThat(repository.recent().single().recipe?.title).isEqualTo("Pão")
    }

    @Test
    fun savedRecipeSurvivesTrimmingQuickHistory() = runBlocking {
        val recipe = AdaptedRecipe("recipe-ai-v1", "Pão", "br", groups = emptyList(), preparation = null, metadata = null)
        val saved = HistorySnapshot("Pão", recipe, ConversionHistoryEntryType.SavedRecipe)
        assertThat(repository.saveRecipe(saved, null)).isTrue()
        repeat(6) {
            repository.recordConversion(HistorySnapshot("item $it", recipe, ConversionHistoryEntryType.QuickConversion))
        }
        val entries = repository.recent()
        assertThat(entries).hasSize(6)
        assertThat(entries.single { it.recipe != null }.recipe?.title).isEqualTo("Pão")
        assertThat(entries.map { it.inputText }).doesNotContain("item 0")
    }

    @Test
    fun readsLegacyRecipeWithIngredientsAndPreparation() = runBlocking {
        insertSnapshot(
            ConversionHistoryEntity(
                createdAtEpochMillis = 1L,
                inputText = "Massa",
                resultText = "Ingredientes\n- 150 g farinha\nMisture",
                schemaVersion = "v1",
                hasApproximation = false,
                entryType = "saved_recipe",
            ),
        )
        val recipe = checkNotNull(repository.recent().single().recipe)
        assertThat(recipe.title).isEqualTo("Massa")
        assertThat(recipe.groups.single().items.single().convertedQuantity).isEqualTo(150.0)
        assertThat(recipe.preparation?.adaptedText).isEqualTo("Misture")
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `saves structured snapshot without recalculating later`() = runBlocking {
        insertSnapshot(
            ConversionHistoryEntity(
                createdAtEpochMillis = 10L,
                inputText = "4 colheres de acucar",
                resultText = "aprox. 50 g de acucar",
                schemaVersion = "recipe-ai-v1",
                hasApproximation = true,
                entryType = ConversionHistoryEntryType.QuickConversion.storedValue,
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
            insertSnapshot(
                ConversionHistoryEntity(
                    createdAtEpochMillis = index.toLong(),
                    inputText = "$index g",
                    resultText = "$index g",
                    schemaVersion = "recipe-ai-v1",
                    hasApproximation = false,
                    entryType = ConversionHistoryEntryType.QuickConversion.storedValue,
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
        insertSnapshot(
            ConversionHistoryEntity(
                createdAtEpochMillis = 1L,
                inputText = "1 ovo",
                resultText = "1 ovo",
                schemaVersion = "recipe-ai-v1",
                hasApproximation = false,
                entryType = ConversionHistoryEntryType.SavedRecipe.storedValue,
            ),
        )

        repository.clear()

        assertThat(repository.recent()).isEmpty()
    }

    @Test
    fun `deletes one entry without clearing the rest`() = runBlocking {
        val firstId = insertSnapshot(
            ConversionHistoryEntity(
                createdAtEpochMillis = 1L,
                inputText = "Bolo",
                resultText = "Bolo adaptado",
                schemaVersion = "recipe-ai-v1",
                hasApproximation = false,
                entryType = ConversionHistoryEntryType.SavedRecipe.storedValue,
            ),
        )
        insertSnapshot(
            ConversionHistoryEntity(
                createdAtEpochMillis = 2L,
                inputText = "Pao",
                resultText = "Pao adaptado",
                schemaVersion = "recipe-ai-v1",
                hasApproximation = false,
                entryType = ConversionHistoryEntryType.SavedRecipe.storedValue,
            ),
        )

        repository.delete(firstId)

        val entries = repository.recent()
        assertThat(entries).hasSize(1)
        assertThat(entries.single().inputText).isEqualTo("Pao")
    }
}
