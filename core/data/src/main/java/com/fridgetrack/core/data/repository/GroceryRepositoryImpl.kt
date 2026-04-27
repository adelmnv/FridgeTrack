package com.fridgetrack.core.data.repository

import com.fridgetrack.core.data.local.dao.GroceryDao
import com.fridgetrack.core.data.mapper.toDomain
import com.fridgetrack.core.data.mapper.toEntity
import com.fridgetrack.core.domain.model.GroceryItem
import com.fridgetrack.core.domain.repository.GroceryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GroceryRepositoryImpl @Inject constructor(
    private val groceryDao: GroceryDao
) : GroceryRepository {

    override fun getAllGroceryItems(): Flow<List<GroceryItem>> =
        groceryDao.getAllGroceryItems().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun addGroceryItem(item: GroceryItem): Long =
        groceryDao.insertGroceryItem(item.toEntity())

    override suspend fun toggleItemChecked(itemId: Long) =
        groceryDao.toggleItemChecked(itemId)

    override suspend fun deleteGroceryItem(itemId: Long) =
        groceryDao.deleteGroceryItem(itemId)

    override suspend fun deleteAllCheckedItems() =
        groceryDao.deleteAllCheckedItems()
}