package br.com.receitanamedida.data.api.recipe

import br.com.receitanamedida.domain.model.QuickConversionInput
import br.com.receitanamedida.domain.model.QuickTargetOption

internal fun QuickConversionInput.toRequest(languageTag: String) = RecipeAiRequest(
    inputText = description(),
    inputType = RecipeInputType.SingleItem,
    outputLanguageTag = languageTag,
    itemNameText = ingredient.trim().ifBlank { null },
    quantityText = quantity.trim().ifBlank { null },
    targetUnit = when (target) {
        QuickTargetOption.Gram -> "g"
        QuickTargetOption.Milliliter -> "ml"
        QuickTargetOption.Ounce -> "oz"
        QuickTargetOption.FluidOunce -> "fl_oz"
        QuickTargetOption.Cup -> "cup"
        QuickTargetOption.Tablespoon -> "tbsp"
        QuickTargetOption.Teaspoon -> "tsp"
        QuickTargetOption.Other -> customUnit.trim()
    },
)
