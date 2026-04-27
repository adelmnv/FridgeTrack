package com.fridgetrack.core.domain.usecase.recipe

import com.fridgetrack.core.domain.model.Recipe
import com.fridgetrack.core.domain.repository.RecipeRepository
import javax.inject.Inject

class SaveRecipeUseCase @Inject constructor(
    private val repository: RecipeRepository
) {
    suspend operator fun invoke(recipe: Recipe): Long =
        repository.saveRecipe(recipe)
}