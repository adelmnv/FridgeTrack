package com.fridgetrack.core.data.repository

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fridgetrack.core.domain.model.TastePreference
import com.fridgetrack.core.domain.model.UserPreferences
import com.fridgetrack.core.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.userPreferencesDataStore by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : UserPreferencesRepository {

    private object Keys {
        val tastePreferences = stringPreferencesKey("taste_preferences")
        val expiryWarningDays = intPreferencesKey("expiry_warning_days")
        val notificationsEnabled = booleanPreferencesKey("notifications_enabled")
        val preferredCuisine = stringPreferencesKey("preferred_cuisine")
        val allergies = stringPreferencesKey("allergies")
        val dislikedIngredients = stringPreferencesKey("disliked_ingredients")
        val cookingSkillLevel = stringPreferencesKey("cooking_skill_level")
    }

    override fun getUserPreferences(): Flow<UserPreferences> {
        return context.userPreferencesDataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences())
                else throw exception
            }
            .map { preferences -> preferences.toDomain() }
    }

    override suspend fun updatePreferences(preferences: UserPreferences) {
        context.userPreferencesDataStore.edit { mutablePrefs ->
            mutablePrefs[Keys.tastePreferences] =
                preferences.tastePref.joinToString(",") { it.name }
            mutablePrefs[Keys.expiryWarningDays] = preferences.expiryWarningDays
            mutablePrefs[Keys.notificationsEnabled] = preferences.notificationsEnabled
            mutablePrefs[Keys.preferredCuisine] = preferences.preferredCuisine
            mutablePrefs[Keys.allergies] = preferences.allergies
            mutablePrefs[Keys.dislikedIngredients] = preferences.dislikedIngredients
            mutablePrefs[Keys.cookingSkillLevel] = preferences.cookingSkillLevel
        }
    }

    private fun Preferences.toDomain(): UserPreferences {
        val tastes = this[Keys.tastePreferences]
            .orEmpty()
            .split(",")
            .mapNotNull { raw ->
                runCatching { TastePreference.valueOf(raw) }.getOrNull()
            }

        return UserPreferences(
            tastePref = tastes,
            expiryWarningDays = this[Keys.expiryWarningDays] ?: 3,
            notificationsEnabled = this[Keys.notificationsEnabled] ?: true,
            preferredCuisine = this[Keys.preferredCuisine].orEmpty(),
            allergies = this[Keys.allergies].orEmpty(),
            dislikedIngredients = this[Keys.dislikedIngredients].orEmpty(),
            cookingSkillLevel = this[Keys.cookingSkillLevel] ?: "Any"
        )
    }
}