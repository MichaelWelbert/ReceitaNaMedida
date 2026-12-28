package br.com.receitanamedida.domain.model

data class QuickConversionInput(
    val quantity: String,
    val ingredient: String,
    val target: QuickTargetOption,
    val customUnit: String,
    val separator: String,
) {
    fun validationError(): RecipeAiFailureReason? = when {
        quantity.isBlank() && ingredient.isBlank() -> RecipeAiFailureReason.EmptyQuickInput
        target == QuickTargetOption.Other && customUnit.isBlank() -> RecipeAiFailureReason.EmptyTargetUnit
        else -> null
    }

    fun description(): String {
        val measure = quantity.trim()
        val name = ingredient.trim()
        return when {
            measure.isBlank() -> name
            name.isBlank() -> measure
            else -> "$measure $separator $name"
        }
    }
}
