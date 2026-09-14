package br.com.receitanamedida.core.domain.conversion

import br.com.receitanamedida.core.domain.catalog.MvpIngredientCatalog
import br.com.receitanamedida.core.domain.model.ConversionStatus
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.FillKind
import br.com.receitanamedida.core.domain.model.IngredientLineInput
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ConversionEngineTest {
    private val engine = ConversionEngine(MvpIngredientCatalog)

    @Test
    fun `converts milliliters to liters without ingredient`() {
        val result = engine.convert(
            input = IngredientLineInput(
                quantity = 500.0,
                unit = CulinaryUnit.Milliliter,
                ingredientId = null,
                originalText = "500 ml",
            ),
            targetUnit = CulinaryUnit.Liter,
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Converted)
        assertThat(result.amount).isEqualTo(0.5)
        assertThat(result.unit).isEqualTo(CulinaryUnit.Liter)
    }

    @Test
    fun `converts cup to milliliters from selected profile without ingredient`() {
        val result = engine.convert(
            input = IngredientLineInput(
                quantity = 1.0,
                unit = CulinaryUnit.Cup,
                ingredientId = null,
                originalText = "1 xicara",
            ),
            targetUnit = CulinaryUnit.Milliliter,
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Converted)
        assertThat(result.amount).isEqualTo(240.0)
        assertThat(result.unit).isEqualTo(CulinaryUnit.Milliliter)
    }

    @Test
    fun `converts tablespoon to milliliters without asking for ingredient`() {
        val result = engine.convert(
            input = IngredientLineInput(
                quantity = 1.0,
                unit = CulinaryUnit.Tablespoon,
                ingredientId = null,
                originalText = "1 colher de sopa",
            ),
            targetUnit = CulinaryUnit.Milliliter,
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Converted)
        assertThat(result.amount).isEqualTo(15.0)
        assertThat(result.unit).isEqualTo(CulinaryUnit.Milliliter)
    }

    @Test
    fun `preserves cup to grams when ingredient is missing`() {
        val result = engine.convert(
            input = IngredientLineInput(
                quantity = 1.0,
                unit = CulinaryUnit.Cup,
                ingredientId = null,
                originalText = "1 xicara",
            ),
            targetUnit = CulinaryUnit.Gram,
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Preserved)
        assertThat(result.reason).isEqualTo("ingredient_required_for_mass_conversion")
    }

    @Test
    fun `converts Fahrenheit to Celsius preserving internal precision`() {
        val result = engine.convert(
            input = IngredientLineInput(
                quantity = 350.0,
                unit = CulinaryUnit.Fahrenheit,
                ingredientId = null,
                originalText = "350 F",
            ),
            targetUnit = CulinaryUnit.Celsius,
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Converted)
        assertThat(result.amount).isWithin(0.0001).of(176.6667)
        assertThat(CulinaryAmountFormatter.roundedAmount(result.amount!!, result.unit!!)).isEqualTo("177")
    }

    @Test
    fun `rejects invalid non-temperature quantities`() {
        val result = engine.convert(
            input = IngredientLineInput(
                quantity = 0.0,
                unit = CulinaryUnit.Gram,
                ingredientId = null,
                originalText = "0 g",
            ),
            targetUnit = CulinaryUnit.Kilogram,
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Invalid)
        assertThat(result.reason).isEqualTo("invalid_quantity")
        assertThat(result.amount).isNull()
    }

    @Test
    fun `does not round tiny positive amount to zero for display`() {
        assertThat(CulinaryAmountFormatter.roundedAmount(0.04, CulinaryUnit.Gram)).isEqualTo("0.04")
    }

    @Test
    fun `converts sugar tablespoon using approved derived equivalence`() {
        val result = engine.convertToMixedGramsAndMilliliters(
            IngredientLineInput(
                quantity = 4.0,
                unit = CulinaryUnit.Tablespoon,
                ingredientId = "white_sugar",
                originalText = "4 colheres (sopa) de acucar",
            ),
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Approximate)
        assertThat(result.amount).isWithin(0.0001).of(50.4)
        assertThat(result.unit).isEqualTo(CulinaryUnit.Gram)
        assertThat(result.reason).isEqualTo("approved_derived_equivalence")

        val scaled = engine.scale(result, 2.0)
        assertThat(scaled.amount).isWithin(0.0001).of(100.8)
    }

    @Test
    fun `converts table salt tablespoon using direct equivalence`() {
        val result = engine.convertToMixedGramsAndMilliliters(
            IngredientLineInput(
                quantity = 1.0,
                unit = CulinaryUnit.Tablespoon,
                ingredientId = "table_salt",
                originalText = "1 colher (sopa) de sal",
            ),
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Converted)
        assertThat(result.amount).isEqualTo(18.0)
        assertThat(result.sourceRef).isEqualTo("usda_sr_92595")
    }

    @Test
    fun `converts Brazilian wheat flour cup using approved label approximation`() {
        val result = engine.convertToMixedGramsAndMilliliters(
            IngredientLineInput(
                quantity = 0.5,
                unit = CulinaryUnit.Cup,
                ingredientId = "wheat_flour",
                originalText = "1/2 xicara de farinha de trigo",
            ),
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Approximate)
        assertThat(result.amount).isEqualTo(50.0)
        assertThat(result.reason).isEqualTo("approved_label_approximation")
    }

    @Test
    fun `preserves cassava starch tablespoon in MVP`() {
        val result = engine.convertToMixedGramsAndMilliliters(
            IngredientLineInput(
                quantity = 1.0,
                unit = CulinaryUnit.Tablespoon,
                ingredientId = "sweet_cassava_starch",
                originalText = "1 colher de sopa de polvilho doce",
            ),
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Preserved)
        assertThat(result.amount).isEqualTo(1.0)
        assertThat(result.unit).isEqualTo(CulinaryUnit.Tablespoon)
        assertThat(result.reason).isEqualTo("mvp_preserve_volume_to_mass")
    }

    @Test
    fun `does not use not reported label for explicit level fill`() {
        val result = engine.convertToMixedGramsAndMilliliters(
            IngredientLineInput(
                quantity = 0.5,
                unit = CulinaryUnit.Cup,
                ingredientId = "wheat_flour",
                originalText = "1/2 xicara rasa de farinha de trigo",
                fill = FillKind.Level,
            ),
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Preserved)
        assertThat(result.reason).isEqualTo("fill_specific_reference_required")
    }

    @Test
    fun `converts all purpose flour only when identity is explicit`() {
        val result = engine.convertToMixedGramsAndMilliliters(
            IngredientLineInput(
                quantity = 1.0,
                unit = CulinaryUnit.Cup,
                ingredientId = "all_purpose_flour",
                originalText = "1 cup all-purpose flour",
            ),
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Converted)
        assertThat(result.amount).isEqualTo(125.0)
    }

    @Test
    fun `preserves cornstarch cup because MVP defers conflicting references`() {
        val result = engine.convertToMixedGramsAndMilliliters(
            IngredientLineInput(
                quantity = 1.0,
                unit = CulinaryUnit.Cup,
                ingredientId = "cornstarch",
                originalText = "1 xicara de amido de milho",
            ),
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Preserved)
        assertThat(result.reason).isEqualTo("mvp_preserve_volume_to_mass")
    }

    @Test
    fun `converts honey cup using direct equivalence`() {
        val result = engine.convertToMixedGramsAndMilliliters(
            IngredientLineInput(
                quantity = 1.0,
                unit = CulinaryUnit.Cup,
                ingredientId = "honey",
                originalText = "1 cup honey",
            ),
        )

        assertThat(result.status).isEqualTo(ConversionStatus.Converted)
        assertThat(result.amount).isEqualTo(339.0)
    }
}
