package com.fridgetrack.feature.profile.presentation

import com.fridgetrack.core.domain.model.TastePreference

data class UserPreferencesUiState(
    val tastePreferences: Set<TastePreference> = emptySet(),
    val expiryWarningDays: Int = 3,
    val notificationsEnabled: Boolean = true,
    val preferredCuisine: String = "",
    val allergies: String = "",
    val dislikedIngredients: String = "",
    val cookingSkillLevel: String = "Any",
    val isSaving: Boolean = false,
    val message: String? = null
)
