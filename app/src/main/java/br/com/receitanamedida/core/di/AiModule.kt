package br.com.receitanamedida.core.di

import br.com.receitanamedida.BuildConfig
import br.com.receitanamedida.core.ai.client.FirebaseCallableInvoker
import br.com.receitanamedida.core.ai.client.FunctionsRecipeAiClient
import br.com.receitanamedida.core.ai.client.HttpRecipeAiClient
import br.com.receitanamedida.core.ai.client.RecipeAiClient
import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator
import com.google.firebase.Firebase
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.functions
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
    fun provideFirebaseFunctions(): FirebaseFunctions =
        Firebase.functions("southamerica-east1").apply {
            if (BuildConfig.USE_FUNCTIONS_EMULATOR) {
                // 10.0.2.2 e o localhost da maquina visto de dentro do emulador Android.
                useEmulator("10.0.2.2", 5001)
            }
        }

    @Provides
    @Singleton
    fun provideRecipeAiClient(
        validator: StructuredRecipeValidator,
        functions: FirebaseFunctions,
    ): RecipeAiClient =
        if (BuildConfig.USE_CLOUD_FUNCTIONS) {
            FunctionsRecipeAiClient(
                invoker = FirebaseCallableInvoker(functions),
                validator = validator,
            )
        } else {
            HttpRecipeAiClient(
                baseUrl = BuildConfig.RECIPE_AI_BASE_URL,
                validator = validator,
            )
        }
}
