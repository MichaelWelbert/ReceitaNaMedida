package br.com.receitanamedida.di

import br.com.receitanamedida.data.ads.DataStoreAdsSessionRepository
import br.com.receitanamedida.data.repository.FirebaseEntitlementRepository
import br.com.receitanamedida.data.repository.RecipeRepositoryImpl
import br.com.receitanamedida.domain.repository.AdsSessionRepository
import br.com.receitanamedida.domain.repository.ConversionHistoryRepository
import br.com.receitanamedida.domain.repository.EntitlementRepository
import br.com.receitanamedida.domain.repository.RecipeRepository
import br.com.receitanamedida.domain.usecase.recipe.AdaptRecipeUseCase
import br.com.receitanamedida.domain.usecase.recipe.ConvertIngredientUseCase
import br.com.receitanamedida.domain.usecase.recipe.SaveRecipeUseCase
import br.com.receitanamedida.domain.usecase.recipe.ScaleRecipeUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides
    fun sessions(impl: DataStoreAdsSessionRepository): AdsSessionRepository = impl

    @Provides
    fun recipes(impl: RecipeRepositoryImpl): RecipeRepository = impl

    @Provides
    fun entitlement(impl: FirebaseEntitlementRepository): EntitlementRepository = impl

    @Provides
    fun adaptRecipe(recipes: RecipeRepository) = AdaptRecipeUseCase(recipes)

    @Provides
    fun convertIngredient(recipes: RecipeRepository, history: ConversionHistoryRepository) =
        ConvertIngredientUseCase(recipes, history)

    @Provides
    fun scaleRecipe() = ScaleRecipeUseCase()

    @Provides
    fun saveRecipe(history: ConversionHistoryRepository, entitlement: EntitlementRepository) =
        SaveRecipeUseCase(history, entitlement)
}
