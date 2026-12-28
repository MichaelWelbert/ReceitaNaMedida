package br.com.receitanamedida.presentation.ui.home

import br.com.receitanamedida.R
import org.junit.Assert.assertEquals
import org.junit.Test

class RecipeHomeComponentsTest {
    @Test
    fun `selects localized home logo for light and dark themes`() {
        assertEquals(R.drawable.home_logo_recipe_en_light, homeLogoResource("en-US", isDark = false))
        assertEquals(R.drawable.home_logo_recipe_en_dark, homeLogoResource("en", isDark = true))
        assertEquals(R.drawable.home_logo_recipe_es_light, homeLogoResource("es-ES", isDark = false))
        assertEquals(R.drawable.home_logo_recipe_es_dark, homeLogoResource("es", isDark = true))
        assertEquals(R.drawable.home_logo_recipe_pt_light, homeLogoResource("pt-BR", isDark = false))
        assertEquals(R.drawable.home_logo_recipe_pt_dark, homeLogoResource("pt", isDark = true))
    }

    @Test
    fun `falls back to portuguese logo for unsupported language`() {
        assertEquals(R.drawable.home_logo_recipe_pt_light, homeLogoResource("fr", isDark = false))
    }
}
