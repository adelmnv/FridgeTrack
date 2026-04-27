package com.fridgetrack.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgetrack.core.domain.model.TastePreference
import com.fridgetrack.core.domain.model.UserPreferences
import com.fridgetrack.core.domain.usecase.preferences.GetUserPreferencesUseCase
import com.fridgetrack.core.domain.usecase.preferences.UpdateUserPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class UserPreferencesViewModel @Inject constructor(
    getUserPreferences: GetUserPreferencesUseCase,
    private val updateUserPreferences: UpdateUserPreferencesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserPreferencesUiState())
    val uiState: StateFlow<UserPreferencesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getUserPreferences().collect { prefs ->
                _uiState.update {
                    it.copy(
                        tastePreferences = prefs.tastePref.toSet(),
                        expiryWarningDays = prefs.expiryWarningDays,
                        notificationsEnabled = prefs.notificationsEnabled,
                        preferredCuisine = prefs.preferredCuisine,
                        allergies = prefs.allergies,
                        dislikedIngredients = prefs.dislikedIngredients,
                        cookingSkillLevel = prefs.cookingSkillLevel
                    )
                }
            }
        }
    }

    fun onTastePreferenceToggled(value: TastePreference) {
        _uiState.update { current ->
            val next = current.tastePreferences.toMutableSet()
            if (!next.add(value)) next.remove(value)
            current.copy(tastePreferences = next)
        }
    }

    fun onExpiryWarningDaysChanged(days: Int) {
        _uiState.update { it.copy(expiryWarningDays = days.coerceIn(1, 14)) }
    }

    fun onNotificationsEnabledChanged(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun onPreferredCuisineChanged(value: String) {
        _uiState.update { it.copy(preferredCuisine = value) }
    }

    fun onAllergiesChanged(value: String) {
        _uiState.update { it.copy(allergies = value) }
    }

    fun onDislikedIngredientsChanged(value: String) {
        _uiState.update { it.copy(dislikedIngredients = value) }
    }

    fun onSkillLevelChanged(value: String) {
        _uiState.update { it.copy(cookingSkillLevel = value) }
    }

    fun savePreferences() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, message = null) }
            runCatching {
                val current = _uiState.value
                updateUserPreferences(
                    UserPreferences(
                        tastePref = current.tastePreferences.toList(),
                        expiryWarningDays = current.expiryWarningDays,
                        notificationsEnabled = current.notificationsEnabled,
                        preferredCuisine = current.preferredCuisine.trim(),
                        allergies = current.allergies.trim(),
                        dislikedIngredients = current.dislikedIngredients.trim(),
                        cookingSkillLevel = current.cookingSkillLevel
                    )
                )
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, message = "Preferences saved") }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        message = "Failed to save preferences: ${error.message}"
                    )
                }
            }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }
}
