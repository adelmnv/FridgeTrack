package com.fridgetrack.core.data.repository

import com.fridgetrack.core.data.local.dao.RecipeDao
import com.fridgetrack.core.data.mapper.toDomain
import com.fridgetrack.core.data.mapper.toEntity
import com.fridgetrack.core.data.remote.ai.AiRecipeService
import com.fridgetrack.core.domain.model.Recipe
import com.fridgetrack.core.domain.model.RecipeDifficulty
import com.fridgetrack.core.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RecipeRepositoryImpl @Inject constructor(
    private val recipeDao: RecipeDao,
    private val aiService: AiRecipeService
) : RecipeRepository {

    override fun getFavouriteRecipes(): Flow<List<Recipe>> =
        recipeDao.getFavouriteRecipes().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun saveRecipe(recipe: Recipe): Long =
        recipeDao.insertRecipe(recipe.toEntity())

    override suspend fun toggleFavourite(recipeId: Long) =
        recipeDao.toggleFavourite(recipeId)

    override suspend fun deleteRecipe(recipeId: Long) =
        recipeDao.deleteRecipe(recipeId)

    override suspend fun generateRecipe(
        availableIngredients: List<String>,
        prioritizeExpiring: Boolean,
        difficulty: RecipeDifficulty?,
        maxCookingTimeMinutes: Int?,
        feedback: String?
    ): Result<Recipe> = aiService.generateRecipe(
        availableIngredients = availableIngredients,
        prioritizeExpiring = prioritizeExpiring,
        difficulty = difficulty,
        maxCookingTimeMinutes = maxCookingTimeMinutes,
        feedback = feedback
    )
}