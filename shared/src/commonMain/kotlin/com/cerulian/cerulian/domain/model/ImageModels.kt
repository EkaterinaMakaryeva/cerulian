package com.cerulian.cerulian.domain.model

/**
 * Sealed class representing different storage tiers for images
 * Follows the multi-tier storage strategy for optimal performance
 */
sealed class ImageSize {
    /** Thumbnail size (200x200) for grid views - ~10-20KB */
    data object Thumbnail : ImageSize()

    /** Medium size (800x800) for detail views - ~100-150KB */
    data object Medium : ImageSize()

    /** Large size (1200x1200) for full screen/AI processing - ~200-300KB */
    data object Large : ImageSize()

    /** Original high-quality image - varies */
    data object Original : ImageSize()
}

/**
 * Result of image storage operation containing paths to all generated sizes
 */
data class StoredImage(
    val originalPath: String? = null,
    val thumbnailPath: String,
    val mediumPath: String,
    val largePath: String
)

/**
 * Storage statistics for monitoring app data usage
 */
data class StorageStats(
    val bodyPhotoSizeBytes: Long = 0,
    val originalsSizeBytes: Long = 0,
    val processedSizeBytes: Long = 0
) {
    val totalSizeBytes: Long = bodyPhotoSizeBytes + originalsSizeBytes + processedSizeBytes

    fun totalSizeMB(): Float = totalSizeBytes / (1024f * 1024f)
}
