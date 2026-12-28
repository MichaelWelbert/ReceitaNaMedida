package br.com.receitanamedida.presentation.ui.recipeadaptation

import br.com.receitanamedida.data.api.recipe.RecipeAiClient
import br.com.receitanamedida.data.api.recipe.RecipeAiRequest
import br.com.receitanamedida.data.network.NetworkMonitor
import br.com.receitanamedida.data.repository.RecipeRepositoryImpl
import br.com.receitanamedida.data.repository.UsageStore
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.ConversionHistoryEntry
import br.com.receitanamedida.domain.model.EntitlementState
import br.com.receitanamedida.domain.model.HistorySnapshot
import br.com.receitanamedida.domain.model.RecipeAiResult
import br.com.receitanamedida.domain.model.SubscriptionPlan
import br.com.receitanamedida.domain.repository.ConversionHistoryRepository
import br.com.receitanamedida.domain.repository.EntitlementRepository
import br.com.receitanamedida.domain.usecase.recipe.AdaptRecipeUseCase
import br.com.receitanamedida.domain.usecase.recipe.ConvertIngredientUseCase
import br.com.receitanamedida.domain.usecase.recipe.SaveRecipeUseCase
import br.com.receitanamedida.domain.usecase.recipe.ScaleRecipeUseCase
import br.com.receitanamedida.presentation.ui.quickconversion.QuickConversionViewModel
import br.com.receitanamedida.presentation.ui.shared.RecipeAiError
import br.com.receitanamedida.presentation.ui.shared.RecipeAiUiEvent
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
class RecipeFlowFailureTest {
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
        val viewModel = quickViewModel(client = FakeRecipeAiClient.failing())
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
        val viewModel = quickViewModel(client = FakeRecipeAiClient.throwing())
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
        val viewModel = quickViewModel(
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
        val viewModel = quickViewModel(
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

    @Test
    fun `salvar respeita o limite sem marcar a receita como salva`() = runTest {
        val viewModel = viewModel(FakeRecipeAiClient.succeeding(), limit = 1)
        viewModel.updateRecipeInput("Pão")
        viewModel.adaptRecipeInput()
        dispatcher.scheduler.advanceUntilIdle()
        val event = async(start = CoroutineStart.UNDISPATCHED) { viewModel.events.first() }
        viewModel.saveCurrentAdaptedRecipe("")
        dispatcher.scheduler.advanceUntilIdle()
        assertThat(event.await()).isEqualTo(RecipeAiUiEvent.Error(RecipeAiError.SavedRecipesLimitReached(1)))
        assertThat(viewModel.state.value.currentRecipeSaved).isFalse()
    }

    @Test
    fun `falha local no salvamento explicito permite nova tentativa`() = runTest {
        val history = FakeConversionHistoryRepository()
        val viewModel = viewModel(FakeRecipeAiClient.succeeding(), history = history)
        viewModel.updateRecipeInput("Pão")
        viewModel.adaptRecipeInput()
        dispatcher.scheduler.advanceUntilIdle()
        history.throwOnSave = true
        viewModel.saveCurrentAdaptedRecipe("  Título novo  ")
        dispatcher.scheduler.advanceUntilIdle()
        assertThat(viewModel.state.value.currentRecipeSaved).isFalse()
        history.throwOnSave = false
        viewModel.saveCurrentAdaptedRecipe("  Título novo  ")
        dispatcher.scheduler.advanceUntilIdle()
        assertThat(viewModel.state.value.currentRecipeSaved).isTrue()
        assertThat(history.lastSaved?.recipe?.title).isEqualTo("Título novo")
    }

    private fun quickViewModel(
        client: RecipeAiClient,
        networkMonitor: NetworkMonitor = NetworkMonitor { true },
        historyRepository: ConversionHistoryRepository = FakeConversionHistoryRepository(),
    ) = QuickConversionViewModel(
        ConvertIngredientUseCase(RecipeRepositoryImpl(client, networkMonitor, UsageStore()), historyRepository),
    )

    private fun viewModel(
        client: RecipeAiClient,
        networkMonitor: NetworkMonitor = NetworkMonitor { true },
        limit: Int? = null,
        history: FakeConversionHistoryRepository = FakeConversionHistoryRepository(),
    ) = AdaptRecipeViewModel(
        AdaptRecipeUseCase(RecipeRepositoryImpl(client, networkMonitor, UsageStore())),
        ScaleRecipeUseCase(),
        SaveRecipeUseCase(history, FakeEntitlementRepository(limit)),
    )
}

internal class FakeEntitlementRepository(private val limit: Int? = null) : EntitlementRepository {
    override val state = MutableStateFlow(EntitlementState(savedRecipesLimit = limit, loaded = true))
    override suspend fun refresh() = state.value
    override suspend fun claimRewardedCredit(rewardEventId: String) = state.value
    override suspend fun setDebugPlan(plan: SubscriptionPlan) = state.value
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
            result = { RecipeAiResult.Failure() },
        )

        fun throwing() = FakeRecipeAiClient(error = IllegalStateException("indisponivel"))
    }
}

private fun validRecipe(): br.com.receitanamedida.domain.model.AdaptedRecipe =
    br.com.receitanamedida.domain.model.AdaptedRecipe(
        schemaVersion = "recipe-ai-v1",
        title = "Receita",
        target = "br_metric",
        groups = emptyList(),
        preparation = null,
        metadata = null,
    )

private class FakeConversionHistoryRepository(
    var throwOnSave: Boolean = false,
) : ConversionHistoryRepository {
    override fun observeRecent(limit: Int) = MutableStateFlow(emptyList<br.com.receitanamedida.domain.model.ConversionHistoryEntry>())

    override suspend fun recent(limit: Int) = emptyList<br.com.receitanamedida.domain.model.ConversionHistoryEntry>()

    override suspend fun recordConversion(snapshot: HistorySnapshot) {
        if (throwOnSave) throw IllegalStateException("falha ao salvar historico")
    }

    var lastSaved: HistorySnapshot? = null

    override suspend fun saveRecipe(snapshot: HistorySnapshot, limit: Int?): Boolean {
        if (throwOnSave) error("sem espaço")
        if (limit == 1) return false
        lastSaved = snapshot
        return true
    }

    override suspend fun delete(id: Long) = Unit

    override suspend fun clear() = Unit

    companion object {
        fun throwingOnSave() = FakeConversionHistoryRepository(throwOnSave = true)
    }
}
