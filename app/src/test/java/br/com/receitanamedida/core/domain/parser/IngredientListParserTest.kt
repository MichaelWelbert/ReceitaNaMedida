package br.com.receitanamedida.core.domain.parser

import br.com.receitanamedida.core.domain.catalog.MvpIngredientCatalog
import br.com.receitanamedida.core.domain.model.DerivedEquivalence
import br.com.receitanamedida.core.domain.model.DirectEquivalence
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.FillKind
import br.com.receitanamedida.core.domain.model.Ingredient
import br.com.receitanamedida.core.domain.model.LabelApproximation
import br.com.receitanamedida.core.domain.model.MeasureProfile
import br.com.receitanamedida.core.domain.repository.IngredientRepository
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class IngredientListParserTest {
    private val parser = IngredientListParser(FixtureIngredientRepository)

    @Test
    fun `parses grams and resolves ingredient alias`() {
        val line = parser.parseLine("500 g de polvilho doce")

        assertThat(line.status).isEqualTo(ParsedLineStatus.Parsed)
        assertThat(line.quantity).isEqualTo(500.0)
        assertThat(line.unit).isEqualTo(CulinaryUnit.Gram)
        assertThat(line.ingredientName).isEqualTo("polvilho doce")
        assertThat(line.ingredientId).isEqualTo("sweet_cassava_starch")
    }

    @Test
    fun `removes list marker from parsed ingredient name`() {
        val line = parser.parseLine("- 1 pacote de queijo ralado parmesao")

        assertThat(line.quantity).isEqualTo(1.0)
        assertThat(line.unit).isEqualTo(CulinaryUnit.Package)
        assertThat(line.ingredientName).isEqualTo("queijo ralado parmesao")
    }

    @Test
    fun `parses alternative without choosing a value`() {
        val line = parser.parseLine("1 ou 2 ovos")

        assertThat(line.relation).isEqualTo(QuantityRelation.Alternative)
        assertThat(line.quantity).isEqualTo(1.0)
        assertThat(line.quantityUpper).isEqualTo(2.0)
        assertThat(line.unit).isEqualTo(CulinaryUnit.Unit)
        assertThat(line.ingredientName).isNull()
    }

    @Test
    fun `parses fractions and cup aliases`() {
        val line = parser.parseLine("1/2 copo de oleo")

        assertThat(line.quantity).isEqualTo(0.5)
        assertThat(line.unit).isEqualTo(CulinaryUnit.Cup)
        assertThat(line.unitText).isEqualTo("copo")
        assertThat(line.ingredientName).isEqualTo("oleo")
    }

    @Test
    fun `parses mixed number with portuguese connector`() {
        val line = parser.parseLine("1 e 1/2 xicara de leite morno")

        assertThat(line.quantity).isEqualTo(1.5)
        assertThat(line.unit).isEqualTo(CulinaryUnit.Cup)
        assertThat(line.ingredientName).isEqualTo("leite morno")
    }

    @Test
    fun `parses tablespoon fill qualifier separately`() {
        val line = parser.parseLine("1 colher (sopa) rasa de sal")

        assertThat(line.quantity).isEqualTo(1.0)
        assertThat(line.unit).isEqualTo(CulinaryUnit.Tablespoon)
        assertThat(line.fill).isEqualTo(FillKind.Level)
        assertThat(line.ingredientName).isEqualTo("sal")
        assertThat(line.ingredientId).isEqualTo("table_salt")
    }

    @Test
    fun `parses explicit gram equivalent for same quantity`() {
        val line = parser.parseLine("1 prato cheio (350 g) de queijo")

        assertThat(line.quantity).isEqualTo(1.0)
        assertThat(line.unit).isEqualTo(CulinaryUnit.Unit)
        assertThat(line.fill).isEqualTo(FillKind.Full)
        assertThat(line.explicitGramEquivalent).isEqualTo(350.0)
        assertThat(line.ingredientName).isEqualTo("queijo")
    }

    @Test
    fun `parses package gram equivalent without treating it as total weight`() {
        val line = parser.parseLine("2 pacotes de 50 g de queijo ralado")

        assertThat(line.quantity).isEqualTo(2.0)
        assertThat(line.unit).isEqualTo(CulinaryUnit.Package)
        assertThat(line.packageGramEquivalent).isEqualTo(50.0)
        assertThat(line.explicitGramEquivalent).isNull()
        assertThat(line.ingredientName).isEqualTo("queijo ralado")
    }

    @Test
    fun `keeps unrecognized line for review`() {
        val line = parser.parseLine("misture ate ficar liso")

        assertThat(line.status).isEqualTo(ParsedLineStatus.Unrecognized)
        assertThat(line.originalText).isEqualTo("misture ate ficar liso")
    }

    @Test
    fun `does not parse short unit alias inside ingredient word`() {
        val line = parser.parseLine("1 limao")

        assertThat(line.status).isEqualTo(ParsedLineStatus.Unrecognized)
    }

    @Test
    fun `keeps repeated ingredients as separate lines`() {
        val lines = parser.parse(
            """
            1 colher (sopa) de sal
            1 colher (cha) de sal
            """.trimIndent(),
        )

        assertThat(lines).hasSize(2)
        assertThat(lines[0].unit).isEqualTo(CulinaryUnit.Tablespoon)
        assertThat(lines[1].unit).isEqualTo(CulinaryUnit.Teaspoon)
    }

    @Test
    fun `parses range without averaging`() {
        val line = parser.parseLine("2 a 3 xicaras de farinha")

        assertThat(line.relation).isEqualTo(QuantityRelation.Range)
        assertThat(line.quantity).isEqualTo(2.0)
        assertThat(line.quantityUpper).isEqualTo(3.0)
        assertThat(line.unit).isEqualTo(CulinaryUnit.Cup)
        assertThat(line.ingredientName).isEqualTo("farinha")
    }

    @Test
    fun `parses sum as separate parts`() {
        val line = parser.parseLine("1 xicara + 2 colheres de sopa de leite")

        assertThat(line.relation).isEqualTo(QuantityRelation.Sum)
        assertThat(line.parts).containsExactly(
            ParsedQuantityPart(1.0, CulinaryUnit.Cup, "xicara"),
            ParsedQuantityPart(2.0, CulinaryUnit.Tablespoon, "colheres de sopa"),
        ).inOrder()
        assertThat(line.ingredientName).isEqualTo("leite")
    }

    @Test
    fun `parses explicit pinch as practical unit`() {
        val line = parser.parseLine("1 pitada de sal")

        assertThat(line.quantity).isEqualTo(1.0)
        assertThat(line.unit).isEqualTo(CulinaryUnit.Pinch)
        assertThat(line.ingredientName).isEqualTo("sal")
    }

    @Test
    fun `invalid fraction remains available for review`() {
        val line = parser.parseLine("1/0 xicara de agua")

        assertThat(line.status).isEqualTo(ParsedLineStatus.Unrecognized)
        assertThat(line.originalText).isEqualTo("1/0 xicara de agua")
    }
}

private object FixtureIngredientRepository : IngredientRepository {
    override val defaultMeasureProfile: MeasureProfile
        get() = MvpIngredientCatalog.defaultMeasureProfile

    override fun ingredient(id: String): Ingredient? = MvpIngredientCatalog.ingredient(id)

    override fun directEquivalence(
        ingredientId: String,
        unit: CulinaryUnit,
    ): DirectEquivalence? = MvpIngredientCatalog.directEquivalence(ingredientId, unit)

    override fun derivedEquivalence(
        ingredientId: String,
        unit: CulinaryUnit,
    ): DerivedEquivalence? = MvpIngredientCatalog.derivedEquivalence(ingredientId, unit)

    override fun labelApproximation(
        ingredientId: String,
        unit: CulinaryUnit,
    ): LabelApproximation? = MvpIngredientCatalog.labelApproximation(ingredientId, unit)

    override fun shouldPreserveVolumeToMass(ingredientId: String): Boolean =
        MvpIngredientCatalog.shouldPreserveVolumeToMass(ingredientId)

    override fun findByAlias(
        text: String,
        language: String?,
    ): Ingredient? = when (SeedAliasNormalizer.normalize(text)) {
        "polvilho doce" -> MvpIngredientCatalog.ingredient("sweet_cassava_starch")
        "sal" -> MvpIngredientCatalog.ingredient("table_salt")
        else -> null
    }
}

private object SeedAliasNormalizer {
    fun normalize(text: String): String =
        text.lowercase()
            .replace("ç", "c")
            .trim()
}
