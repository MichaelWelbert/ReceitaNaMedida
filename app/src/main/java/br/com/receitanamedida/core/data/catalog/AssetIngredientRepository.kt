package br.com.receitanamedida.core.data.catalog

import android.content.Context
import br.com.receitanamedida.core.domain.catalog.SeedIngredientCatalog

object AssetIngredientRepository {
    private const val MVP_CATALOG_ASSET = "catalog/mvp_catalog.v1.json"

    fun load(context: Context): SeedIngredientCatalog {
        val json = context.assets.open(MVP_CATALOG_ASSET).bufferedReader().use { it.readText() }
        return MvpCatalogJsonParser.parse(json)
    }
}
