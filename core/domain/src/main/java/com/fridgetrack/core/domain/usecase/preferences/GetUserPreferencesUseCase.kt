package com.fridgetrack.core.domain.usecase.preferences

import com.fridgetrack.core.domain.model.UserPreferences
import com.fridgetrack.core.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserPreferencesUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> = repository.getUserPreferences()
}
