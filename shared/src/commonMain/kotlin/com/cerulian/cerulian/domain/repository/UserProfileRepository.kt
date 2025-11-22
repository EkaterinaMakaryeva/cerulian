package com.cerulian.cerulian.domain.repository

import com.cerulian.cerulian.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user profile data access
 * Following Repository Pattern and Dependency Inversion Principle
 */
interface UserProfileRepository {
    /**
     * Get the user profile as a Flow for reactive updates
     * Returns null if no profile exists yet
     */
    fun getUserProfile(): Flow<UserProfile?>

    /**
     * Save or update the user profile
     * @param profile The profile to save
     */
    suspend fun saveUserProfile(profile: UserProfile)

    /**
     * Update specific fields of the user profile
     * @param update Lambda that receives current profile and returns updated profile
     */
    suspend fun updateUserProfile(update: (UserProfile) -> UserProfile)

    /**
     * Delete all user profile data
     */
    suspend fun deleteUserProfile()

    /**
     * Check if a user profile exists
     */
    suspend fun hasUserProfile(): Boolean
}
