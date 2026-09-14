package br.com.receitanamedida.core.domain.model

data class Ingredient(
    val id: String,
    val names: Map<String, String>,
    val preferredUnit: CulinaryUnit,
)

data class MeasureProfile(
    val id: String,
    val cupMl: Double,
    val tablespoonMl: Double,
    val teaspoonMl: Double,
) {
    fun volumeFor(amount: Double, unit: CulinaryUnit): Double? = when (unit) {
        CulinaryUnit.Cup -> amount * cupMl
        CulinaryUnit.Tablespoon -> amount * tablespoonMl
        CulinaryUnit.Teaspoon -> amount * teaspoonMl
        CulinaryUnit.Milliliter -> amount
        CulinaryUnit.Liter -> amount * 1_000.0
        else -> null
    }
}

data class DirectEquivalence(
    val ingredientId: String,
    val amount: Double,
    val unit: CulinaryUnit,
    val grams: Double,
    val sourceRef: String,
)

data class DerivedEquivalence(
    val ingredientId: String,
    val amount: Double,
    val unit: CulinaryUnit,
    val grams: Double,
    val sourceRef: String,
    val profileId: String,
)

data class LabelApproximation(
    val ingredientId: String,
    val amount: Double,
    val unit: CulinaryUnit,
    val grams: Double,
    val market: String,
    val sourceRefs: List<String>,
)

data class IngredientLineInput(
    val quantity: Double,
    val unit: CulinaryUnit,
    val ingredientId: String?,
    val originalText: String,
    val fill: FillKind = FillKind.Unspecified,
    val explicitGramEquivalent: Double? = null,
)

data class ConversionResult(
    val status: ConversionStatus,
    val amount: Double?,
    val unit: CulinaryUnit?,
    val originalText: String,
    val reason: String,
    val sourceRef: String? = null,
)
