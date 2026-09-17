package br.com.receitanamedida.core.ai.model

import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RecipeAiJsonParserTest {
    private val validator = StructuredRecipeValidator()

    @Test
    fun `parses valid adapted recipe contract`() {
        val recipe = RecipeAiJsonParser.parse(validRecipeJson)

        assertThat(recipe.schemaVersion).isEqualTo("recipe-ai-v1")
        assertThat(recipe.title).isEqualTo("Bolo de chocolate")
        assertThat(recipe.target).contains("br_metric")
        assertThat(recipe.target).contains("secos: grams")
        assertThat(recipe.groups.single().items).hasSize(2)
        assertThat(recipe.groups.single().items.first().convertedQuantity).isEqualTo(300.0)
        assertThat(validator.validate(recipe)).isEmpty()
    }

    @Test
    fun `accepts low confidence without review fields`() {
        val recipe = RecipeAiJsonParser.parse(
            validRecipeJson.replace(
                oldValue = """"confidence": "high"""",
                newValue = """"confidence": "low"""",
            ),
        )

        assertThat(validator.validate(recipe)).isEmpty()
        assertThat(recipe.groups.single().items.first().confidence).isEqualTo(RecipeAiConfidence.Low)
    }

    @Test
    fun `serializes structured target in request`() {
        val json = RecipeAiJsonParser.requestJson(
            RecipeAiRequest(
                inputText = "1 cup de flour",
                target = TargetPreset.UsCulinary.target.copy(
                    profile = "specific_unit",
                    dryIngredients = "g",
                    liquids = "g",
                    specificUnit = "g",
                ),
                inputType = RecipeInputType.SingleItem,
                itemNameText = "flour 2 cups",
                quantityText = "1 cup flour",
            ),
        )

        assertThat(json).contains(""""input_type":"single_item"""")
        assertThat(json).contains(""""item_name_text":"flour 2 cups"""")
        assertThat(json).contains(""""quantity_text":"1 cup flour"""")
        assertThat(json).contains(""""profile":"specific_unit"""")
        assertThat(json).contains(""""dry_ingredients":"g"""")
        assertThat(json).contains(""""specific_unit":"g"""")
        assertThat(json).contains(""""temperature":"fahrenheit"""")
    }

    @Test
    fun `parse ignora original_text do preparo`() {
        val json = """
            {
              "schema_version": "recipe-ai-v1",
              "title": "Bolo simples",
              "target": { "profile": "br_metric" },
              "groups": [
                {
                  "name": "Ingredientes",
                  "items": [
                    {
                      "id": "1",
                      "original_text": "2 xicaras de farinha",
                      "name": "farinha de trigo",
                      "normalized_quantity": 2.0,
                      "normalized_unit": "cup",
                      "converted_quantity": 240.0,
                      "converted_unit": "g",
                      "approximate": true,
                      "optional": false,
                      "alternatives": [],
                      "confidence": "medium"
                    }
                  ]
                }
              ],
              "preparation": {
                "original_text": "Misture tudo e asse a 180 C.",
                "adapted_text": "Misture tudo e asse a 350 F."
              },
              "metadata": null
            }
        """.trimIndent()

        val recipe = RecipeAiJsonParser.parse(json)

        assertThat(recipe.preparation?.adaptedText).isEqualTo("Misture tudo e asse a 350 F.")
    }
}

private const val validRecipeJson = """
{
  "schema_version": "recipe-ai-v1",
  "title": "Bolo de chocolate",
  "target": {
    "profile": "br_metric",
    "dry_ingredients": "grams",
    "liquids": "milliliters",
    "temperature": "celsius",
    "pan_size": "centimeters",
    "output_language_tag": "pt-BR"
  },
  "groups": [
    {
      "name": "Massa",
      "items": [
        {
          "id": "item-1",
          "original_text": "1 xicara e meia de acucar",
          "name": "acucar",
          "normalized_quantity": 1.5,
          "normalized_unit": "xicara",
          "converted_quantity": 300,
          "converted_unit": "g",
          "approximate": true,
          "optional": false,
          "alternatives": [],
          "confidence": "high"
        },
        {
          "id": "item-2",
          "original_text": "3 ovos",
          "name": "ovos",
          "normalized_quantity": 3,
          "normalized_unit": "unidade",
          "converted_quantity": 3,
          "converted_unit": "unidade",
          "approximate": false,
          "optional": false,
          "alternatives": [],
          "confidence": "high"
        }
      ]
    }
  ],
  "preparation": {
    "original_text": "Misture tudo.",
    "adapted_text": "Misture tudo."
  },
  "metadata": {
    "pan": null,
    "oven_temperature_c": null,
    "bake_time_minutes_min": null,
    "bake_time_minutes_max": null
  }
}
"""
