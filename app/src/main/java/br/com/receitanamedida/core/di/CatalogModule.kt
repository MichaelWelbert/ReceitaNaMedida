package br.com.receitanamedida.core.di

import android.content.Context
import br.com.receitanamedida.core.data.catalog.AssetIngredientRepository
import br.com.receitanamedida.core.domain.catalog.IngredientCatalog
import br.com.receitanamedida.core.domain.conversion.ConversionEngine
import br.com.receitanamedida.core.domain.repository.IngredientRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CatalogModule {
    @Provides
    @Singleton
    fun provideIngredientRepository(
        @ApplicationContext context: Context,
    ): IngredientRepository = AssetIngredientRepository.load(context)

    @Provides
    fun provideIngredientCatalog(
        repository: IngredientRepository,
    ): IngredientCatalog = repository

    @Provides
    fun provideConversionEngine(
        catalog: IngredientCatalog,
    ): ConversionEngine = ConversionEngine(catalog)
}
