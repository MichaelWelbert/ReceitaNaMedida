package br.com.receitanamedida.domain.model

data class AdaptedRecipe(
    val schemaVersion: String,
    val title: String?,
    val target: String,
    val sourceMeasurement: SourceMeasurement? = null,
    val groups: List<RecipeGroup>,
    val preparation: AdaptedPreparation?,
    val metadata: RecipeMetadata?,
)

data class SourceMeasurement(
    val profileId: String?,
    val confidence: RecipeAiConfidence,
    val evidence: List<String> = emptyList(),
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
    val adaptedText: String?,
)

data class RecipeMetadata(
    val pan: String?,
    val ovenTemperatureC: Int?,
    val sourceOvenTemperature: Double? = null,
    val sourceOvenTemperatureUnit: String? = null,
    val ovenTemperatureValue: Double? = null,
    val ovenTemperatureUnit: String? = null,
    val bakeTimeMinutesMin: Int?,
    val bakeTimeMinutesMax: Int?,
)
