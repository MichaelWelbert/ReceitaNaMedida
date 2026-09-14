package br.com.receitanamedida.core.domain.model

data class IngredientLineCorrection(
    val quantity: Double? = null,
    val unit: CulinaryUnit? = null,
    val ingredientId: String? = null,
    val ingredientName: String? = null,
    val fill: FillKind? = null,
)

data class IngredientLineReview(
    val message: String,
    val canEditQuantity: Boolean,
    val canEditUnit: Boolean,
    val canEditIngredient: Boolean,
    val canEditMeasureCapacity: Boolean,
)
