package com.fridgetrack.core.domain.model

data class UserPreferences(
    val tastePref: List<TastePreference> = emptyList(),
    val expiryWarningDays: Int = 3,
    val notificationsEnabled: Boolean = true,
    val preferredCuisine: String = "",
    val allergies: String = "",
    val dislikedIngredients: String = "",
    val cookingSkillLevel: String = "Any"
)