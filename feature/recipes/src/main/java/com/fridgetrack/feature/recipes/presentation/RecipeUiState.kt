package com.fridgetrack.feature.recipes.presentation

import com.fridgetrack.core.domain.model.Recipe
import com.fridgetrack.core.domain.model.RecipeDifficulty

data class RecipeUiState(
    val isGenerating: Boolean = false,
    val currentRecipe: Recipe? = null,
    val favouriteRecipes: List<Recipe> = emptyList(),
    val selectedTab: RecipeTab = RecipeTab.GENERATE,
    val selectedDifficulty: RecipeDifficulty? = null,
    val maxCookingTime: Int? = null,
    val prioritizeExpiring: Boolean = true,
    val selectedMealType: MealType? = null,   // add this
    val feedbackText: String = "",
    val showFeedbackInput: Boolean = false,
    val error: String? = null
)

enum class RecipeTab(val displayName: String) {
    GENERATE("Generate"),
    FAVOURITES("Favourites")
}

// Add this new enum
enum class MealType(val displayName: String, val emoji: String) {
    BREAKFAST("Breakfast", "🌅"),
    LUNCH("Lunch", "☀️"),
    DINNER("Dinner", "🌙"),
    SNACK("Snack", "🍎")
}