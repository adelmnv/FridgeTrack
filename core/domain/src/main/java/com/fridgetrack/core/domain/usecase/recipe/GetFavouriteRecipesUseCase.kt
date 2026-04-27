package com.fridgetrack.core.domain.usecase.recipe

import com.fridgetrack.core.domain.model.Recipe
import com.fridgetrack.core.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavouriteRecipesUseCase @Inject constructor(
    private val repository: RecipeRepository
) {
    operator fun invoke(): Flow<List<Recipe>> =
        repository.getFavouriteRecipes()
}