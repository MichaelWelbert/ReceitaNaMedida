package br.com.receitanamedida.core.domain.usecase

import br.com.receitanamedida.core.domain.conversion.ConversionEngine
import br.com.receitanamedida.core.domain.model.ConversionStatus
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.RecipeScale
import br.com.receitanamedida.core.domain.parser.IngredientListParser
import br.com.receitanamedida.core.data.catalog.MvpCatalogJsonParser
import com.google.common.truth.Truth.assertThat
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ConvertIngredientListUseCaseTest {
    private val catalog = MvpCatalogJsonParser.parse(seedFile.readText())
    private val useCase = ConvertIngredientListUseCase(
        parser = IngredientListParser(catalog),
        conversionEngine = ConversionEngine(catalog),
        measureProfile = catalog.defaultMeasureProfile,
    )

    @Test
    fun `converts user bread example to grams and milliliters`() {
        val result = useCase.convertToMixedGramsAndMilliliters(BREAD_INPUT)

        assertThat(result.displayText).isEqualTo(
            """
            1 kg de farinha de trigo aproximadamente
            360 ml de leite morno
            120 ml de agua morna
            120 ml de oleo
            aprox. 50 g de acucar
            18 g de sal
            2 ovos
            10 g de fermento biologico seco
            """.trimIndent(),
        )
    }

    @Test
    fun `applies factor before rounding bread example`() {
        val result = useCase.convertToMixedGramsAndMilliliters(BREAD_INPUT, factor = 2.0)

        assertThat(result.displayText).isEqualTo(
            """
            2 kg de farinha de trigo aproximadamente
            720 ml de leite morno
            240 ml de agua morna
            240 ml de oleo
            aprox. 101 g de acucar
            36 g de sal
            4 ovos
            20 g de fermento biologico seco
            """.trimIndent(),
        )
    }

    @Test
    fun `keeps preserved MVP ingredients usable in a partial list`() {
        val result = useCase.convertToMixedGramsAndMilliliters(
            """
            1 colher de sopa de polvilho doce
            1 xicara de amido de milho
            1 colher (sopa) de sal
            """.trimIndent(),
        )

        assertThat(result.items.map { it.displayText }).containsExactly(
            "1 colher de sopa de polvilho doce",
            "1 xicara de amido de milho",
            "18 g de sal",
        ).inOrder()
        assertThat(result.items[0].status).isEqualTo(ConversionStatus.Preserved)
        assertThat(result.items[1].status).isEqualTo(ConversionStatus.Preserved)
        assertThat(result.items[2].status).isEqualTo(ConversionStatus.Converted)
    }

    @Test
    fun `uses explicit gram equivalent without summing the practical measure`() {
        val result = useCase.convertToMixedGramsAndMilliliters("1 prato cheio (350 g) de queijo", factor = 2.0)

        assertThat(result.displayText).isEqualTo("700 g de queijo")
        assertThat(result.items.single().conversionResult?.amount).isEqualTo(700.0)
    }

    @Test
    fun `preserves package weight per package when scaling`() {
        val result = useCase.convertToMixedGramsAndMilliliters("2 pacotes de 50 g de queijo ralado", factor = 2.0)

        assertThat(result.displayText).isEqualTo("4 pacotes de 50 g de queijo ralado")
        assertThat(result.items.single().status).isEqualTo(ConversionStatus.Preserved)
    }

    @Test
    fun `sums volume parts for liquids`() {
        val result = useCase.convertToMixedGramsAndMilliliters("1 xicara + 2 colheres de sopa de leite", factor = 2.0)

        assertThat(result.displayText).isEqualTo("540 ml de leite")
        assertThat(result.items.single().conversionResult?.unit).isEqualTo(CulinaryUnit.Milliliter)
    }

    @Test
    fun `scales practical alternatives without choosing one`() {
        val result = useCase.convertToMixedGramsAndMilliliters("1 ou 2 ovos", factor = 2.0)

        assertThat(result.displayText).isEqualTo("2 ou 4 ovos")
        assertThat(result.items.single().status).isEqualTo(ConversionStatus.Preserved)
    }

    @Test
    fun `scales by yield factor`() {
        val result = useCase.convertToMixedGramsAndMilliliters(
            text = "100 g de farinha de trigo",
            scale = RecipeScale.yield(original = 4.0, desired = 8.0),
        )

        assertThat(result.displayText).isEqualTo("200 g de farinha de trigo")
        assertThat(result.items.single().conversionResult?.amount).isEqualTo(200.0)
    }

    @Test
    fun `recalculates from original when multiplier changes`() {
        val input = "100 g de farinha de trigo"

        val doubled = useCase.convertToMixedGramsAndMilliliters(input, scale = RecipeScale.multiplier(2.0))
        val tripled = useCase.convertToMixedGramsAndMilliliters(input, scale = RecipeScale.multiplier(3.0))

        assertThat(doubled.displayText).isEqualTo("200 g de farinha de trigo")
        assertThat(tripled.displayText).isEqualTo("300 g de farinha de trigo")
    }

    @Test
    fun `keeps fractional practical counts when reducing`() {
        val result = useCase.convertToMixedGramsAndMilliliters(
            """
            1 ovo
            3 ovos
            1 pacote de parmesao
            """.trimIndent(),
            scale = RecipeScale.multiplier(0.5),
        )

        assertThat(result.displayText).isEqualTo(
            """
            1/2 ovo
            1 1/2 ovos
            1/2 pacote de parmesao
            """.trimIndent(),
        )
    }

    @Test
    fun `scales explicit pinch without converting to grams`() {
        val result = useCase.convertToMixedGramsAndMilliliters("1 pitada de sal", scale = RecipeScale.multiplier(2.0))

        assertThat(result.displayText).isEqualTo("2 pitadas de sal")
        assertThat(result.items.single().status).isEqualTo(ConversionStatus.Preserved)
    }

    @Test
    fun `keeps qualitative item without quantity unchanged`() {
        val result = useCase.convertToMixedGramsAndMilliliters("sal a gosto", scale = RecipeScale.multiplier(2.0))

        assertThat(result.displayText).isEqualTo("sal a gosto")
        assertThat(result.items.single().reason).isEqualTo("unrecognized_line")
    }

    private companion object {
        private val projectRoot = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
            .first { File(it, "settings.gradle.kts").exists() }
        private val seedFile = File(projectRoot, "app/src/main/assets/catalog/mvp_catalog.v1.json")

        private val BREAD_INPUT = """
            1 kg de farinha de trigo aproximadamente
            1 e 1/2 xicara de leite morno
            1/2 xicara de agua morna
            1/2 xicara de oleo
            4 colheres (sopa) de acucar
            1 colher (sopa) de sal
            2 ovos
            10 g de fermento biologico seco
        """.trimIndent()
    }
}
