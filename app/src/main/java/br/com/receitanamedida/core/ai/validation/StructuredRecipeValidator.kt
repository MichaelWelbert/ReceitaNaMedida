package br.com.receitanamedida.core.ai.validation

import br.com.receitanamedida.core.ai.model.AdaptedRecipe
import br.com.receitanamedida.core.ai.model.RecipeAiConfidence

class StructuredRecipeValidator {
    fun validate(recipe: AdaptedRecipe): List<String> {
        val errors = mutableListOf<String>()
        if (recipe.schemaVersion != SCHEMA_VERSION) {
            errors += "Schema nao suportado: ${recipe.schemaVersion}"
        }
        if (recipe.groups.isEmpty()) {
            errors += "Receita sem grupos de ingredientes."
        }
        recipe.groups.forEachIndexed { groupIndex, group ->
            if (group.items.isEmpty()) {
                errors += "Grupo ${groupIndex + 1} sem ingredientes."
            }
            group.items.forEach { item ->
                if (item.id.isBlank()) errors += "Item sem id."
                if (item.originalText.isBlank()) errors += "Item ${item.id} sem texto original."
                if (item.name.isBlank()) errors += "Item ${item.id} sem nome."
                if (item.convertedQuantity != null && !item.convertedQuantity.isFinite()) {
                    errors += "Item ${item.id} com quantidade invalida."
                }
                if (item.convertedQuantity != null && item.convertedQuantity < 0.0) {
                    errors += "Item ${item.id} com quantidade negativa."
                }
                if (item.confidence == RecipeAiConfidence.Low && item.reviewReason.isNullOrBlank()) {
                    errors += "Item ${item.id} tem baixa confianca sem motivo de revisao."
                }
            }
        }
        return errors
    }

    companion object {
        const val SCHEMA_VERSION = "recipe-ai-v1"
    }
}
