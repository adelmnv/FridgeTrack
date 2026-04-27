package com.fridgetrack.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val ingredients: String,     // stored as JSON string, we convert later
    val steps: String,           // stored as JSON string
    val cookingTimeMinutes: Int,
    val difficulty: String,
    val isFavourite: Boolean = false,
    val generatedAt: Long = System.currentTimeMillis()
)