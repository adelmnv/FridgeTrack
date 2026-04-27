package com.fridgetrack.core.data.di

import com.fridgetrack.core.data.repository.GroceryRepositoryImpl
import com.fridgetrack.core.data.repository.ProductRepositoryImpl
import com.fridgetrack.core.data.repository.RecipeRepositoryImpl
import com.fridgetrack.core.data.repository.UserPreferencesRepositoryImpl
import com.fridgetrack.core.domain.repository.GroceryRepository
import com.fridgetrack.core.domain.repository.ProductRepository
import com.fridgetrack.core.domain.repository.RecipeRepository
import com.fridgetrack.core.domain.repository.UserPreferencesRepository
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
    abstract fun bindProductRepository(
        impl: ProductRepositoryImpl
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindRecipeRepository(
        impl: RecipeRepositoryImpl
    ): RecipeRepository

    @Binds
    @Singleton
    abstract fun bindGroceryRepository(
        impl: GroceryRepositoryImpl
    ): GroceryRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository
}