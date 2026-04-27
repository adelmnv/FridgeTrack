package com.fridgetrack.core.domain.model

import java.time.LocalDate

data class Product(
    val id: Long = 0,
    val name: String,
    val barcode: String? = null,
    val imageUrl: String? = null,
    val quantity: Int = 1,
    val unit: String = "pcs",
    val expiryDate: LocalDate,
    val category: ProductCategory = ProductCategory.OTHER,
    val addedDate: LocalDate = LocalDate.now(),
    val notes: String? = null
)