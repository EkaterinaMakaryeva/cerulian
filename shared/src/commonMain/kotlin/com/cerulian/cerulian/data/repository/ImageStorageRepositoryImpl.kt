package com.cerulian.cerulian.data.repository

import com.cerulian.cerulian.data.storage.ImageStorage
import com.cerulian.cerulian.domain.model.ImageSize
import com.cerulian.cerulian.domain.model.StorageStats
import com.cerulian.cerulian.domain.model.StoredImage
import com.cerulian.cerulian.domain.repository.ImageStorageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

/**
 * Implementation of ImageStorageRepository using platform-specific ImageStorage
 * Implements multi-tier storage strategy for optimal performance
 */
class ImageStorageRepositoryImpl(
    private val imageStorage: ImageStorage,
    private val basePath: String
) : ImageStorageRepository {

    private val bodyDir = "$basePath/body"
    private val originalsDir = "$basePath/originals"
    private val processedDir = "$basePath/processed"

    init {
        imageStorage.ensureDirectoryExists(bodyDir)
        imageStorage.ensureDirectoryExists(originalsDir)
        imageStorage.ensureDirectoryExists(processedDir)
    }

    override suspend fun saveBodyPhoto(imageData: ByteArray, blurFace: Boolean): String? = withContext(Dispatchers.IO) {
        try {
            // TODO: Implement face blurring if enabled
            val finalImage = if (blurFace) {
                // Placeholder for face blur implementation
                imageData
            } else {
                imageData
            }

            val path = "$bodyDir/body_model.jpg"
            val success = imageStorage.saveImage(finalImage, path, quality = 95)
            if (success) path else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun getBodyPhotoPath(): String? {
        val path = "$bodyDir/body_model.jpg"
        return if (imageStorage.imageExists(path)) path else null
    }

    override suspend fun loadBodyPhoto(): ByteArray? = withContext(Dispatchers.IO) {
        val path = getBodyPhotoPath() ?: return@withContext null
        imageStorage.loadImage(path)
    }

    override suspend fun deleteBodyPhoto(): Boolean = withContext(Dispatchers.IO) {
        val path = "$bodyDir/body_model.jpg"
        imageStorage.deleteImage(path)
    }

    override suspend fun saveWardrobeItem(imageData: ByteArray, itemId: String): StoredImage? = withContext(Dispatchers.IO) {
        try {
            // Save original
            val originalPath = "$originalsDir/${itemId}_original.jpg"
            imageStorage.saveImage(imageData, originalPath, quality = 90)

            // Generate thumbnails in parallel
            val thumbDeferred = async {
                val scaled = imageStorage.scaleImage(imageData, 200, 200)
                val compressed = imageStorage.compressToWebP(scaled, 85)
                val path = "$processedDir/${itemId}_thumb.webp"
                imageStorage.saveImage(compressed, path, 100)  // Already compressed
                path
            }

            val mediumDeferred = async {
                val scaled = imageStorage.scaleImage(imageData, 800, 800)
                val compressed = imageStorage.compressToWebP(scaled, 85)
                val path = "$processedDir/${itemId}_medium.webp"
                imageStorage.saveImage(compressed, path, 100)
                path
            }

            val largeDeferred = async {
                val scaled = imageStorage.scaleImage(imageData, 1200, 1200)
                val compressed = imageStorage.compressToWebP(scaled, 85)
                val path = "$processedDir/${itemId}_large.webp"
                imageStorage.saveImage(compressed, path, 100)
                path
            }

            StoredImage(
                originalPath = originalPath,
                thumbnailPath = thumbDeferred.await(),
                mediumPath = mediumDeferred.await(),
                largePath = largeDeferred.await()
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun loadWardrobeItem(itemId: String, size: ImageSize): ByteArray? = withContext(Dispatchers.IO) {
        val path = when (size) {
            is ImageSize.Thumbnail -> "$processedDir/${itemId}_thumb.webp"
            is ImageSize.Medium -> "$processedDir/${itemId}_medium.webp"
            is ImageSize.Large -> "$processedDir/${itemId}_large.webp"
            is ImageSize.Original -> "$originalsDir/${itemId}_original.jpg"
        }
        imageStorage.loadImage(path)
    }

    override suspend fun deleteWardrobeItem(itemId: String): Boolean = withContext(Dispatchers.IO) {
        val paths = listOf(
            "$originalsDir/${itemId}_original.jpg",
            "$processedDir/${itemId}_thumb.webp",
            "$processedDir/${itemId}_medium.webp",
            "$processedDir/${itemId}_large.webp"
        )
        paths.all { imageStorage.deleteImage(it) }
    }

    override suspend fun deleteAllData(): Boolean = withContext(Dispatchers.IO) {
        try {
            imageStorage.deleteDirectory(bodyDir)
            imageStorage.deleteDirectory(originalsDir)
            imageStorage.deleteDirectory(processedDir)

            // Recreate directories
            imageStorage.ensureDirectoryExists(bodyDir)
            imageStorage.ensureDirectoryExists(originalsDir)
            imageStorage.ensureDirectoryExists(processedDir)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun getStorageStats(): StorageStats = withContext(Dispatchers.IO) {
        StorageStats(
            bodyPhotoSizeBytes = imageStorage.getDirectorySize(bodyDir),
            originalsSizeBytes = imageStorage.getDirectorySize(originalsDir),
            processedSizeBytes = imageStorage.getDirectorySize(processedDir)
        )
    }
}
