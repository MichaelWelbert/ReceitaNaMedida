package br.com.receitanamedida.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import br.com.receitanamedida.core.data.history.RoomConversionHistoryRepository
import br.com.receitanamedida.core.data.preferences.AndroidPreferencesRepository
import br.com.receitanamedida.core.data.preferences.DataStoreDraftRepository
import br.com.receitanamedida.core.database.ReceitaNaMedidaDatabase
import br.com.receitanamedida.core.database.dao.ConversionHistoryDao
import br.com.receitanamedida.core.domain.repository.ConversionHistoryRepository
import br.com.receitanamedida.core.domain.repository.DraftRepository
import br.com.receitanamedida.core.domain.repository.PreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PersistenceModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): ReceitaNaMedidaDatabase = Room.databaseBuilder(
        context,
        ReceitaNaMedidaDatabase::class.java,
        "receita_na_medida.db",
    ).build()

    @Provides
    fun provideConversionHistoryDao(
        database: ReceitaNaMedidaDatabase,
    ): ConversionHistoryDao = database.conversionHistoryDao()

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create {
        context.preferencesDataStoreFile("receita_na_medida.preferences_pb")
    }

    @Provides
    @Singleton
    fun provideConversionHistoryRepository(
        dao: ConversionHistoryDao,
    ): ConversionHistoryRepository = RoomConversionHistoryRepository(dao)

    @Provides
    @Singleton
    fun providePreferencesRepository(
        dataStore: DataStore<Preferences>,
    ): PreferencesRepository = AndroidPreferencesRepository(dataStore)

    @Provides
    @Singleton
    fun provideDraftRepository(
        dataStore: DataStore<Preferences>,
    ): DraftRepository = DataStoreDraftRepository(dataStore)
}
