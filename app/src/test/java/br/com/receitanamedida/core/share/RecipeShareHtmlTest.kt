package br.com.receitanamedida.core.share

import br.com.receitanamedida.core.ai.model.AdaptedIngredientItem
import br.com.receitanamedida.core.ai.model.AdaptedPreparation
import br.com.receitanamedida.core.ai.model.AdaptedRecipe
import br.com.receitanamedida.core.ai.model.RecipeAiConfidence
import br.com.receitanamedida.core.ai.model.RecipeGroup
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeShareHtmlTest {
    private val labels = RecipeShareLabels(
        languageTag = "pt-BR", titleFallback = "Receita", appName = "Receita na Medida",
        adaptedLabel = "Receita adaptada", ingredientsTitle = "Ingredientes", preparationTitle = "Preparo",
        originalMeasureFormat = "na receita: %1\$s", approximateLabel = "aproximado", noteText = "Tempo pode variar.",
        generatedByLabel = "Gerado por", generatedDate = "15/09/2026", siteLabel = "receitanamedida.app",
        targetLabel = "Brasil", ingredientCountLabel = "1 ingrediente", scaleChipLabel = null,
    )
    private val template = "{{title}} {{ingredients}} {{preparation}} {{appName}} {{chips}}"

    @Test
    fun `recipe text cannot inject markup or expand other template placeholders`() {
        val html = render(recipe().copy(title = "<script>alert(1)</script> {{appName}} & sal"))
        assertFalse(html.contains("<script>"))
        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt; {{appName}} &amp; sal"))
    }

    @Test
    fun `amount uses selected locale and preserves approximation tag and original text`() {
        val html = render(recipe(item().copy(convertedQuantity = 1.5, approximate = true)))
        assertTrue(html.contains("class=\"amount\">~1,5 kg</div>"))
        assertTrue(html.contains("class=\"orig\">na receita: 1 xicara</div>"))
        assertTrue(html.contains("class=\"tag\">aproximado</span>"))
        val english = buildRecipeShareHtml(template, recipe(item().copy(convertedQuantity = 1.5)), labels.copy(languageTag = "en"))
        assertTrue(english.contains("class=\"amount\">1.5 kg</div>"))
    }

    @Test
    fun `qualitative ingredient has no invented amount and absent preparation stays absent`() {
        val html = render(recipe(item().copy(convertedQuantity = null, normalizedQuantity = null)))
        assertFalse(html.contains("class=\"amount\""))
        assertFalse(html.contains("class=\"step\""))
        assertFalse(html.contains("class=\"note\""))
        assertTrue(html.contains("farinha"))
    }

    @Test
    fun `long ingredients and steps are preserved including the last words`() {
        val longText = "palavra ".repeat(500) + "FIM"
        val recipe = recipe().copy(
            groups = listOf(RecipeGroup("Massa", (1..80).map { item().copy(name = "$it $longText") })),
            preparation = AdaptedPreparation(null, (1..40).joinToString("\n") { "$it. $longText" }),
        )
        val html = render(recipe)
        assertTrue(html.contains("80 $longText"))
        assertTrue(html.contains("class=\"n\">40</span><p>$longText</p>"))
        assertTrue(html.split("FIM").size - 1 == 120)
    }

    @Test
    fun `preserves groups and bold text without accepting html in steps`() {
        val recipe = recipe().copy(
            groups = listOf(RecipeGroup("Massa", listOf(item())), RecipeGroup("Cobertura", listOf(item()))),
            preparation = AdaptedPreparation(null, "1. Misture **farinha** e asse.\n2. Espere <img src=x> esfriar."),
        )
        val html = render(recipe)
        assertTrue(html.contains("class=\"inggroup\">Cobertura</div>"))
        assertTrue(html.contains("Misture <strong>farinha</strong> e asse."))
        assertTrue(html.contains("Espere &lt;img src=x&gt; esfriar."))
    }

    private fun render(recipe: AdaptedRecipe) = buildRecipeShareHtml(template, recipe, labels)

    private fun recipe(item: AdaptedIngredientItem = item()) = AdaptedRecipe(
        schemaVersion = "recipe-ai-v1", title = "Pao", target = "grams_and_ml",
        groups = listOf(RecipeGroup("Ingredientes", listOf(item))), preparation = null, metadata = null,
    )

    private fun item() = AdaptedIngredientItem(
        id = "1", originalText = "1 xicara", name = "farinha", normalizedQuantity = 1.0,
        normalizedUnit = "xicara", convertedQuantity = 2.0, convertedUnit = "kg", approximate = false,
        optional = false, alternatives = emptyList(), confidence = RecipeAiConfidence.High,
    )
}
