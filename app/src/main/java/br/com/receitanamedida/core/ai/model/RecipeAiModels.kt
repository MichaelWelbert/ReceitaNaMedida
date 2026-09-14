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
    val target: RecipeAdaptationTarget,
) {
    BrMetric(
        label = "Brasil metrico",
        description = "Secos em gramas, liquidos em ml, temperatura em Celsius e forma em cm.",
        target = RecipeAdaptationTarget(
            profile = "br_metric",
            dryIngredients = "grams",
            liquids = "milliliters",
            temperature = "celsius",
            panSize = "centimeters",
            outputLanguageTag = "pt-BR",
        ),
    ),
    UsWithScale(
        label = "EUA com balanca",
        description = "Mantem padrao dos EUA para forno e forma, mas usa balanca para secos.",
        target = RecipeAdaptationTarget(
            profile = "us_culinary",
            dryIngredients = "grams",
            liquids = "milliliters",
            temperature = "fahrenheit",
            panSize = "inches",
            outputLanguageTag = "pt-BR",
        ),
    ),
    UsCulinary(
        label = "EUA culinario",
        description = "Adapta para cups, tbsp, tsp, fl oz, Fahrenheit e inches.",
        target = RecipeAdaptationTarget(
            profile = "us_culinary",
            dryIngredients = "cups_tbsp_tsp",
            liquids = "cups_fl_oz",
            temperature = "fahrenheit",
            panSize = "inches",
            outputLanguageTag = "pt-BR",
        ),
    ),
    Preserve(
        label = "Manter medidas",
        description = "Preserva as medidas originais e so estrutura a receita quando possivel.",
        target = RecipeAdaptationTarget(
            profile = "preserve_original",
            dryIngredients = "preserve",
            liquids = "preserve",
            temperature = "preserve",
            panSize = "preserve",
            outputLanguageTag = "pt-BR",
        ),
    ),
    ;

    companion object {
        fun fromStoredValue(value: String?): TargetPreset =
            entries.firstOrNull { it.name == value || it.target.profile == value } ?: BrMetric
    }
}

enum class QuickTargetOption(
    val label: String,
    val specificUnit: String?,
) {
    MyPreferences("Minhas prefs.", null),
    Gram("g", "g"),
    Milliliter("ml", "ml"),
    Ounce("oz", "oz"),
    FluidOunce("fl oz", "fl_oz"),
    Cup("cup", "cup"),
    Tablespoon("tbsp", "tbsp"),
    Teaspoon("tsp", "tsp"),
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
