package com.cerulian.cerulian.domain.usecase

import com.cerulian.cerulian.domain.model.UserProfile
import com.cerulian.cerulian.domain.repository.UserProfileRepository

/**
 * Use case for saving or updating user profile
 * Updates the timestamp on save
 *
 * Single Responsibility: Persist user profile with business rules
 */
class SaveUserProfileUseCase(
    private val userProfileRepository: UserProfileRepository
) {
    suspend operator fun invoke(profile: UserProfile): Result<Unit> = runCatching {
        val updatedProfile = profile.copy(
            updatedAt = System.currentTimeMillis()
        )
        userProfileRepository.saveUserProfile(updatedProfile)
    }
}
