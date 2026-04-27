package com.fridgetrack.core.data.mapper

import com.fridgetrack.core.data.local.entity.ProductEntity
import com.fridgetrack.core.domain.model.Product
import com.fridgetrack.core.domain.model.ProductCategory
import java.time.LocalDate

// Extension functions — called like entity.toDomain() or product.toEntity()

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    name = name,
    barcode = barcode,
    imageUrl = imageUrl,
    quantity = quantity,
    unit = unit,
    expiryDate = LocalDate.parse(expiryDate),
    category = runCatching {
        ProductCategory.valueOf(category)
    }.getOrDefault(ProductCategory.OTHER),
    addedDate = LocalDate.parse(addedDate),
    notes = notes
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    barcode = barcode,
    imageUrl = imageUrl,
    quantity = quantity,
    unit = unit,
    expiryDate = expiryDate.toString(),
    category = category.name,
    addedDate = addedDate.toString(),
    notes = notes
)