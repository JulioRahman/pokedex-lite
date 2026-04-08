package com.juliorahman.pokedex.di

import com.juliorahman.pokedex.core.data.repository.AuthRepositoryImpl
import com.juliorahman.pokedex.core.data.repository.PokemonRepositoryImpl
import com.juliorahman.pokedex.core.domain.repository.AuthRepository
import com.juliorahman.pokedex.core.domain.repository.PokemonRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPokemonRepository(impl: PokemonRepositoryImpl): PokemonRepository
}
