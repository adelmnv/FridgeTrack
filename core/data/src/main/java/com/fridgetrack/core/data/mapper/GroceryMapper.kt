package com.fridgetrack.core.data.mapper

import com.fridgetrack.core.data.local.entity.GroceryItemEntity
import com.fridgetrack.core.domain.model.GroceryItem
import com.fridgetrack.core.domain.model.ProductCategory

fun GroceryItemEntity.toDomain(): GroceryItem = GroceryItem(
    id = id,
    name = name,
    quantity = quantity,
    unit = unit,
    isChecked = isChecked,
    category = runCatching {
        ProductCategory.valueOf(category)
    }.getOrDefault(ProductCategory.OTHER),
    addedAt = addedAt
)

fun GroceryItem.toEntity(): GroceryItemEntity = GroceryItemEntity(
    id = id,
    name = name,
    quantity = quantity,
    unit = unit,
    isChecked = isChecked,
    category = category.name,
    addedAt = addedAt
)