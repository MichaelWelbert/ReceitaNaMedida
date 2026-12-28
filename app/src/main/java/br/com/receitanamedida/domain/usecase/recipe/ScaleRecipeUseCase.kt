package br.com.receitanamedida.domain.usecase.recipe

import br.com.receitanamedida.domain.model.AdaptedIngredientItem
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.IngredientAlternative
import br.com.receitanamedida.domain.model.RecipeScale

class ScaleRecipeUseCase {
    operator fun invoke(original: AdaptedRecipe, scale: RecipeScale): AdaptedRecipe =
        original.scaledBy(scale.factor)
}

private fun AdaptedRecipe.scaledBy(scaleFactor: Double): AdaptedRecipe =
    copy(
        groups = groups.map { group ->
            group.copy(items = group.items.map { it.scaledBy(scaleFactor) })
        },
    )

private fun AdaptedIngredientItem.scaledBy(scaleFactor: Double): AdaptedIngredientItem =
    copy(
        normalizedQuantity = normalizedQuantity?.times(scaleFactor),
        convertedQuantity = convertedQuantity?.times(scaleFactor),
        alternatives = alternatives.map { it.scaledBy(scaleFactor) },
    )

private fun IngredientAlternative.scaledBy(scaleFactor: Double): IngredientAlternative =
    copy(convertedQuantity = convertedQuantity?.times(scaleFactor))
