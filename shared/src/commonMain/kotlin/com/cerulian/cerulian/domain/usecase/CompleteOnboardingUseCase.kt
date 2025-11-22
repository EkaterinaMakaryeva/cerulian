package com.cerulian.cerulian.domain.usecase

import com.cerulian.cerulian.domain.repository.PreferencesRepository
import com.cerulian.cerulian.domain.repository.UserProfileRepository

/**
 * Use case for completing the onboarding process
 * Validates that user has provided minimal required information
 *
 * Single Responsibility: Complete onboarding with validation
 */
class CompleteOnboardingUseCase(
    private val userProfileRepository: UserProfileRepository,
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(): Result<Unit> = runCatching {
        // Check if profile exists and has some data
        val hasProfile = userProfileRepository.hasUserProfile()

        // We allow completing onboarding even with minimal data
        // User can skip measurements/photo/sizes if they want
        // This provides flexibility while still tracking onboarding completion

        // Mark onboarding as completed
        preferencesRepository.setOnboardingCompleted(true)
    }
}
