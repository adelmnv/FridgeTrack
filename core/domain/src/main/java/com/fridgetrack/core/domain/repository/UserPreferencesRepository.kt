package com.fridgetrack.core.domain.repository

import com.fridgetrack.core.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {

    fun getUserPreferences(): Flow<UserPreferences>

    suspend fun updatePreferences(preferences: UserPreferences)
}