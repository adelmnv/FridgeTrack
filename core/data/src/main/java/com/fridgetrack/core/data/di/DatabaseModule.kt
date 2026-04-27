package com.fridgetrack.core.data.di

import android.content.Context
import androidx.room.Room
import com.fridgetrack.core.data.local.FridgeTrackDatabase
import com.fridgetrack.core.data.local.dao.GroceryDao
import com.fridgetrack.core.data.local.dao.ProductDao
import com.fridgetrack.core.data.local.dao.RecipeDao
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
    fun provideDatabase(@ApplicationContext context: Context): FridgeTrackDatabase =
        Room.databaseBuilder(
            context,
            FridgeTrackDatabase::class.java,
            "fridgetrack.db"
        ).build()

    @Provides
    fun provideProductDao(db: FridgeTrackDatabase): ProductDao = db.productDao()

    @Provides
    fun provideRecipeDao(db: FridgeTrackDatabase): RecipeDao = db.recipeDao()

    @Provides
    fun provideGroceryDao(db: FridgeTrackDatabase): GroceryDao = db.groceryDao()
}