package com.cerulian.cerulian.domain.model

import kotlinx.serialization.Serializable

/**
 * Domain model representing user's complete profile
 * Aggregates measurements, sizes, and photo information
 */
@Serializable
data class UserProfile(
    val id: Long = 1, // Single user profile
    val measurements: BodyMeasurements = BodyMeasurements(),
    val sizes: ClothingSizes = ClothingSizes(),
    val bodyPhotoPath: String? = null,
    val blurFaceEnabled: Boolean = false,
    val createdAt: Long = 0,
    val updatedAt: Long = 0
) {
    fun hasBodyPhoto(): Boolean = !bodyPhotoPath.isNullOrBlank()

    fun hasMeasurements(): Boolean = measurements.isValid()

    fun hasSizes(): Boolean = sizes.hasAnySize()

    fun isProfileComplete(): Boolean =
        hasMeasurements() || hasBodyPhoto() || hasSizes()
}
