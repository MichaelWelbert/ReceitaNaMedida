package br.com.receitanamedida.data.api.recipe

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
