package br.com.receitanamedida.core.domain.catalog

import br.com.receitanamedida.core.domain.model.CulinaryUnit
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MvpIngredientCatalogTest {
    @Test
    fun `contains approved MVP defaults`() {
        assertThat(MvpIngredientCatalog.defaultMeasureProfile.cupMl).isEqualTo(240.0)
        assertThat(MvpIngredientCatalog.directEquivalence("table_salt", CulinaryUnit.Tablespoon)?.grams)
            .isEqualTo(18.0)
        assertThat(MvpIngredientCatalog.derivedEquivalence("white_sugar", CulinaryUnit.Tablespoon)?.grams)
            .isEqualTo(12.6)
        assertThat(MvpIngredientCatalog.labelApproximation("wheat_flour", CulinaryUnit.Cup)?.grams)
            .isEqualTo(50.0)
        assertThat(MvpIngredientCatalog.shouldPreserveVolumeToMass("sweet_cassava_starch")).isTrue()
    }
}
