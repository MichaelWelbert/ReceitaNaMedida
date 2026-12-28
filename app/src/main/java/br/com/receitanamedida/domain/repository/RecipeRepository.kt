package br.com.receitanamedida.domain.repository

import br.com.receitanamedida.domain.model.MeasurementProfileId
import br.com.receitanamedida.domain.model.QuickConversionInput
import br.com.receitanamedida.domain.model.RecipeAiResult

interface RecipeRepository {
    suspend fun convert(input: QuickConversionInput, languageTag: String): RecipeAiResult
    suspend fun adapt(input: String, languageTag: String, profileId: MeasurementProfileId?): RecipeAiResult
}
