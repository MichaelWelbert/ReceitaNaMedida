package br.com.receitanamedida.core.domain.catalog

import br.com.receitanamedida.core.domain.model.CulinaryUnit
import br.com.receitanamedida.core.domain.model.DerivedEquivalence
import br.com.receitanamedida.core.domain.model.DirectEquivalence
import br.com.receitanamedida.core.domain.model.Ingredient
import br.com.receitanamedida.core.domain.model.LabelApproximation
import br.com.receitanamedida.core.domain.model.MeasureProfile

interface IngredientCatalog {
    val defaultMeasureProfile: MeasureProfile

    fun ingredient(id: String): Ingredient?

    fun directEquivalence(
        ingredientId: String,
        unit: CulinaryUnit,
    ): DirectEquivalence?

    fun derivedEquivalence(
        ingredientId: String,
        unit: CulinaryUnit,
    ): DerivedEquivalence?

    fun labelApproximation(
        ingredientId: String,
        unit: CulinaryUnit,
    ): LabelApproximation?

    fun shouldPreserveVolumeToMass(ingredientId: String): Boolean
}
