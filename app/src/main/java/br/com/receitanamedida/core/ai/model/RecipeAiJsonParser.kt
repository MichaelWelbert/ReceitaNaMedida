package br.com.receitanamedida.core.ai.model

import org.json.JSONArray
import org.json.JSONObject

object RecipeAiJsonParser {
    fun parse(json: String): AdaptedRecipe {
        val root = JSONObject(json)
        return AdaptedRecipe(
            schemaVersion = root.getString("schema_version"),
            title = root.optStringOrNull("title"),
            target = root.optTargetSummary(),
            groups = root.getJSONArray("groups").mapObjects { group ->
                RecipeGroup(
                    name = group.optString("name", "Ingredientes"),
                    items = group.getJSONArray("items").mapObjects { item -> item.toItem() },
                )
            },
            preparation = root.optJSONObject("preparation")?.let {
                AdaptedPreparation(
                    originalText = it.optStringOrNull("original_text"),
                    adaptedText = it.optStringOrNull("adapted_text"),
                )
            },
            metadata = root.optJSONObject("metadata")?.let {
                RecipeMetadata(
                    pan = it.optStringOrNull("pan"),
                    ovenTemperatureC = it.optIntOrNull("oven_temperature_c"),
                    bakeTimeMinutesMin = it.optIntOrNull("bake_time_minutes_min"),
                    bakeTimeMinutesMax = it.optIntOrNull("bake_time_minutes_max"),
                )
            },
        )
    }

    fun requestJson(request: RecipeAiRequest): String =
        JSONObject()
            .put("input_text", request.inputText)
            .put("input_type", request.inputType.apiValue)
            .put("target", request.target.toJson())
            .put("language_tag", request.languageTag)
            .apply {
                if (request.itemNameText != null) {
                    put("item_name_text", request.itemNameText)
                }
                if (request.quantityText != null) {
                    put("quantity_text", request.quantityText)
                }
            }
            .toString()

    fun recipeJson(recipe: AdaptedRecipe): String =
        JSONObject()
            .put("schema_version", recipe.schemaVersion)
            .put("title", recipe.title)
            .put("target", recipe.target)
            .put(
                "groups",
                JSONArray(
                    recipe.groups.map { group ->
                        JSONObject()
                            .put("name", group.name)
                            .put(
                                "items",
                                JSONArray(group.items.map { it.toJson() }),
                            )
                    },
                ),
            )
            .put(
                "preparation",
                recipe.preparation?.let {
                    JSONObject()
                        .put("original_text", it.originalText)
                        .put("adapted_text", it.adaptedText)
                },
            )
            .put(
                "metadata",
                recipe.metadata?.let {
                    JSONObject()
                        .put("pan", it.pan)
                        .put("oven_temperature_c", it.ovenTemperatureC)
                        .put("bake_time_minutes_min", it.bakeTimeMinutesMin)
                        .put("bake_time_minutes_max", it.bakeTimeMinutesMax)
                },
            )
            .toString()

    private val RecipeInputType.apiValue: String
        get() = when (this) {
            RecipeInputType.Text -> "text"
            RecipeInputType.SingleItem -> "single_item"
            RecipeInputType.Recipe -> "recipe"
        }

    private fun RecipeAdaptationTarget.toJson(): JSONObject =
        JSONObject()
            .put("profile", profile)
            .put("dry_ingredients", dryIngredients)
            .put("liquids", liquids)
            .put("temperature", temperature)
            .put("pan_size", panSize)
            .put("output_language_tag", outputLanguageTag)
            .apply {
                if (specificUnit != null) {
                    put("specific_unit", specificUnit)
                }
            }

    private fun JSONObject.optTargetSummary(): String {
        val targetObject = optJSONObject("target")
        if (targetObject != null) {
            return listOfNotNull(
                targetObject.optStringOrNull("profile"),
                targetObject.optStringOrNull("dry_ingredients")?.let { "secos: $it" },
                targetObject.optStringOrNull("liquids")?.let { "liquidos: $it" },
                targetObject.optStringOrNull("temperature")?.let { "temp: $it" },
                targetObject.optStringOrNull("pan_size")?.let { "forma: $it" },
                targetObject.optStringOrNull("specific_unit")?.let { "unidade: $it" },
            ).joinToString(" | ").ifBlank { "personalizado" }
        }
        return optString("target", "br_metric")
    }

    private fun JSONObject.toItem(): AdaptedIngredientItem =
        AdaptedIngredientItem(
            id = getString("id"),
            originalText = getString("original_text"),
            name = getString("name"),
            normalizedQuantity = optDoubleOrNull("normalized_quantity"),
            normalizedUnit = optStringOrNull("normalized_unit"),
            convertedQuantity = optDoubleOrNull("converted_quantity"),
            convertedUnit = optStringOrNull("converted_unit"),
            approximate = optBoolean("approximate", false),
            optional = optBoolean("optional", false),
            alternatives = optJSONArray("alternatives").orEmpty().mapObjects {
                IngredientAlternative(
                    originalText = it.getString("original_text"),
                    convertedQuantity = it.optDoubleOrNull("converted_quantity"),
                    convertedUnit = it.optStringOrNull("converted_unit"),
                    approximate = it.optBoolean("approximate", false),
                )
            },
            confidence = when (optString("confidence", "low").lowercase()) {
                "high" -> RecipeAiConfidence.High
                "medium" -> RecipeAiConfidence.Medium
                else -> RecipeAiConfidence.Low
            },
        )

    private fun AdaptedIngredientItem.toJson(): JSONObject =
        JSONObject()
            .put("id", id)
            .put("original_text", originalText)
            .put("name", name)
            .put("normalized_quantity", normalizedQuantity)
            .put("normalized_unit", normalizedUnit)
            .put("converted_quantity", convertedQuantity)
            .put("converted_unit", convertedUnit)
            .put("approximate", approximate)
            .put("optional", optional)
            .put(
                "alternatives",
                JSONArray(
                    alternatives.map {
                        JSONObject()
                            .put("original_text", it.originalText)
                            .put("converted_quantity", it.convertedQuantity)
                            .put("converted_unit", it.convertedUnit)
                            .put("approximate", it.approximate)
                    },
                ),
            )
            .put("confidence", confidence.name.lowercase())

    private fun JSONArray?.orEmpty(): JSONArray = this ?: JSONArray()

    private fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
        (0 until length()).map { index -> transform(getJSONObject(index)) }

    private fun JSONObject.optStringOrNull(name: String): String? =
        if (has(name) && !isNull(name)) optString(name).takeIf { it.isNotBlank() } else null

    private fun JSONObject.optDoubleOrNull(name: String): Double? =
        if (has(name) && !isNull(name)) optDouble(name) else null

    private fun JSONObject.optIntOrNull(name: String): Int? =
        if (has(name) && !isNull(name)) optInt(name) else null
}
