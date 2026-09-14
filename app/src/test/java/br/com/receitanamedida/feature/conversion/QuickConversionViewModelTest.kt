package br.com.receitanamedida.feature.conversion

import br.com.receitanamedida.core.data.catalog.MvpCatalogJsonParser
import br.com.receitanamedida.core.domain.conversion.ConversionEngine
import br.com.receitanamedida.core.domain.model.ConversionStatus
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.testing.MainDispatcherRule
import com.google.common.truth.Truth.assertThat
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class QuickConversionViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val catalog = MvpCatalogJsonParser.parse(seedFile.readText())

    @Test
    fun `converts volume without ingredient`() {
        val viewModel = QuickConversionViewModel(ConversionEngine(catalog), catalog)

        viewModel.updateQuantity("500")

        assertThat(viewModel.state.value.resultText).isEqualTo("0.5 l")
        assertThat(viewModel.state.value.status).isEqualTo(ConversionStatus.Converted)
    }

    @Test
    fun `uses ingredient alias when needed`() {
        val viewModel = QuickConversionViewModel(ConversionEngine(catalog), catalog)

        viewModel.selectFromUnit(CulinaryUnit.Tablespoon)
        viewModel.selectToUnit(CulinaryUnit.Gram)
        viewModel.updateIngredient("acucar")
        viewModel.updateQuantity("1")

        assertThat(viewModel.state.value.resultText).isEqualTo("aprox. 12.6 g")
        assertThat(viewModel.state.value.status).isEqualTo(ConversionStatus.Approximate)
    }

    @Test
    fun `invalid quantity updates local error state`() {
        val viewModel = QuickConversionViewModel(ConversionEngine(catalog), catalog)

        viewModel.updateQuantity("abc")

        assertThat(viewModel.state.value.status).isEqualTo(ConversionStatus.Invalid)
        assertThat(viewModel.state.value.message).contains("quantidade")
    }

    private companion object {
        private val projectRoot = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
            .first { File(it, "settings.gradle.kts").exists() }
        private val seedFile = File(projectRoot, "app/src/main/assets/catalog/mvp_catalog.v1.json")
    }
}
