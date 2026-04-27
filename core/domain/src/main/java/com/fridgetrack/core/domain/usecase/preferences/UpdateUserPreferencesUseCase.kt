package com.fridgetrack.core.domain.usecase.preferences

import com.fridgetrack.core.domain.model.UserPreferences
import com.fridgetrack.core.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class UpdateUserPreferencesUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(preferences: UserPreferences) {
        repository.updatePreferences(preferences)
    }
}
