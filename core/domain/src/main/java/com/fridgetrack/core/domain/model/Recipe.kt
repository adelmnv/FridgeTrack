package com.fridgetrack.core.domain.model

data class Recipe(
    val id: Long = 0,
    val title: String,
    val description: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val cookingTimeMinutes: Int,
    val difficulty: RecipeDifficulty,
    val isFavourite: Boolean = false,
    val generatedAt: Long = System.currentTimeMillis()
)