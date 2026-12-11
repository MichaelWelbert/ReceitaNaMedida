package br.com.receitanamedida.feature.recipeai

import br.com.receitanamedida.core.ai.client.NetworkMonitor
import br.com.receitanamedida.core.ai.client.RecipeAiClient
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import br.com.receitanamedida.core.domain.model.NewConversionHistoryEntry
import br.com.receitanamedida.core.domain.model.ConversionHistoryEntryType
import br.com.receitanamedida.core.domain.model.UserPreferences
import br.com.receitanamedida.core.domain.repository.ConversionHistoryRepository
import br.com.receitanamedida.core.domain.TestMeasurementProfileRepository
import br.com.receitanamedida.core.domain.usecase.AdaptRecipeUseCase
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeAiViewModelFailureTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `receita falha quando o cliente devolve Failure`() = runTest {
        val viewModel = viewModel(client = FakeRecipeAiClient.failing())
        val event = async(start = CoroutineStart.UNDISPATCHED) { viewModel.events.first() }

        viewModel.updateRecipeInput("2 xicaras de farinha")
        viewModel.adaptRecipeInput()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(event.await()).isEqualTo(RecipeAiUiEvent.Error(RecipeAiError.RequestFailed))
        assertThat(viewModel.events.replayCache).isEmpty()
        assertThat(state.isLoading).isFalse()
    }

    @Test
    fun `receita falha quando o cliente lanca excecao`() = runTest {
        val viewModel = viewModel(client = FakeRecipeAiClient.throwing())
        val event = async(start = CoroutineStart.UNDISPATCHED) { viewModel.events.first() }

        viewModel.updateRecipeInput("2 xicaras de farinha")
        viewModel.adaptRecipeInput()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(event.await()).isEqualTo(RecipeAiUiEvent.Error(RecipeAiError.RequestFailed))
        assertThat(viewModel.events.replayCache).isEmpty()
        assertThat(state.isLoading).isFalse()
        assertThat(state.isWaitingLong).isFalse()
    }

    @Test
    fun `receita falha sem conexao`() = runTest {
        val viewModel = viewModel(
            client = FakeRecipeAiClient.succeeding(),
            networkMonitor = NetworkMonitor { false },
        )
        val event = async(start = CoroutineStart.UNDISPATCHED) { viewModel.events.first() }

        viewModel.updateRecipeInput("2 xicaras de farinha")
        viewModel.adaptRecipeInput()
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(event.await()).isEqualTo(RecipeAiUiEvent.Error(RecipeAiError.NoConnection))
        assertThat(viewModel.events.replayCache).isEmpty()
        assertThat(state.isLoading).isFalse()
    }

    @Test
    fun `item avulso falha quando o cliente devolve Failure`() = runTest {
        val viewModel = viewModel(client = FakeRecipeAiClient.failing())
        val event = async(start = CoroutineStart.UNDISPATCHED) { viewModel.events.first() }

        viewModel.adaptQuickInput("de")
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(event.await()).isEqualTo(RecipeAiUiEvent.Error(RecipeAiError.RequestFailed))
        assertThat(viewModel.events.replayCache).isEmpty()
        assertThat(state.isLoading).isFalse()
    }

    @Test
    fun `item avulso falha quando o cliente lanca excecao`() = runTest {
        val viewModel = viewModel(client = FakeRecipeAiClient.throwing())
        val event = async(start = CoroutineStart.UNDISPATCHED) { viewModel.events.first() }

        viewModel.adaptQuickInput("de")
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(event.await()).isEqualTo(RecipeAiUiEvent.Error(RecipeAiError.RequestFailed))
        assertThat(viewModel.events.replayCache).isEmpty()
        assertThat(state.isLoading).isFalse()
        assertThat(state.isWaitingLong).isFalse()
    }

    @Test
    fun `item avulso falha sem conexao`() = runTest {
        val viewModel = viewModel(
            client = FakeRecipeAiClient.succeeding(),
            networkMonitor = NetworkMonitor { false },
        )
        val event = async(start = CoroutineStart.UNDISPATCHED) { viewModel.events.first() }

        viewModel.adaptQuickInput("de")
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(event.await()).isEqualTo(RecipeAiUiEvent.Error(RecipeAiError.NoConnection))
        assertThat(viewModel.events.replayCache).isEmpty()
        assertThat(state.isLoading).isFalse()
    }

    @Test
    fun `item avulso mantem a receita adaptada quando salvar o historico lanca excecao`() = runTest {
        val viewModel = viewModel(
            client = FakeRecipeAiClient.succeeding(),
            historyRepository = FakeConversionHistoryRepository.throwingOnSave(),
        )
        val event = async(start = CoroutineStart.UNDISPATCHED) { viewModel.events.first() }

        viewModel.adaptQuickInput("de")
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(event.await()).isEqualTo(RecipeAiUiEvent.QuickConversionCompleted)
        assertThat(viewModel.events.replayCache).isEmpty()
        assertThat(state.adaptedRecipe).isNotNull()
        assertThat(state.isLoading).isFalse()
    }

    private fun viewModel(
        client: RecipeAiClient,
        networkMonitor: NetworkMonitor = NetworkMonitor { true },
        historyRepository: ConversionHistoryRepository = FakeConversionHistoryRepository(),
    ): RecipeAiViewModel =
        RecipeAiViewModel(
            adaptRecipe = AdaptRecipeUseCase(client),
            preferencesRepository = FakePreferencesRepository(),
            historyRepository = historyRepository,
            networkMonitor = networkMonitor,
            measurementProfiles = TestMeasurementProfileRepository(),
        )
}

private class FakeRecipeAiClient(
    private val result: (() -> RecipeAiResult)? = null,
    private val error: Throwable? = null,
) : RecipeAiClient {
    override suspend fun adaptRecipe(request: RecipeAiRequest): RecipeAiResult {
        error?.let { throw it }
        return result!!.invoke()
    }

    companion object {
        fun succeeding() = FakeRecipeAiClient(result = { RecipeAiResult.Success(validRecipe()) })

        fun failing() = FakeRecipeAiClient(
            result = { RecipeAiResult.Failure(message = "falhou") },
        )

        fun throwing() = FakeRecipeAiClient(error = IllegalStateException("indisponivel"))
    }
}

private fun validRecipe(): br.com.receitanamedida.core.ai.model.AdaptedRecipe =
    br.com.receitanamedida.core.ai.model.AdaptedRecipe(
        schemaVersion = "recipe-ai-v1",
        title = "Receita",
        target = "br_metric",
        groups = emptyList(),
        preparation = null,
        metadata = null,
    )

private class FakePreferencesRepository : br.com.receitanamedida.core.domain.repository.PreferencesRepository {
    override val preferences = MutableStateFlow(UserPreferences())

    override suspend fun save(preferences: UserPreferences) {
        this.preferences.value = preferences
    }
}

private class FakeConversionHistoryRepository(
    private val throwOnSave: Boolean = false,
) : ConversionHistoryRepository {
    override fun observeRecent(limit: Int) = MutableStateFlow(emptyList<br.com.receitanamedida.core.domain.model.ConversionHistoryEntry>())

    override suspend fun recent(limit: Int) = emptyList<br.com.receitanamedida.core.domain.model.ConversionHistoryEntry>()

    override suspend fun count(entryType: ConversionHistoryEntryType): Int = 0

    override suspend fun save(entry: NewConversionHistoryEntry): Long {
        if (throwOnSave) throw IllegalStateException("falha ao salvar historico")
        return 1L
    }

    override suspend fun delete(id: Long) = Unit

    override suspend fun clear() = Unit

    companion object {
        fun throwingOnSave() = FakeConversionHistoryRepository(throwOnSave = true)
    }
}
