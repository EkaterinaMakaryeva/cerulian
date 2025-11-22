package com.cerulian.cerulian.domain.model

import kotlinx.serialization.Serializable

/**
 * Domain model representing user's body measurements
 * All measurements in centimeters for consistency
 */
@Serializable
data class BodyMeasurements(
    val heightCm: Int? = null,
    val bustCm: Int? = null,
    val waistCm: Int? = null,
    val hipsCm: Int? = null
) {
    fun isValid(): Boolean =
        heightCm != null && heightCm > 0

    fun isComplete(): Boolean =
        heightCm != null && heightCm > 0 &&
        bustCm != null && bustCm > 0 &&
        waistCm != null && waistCm > 0 &&
        hipsCm != null && hipsCm > 0
}
