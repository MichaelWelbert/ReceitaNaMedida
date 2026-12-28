package br.com.receitanamedida.presentation.ui.quickconversion

import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.QuickTargetOption

data class QuickConversionState(
    val quickInput: String = "1 e 1/2 xicara",
    val quickIngredientName: String = "farinha de trigo",
    val quickTargetOption: QuickTargetOption = QuickTargetOption.Gram,
    val quickCustomTargetUnit: String = "",
    val isLoading: Boolean = false,
    val adaptedRecipe: AdaptedRecipe? = null,
    val isWaitingLong: Boolean = false,
)
