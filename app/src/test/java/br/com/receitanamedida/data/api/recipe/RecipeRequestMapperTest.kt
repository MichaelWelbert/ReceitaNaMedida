package br.com.receitanamedida.data.api.recipe

import br.com.receitanamedida.domain.model.QuickConversionInput
import br.com.receitanamedida.domain.model.QuickTargetOption
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RecipeRequestMapperTest {
    @Test
    fun requestPreservesLanguageAndUsesTheUnitExpectedByTheServer() {
        val input = QuickConversionInput(" 1 cup ", " water ", QuickTargetOption.FluidOunce, "", "of")
        val request = input.toRequest("en-US")
        assertThat(request.inputText).isEqualTo("1 cup of water")
        assertThat(request.targetUnit).isEqualTo("fl_oz")
        assertThat(request.outputLanguageTag).isEqualTo("en-US")
        assertThat(request.quantityText).isEqualTo("1 cup")
    }

    @Test
    fun quantityOnlyDoesNotInventAnIngredientName() {
        val input = QuickConversionInput("20 ml", " ", QuickTargetOption.Other, " gotas ", "de")
        val request = input.toRequest("pt-BR")
        assertThat(request.itemNameText).isNull()
        assertThat(request.targetUnit).isEqualTo("gotas")
    }
}
