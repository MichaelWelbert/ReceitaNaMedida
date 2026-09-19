package br.com.receitanamedida.core.ai.model

data class RecipeAiRequest(
    val inputText: String,
    val target: RecipeAdaptationTarget,
    val inputType: RecipeInputType = RecipeInputType.Text,
    val languageTag: String = "pt-BR",
    val itemNameText: String? = null,
    val quantityText: String? = null,
)

enum class RecipeInputType {
    Text,
    SingleItem,
    Recipe,
}

data class RecipeAdaptationTarget(
    val profile: String,
    val dryIngredients: String,
    val liquids: String,
    val temperature: String,
    val panSize: String,
    val outputLanguageTag: String,
    val specificUnit: String? = null,
)

enum class TargetPreset(
    val label: String,
    val description: String,
    val typeLabel: String,
    val supportsKitchenScale: Boolean = false,
    val target: RecipeAdaptationTarget,
) {
    BrMetric(
        label = "Brasil",
        description = "Usa o padrão mais comum no Brasil: ingredientes em gramas e ml, forno em Celsius e formas em cm.",
        typeLabel = "Padrão regional",
        target = RecipeAdaptationTarget(
            profile = "br_metric",
            dryIngredients = "grams",
            liquids = "milliliters",
            temperature = "celsius",
            panSize = "centimeters",
            outputLanguageTag = "pt-BR",
        ),
    ),
    EsMetric(
        label = "Países em espanhol",
        description = "Usa medidas métricas comuns em receitas em espanhol: gramas, ml, Celsius e formas em cm.",
        typeLabel = "Padrão regional",
        target = RecipeAdaptationTarget(
            profile = "es_metric",
            dryIngredients = "grams",
            liquids = "milliliters",
            temperature = "celsius",
            panSize = "centimeters",
            outputLanguageTag = "es",
        ),
    ),
    UsCulinary(
        label = "Estados Unidos",
        description = "Usa o padrão comum de receitas dos EUA: cups, colheres, fl oz, Fahrenheit e formas em inches.",
        typeLabel = "Padrão regional",
        supportsKitchenScale = true,
        target = RecipeAdaptationTarget(
            profile = "us_culinary",
            dryIngredients = "cups_tbsp_tsp",
            liquids = "cups_fl_oz",
            temperature = "fahrenheit",
            panSize = "inches",
            outputLanguageTag = "en",
        ),
    ),
    Preserve(
        label = "Não adaptar medidas",
        description = "Preserva as medidas originais e só estrutura a receita quando possível.",
        typeLabel = "Sem conversão",
        target = RecipeAdaptationTarget(
            profile = "preserve_original",
            dryIngredients = "preserve",
            liquids = "preserve",
            temperature = "preserve",
            panSize = "preserve",
            outputLanguageTag = "original",
        ),
    ),
    ;

    companion object {
        fun fromStoredValue(value: String?): TargetPreset =
            if (value == "UsWithScale") {
                UsCulinary
            } else {
                entries.firstOrNull { it.name == value || it.target.profile == value } ?: BrMetric
            }
    }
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
    val groups: List<RecipeGroup>,
    val preparation: AdaptedPreparation?,
    val metadata: RecipeMetadata?,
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
