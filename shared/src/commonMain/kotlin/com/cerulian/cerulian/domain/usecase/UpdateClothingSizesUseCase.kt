package com.cerulian.cerulian.domain.usecase

import com.cerulian.cerulian.domain.model.ClothingSizes
import com.cerulian.cerulian.domain.repository.UserProfileRepository

/**
 * Use case for updating clothing sizes
 *
 * Single Responsibility: Update clothing sizes
 */
class UpdateClothingSizesUseCase(
    private val userProfileRepository: UserProfileRepository
) {
    suspend operator fun invoke(sizes: ClothingSizes): Result<Unit> = runCatching {
        userProfileRepository.updateUserProfile { currentProfile ->
            currentProfile.copy(
                sizes = sizes,
                updatedAt = System.currentTimeMillis()
            )
        }
    }
}
