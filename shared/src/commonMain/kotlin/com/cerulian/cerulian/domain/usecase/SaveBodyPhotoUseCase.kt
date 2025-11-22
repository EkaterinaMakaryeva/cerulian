package com.cerulian.cerulian.domain.usecase

import com.cerulian.cerulian.domain.repository.ImageStorageRepository
import com.cerulian.cerulian.domain.repository.PreferencesRepository
import com.cerulian.cerulian.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.first

/**
 * Use case for saving body photo
 * Handles image storage and profile update
 *
 * Single Responsibility: Save body photo with blur preference
 */
class SaveBodyPhotoUseCase(
    private val imageStorageRepository: ImageStorageRepository,
    private val userProfileRepository: UserProfileRepository,
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(imageData: ByteArray): Result<String> = runCatching {
        // Get blur face preference
        val blurFace = preferencesRepository.isBlurFaceEnabled.first()

        // Save photo
        val photoPath = imageStorageRepository.saveBodyPhoto(imageData, blurFace)
            ?: throw IllegalStateException("Failed to save body photo")

        // Update profile with photo path
        userProfileRepository.updateUserProfile { currentProfile ->
            currentProfile.copy(
                bodyPhotoPath = photoPath,
                blurFaceEnabled = blurFace,
                updatedAt = System.currentTimeMillis()
            )
        }

        photoPath
    }
}
