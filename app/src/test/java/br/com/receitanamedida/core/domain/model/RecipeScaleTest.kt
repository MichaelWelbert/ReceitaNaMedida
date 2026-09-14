package br.com.receitanamedida.core.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class RecipeScaleTest {
    @Test
    fun `allows approved multiplier presets`() {
        assertThat(RecipeScale.AllowedMultipliers).containsExactly(0.5, 1.0, 1.5, 2.0, 3.0)
        assertThat(RecipeScale.multiplier(1.5).factor).isEqualTo(1.5)
        assertThat(RecipeScale.multiplier(1.5).source).isEqualTo(RecipeScale.Source.Multiplier)
    }

    @Test
    fun `rejects unsupported multiplier`() {
        assertThrows(IllegalArgumentException::class.java) {
            RecipeScale.multiplier(4.0)
        }
    }

    @Test
    fun `calculates factor from yield`() {
        val scale = RecipeScale.yield(original = 4.0, desired = 8.0)

        assertThat(scale.factor).isEqualTo(2.0)
        assertThat(scale.source).isEqualTo(RecipeScale.Source.Yield)
    }

    @Test
    fun `rejects invalid yield values`() {
        assertThrows(IllegalArgumentException::class.java) {
            RecipeScale.yield(original = 0.0, desired = 8.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            RecipeScale.yield(original = 4.0, desired = 0.0)
        }
    }
}
