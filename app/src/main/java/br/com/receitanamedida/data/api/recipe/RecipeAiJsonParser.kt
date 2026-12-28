package br.com.receitanamedida.data.api.recipe

import br.com.receitanamedida.domain.model.AdaptedIngredientItem
import br.com.receitanamedida.domain.model.AdaptedPreparation
import br.com.receitanamedida.domain.model.AdaptedRecipe
import br.com.receitanamedida.domain.model.IngredientAlternative
import br.com.receitanamedida.domain.model.RecipeAiConfidence
import br.com.receitanamedida.domain.model.RecipeGroup
import br.com.receitanamedida.domain.model.RecipeMetadata
import br.com.receitanamedida.domain.model.SourceMeasurement
import org.json.JSONArray
import org.json.JSONObject

object RecipeAiJsonParser {
    fun parse(json: String): AdaptedRecipe {
        val root = JSONObject(json)
        return AdaptedRecipe(
            schemaVersion = root.getString("schema_version"),
            title = root.optStringOrNull("title"),
            target = root.optTargetSummary(),
            sourceMeasurement = root.optJSONObject("source_measurement")?.let {
                SourceMeasurement(
                    profileId = it.optStringOrNull("profile_id"),
                    confidence = it.optConfidence(),
                    evidence = it.optJSONArray("evidence").orEmpty().mapStrings(),
                )
            },
            groups = root.getJSONArray("groups").mapObjects { group ->
                RecipeGroup(
                    name = group.optString("name", "Ingredientes"),
                    items = group.getJSONArray("items").mapObjects { item -> item.toItem() },
                )
            },
            preparation = root.optJSONObject("preparation")?.let {
                AdaptedPreparation(
                    adaptedText = it.optStringOrNull("adapted_text"),
                )
            },
            metadata = root.optJSONObject("metadata")?.let {
                RecipeMetadata(
                    pan = it.optStringOrNull("pan"),
                    ovenTemperatureC = it.optIntOrNull("oven_temperature_c"),
                    sourceOvenTemperature = it.optDoubleOrNull("source_oven_temperature"),
                    sourceOvenTemperatureUnit = it.optStringOrNull("source_oven_temperature_unit"),
                    ovenTemperatureValue = it.optDoubleOrNull("oven_temperature_value"),
                    ovenTemperatureUnit = it.optStringOrNull("oven_temperature_unit"),
                    bakeTimeMinutesMin = it.optIntOrNull("bake_time_minutes_min"),
                    bakeTimeMinutesMax = it.optIntOrNull("bake_time_minutes_max"),
                )
            },
        )
    }

    fun requestJson(request: RecipeAiRequest): String = when (request.inputType) {
        RecipeInputType.Recipe, RecipeInputType.Text -> JSONObject()
            .put("contract_version", "recipe-adaptation-v2")
            .put(
                "input",
                JSONObject()
                    .put("type", "recipe")
                    .put("text", request.inputText),
            )
            .put(
                "output",
                JSONObject()
                    .put("language_tag", request.outputLanguageTag)
                    .put("measurement_profile_id", request.measurementProfileId),
            )
            .toString()

        RecipeInputType.SingleItem -> JSONObject()
            .put("contract_version", "measure-conversion-v2")
            .put(
                "input",
                JSONObject()
                    .put("ingredient_text", request.itemNameText)
                    .put("quantity_text", request.quantityText)
                    .put("fallback_text", request.inputText),
            )
            .put(
                "output",
                JSONObject()
                    .put("language_tag", request.outputLanguageTag)
                    .put("unit", request.targetUnit),
            )
            .toString()
    }

    fun recipeJson(recipe: AdaptedRecipe): String =
        JSONObject()
            .put("schema_version", recipe.schemaVersion)
            .put("title", recipe.title)
            .put("target", recipe.target)
            .put(
                "source_measurement",
                recipe.sourceMeasurement?.let {
                    JSONObject()
                        .put("profile_id", it.profileId)
                        .put("confidence", it.confidence.name.lowercase())
                        .put("evidence", JSONArray(it.evidence))
                },
            )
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
                    JSONObject().put("adapted_text", it.adaptedText)
                },
            )
            .put(
                "metadata",
                recipe.metadata?.let {
                    JSONObject()
                    .put("pan", it.pan)
                    .put("oven_temperature_c", it.ovenTemperatureC)
                    .put("source_oven_temperature", it.sourceOvenTemperature)
                    .put("source_oven_temperature_unit", it.sourceOvenTemperatureUnit)
                    .put("oven_temperature_value", it.ovenTemperatureValue)
                    .put("oven_temperature_unit", it.ovenTemperatureUnit)
                        .put("bake_time_minutes_min", it.bakeTimeMinutesMin)
                        .put("bake_time_minutes_max", it.bakeTimeMinutesMax)
                },
            )
            .toString()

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
        return optString("target", "METRIC_INTL")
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
            confidence = optConfidence(),
        )

    private fun JSONObject.optConfidence(): RecipeAiConfidence = when (optString("confidence", "low").lowercase()) {
        "high" -> RecipeAiConfidence.High
        "medium" -> RecipeAiConfidence.Medium
        else -> RecipeAiConfidence.Low
    }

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

    private fun JSONArray.mapStrings(): List<String> =
        (0 until length()).mapNotNull { index -> optString(index).takeIf { it.isNotBlank() } }

    private fun JSONObject.optStringOrNull(name: String): String? =
        if (has(name) && !isNull(name)) optString(name).takeIf { it.isNotBlank() } else null

    private fun JSONObject.optDoubleOrNull(name: String): Double? =
        if (has(name) && !isNull(name)) optDouble(name) else null

    private fun JSONObject.optIntOrNull(name: String): Int? =
        if (has(name) && !isNull(name)) optInt(name) else null
}
