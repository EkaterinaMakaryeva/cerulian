package com.cerulian.cerulian.data.storage

/**
 * Expect/Actual interface for platform-specific image operations
 * Each platform implements image scaling, compression, and file I/O
 */
expect class ImageStorage {
    /**
     * Save image with specified quality
     * @param imageData Raw image bytes
     * @param path File path to save to
     * @param quality Quality (0-100)
     * @return true if successful
     */
    suspend fun saveImage(imageData: ByteArray, path: String, quality: Int = 90): Boolean

    /**
     * Load image from path
     * @param path File path
     * @return Image bytes or null if not found
     */
    suspend fun loadImage(path: String): ByteArray?

    /**
     * Scale image to fit within maxWidth x maxHeight maintaining aspect ratio
     * @param imageData Raw image bytes
     * @param maxWidth Maximum width
     * @param maxHeight Maximum height
     * @return Scaled image bytes
     */
    suspend fun scaleImage(imageData: ByteArray, maxWidth: Int, maxHeight: Int): ByteArray

    /**
     * Compress image to WebP format (or fallback to JPEG if not supported)
     * @param imageData Raw image bytes
     * @param quality Quality (0-100)
     * @return Compressed image bytes
     */
    suspend fun compressToWebP(imageData: ByteArray, quality: Int = 85): ByteArray

    /**
     * Delete image file
     * @param path File path
     * @return true if successful
     */
    suspend fun deleteImage(path: String): Boolean

    /**
     * Check if image file exists
     * @param path File path
     * @return true if exists
     */
    fun imageExists(path: String): Boolean

    /**
     * Get file size in bytes
     * @param path File path
     * @return Size in bytes or 0 if not found
     */
    fun getFileSize(path: String): Long

    /**
     * Get total size of directory
     * @param directoryPath Directory path
     * @return Total size in bytes
     */
    fun getDirectorySize(directoryPath: String): Long

    /**
     * Delete directory and all contents
     * @param directoryPath Directory path
     * @return true if successful
     */
    suspend fun deleteDirectory(directoryPath: String): Boolean

    /**
     * Ensure directory exists, create if needed
     * @param directoryPath Directory path
     */
    fun ensureDirectoryExists(directoryPath: String)
}
