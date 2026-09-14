package br.com.receitanamedida.core.domain.repository

import br.com.receitanamedida.core.domain.catalog.IngredientCatalog
import br.com.receitanamedida.core.domain.model.Ingredient

interface IngredientRepository : IngredientCatalog {
    fun findByAlias(
        text: String,
        language: String? = null,
    ): Ingredient?
}
