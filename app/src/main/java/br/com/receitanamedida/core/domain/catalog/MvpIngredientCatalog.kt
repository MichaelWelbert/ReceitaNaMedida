package br.com.receitanamedida.core.domain.catalog

import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.DerivedEquivalence
import br.com.receitanamedida.core.domain.model.DirectEquivalence
import br.com.receitanamedida.core.domain.model.Ingredient
import br.com.receitanamedida.core.domain.model.LabelApproximation
import br.com.receitanamedida.core.domain.model.MeasureProfile

object MvpIngredientCatalog : IngredientCatalog {
    override val defaultMeasureProfile = MeasureProfile(
        id = "culinary_240_15_5",
        cupMl = 240.0,
        tablespoonMl = 15.0,
        teaspoonMl = 5.0,
    )

    private val ingredients = listOf(
        Ingredient("wheat_flour", mapOf("pt" to "farinha de trigo", "en" to "wheat flour", "es" to "harina de trigo"), CulinaryUnit.Gram),
        Ingredient("white_sugar", mapOf("pt" to "acucar branco", "en" to "white granulated sugar", "es" to "azucar blanco granulado"), CulinaryUnit.Gram),
        Ingredient("table_salt", mapOf("pt" to "sal fino", "en" to "table salt", "es" to "sal fina"), CulinaryUnit.Gram),
        Ingredient("honey", mapOf("pt" to "mel", "en" to "honey", "es" to "miel"), CulinaryUnit.Gram),
        Ingredient("all_purpose_flour", mapOf("pt" to "farinha de trigo de uso geral", "en" to "all-purpose flour", "es" to "harina de trigo de uso general"), CulinaryUnit.Gram),
        Ingredient("sweet_cassava_starch", mapOf("pt" to "polvilho doce", "en" to "sweet cassava starch", "es" to "almidon dulce de yuca"), CulinaryUnit.Gram),
        Ingredient("sour_cassava_starch", mapOf("pt" to "polvilho azedo", "en" to "sour cassava starch", "es" to "almidon agrio de yuca"), CulinaryUnit.Gram),
        Ingredient("cornstarch", mapOf("pt" to "amido de milho", "en" to "cornstarch", "es" to "almidon de maiz"), CulinaryUnit.Gram),
        Ingredient("butter", mapOf("pt" to "manteiga", "en" to "butter", "es" to "mantequilla"), CulinaryUnit.Gram),
    ).associateBy { it.id }

    private val directEquivalences = listOf(
        DirectEquivalence("honey", 1.0, CulinaryUnit.Cup, 339.0, "usda_sr_85264"),
        DirectEquivalence("honey", 1.0, CulinaryUnit.Tablespoon, 21.0, "usda_sr_85265"),
        DirectEquivalence("white_sugar", 1.0, CulinaryUnit.Cup, 200.0, "usda_sr_85288"),
        DirectEquivalence("white_sugar", 1.0, CulinaryUnit.Teaspoon, 4.2, "usda_sr_85287"),
        DirectEquivalence("table_salt", 1.0, CulinaryUnit.Teaspoon, 6.0, "usda_sr_92594"),
        DirectEquivalence("table_salt", 1.0, CulinaryUnit.Tablespoon, 18.0, "usda_sr_92595"),
        DirectEquivalence("table_salt", 1.0, CulinaryUnit.Cup, 292.0, "usda_sr_92596"),
        DirectEquivalence("all_purpose_flour", 1.0, CulinaryUnit.Cup, 125.0, "usda_sr_85466"),
    )

    private val derivedEquivalences = listOf(
        DerivedEquivalence("white_sugar", 1.0, CulinaryUnit.Tablespoon, 12.6, "usda_sr_85287", "culinary_240_15_5"),
    )

    private val labelApproximations = listOf(
        LabelApproximation(
            ingredientId = "wheat_flour",
            amount = 0.5,
            unit = CulinaryUnit.Cup,
            grams = 50.0,
            market = "BR",
            sourceRefs = listOf(
                "label_br_dona_benta_wheat_1",
                "label_br_marata_wheat_1",
                "label_br_vilma_wheat_1",
            ),
        ),
    )

    private val preserveVolumeToMass = setOf(
        "sweet_cassava_starch",
        "sour_cassava_starch",
        "cornstarch",
        "butter",
    )

    override fun ingredient(id: String): Ingredient? = ingredients[id]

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
        ingredientId in preserveVolumeToMass
}
