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
    data class FreeDailyLimitReached(val limit: Int) : RecipeAiFailureReason
    data class RewardedLimitReached(val limit: Int) : RecipeAiFailureReason
    data class PremiumMonthlyLimitReached(val limit: Int) : RecipeAiFailureReason
    data class AppQuotaReached(val limit: Int) : RecipeAiFailureReason
    data class InputTooLong(val limit: Int) : RecipeAiFailureReason
    data object AccessVerificationFailed : RecipeAiFailureReason
    data object Unknown : RecipeAiFailureReason
}

sealed interface RecipeAiResult {
    data class Success(
        val recipe: AdaptedRecipe,
        val remaining: Int? = null,
        val usage: EntitlementState? = null,
    ) : RecipeAiResult
    data class Failure(
        val message: String,
        val reason: RecipeAiFailureReason = RecipeAiFailureReason.Unknown,
        val cause: Throwable? = null,
    ) : RecipeAiResult
}

enum class SubscriptionPlan { Free, Premium }

data class AdaptationAllowance(
    val remaining: Int = 0,
    val limit: Int = 0,
    val period: String = "DAILY",
    val rewardedAvailable: Boolean = false,
    val rewardedRemainingToday: Int = 0,
)

/** Politica recebida da Function, que a resolve a partir do Firebase Remote Config. */
data class UsagePolicy(
    val freeDailyBase: Int = 0,
    val rewardedBonusLimit: Int = 0,
    val premiumMonthlyLimit: Int = 0,
    val freeSavedRecipesLimit: Int = 0,
)

data class EntitlementState(
    val plan: SubscriptionPlan = SubscriptionPlan.Free,
    val adaptations: AdaptationAllowance = AdaptationAllowance(),
    val savedRecipesLimit: Int? = null,
    val policy: UsagePolicy = UsagePolicy(),
    val loaded: Boolean = false,
) {
    val isPremium: Boolean get() = plan == SubscriptionPlan.Premium

    companion object {
        fun fromWire(value: Map<*, *>?): EntitlementState? {
            val plan = when (value?.get("plan")) {
                "PREMIUM" -> SubscriptionPlan.Premium
                "FREE" -> SubscriptionPlan.Free
                else -> return null
            }
            val adaptations = value["adaptations"] as? Map<*, *> ?: return null
            val savedRecipes = value["savedRecipes"] as? Map<*, *>
            val policy = value["policy"] as? Map<*, *> ?: return null
            return EntitlementState(
                plan = plan,
                adaptations = AdaptationAllowance(
                    remaining = (adaptations["remaining"] as? Number)?.toInt() ?: 0,
                    limit = (adaptations["limit"] as? Number)?.toInt() ?: 0,
                    period = adaptations["period"] as? String ?: "DAILY",
                    rewardedAvailable = adaptations["rewardedAvailable"] as? Boolean ?: false,
                    rewardedRemainingToday = (adaptations["rewardedRemainingToday"] as? Number)?.toInt() ?: 0,
                ),
                savedRecipesLimit = (savedRecipes?.get("limit") as? Number)?.toInt(),
                policy = UsagePolicy(
                    freeDailyBase = (policy["freeDailyBase"] as? Number)?.toInt() ?: 0,
                    rewardedBonusLimit = (policy["rewardedBonusLimit"] as? Number)?.toInt() ?: 0,
                    premiumMonthlyLimit = (policy["premiumMonthlyLimit"] as? Number)?.toInt() ?: 0,
                    freeSavedRecipesLimit = (policy["freeSavedRecipesLimit"] as? Number)?.toInt() ?: 0,
                ),
                loaded = true,
            )
        }
    }
}
