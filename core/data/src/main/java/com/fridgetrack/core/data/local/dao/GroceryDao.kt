package com.fridgetrack.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fridgetrack.core.data.local.entity.GroceryItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GroceryDao {

    @Query("SELECT * FROM grocery_items ORDER BY isChecked ASC, addedAt DESC")
    fun getAllGroceryItems(): Flow<List<GroceryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroceryItem(item: GroceryItemEntity): Long

    @Query("UPDATE grocery_items SET isChecked = NOT isChecked WHERE id = :itemId")
    suspend fun toggleItemChecked(itemId: Long)

    @Query("DELETE FROM grocery_items WHERE id = :id")
    suspend fun deleteGroceryItem(id: Long)

    @Query("DELETE FROM grocery_items WHERE isChecked = 1")
    suspend fun deleteAllCheckedItems()
}