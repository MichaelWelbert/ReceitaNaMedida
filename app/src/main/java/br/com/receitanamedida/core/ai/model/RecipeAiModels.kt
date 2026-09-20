package br.com.receitanamedida.core.ai.model

data class RecipeAiRequest(
    val inputText: String,
    val inputType: RecipeInputType = RecipeInputType.Text,
    val outputLanguageTag: String = "pt-BR",
    val measurementProfileId: String? = null,
    val itemNameText: String? = null,
    val quantityText: String? = null,
    val targetUnit: String? = null,
)

enum class RecipeInputType {
    Text,
    SingleItem,
    Recipe,
}

enum class QuickTargetOption(
    val label: String,
    val specificUnit: String?,
) {
    Gram("g", "g"),
    Milliliter("ml", "ml"),
    Ounce("oz", "oz"),
    FluidOunce("fl oz", "fl_oz"),
    Cup("cup", "cup"),
    Tablespoon("tbsp", "tbsp"),
    Teaspoon("tsp", "tsp"),
    Other("Outro", null),
}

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

sealed interface RecipeAiFailureReason {
    data class DailyLimitReached(val limit: Int) : RecipeAiFailureReason
    data class AppQuotaReached(val limit: Int) : RecipeAiFailureReason
    data class InputTooLong(val limit: Int) : RecipeAiFailureReason
    data object AccessVerificationFailed : RecipeAiFailureReason
    data object Unknown : RecipeAiFailureReason
}

sealed interface RecipeAiResult {
    data class Success(
        val recipe: AdaptedRecipe,
        val remaining: Int? = null,
    ) : RecipeAiResult
    data class Failure(
        val message: String,
        val reason: RecipeAiFailureReason = RecipeAiFailureReason.Unknown,
        val cause: Throwable? = null,
    ) : RecipeAiResult
}
