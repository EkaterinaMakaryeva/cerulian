package com.cerulian.cerulian.domain.usecase

import com.cerulian.cerulian.domain.model.BodyMeasurements
import com.cerulian.cerulian.domain.repository.UserProfileRepository

/**
 * Use case for updating body measurements
 * Validates measurements before saving
 *
 * Single Responsibility: Update body measurements with validation
 */
class UpdateBodyMeasurementsUseCase(
    private val userProfileRepository: UserProfileRepository
) {
    suspend operator fun invoke(measurements: BodyMeasurements): Result<Unit> = runCatching {
        // Validation: measurements should have at least height
        require(measurements.isValid()) {
            "Invalid measurements: height is required and must be positive"
        }

        userProfileRepository.updateUserProfile { currentProfile ->
            currentProfile.copy(
                measurements = measurements,
                updatedAt = System.currentTimeMillis()
            )
        }
    }
}
