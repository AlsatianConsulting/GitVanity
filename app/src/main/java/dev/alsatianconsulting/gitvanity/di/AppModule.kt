package dev.alsatianconsulting.gitvanity.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.alsatianconsulting.gitvanity.data.local.AppDatabase
import dev.alsatianconsulting.gitvanity.data.local.dao.CachedApiDataDao
import dev.alsatianconsulting.gitvanity.data.local.dao.SavedRepoDao
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "gitvanity_prefs")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.dataStore

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "gitvanity_db")
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideSavedRepoDao(db: AppDatabase): SavedRepoDao = db.savedRepoDao()

    @Provides
    fun provideCachedApiDataDao(db: AppDatabase): CachedApiDataDao = db.cachedApiDataDao()
}
