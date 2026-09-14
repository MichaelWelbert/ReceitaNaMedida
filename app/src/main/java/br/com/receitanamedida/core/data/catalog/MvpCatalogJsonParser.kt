package br.com.receitanamedida.core.data.catalog

import br.com.receitanamedida.core.domain.catalog.IngredientAlias
import br.com.receitanamedida.core.domain.catalog.SeedIngredientCatalog
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.DerivedEquivalence
import br.com.receitanamedida.core.domain.model.DirectEquivalence
import br.com.receitanamedida.core.domain.model.Ingredient
import br.com.receitanamedida.core.domain.model.LabelApproximation
import br.com.receitanamedida.core.domain.model.MeasureProfile
import org.json.JSONArray
import org.json.JSONObject

object MvpCatalogJsonParser {
    fun parse(json: String): SeedIngredientCatalog {
        val root = JSONObject(json)
        val profiles = root.getJSONArray("measureProfiles").mapObjects { it.toMeasureProfile() }
        val defaultProfileId = root.getString("defaultMeasureProfileId")
        val defaultProfile = profiles.firstOrNull { it.id == defaultProfileId }
            ?: error("Default measure profile not found: $defaultProfileId")

        return SeedIngredientCatalog(
            defaultMeasureProfile = defaultProfile,
            ingredients = root.getJSONArray("ingredients").mapObjects { it.toIngredient() },
            aliases = root.getJSONArray("aliases").mapObjects { it.toAlias() },
            directEquivalences = root.getJSONArray("directEquivalences").mapObjects { it.toDirectEquivalence() },
            derivedEquivalences = root.getJSONArray("derivedEquivalences").mapObjects { it.toDerivedEquivalence() },
            labelApproximations = root.getJSONArray("labelApproximations").mapObjects { it.toLabelApproximation() },
            preserveVolumeToMass = root.getJSONArray("preserveVolumeToMass").mapStrings().toSet(),
        )
    }

    private fun JSONObject.toMeasureProfile(): MeasureProfile = MeasureProfile(
        id = getString("id"),
        cupMl = getDouble("cupMl"),
        tablespoonMl = getDouble("tablespoonMl"),
        teaspoonMl = getDouble("teaspoonMl"),
    )

    private fun JSONObject.toIngredient(): Ingredient = Ingredient(
        id = getString("id"),
        names = getJSONObject("names").toStringMap(),
        preferredUnit = getString("preferredUnit").toCulinaryUnit(),
    )

    private fun JSONObject.toAlias(): IngredientAlias = IngredientAlias(
        text = getString("text"),
        language = getString("language"),
        ingredientId = getString("ingredientId"),
    )

    private fun JSONObject.toDirectEquivalence(): DirectEquivalence = DirectEquivalence(
        ingredientId = getString("ingredientId"),
        amount = getDouble("amount"),
        unit = getString("unit").toCulinaryUnit(),
        grams = getDouble("grams"),
        sourceRef = getString("sourceRef"),
    )

    private fun JSONObject.toDerivedEquivalence(): DerivedEquivalence = DerivedEquivalence(
        ingredientId = getString("ingredientId"),
        amount = getDouble("amount"),
        unit = getString("unit").toCulinaryUnit(),
        grams = getDouble("grams"),
        sourceRef = getString("sourceRef"),
        profileId = getString("profileId"),
    )

    private fun JSONObject.toLabelApproximation(): LabelApproximation = LabelApproximation(
        ingredientId = getString("ingredientId"),
        amount = getDouble("amount"),
        unit = getString("unit").toCulinaryUnit(),
        grams = getDouble("grams"),
        market = getString("market"),
        sourceRefs = getJSONArray("sourceRefs").mapStrings(),
    )

    private fun JSONObject.toStringMap(): Map<String, String> =
        keys().asSequence().associateWith { key -> getString(key) }

    private fun String.toCulinaryUnit(): CulinaryUnit = when (this) {
        "g" -> CulinaryUnit.Gram
        "kg" -> CulinaryUnit.Kilogram
        "ml" -> CulinaryUnit.Milliliter
        "l" -> CulinaryUnit.Liter
        "cup" -> CulinaryUnit.Cup
        "tablespoon" -> CulinaryUnit.Tablespoon
        "teaspoon" -> CulinaryUnit.Teaspoon
        "unit" -> CulinaryUnit.Unit
        "package" -> CulinaryUnit.Package
        "pinch" -> CulinaryUnit.Pinch
        else -> error("Unsupported culinary unit: $this")
    }

    private inline fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
        List(length()) { index -> transform(getJSONObject(index)) }

    private fun JSONArray.mapStrings(): List<String> =
        List(length()) { index -> getString(index) }
}
