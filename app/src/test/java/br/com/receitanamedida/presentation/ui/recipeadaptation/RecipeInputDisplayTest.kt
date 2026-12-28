package br.com.receitanamedida.presentation.ui.recipeadaptation

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RecipeInputDisplayTest {
    private val limit = 8000

    @Test
    fun `contador fica escondido abaixo de 75 por cento`() {
        assertThat(RecipeInputDisplay.shouldShowCounter(5999, limit)).isFalse()
    }

    @Test
    fun `contador aparece a partir de 75 por cento`() {
        assertThat(RecipeInputDisplay.shouldShowCounter(6000, limit)).isTrue()
    }

    @Test
    fun `o ponto de aparicao acompanha o limite`() {
        assertThat(RecipeInputDisplay.shouldShowCounter(3000, 4000)).isTrue()
        assertThat(RecipeInputDisplay.shouldShowCounter(2999, 4000)).isFalse()
    }

    @Test
    fun `exatamente no limite nao e excesso`() {
        assertThat(RecipeInputDisplay.isOverLimit(8000, limit)).isFalse()
        assertThat(RecipeInputDisplay.isOverLimit(8001, limit)).isTrue()
    }

    @Test
    fun `campo vazio nao permite enviar`() {
        assertThat(RecipeInputDisplay.canSubmit(0, limit)).isFalse()
    }

    @Test
    fun `entrada acima do limite nao permite enviar`() {
        assertThat(RecipeInputDisplay.canSubmit(8001, limit)).isFalse()
    }

    @Test
    fun `entrada dentro do limite permite enviar`() {
        assertThat(RecipeInputDisplay.canSubmit(1, limit)).isTrue()
        assertThat(RecipeInputDisplay.canSubmit(8000, limit)).isTrue()
    }

    @Test
    fun `sem saldo conhecido nao avisa`() {
        assertThat(RecipeInputDisplay.shouldWarnLowBalance(null)).isFalse()
    }

    @Test
    fun `avisa quando restam duas ou menos`() {
        assertThat(RecipeInputDisplay.shouldWarnLowBalance(2)).isTrue()
        assertThat(RecipeInputDisplay.shouldWarnLowBalance(0)).isTrue()
    }

    @Test
    fun `nao avisa com folga`() {
        assertThat(RecipeInputDisplay.shouldWarnLowBalance(3)).isFalse()
    }
}
