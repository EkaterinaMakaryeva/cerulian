package com.cerulian.cerulian.data.mapper

import com.cerulian.cerulian.database.UserProfile as DbUserProfile
import com.cerulian.cerulian.domain.model.BodyMeasurements
import com.cerulian.cerulian.domain.model.ClothingSizes
import com.cerulian.cerulian.domain.model.UserProfile as DomainUserProfile

/**
 * Mapper functions to convert between database entities and domain models
 * Following Clean Architecture - data layer knows about domain, not vice versa
 */

fun DbUserProfile.toDomain(): DomainUserProfile {
    return DomainUserProfile(
        id = id,
        measurements = BodyMeasurements(
            heightCm = heightCm?.toInt(),
            bustCm = bustCm?.toInt(),
            waistCm = waistCm?.toInt(),
            hipsCm = hipsCm?.toInt()
        ),
        sizes = ClothingSizes(
            sizeUS = sizeUS,
            sizeUK = sizeUK,
            sizeEU = sizeEU,
            shoeSize = shoeSize,
            ringSize = ringSize,
            underwearSize = underwearSize
        ),
        bodyPhotoPath = bodyPhotoPath,
        blurFaceEnabled = blurFaceEnabled != 0L,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun DomainUserProfile.toDbParams(): DbUserProfileParams {
    return DbUserProfileParams(
        id = id,
        heightCm = measurements.heightCm?.toLong(),
        bustCm = measurements.bustCm?.toLong(),
        waistCm = measurements.waistCm?.toLong(),
        hipsCm = measurements.hipsCm?.toLong(),
        sizeUS = sizes.sizeUS,
        sizeUK = sizes.sizeUK,
        sizeEU = sizes.sizeEU,
        shoeSize = sizes.shoeSize,
        ringSize = sizes.ringSize,
        underwearSize = sizes.underwearSize,
        bodyPhotoPath = bodyPhotoPath,
        blurFaceEnabled = if (blurFaceEnabled) 1L else 0L,
        createdAt = if (createdAt == 0L) System.currentTimeMillis() else createdAt,
        updatedAt = updatedAt
    )
}

/**
 * Data class for database parameters to avoid long parameter lists
 */
data class DbUserProfileParams(
    val id: Long,
    val heightCm: Long?,
    val bustCm: Long?,
    val waistCm: Long?,
    val hipsCm: Long?,
    val sizeUS: String?,
    val sizeUK: String?,
    val sizeEU: String?,
    val shoeSize: String?,
    val ringSize: String?,
    val underwearSize: String?,
    val bodyPhotoPath: String?,
    val blurFaceEnabled: Long,
    val createdAt: Long,
    val updatedAt: Long
)
