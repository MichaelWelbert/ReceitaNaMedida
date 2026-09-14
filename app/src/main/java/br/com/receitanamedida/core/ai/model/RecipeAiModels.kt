package br.com.receitanamedida.core.ai.model

data class RecipeAiRequest(
    val inputText: String,
    val target: String,
    val inputType: RecipeInputType = RecipeInputType.Text,
    val languageTag: String = "pt-BR",
)

enum class RecipeInputType {
    Text,
}

data class AdaptedRecipe(
    val schemaVersion: String,
    val title: String?,
    val target: String,
    val groups: List<RecipeGroup>,
    val preparation: AdaptedPreparation?,
    val metadata: RecipeMetadata?,
    val reviewRequired: Boolean,
    val reviewItems: List<ReviewItem>,
)

data class RecipeGroup(
    val name: String,
    val items: List<AdaptedIngredientItem>,
)

data class AdaptedIngredientItem(
    val id: String,
    val originalText: String,
    val name: String,
    val normalizedQuantity: Double?,
    val normalizedUnit: String?,
    val convertedQuantity: Double?,
    val convertedUnit: String?,
    val approximate: Boolean,
    val optional: Boolean,
    val alternatives: List<IngredientAlternative>,
    val confidence: RecipeAiConfidence,
    val reviewReason: String?,
)

data class IngredientAlternative(
    val originalText: String,
    val convertedQuantity: Double?,
    val convertedUnit: String?,
    val approximate: Boolean,
)

enum class RecipeAiConfidence {
    High,
    Medium,
    Low,
}

data class AdaptedPreparation(
    val originalText: String?,
    val adaptedText: String?,
)

data class RecipeMetadata(
    val pan: String?,
    val ovenTemperatureC: Int?,
    val bakeTimeMinutesMin: Int?,
    val bakeTimeMinutesMax: Int?,
)

data class ReviewItem(
    val itemId: String,
    val reason: String,
)

sealed interface RecipeAiResult {
    data class Success(val recipe: AdaptedRecipe) : RecipeAiResult
    data class Failure(val message: String, val cause: Throwable? = null) : RecipeAiResult
}
