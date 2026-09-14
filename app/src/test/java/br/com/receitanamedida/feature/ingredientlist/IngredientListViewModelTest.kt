package br.com.receitanamedida.feature.ingredientlist

import br.com.receitanamedida.core.data.catalog.MvpCatalogJsonParser
import br.com.receitanamedida.core.domain.conversion.ConversionEngine
import br.com.receitanamedida.core.domain.model.ConversionMode
import br.com.receitanamedida.core.domain.model.DraftState
import br.com.receitanamedida.core.domain.model.IngredientLineCorrection
import br.com.receitanamedida.core.domain.parser.IngredientListParser
import br.com.receitanamedida.core.domain.repository.DraftRepository
import br.com.receitanamedida.core.domain.usecase.ConvertIngredientListUseCase
import br.com.receitanamedida.core.testing.MainDispatcherRule
import com.google.common.truth.Truth.assertThat
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IngredientListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val catalog = MvpCatalogJsonParser.parse(seedFile.readText())
    private val useCase = ConvertIngredientListUseCase(
        parser = IngredientListParser(catalog),
        conversionEngine = ConversionEngine(catalog),
        measureProfile = catalog.defaultMeasureProfile,
    )

    @Test
    fun `converts list and exposes pending count`() {
        val viewModel = IngredientListViewModel(useCase, FakeDraftRepository())

        viewModel.updateInputText(
            """
            1 xicara de farinha
            1 colher (sopa) de sal
            """.trimIndent(),
        )
        viewModel.convert()

        assertThat(viewModel.state.value.pendingCount).isEqualTo(1)
        assertThat(viewModel.state.value.resultText).contains("18 g de sal")
    }

    @Test
    fun `applies correction and recalculates item`() {
        val viewModel = IngredientListViewModel(useCase, FakeDraftRepository())

        viewModel.updateInputText("1 xicara de farinha")
        viewModel.applyCorrection(
            lineIndex = 0,
            correction = IngredientLineCorrection(
                ingredientId = "wheat_flour",
                ingredientName = "farinha de trigo",
            ),
        )

        assertThat(viewModel.state.value.pendingCount).isEqualTo(0)
        assertThat(viewModel.state.value.resultText).isEqualTo("aprox. 100 g de farinha de trigo")
    }

    @Test
    fun `restores draft on init`() {
        val draftRepository = FakeDraftRepository(
            DraftState(
                inputText = "1 colher (sopa) de sal",
                targetMode = ConversionMode.IngredientList,
                scaleFactor = 2.0,
            ),
        )

        val viewModel = IngredientListViewModel(useCase, draftRepository)

        assertThat(viewModel.state.value.inputText).isEqualTo("1 colher (sopa) de sal")
        assertThat(viewModel.state.value.resultText).isEqualTo("36 g de sal")
    }

    private class FakeDraftRepository(
        initialDraft: DraftState = DraftState(),
    ) : DraftRepository {
        private val state = MutableStateFlow(initialDraft)

        override val draft: Flow<DraftState> = state

        override suspend fun save(draft: DraftState) {
            state.value = draft
        }

        override suspend fun clear() {
            state.value = DraftState()
        }
    }

    private companion object {
        private val projectRoot = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
            .first { File(it, "settings.gradle.kts").exists() }
        private val seedFile = File(projectRoot, "app/src/main/assets/catalog/mvp_catalog.v1.json")
    }
}
