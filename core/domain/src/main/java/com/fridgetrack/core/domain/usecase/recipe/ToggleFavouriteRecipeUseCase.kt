package com.fridgetrack.core.domain.usecase.recipe

import com.fridgetrack.core.domain.repository.RecipeRepository
import javax.inject.Inject

class ToggleFavouriteRecipeUseCase @Inject constructor(private val repository: RecipeRepository) {
    suspend operator fun invoke(recipeId: Long) = repository.toggleFavourite(recipeId)
}