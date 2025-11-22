package com.cerulian.cerulian.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for app preferences and settings
 * Uses DataStore for persistence
 */
interface PreferencesRepository {
    /**
     * Check if onboarding has been completed
     */
    val isOnboardingCompleted: Flow<Boolean>

    /**
     * Check if face blurring is enabled for body photos
     */
    val isBlurFaceEnabled: Flow<Boolean>

    /**
     * Mark onboarding as completed
     * @param completed Whether onboarding is completed
     */
    suspend fun setOnboardingCompleted(completed: Boolean)

    /**
     * Enable or disable face blurring
     * @param enabled Whether face blurring should be enabled
     */
    suspend fun setBlurFaceEnabled(enabled: Boolean)

    /**
     * Clear all preferences (for testing or data reset)
     */
    suspend fun clearAll()
}
