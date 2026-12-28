package br.com.receitanamedida.domain.usecase.recipe

import br.com.receitanamedida.domain.model.AdaptedIngredientItem
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.HistoryPolicy
import br.com.receitanamedida.domain.model.IngredientAlternative
import br.com.receitanamedida.domain.model.MeasurementProfileId
import br.com.receitanamedida.domain.model.QuickConversionInput
import br.com.receitanamedida.domain.model.QuickTargetOption
import br.com.receitanamedida.domain.model.RecipeAiConfidence
import br.com.receitanamedida.domain.model.RecipeAiFailureReason
import br.com.receitanamedida.domain.model.RecipeAiResult
import br.com.receitanamedida.domain.model.RecipeGroup
import br.com.receitanamedida.domain.model.RecipeScale
import br.com.receitanamedida.domain.repository.RecipeRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class RecipeRulesTest {
    private val example = QuickConversionInput(" 1 xícara ", " açúcar ", QuickTargetOption.Gram, "", "de")

    @Test
    fun acceptsEitherIngredientOrMeasure() {
        assertThat(example.description()).isEqualTo("1 xícara de açúcar")
        val quantityOnly = example.copy(ingredient = " ")
        val ingredientOnly = example.copy(quantity = "")
        assertThat(quantityOnly.validationError()).isNull()
        assertThat(ingredientOnly.validationError()).isNull()
        assertThat(quantityOnly.description()).isEqualTo("1 xícara")
        assertThat(ingredientOnly.description()).isEqualTo("açúcar")
    }

    @Test
    fun rejectsMissingInputAndMissingCustomTarget() {
        assertThat(example.copy(quantity = " ", ingredient = "").validationError())
            .isEqualTo(RecipeAiFailureReason.EmptyQuickInput)
        val other = example.copy(target = QuickTargetOption.Other, customUnit = "  ")
        assertThat(other.validationError()).isEqualTo(RecipeAiFailureReason.EmptyTargetUnit)
        assertThat(other.copy(customUnit = "pitada").validationError()).isNull()
    }

    @Test
    fun recipeLengthIsCheckedBeforeSendingToServer() = runTest {
        val requests = mutableListOf<String>()
        val repository = object : RecipeRepository {
            override suspend fun adapt(input: String, languageTag: String, profileId: MeasurementProfileId?): RecipeAiResult {
                requests.add(input)
                return RecipeAiResult.Failure()
            }
            override suspend fun convert(input: QuickConversionInput, languageTag: String) = error("unexpected method")
        }
        val adapt = AdaptRecipeUseCase(repository)
        val empty = adapt("  ", "pt-BR", null, 3) as RecipeAiResult.Failure
        val tooLong = adapt("ovos", "pt-BR", null, 3) as RecipeAiResult.Failure
        assertThat(empty.reason).isEqualTo(RecipeAiFailureReason.EmptyRecipeInput)
        assertThat(tooLong.reason).isEqualTo(RecipeAiFailureReason.InputTooLong(3))
        adapt("ovo", "pt-BR", null, 3)
        assertThat(requests).containsExactly("ovo")
    }

    @Test
    fun scaleUsesOriginalQuantitiesAndPreservesUnknownAmounts() {
        val item = AdaptedIngredientItem(
            id = "1",
            originalText = "1 ovo",
            name = "ovo",
            normalizedQuantity = 1.0,
            normalizedUnit = null,
            convertedQuantity = null,
            convertedUnit = null,
            approximate = false,
            optional = true,
            alternatives = listOf(IngredientAlternative("leite", 50.0, "ml", true)),
            confidence = RecipeAiConfidence.High,
        )
        val original = AdaptedRecipe(
            schemaVersion = "recipe-ai-v1",
            title = "Teste",
            target = "br",
            groups = listOf(RecipeGroup("Massa", listOf(item))),
            preparation = null,
            metadata = null,
        )
        val scale = ScaleRecipeUseCase()
        fun scaled(factor: Double) = scale(original, RecipeScale.multiplier(factor)).groups.single().items.single()
        assertThat(scaled(2.0).alternatives.single().convertedQuantity).isEqualTo(100.0)
        assertThat(scaled(1.5).alternatives.single().convertedQuantity).isEqualTo(75.0)
        assertThat(scaled(1.5).normalizedQuantity).isEqualTo(1.5)
        assertThat(scaled(1.5).convertedQuantity).isNull()
        assertThat(scaled(1.0)).isEqualTo(item)
    }

    @Test
    fun freeAndUnlimitedLibrariesHaveDifferentPolicies() {
        assertThat(HistoryPolicy.canSave(4, 5)).isTrue()
        assertThat(HistoryPolicy.canSave(5, 5)).isFalse()
        assertThat(HistoryPolicy.canSave(7, 5)).isFalse()
        assertThat(HistoryPolicy.canSave(7, null)).isTrue()
    }
}
