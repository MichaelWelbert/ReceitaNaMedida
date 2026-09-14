package br.com.receitanamedida.feature.recipeai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.receitanamedida.core.ai.client.RecipeAiClient
import br.com.receitanamedida.core.ai.model.AdaptedRecipe
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RecipeAiViewModel @Inject constructor(
    private val recipeAiClient: RecipeAiClient,
) : ViewModel() {
    private val mutableState = MutableStateFlow(RecipeAiUiState())
    val state: StateFlow<RecipeAiUiState> = mutableState.asStateFlow()

    fun updateQuickInput(text: String) {
        mutableState.update { it.copy(quickInput = text) }
    }

    fun updateRecipeInput(text: String) {
        mutableState.update { it.copy(recipeInput = text) }
    }

    fun updateTarget(target: String) {
        mutableState.update { it.copy(target = target) }
    }

    fun adaptQuickInput() {
        adapt(inputText = mutableState.value.quickInput)
    }

    fun adaptRecipeInput() {
        adapt(inputText = mutableState.value.recipeInput)
    }

    private fun adapt(inputText: String) {
        if (inputText.isBlank()) {
            mutableState.update { it.copy(errorMessage = "Informe uma receita ou item para converter.") }
            return
        }
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = recipeAiClient.adaptRecipe(
                    RecipeAiRequest(
                        inputText = inputText,
                        target = mutableState.value.target.apiValue,
                    ),
                )
            ) {
                is RecipeAiResult.Success -> mutableState.update {
                    it.copy(
                        isLoading = false,
                        adaptedRecipe = result.recipe,
                        errorMessage = null,
                    )
                }

                is RecipeAiResult.Failure -> mutableState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.message,
                    )
                }
            }
        }
    }
}

data class RecipeAiUiState(
    val quickInput: String = "1 e 1/2 xicara de farinha para gramas",
    val recipeInput: String = SampleRecipeInput,
    val target: String = "Gramas e ml",
    val isLoading: Boolean = false,
    val adaptedRecipe: AdaptedRecipe? = null,
    val errorMessage: String? = null,
)

private val String.apiValue: String
    get() = when (this) {
        "Manter como esta" -> "preserve"
        else -> "grams_and_ml"
    }

const val SampleRecipeInput = """
Bolo de chocolate simples

3 ovos
1 xicara e meia de acucar
1/2 xicara de oleo
1 xicara de leite
2 xicaras de farinha de trigo
1 colher de sopa de fermento
"""
