package br.com.receitanamedida.core.domain.catalog

import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.DerivedEquivalence
import br.com.receitanamedida.core.domain.model.DirectEquivalence
import br.com.receitanamedida.core.domain.model.Ingredient
import br.com.receitanamedida.core.domain.model.LabelApproximation
import br.com.receitanamedida.core.domain.model.MeasureProfile
import br.com.receitanamedida.core.domain.repository.IngredientRepository
import java.text.Normalizer
import java.util.Locale

data class IngredientAlias(
    val text: String,
    val language: String,
    val ingredientId: String,
)

class SeedIngredientCatalog(
    override val defaultMeasureProfile: MeasureProfile,
    ingredients: List<Ingredient>,
    aliases: List<IngredientAlias>,
    private val directEquivalences: List<DirectEquivalence>,
    private val derivedEquivalences: List<DerivedEquivalence>,
    private val labelApproximations: List<LabelApproximation>,
    preserveVolumeToMass: Set<String>,
) : IngredientRepository {
    private val ingredientsById = ingredients.associateBy { it.id }
    private val preserveVolumeToMassIds = preserveVolumeToMass.toSet()
    private val aliasesByLanguageAndText = aliases.associateBy {
        AliasKey(
            language = it.language,
            normalizedText = normalizeAlias(it.text),
        )
    }
    private val aliasesByText = aliases
        .groupBy { normalizeAlias(it.text) }
        .mapValues { (_, values) -> values.first() }

    override fun ingredient(id: String): Ingredient? = ingredientsById[id]

    override fun findByAlias(
        text: String,
        language: String?,
    ): Ingredient? {
        val normalizedText = normalizeAlias(text)
        val alias = if (language == null) {
            aliasesByText[normalizedText] ?: aliasesByText.longestPrefixMatch(normalizedText)
        } else {
            aliasesByLanguageAndText[AliasKey(language, normalizedText)]
                ?: aliasesByLanguageAndText.longestPrefixMatch(language, normalizedText)
        }
        return alias?.let { ingredient(it.ingredientId) }
    }

    override fun directEquivalence(
        ingredientId: String,
        unit: CulinaryUnit,
    ): DirectEquivalence? = directEquivalences.firstOrNull {
        it.ingredientId == ingredientId && it.unit == unit
    }

    override fun derivedEquivalence(
        ingredientId: String,
        unit: CulinaryUnit,
    ): DerivedEquivalence? = derivedEquivalences.firstOrNull {
        it.ingredientId == ingredientId && it.unit == unit
    }

    override fun labelApproximation(
        ingredientId: String,
        unit: CulinaryUnit,
    ): LabelApproximation? = labelApproximations.firstOrNull {
        it.ingredientId == ingredientId && it.unit == unit
    }

    override fun shouldPreserveVolumeToMass(ingredientId: String): Boolean =
        ingredientId in preserveVolumeToMassIds

    private data class AliasKey(
        val language: String,
        val normalizedText: String,
    )

    companion object {
        fun normalizeAlias(text: String): String {
            val withoutAccents = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replace("\\p{Mn}+".toRegex(), "")
            return withoutAccents
                .lowercase(Locale.ROOT)
                .replace("[^a-z0-9]+".toRegex(), " ")
                .trim()
                .replace("\\s+".toRegex(), " ")
        }
    }

    private fun Map<String, IngredientAlias>.longestPrefixMatch(text: String): IngredientAlias? =
        entries
            .filter { (alias, _) -> text.hasAliasPrefix(alias) }
            .maxByOrNull { (alias, _) -> alias.length }
            ?.value

    private fun Map<AliasKey, IngredientAlias>.longestPrefixMatch(
        language: String,
        text: String,
    ): IngredientAlias? =
        entries
            .filter { (key, _) -> key.language == language && text.hasAliasPrefix(key.normalizedText) }
            .maxByOrNull { (key, _) -> key.normalizedText.length }
            ?.value

    private fun String.hasAliasPrefix(alias: String): Boolean =
        startsWith("$alias ")
}
