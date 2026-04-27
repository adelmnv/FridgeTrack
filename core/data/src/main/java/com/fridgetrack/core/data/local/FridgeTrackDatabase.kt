package com.fridgetrack.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fridgetrack.core.data.local.dao.GroceryDao
import com.fridgetrack.core.data.local.dao.ProductDao
import com.fridgetrack.core.data.local.dao.RecipeDao
import com.fridgetrack.core.data.local.entity.GroceryItemEntity
import com.fridgetrack.core.data.local.entity.ProductEntity
import com.fridgetrack.core.data.local.entity.RecipeEntity

@Database(
    entities = [
        ProductEntity::class,
        RecipeEntity::class,
        GroceryItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FridgeTrackDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun recipeDao(): RecipeDao
    abstract fun groceryDao(): GroceryDao
}