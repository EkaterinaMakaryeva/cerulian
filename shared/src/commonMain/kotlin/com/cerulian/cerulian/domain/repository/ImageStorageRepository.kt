package com.cerulian.cerulian.domain.repository

import com.cerulian.cerulian.domain.model.ImageSize
import com.cerulian.cerulian.domain.model.StorageStats
import com.cerulian.cerulian.domain.model.StoredImage

/**
 * Repository interface for image storage operations
 * Platform-specific implementations use expect/actual pattern
 */
interface ImageStorageRepository {
    /**
     * Save body photo with optional face blurring
     * @param imageData Platform-specific image data (ByteArray for common cases)
     * @param blurFace Whether to apply face blurring
     * @return Path to the saved image, or null if failed
     */
    suspend fun saveBodyPhoto(imageData: ByteArray, blurFace: Boolean = false): String?

    /**
     * Get body photo path if exists
     * @return Path to body photo or null
     */
    fun getBodyPhotoPath(): String?

    /**
     * Load body photo as byte array
     * @return Image data or null if not found
     */
    suspend fun loadBodyPhoto(): ByteArray?

    /**
     * Delete body photo
     * @return true if successful
     */
    suspend fun deleteBodyPhoto(): Boolean

    /**
     * Save wardrobe item image with multi-tier strategy
     * Generates thumbnail, medium, and large versions
     * @param imageData Image data as ByteArray
     * @param itemId Unique identifier for the wardrobe item
     * @return StoredImage with paths to all generated sizes, or null if failed
     */
    suspend fun saveWardrobeItem(imageData: ByteArray, itemId: String): StoredImage?

    /**
     * Load wardrobe item image at specified size
     * @param itemId The wardrobe item identifier
     * @param size The desired image size
     * @return Image data or null if not found
     */
    suspend fun loadWardrobeItem(itemId: String, size: ImageSize): ByteArray?

    /**
     * Delete all images for a wardrobe item
     * @param itemId The wardrobe item identifier
     * @return true if successful
     */
    suspend fun deleteWardrobeItem(itemId: String): Boolean

    /**
     * Delete all user data (for privacy controls)
     * @return true if successful
     */
    suspend fun deleteAllData(): Boolean

    /**
     * Get storage statistics
     * @return StorageStats with size information
     */
    suspend fun getStorageStats(): StorageStats
}
