package com.fridgetrack.feature.recipes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgetrack.core.domain.model.ExpiryStatus
import com.fridgetrack.core.domain.model.Recipe
import com.fridgetrack.core.domain.model.RecipeDifficulty
import com.fridgetrack.core.domain.model.UserPreferences
import com.fridgetrack.core.domain.usecase.product.GetAllProductsUseCase
import com.fridgetrack.core.domain.usecase.preferences.GetUserPreferencesUseCase
import com.fridgetrack.core.domain.usecase.recipe.GenerateRecipeUseCase
import com.fridgetrack.core.domain.usecase.recipe.GetFavouriteRecipesUseCase
import com.fridgetrack.core.domain.usecase.recipe.SaveRecipeUseCase
import com.fridgetrack.core.domain.usecase.recipe.ToggleFavouriteRecipeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val getAllProducts: GetAllProductsUseCase,
    private val getUserPreferences: GetUserPreferencesUseCase,
    private val generateRecipe: GenerateRecipeUseCase,
    private val getFavouriteRecipes: GetFavouriteRecipesUseCase,
    private val toggleFavourite: ToggleFavouriteRecipeUseCase,
    private val saveRecipe: SaveRecipeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeUiState())
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    // Keep products in memory to pass to AI
    private var currentProducts = emptyList<com.fridgetrack.core.domain.model.Product>()
    private var userPreferences: UserPreferences = UserPreferences()

    init {
        loadProducts()
        loadPreferences()
        loadFavourites()
    }

    fun onMealTypeSelected(mealType: MealType?) =
        _uiState.update { it.copy(selectedMealType = mealType) }

    private fun loadProducts() {
        getAllProducts()
            .onEach { products -> currentProducts = products }
            .catch { }
            .launchIn(viewModelScope)
    }

    private fun loadPreferences() {
        getUserPreferences()
            .onEach { preferences -> userPreferences = preferences }
            .catch { }
            .launchIn(viewModelScope)
    }

    private fun loadFavourites() {
        getFavouriteRecipes()
            .onEach { recipes ->
                _uiState.update { it.copy(favouriteRecipes = recipes) }
            }
            .catch { }
            .launchIn(viewModelScope)
    }

    fun onGenerateRecipe(feedback: String? = null) {
        if (currentProducts.isEmpty()) {
            _uiState.update {
                it.copy(error = "Add some products to your fridge first!")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGenerating = true,
                    error = null,
                    showFeedbackInput = false
                )
            }

            // Sort products — expiring first if prioritized
            val ingredients = if (_uiState.value.prioritizeExpiring) {
                currentProducts.sortedBy { it.expiryDate }
            } else {
                currentProducts
            }.map { product ->
                // Give AI useful context about each ingredient
                val status = ExpiryStatus.from(product.expiryDate)
                val expiryNote = when (status) {
                    ExpiryStatus.EXPIRED -> " (EXPIRED - avoid using)"
                    ExpiryStatus.EXPIRING_SOON -> " (expiring soon - prioritize)"
                    ExpiryStatus.FRESH -> ""
                }
                "${product.name} (${product.quantity} ${product.unit})$expiryNote"
            }

            val result = generateRecipe(
                availableIngredients = ingredients,
                prioritizeExpiring = _uiState.value.prioritizeExpiring,
                difficulty = _uiState.value.selectedDifficulty,
                maxCookingTimeMinutes = _uiState.value.maxCookingTime,
                feedback = buildString {
                    // Combine meal type with user feedback
                    _uiState.value.selectedMealType?.let {
                        appendLine("This recipe should be suitable for ${it.displayName.lowercase()}.")
                    }
                    if (userPreferences.preferredCuisine.isNotBlank()) {
                        appendLine("Preferred cuisine: ${userPreferences.preferredCuisine}.")
                    }
                    if (userPreferences.allergies.isNotBlank()) {
                        appendLine("Avoid allergens: ${userPreferences.allergies}.")
                    }
                    if (userPreferences.dislikedIngredients.isNotBlank()) {
                        appendLine("Avoid these ingredients: ${userPreferences.dislikedIngredients}.")
                    }
                    if (userPreferences.tastePref.isNotEmpty()) {
                        appendLine(
                            "Taste preferences: ${
                                userPreferences.tastePref.joinToString { it.displayName }
                            }."
                        )
                    }
                    if (userPreferences.cookingSkillLevel.isNotBlank() &&
                        userPreferences.cookingSkillLevel != "Any"
                    ) {
                        appendLine("Cooking skill level: ${userPreferences.cookingSkillLevel}.")
                    }
                    if (feedback != null) appendLine(feedback)
                }.trim().ifBlank { null }
            )

            result
                .onSuccess { recipe ->
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            currentRecipe = recipe
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            error = "Failed to generate recipe: ${error.message}"
                        )
                    }
                }
        }
    }

    fun onRegenerateWithFeedback() {
        val feedback = _uiState.value.feedbackText.trim()
        if (feedback.isBlank()) return
        onGenerateRecipe(feedback = feedback)
        _uiState.update { it.copy(feedbackText = "") }
    }

    fun onToggleFavourite(recipe: Recipe) {
        viewModelScope.launch {
            if (recipe.id == 0L) {
                // New recipe — save it as favourite immediately
                val savedId = saveRecipe(recipe.copy(isFavourite = true))
                _uiState.update {
                    it.copy(
                        currentRecipe = it.currentRecipe?.copy(
                            id = savedId,
                            isFavourite = true
                        )
                    )
                }
            } else {
                // Already saved — just toggle
                toggleFavourite(recipe.id)
                _uiState.update {
                    it.copy(
                        currentRecipe = it.currentRecipe?.copy(
                            isFavourite = !recipe.isFavourite
                        )
                    )
                }
            }
        }
    }

    fun onTabSelected(tab: RecipeTab) =
        _uiState.update { it.copy(selectedTab = tab) }

    fun onDifficultySelected(difficulty: RecipeDifficulty?) =
        _uiState.update { it.copy(selectedDifficulty = difficulty) }

    fun onCookingTimeSelected(minutes: Int?) =
        _uiState.update { it.copy(maxCookingTime = minutes) }

    fun onPrioritizeExpiringToggled() =
        _uiState.update { it.copy(prioritizeExpiring = !it.prioritizeExpiring) }

    fun onShowFeedbackInput() =
        _uiState.update { it.copy(showFeedbackInput = true) }

    fun onFeedbackTextChange(text: String) =
        _uiState.update { it.copy(feedbackText = text) }

    fun onErrorDismissed() =
        _uiState.update { it.copy(error = null) }
}