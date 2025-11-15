package com.cerulian.cerulian.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.cerulian.cerulian.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementation of PreferencesRepository using DataStore
 * Provides type-safe access to app preferences
 */
class PreferencesRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : PreferencesRepository {

    private companion object {
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_BLUR_FACE_ENABLED = booleanPreferencesKey("blur_face_enabled")
    }

    override val isOnboardingCompleted: Flow<Boolean> =
        dataStore.data.map { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] ?: false
        }

    override val isBlurFaceEnabled: Flow<Boolean> =
        dataStore.data.map { preferences ->
            preferences[KEY_BLUR_FACE_ENABLED] ?: false
        }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    override suspend fun setBlurFaceEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_BLUR_FACE_ENABLED] = enabled
        }
    }

    override suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}
