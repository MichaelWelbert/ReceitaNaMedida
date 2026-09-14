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
        assertThat(recipe.groups.single().items).hasSize(2)
        assertThat(recipe.groups.single().items.first().convertedQuantity).isEqualTo(300.0)
        assertThat(validator.validate(recipe)).isEmpty()
    }

    @Test
    fun `requires review reason for low confidence item`() {
        val recipe = RecipeAiJsonParser.parse(
            validRecipeJson.replace(
                oldValue = """"confidence": "high",""",
                newValue = """"confidence": "low",""",
            ),
        )

        assertThat(validator.validate(recipe)).contains("Item item-1 tem baixa confianca sem motivo de revisao.")
    }
}

private const val validRecipeJson = """
{
  "schema_version": "recipe-ai-v1",
  "title": "Bolo de chocolate",
  "target": "grams_and_ml",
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
          "confidence": "high",
          "review_reason": null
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
          "confidence": "high",
          "review_reason": null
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
  },
  "review_required": false,
  "review_items": []
}
"""
