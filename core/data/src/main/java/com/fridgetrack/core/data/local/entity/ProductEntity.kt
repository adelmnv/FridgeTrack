package com.fridgetrack.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val barcode: String? = null,
    val imageUrl: String? = null,
    val quantity: Int = 1,
    val unit: String = "pcs",
    val expiryDate: String,      // stored as "2025-12-31" string, LocalDate doesn't work directly in Room
    val category: String,
    val addedDate: String,
    val notes: String? = null
)