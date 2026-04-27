package com.fridgetrack.core.domain.repository

import com.fridgetrack.core.domain.model.GroceryItem
import kotlinx.coroutines.flow.Flow

interface GroceryRepository {

    fun getAllGroceryItems(): Flow<List<GroceryItem>>

    suspend fun addGroceryItem(item: GroceryItem): Long

    suspend fun toggleItemChecked(itemId: Long)

    suspend fun deleteGroceryItem(itemId: Long)

    suspend fun deleteAllCheckedItems()
}