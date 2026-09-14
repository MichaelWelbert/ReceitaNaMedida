package br.com.receitanamedida.core.di

import br.com.receitanamedida.BuildConfig
import br.com.receitanamedida.core.ai.client.HttpRecipeAiClient
import br.com.receitanamedida.core.ai.client.RecipeAiClient
import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {
    @Provides
    @Singleton
    fun provideStructuredRecipeValidator(): StructuredRecipeValidator =
        StructuredRecipeValidator()

    @Provides
    @Singleton
    fun provideRecipeAiClient(
        validator: StructuredRecipeValidator,
    ): RecipeAiClient = HttpRecipeAiClient(
        baseUrl = BuildConfig.RECIPE_AI_BASE_URL,
        validator = validator,
    )
}
