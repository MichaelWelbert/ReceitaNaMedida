package br.com.receitanamedida.core.data.catalog

import br.com.receitanamedida.core.domain.catalog.MvpIngredientCatalog
import br.com.receitanamedida.core.domain.model.CulinaryUnit
import com.google.common.truth.Truth.assertThat
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MvpCatalogJsonParserTest {
    private val projectRoot = generateSequence(File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
        .first { File(it, "settings.gradle.kts").exists() }
    private val seedFile = File(projectRoot, "catalog/seed/mvp_catalog.v1.json")
    private val assetFile = File(projectRoot, "app/src/main/assets/catalog/mvp_catalog.v1.json")

    @Test
    fun `loads catalog values equivalent to MVP fixture`() {
        val catalog = MvpCatalogJsonParser.parse(assetFile.readText())

        assertThat(catalog.defaultMeasureProfile).isEqualTo(MvpIngredientCatalog.defaultMeasureProfile)
        assertThat(catalog.ingredient("honey")).isEqualTo(MvpIngredientCatalog.ingredient("honey"))
        assertThat(catalog.directEquivalence("table_salt", CulinaryUnit.Tablespoon))
            .isEqualTo(MvpIngredientCatalog.directEquivalence("table_salt", CulinaryUnit.Tablespoon))
        assertThat(catalog.derivedEquivalence("white_sugar", CulinaryUnit.Tablespoon))
            .isEqualTo(MvpIngredientCatalog.derivedEquivalence("white_sugar", CulinaryUnit.Tablespoon))
        assertThat(catalog.labelApproximation("wheat_flour", CulinaryUnit.Cup))
            .isEqualTo(MvpIngredientCatalog.labelApproximation("wheat_flour", CulinaryUnit.Cup))
        assertThat(catalog.shouldPreserveVolumeToMass("cornstarch")).isTrue()
    }

    @Test
    fun `matches reviewed seed file exactly`() {
        assertThat(assetFile.readText()).isEqualTo(seedFile.readText())
    }

    @Test
    fun `finds aliases with simple normalization across supported languages`() {
        val catalog = MvpCatalogJsonParser.parse(assetFile.readText())

        assertThat(catalog.findByAlias("  Açucar  ", "pt")?.id).isEqualTo("white_sugar")
        assertThat(catalog.findByAlias("azúcar", "es")?.id).isEqualTo("white_sugar")
        assertThat(catalog.findByAlias("ALL PURPOSE FLOUR", "en")?.id).isEqualTo("all_purpose_flour")
        assertThat(catalog.findByAlias("all-purpose flour")?.id).isEqualTo("all_purpose_flour")
        assertThat(catalog.findByAlias("farinha de trigo aproximadamente", "pt")?.id).isEqualTo("wheat_flour")
    }

    @Test
    fun `returns null for unknown aliases and wrong language`() {
        val catalog = MvpCatalogJsonParser.parse(assetFile.readText())

        assertThat(catalog.findByAlias("fermento")).isNull()
        assertThat(catalog.findByAlias("honey", "pt")).isNull()
    }
}
