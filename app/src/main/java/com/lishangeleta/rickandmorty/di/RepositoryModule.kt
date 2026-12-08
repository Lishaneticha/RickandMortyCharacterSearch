package com.lishangeleta.rickandmorty.di

import com.lishangeleta.rickandmorty.data.repository.CharacterRepositoryImpl
import com.lishangeleta.rickandmorty.data.repository.CharacterRepository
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
    abstract fun bindCharacterRepository(repository: CharacterRepositoryImpl): CharacterRepository
}
