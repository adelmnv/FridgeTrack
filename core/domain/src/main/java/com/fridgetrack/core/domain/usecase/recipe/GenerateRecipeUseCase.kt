package com.fridgetrack.core.domain.usecase.recipe

import com.fridgetrack.core.domain.model.Recipe
import com.fridgetrack.core.domain.model.RecipeDifficulty
import com.fridgetrack.core.domain.repository.RecipeRepository
import javax.inject.Inject

class GenerateRecipeUseCase @Inject constructor(private val repository: RecipeRepository) {
    suspend operator fun invoke(
        availableIngredients: List<String>,
        prioritizeExpiring: Boolean = false,
        difficulty: RecipeDifficulty? = null,
        maxCookingTimeMinutes: Int? = null,
        feedback: String? = null
    ): Result<Recipe> = repository.generateRecipe(
        availableIngredients = availableIngredients,
        prioritizeExpiring = prioritizeExpiring,
        difficulty = difficulty,
        maxCookingTimeMinutes = maxCookingTimeMinutes,
        feedback = feedback
    )
}