package com.fridgetrack.core.domain.model

data class GroceryItem(
    val id: Long = 0,
    val name: String,
    val quantity: Int = 1,
    val unit: String = "pcs",
    val isChecked: Boolean = false,
    val category: ProductCategory = ProductCategory.OTHER,
    val addedAt: Long = System.currentTimeMillis()
)