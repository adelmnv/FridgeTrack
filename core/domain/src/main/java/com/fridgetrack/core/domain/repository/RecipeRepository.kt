package com.fridgetrack.core.domain.repository

import com.fridgetrack.core.domain.model.Recipe
import com.fridgetrack.core.domain.model.RecipeDifficulty
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {

    fun getFavouriteRecipes(): Flow<List<Recipe>>

    suspend fun saveRecipe(recipe: Recipe): Long

    suspend fun toggleFavourite(recipeId: Long)

    suspend fun deleteRecipe(recipeId: Long)

    // Calls the AI (Gemini) and returns a generated recipe
    suspend fun generateRecipe(
        availableIngredients: List<String>,
        prioritizeExpiring: Boolean = false,
        difficulty: RecipeDifficulty? = null,
        maxCookingTimeMinutes: Int? = null,
        feedback: String? = null   // for "fix this" functionality
    ): Result<Recipe>
}