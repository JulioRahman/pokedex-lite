package com.juliorahman.pokedex.di

import android.content.Context
import androidx.room.Room
import com.juliorahman.pokedex.core.data.local.CouchbaseManager
import com.juliorahman.pokedex.core.data.local.dao.UserDao
import com.juliorahman.pokedex.core.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "pokedex_db",
        ).build()
    }

    @Provides
    @Singleton
    fun provideCouchbaseManager(@ApplicationContext context: Context): CouchbaseManager {
        return CouchbaseManager(context)
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }
}
