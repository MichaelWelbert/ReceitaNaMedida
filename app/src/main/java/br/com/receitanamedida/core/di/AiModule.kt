package br.com.receitanamedida.core.di

import android.content.Context
import br.com.receitanamedida.BuildConfig
import br.com.receitanamedida.core.ai.client.AndroidNetworkMonitor
import br.com.receitanamedida.core.ai.client.AnonymousAuthenticator
import br.com.receitanamedida.core.ai.client.FirebaseAnonymousAuthGateway
import br.com.receitanamedida.core.ai.client.FirebaseCallableInvoker
import br.com.receitanamedida.core.ai.client.FunctionsRecipeAiClient
import br.com.receitanamedida.core.ai.client.NetworkMonitor
import br.com.receitanamedida.core.ai.client.RecipeAiClient
import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.functions
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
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
    fun provideNetworkMonitor(
        @ApplicationContext context: Context,
    ): NetworkMonitor = AndroidNetworkMonitor(context)

    @Provides
    @Singleton
    fun provideAnonymousAuthenticator(): AnonymousAuthenticator =
        AnonymousAuthenticator(FirebaseAnonymousAuthGateway(Firebase.auth))

    @Provides
    @Singleton
    fun provideRecipeAiClient(
        validator: StructuredRecipeValidator,
        functions: FirebaseFunctions,
        authenticator: AnonymousAuthenticator,
    ): RecipeAiClient = FunctionsRecipeAiClient(
        invoker = FirebaseCallableInvoker(functions, authenticator),
        validator = validator,
    )
}
