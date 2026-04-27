package com.fridgetrack.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grocery_items")
data class GroceryItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val quantity: Int = 1,
    val unit: String = "pcs",
    val isChecked: Boolean = false,
    val category: String,
    val addedAt: Long = System.currentTimeMillis()
)