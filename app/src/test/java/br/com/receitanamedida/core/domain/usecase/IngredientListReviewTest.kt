package br.com.receitanamedida.core.domain.usecase

import br.com.receitanamedida.core.data.catalog.MvpCatalogJsonParser
import br.com.receitanamedida.core.domain.conversion.ConversionEngine
import br.com.receitanamedida.core.domain.model.ConversionStatus
import br.com.receitanamedida.core.domain.model.IngredientLineCorrection
import br.com.receitanamedida.core.domain.parser.IngredientListParser
import com.google.common.truth.Truth.assertThat
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IngredientListReviewTest {
    private val catalog = MvpCatalogJsonParser.parse(seedFile.readText())
    private val useCase = ConvertIngredientListUseCase(
        parser = IngredientListParser(catalog),
        conversionEngine = ConversionEngine(catalog),
        measureProfile = catalog.defaultMeasureProfile,
    )

    @Test
    fun `does not ask review for explicit unit already resolved`() {
        val result = useCase.convertToMixedGramsAndMilliliters("1 colher (sopa) de acucar")
            .items
            .single()

        assertThat(result.status).isEqualTo(ConversionStatus.Approximate)
        assertThat(result.review).isNull()
    }

    @Test
    fun `asks only for ingredient when volume to mass needs identity`() {
        val result = useCase.convertToMixedGramsAndMilliliters("1 xicara de farinha")
            .items
            .single()

        assertThat(result.status).isEqualTo(ConversionStatus.NeedsReview)
        assertThat(result.reason).isEqualTo("ingredient_required_for_mass_conversion")
        assertThat(result.review?.canEditIngredient).isTrue()
        assertThat(result.review?.canEditQuantity).isFalse()
        assertThat(result.review?.canEditUnit).isFalse()
    }

    @Test
    fun `applies item correction and preserves original line`() {
        val result = useCase.convertToMixedGramsAndMilliliters(
            text = "1 xicara de farinha",
            corrections = mapOf(
                0 to IngredientLineCorrection(
                    ingredientId = "wheat_flour",
                    ingredientName = "farinha de trigo",
                ),
            ),
        ).items.single()

        assertThat(result.status).isEqualTo(ConversionStatus.Approximate)
        assertThat(result.displayText).isEqualTo("aprox. 100 g de farinha de trigo")
        assertThat(result.originalText).isEqualTo("1 xicara de farinha")
        assertThat(result.review).isNull()
    }

    @Test
    fun `full spoon without compatible reference needs contextual review`() {
        val result = useCase.convertToMixedGramsAndMilliliters("1 colher (sopa) cheia de acucar")
            .items
            .single()

        assertThat(result.status).isEqualTo(ConversionStatus.NeedsReview)
        assertThat(result.reason).isEqualTo("fill_specific_reference_required")
        assertThat(result.review?.canEditIngredient).isTrue()
    }

    @Test
    fun `cassava starch remains preserved without asking fill details`() {
        val result = useCase.convertToMixedGramsAndMilliliters("1 colher (sopa) cheia de polvilho doce")
            .items
            .single()

        assertThat(result.status).isEqualTo(ConversionStatus.Preserved)
        assertThat(result.reason).isEqualTo("mvp_preserve_volume_to_mass")
        assertThat(result.review).isNull()
    }

    @Test
    fun `packages and eggs are preserved without review`() {
        val result = useCase.convertToMixedGramsAndMilliliters(
            """
            2 ovos
            1 pacote de parmesao
            """.trimIndent(),
        )

        assertThat(result.items.map { it.status }).containsExactly(
            ConversionStatus.Preserved,
            ConversionStatus.Preserved,
        ).inOrder()
        assertThat(result.items.map { it.review }).containsExactly(null, null).inOrder()
    }

    @Test
    fun `qualitative item remains preserved without invented quantity`() {
        val result = useCase.convertToMixedGramsAndMilliliters("sal a gosto")
            .items
            .single()

        assertThat(result.status).isEqualTo(ConversionStatus.Preserved)
        assertThat(result.reason).isEqualTo("qualitative_item")
        assertThat(result.displayText).isEqualTo("sal a gosto")
        assertThat(result.review).isNull()
    }

    private companion object {
        private val projectRoot = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
            .first { File(it, "settings.gradle.kts").exists() }
        private val seedFile = File(projectRoot, "app/src/main/assets/catalog/mvp_catalog.v1.json")
    }
}
