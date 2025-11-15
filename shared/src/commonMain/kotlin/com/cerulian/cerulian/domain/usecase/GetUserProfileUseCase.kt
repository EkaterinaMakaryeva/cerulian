package com.cerulian.cerulian.domain.usecase

import com.cerulian.cerulian.domain.model.UserProfile
import com.cerulian.cerulian.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case for retrieving user profile
 * Returns a Flow for reactive updates
 *
 * Single Responsibility: Read user profile data
 */
class GetUserProfileUseCase(
    private val userProfileRepository: UserProfileRepository
) {
    operator fun invoke(): Flow<UserProfile?> =
        userProfileRepository.getUserProfile()
}
