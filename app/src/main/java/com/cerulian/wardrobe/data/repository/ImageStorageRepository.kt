package com.cerulian.wardrobe.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Repository for managing image storage with multi-tier strategy:
 * - Body photos: High quality, permanent storage
 * - Wardrobe items: Original + WebP thumbnails (small, medium, large)
 */
class ImageStorageRepository(private val context: Context) {

    private val filesDir = context.filesDir

    // Directory structure
    private val bodyDir = File(filesDir, "body").apply { mkdirs() }
    private val originalsDir = File(filesDir, "originals").apply { mkdirs() }
    private val processedDir = File(filesDir, "processed").apply { mkdirs() }

    /**
     * Save body photo with high quality (permanent storage)
     * @param uri Source image URI
     * @param blurFace Whether to blur face (TODO: implement face blurring)
     * @return Path to saved image or null if failed
     */
    suspend fun saveBodyPhoto(uri: Uri, blurFace: Boolean = false): String? = withContext(Dispatchers.IO) {
        try {
            val bitmap = loadBitmapFromUri(uri) ?: return@withContext null

            // TODO: Implement face blurring if enabled
            val finalBitmap = if (blurFace) {
                // Placeholder for face blurring implementation
                bitmap
            } else {
                bitmap
            }

            val outputFile = File(bodyDir, "body_model.jpg")
            saveBitmapAsJpeg(finalBitmap, outputFile, quality = 95)

            finalBitmap.recycle()
            outputFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get body photo path if exists
     */
    fun getBodyPhotoPath(): String? {
        val bodyPhoto = File(bodyDir, "body_model.jpg")
        return if (bodyPhoto.exists()) bodyPhoto.absolutePath else null
    }

    /**
     * Load body photo as bitmap
     */
    suspend fun loadBodyPhoto(): Bitmap? = withContext(Dispatchers.IO) {
        val path = getBodyPhotoPath() ?: return@withContext null
        try {
            BitmapFactory.decodeFile(path)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Delete body photo
     */
    suspend fun deleteBodyPhoto(): Boolean = withContext(Dispatchers.IO) {
        val bodyPhoto = File(bodyDir, "body_model.jpg")
        bodyPhoto.delete()
    }

    /**
     * Save wardrobe item with multi-size strategy
     * @param uri Source image URI
     * @param itemId Unique identifier for the item
     * @return Paths object containing all generated image paths
     */
    suspend fun saveWardrobeItem(uri: Uri, itemId: String): WardrobeItemPaths? = withContext(Dispatchers.IO) {
        try {
            val bitmap = loadBitmapFromUri(uri) ?: return@withContext null

            // Save original (optional - can be disabled in settings)
            val originalPath = File(originalsDir, "${itemId}_original.jpg")
            saveBitmapAsJpeg(bitmap, originalPath, quality = 90)

            // Generate thumbnails (WebP format for better compression)
            val thumbPath = generateThumbnail(bitmap, itemId, 200, 200)
            val mediumPath = generateThumbnail(bitmap, itemId, 800, 800)
            val largePath = generateThumbnail(bitmap, itemId, 1200, 1200)

            bitmap.recycle()

            WardrobeItemPaths(
                originalPath = originalPath.absolutePath,
                thumbPath = thumbPath,
                mediumPath = mediumPath,
                largePath = largePath
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Generate thumbnail in WebP format
     */
    private fun generateThumbnail(
        source: Bitmap,
        itemId: String,
        maxWidth: Int,
        maxHeight: Int
    ): String {
        val scaled = scaleBitmap(source, maxWidth, maxHeight)
        val sizeName = when (maxWidth) {
            200 -> "thumb"
            800 -> "medium"
            else -> "large"
        }

        val outputFile = File(processedDir, "${itemId}_${sizeName}.webp")
        saveBitmapAsWebP(scaled, outputFile, quality = 85)

        if (scaled != source) {
            scaled.recycle()
        }

        return outputFile.absolutePath
    }

    /**
     * Scale bitmap maintaining aspect ratio
     */
    private fun scaleBitmap(source: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val ratio = minOf(
            maxWidth.toFloat() / source.width,
            maxHeight.toFloat() / source.height
        )

        if (ratio >= 1.0f) return source

        val newWidth = (source.width * ratio).toInt()
        val newHeight = (source.height * ratio).toInt()

        return Bitmap.createScaledBitmap(source, newWidth, newHeight, true)
    }

    /**
     * Load bitmap from URI
     */
    private fun loadBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Save bitmap as JPEG
     */
    private fun saveBitmapAsJpeg(bitmap: Bitmap, file: File, quality: Int) {
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
    }

    /**
     * Save bitmap as WebP
     */
    private fun saveBitmapAsWebP(bitmap: Bitmap, file: File, quality: Int) {
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, quality, out)
        }
    }

    /**
     * Delete all user data (for privacy settings)
     */
    suspend fun deleteAllData(): Boolean = withContext(Dispatchers.IO) {
        try {
            bodyDir.deleteRecursively()
            originalsDir.deleteRecursively()
            processedDir.deleteRecursively()

            // Recreate directories
            bodyDir.mkdirs()
            originalsDir.mkdirs()
            processedDir.mkdirs()

            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Get storage statistics
     */
    suspend fun getStorageStats(): StorageStats = withContext(Dispatchers.IO) {
        StorageStats(
            bodyPhotoSize = bodyDir.getTotalSize(),
            originalsSize = originalsDir.getTotalSize(),
            processedSize = processedDir.getTotalSize()
        )
    }

    private fun File.getTotalSize(): Long {
        return walkTopDown().filter { it.isFile }.map { it.length() }.sum()
    }
}

data class WardrobeItemPaths(
    val originalPath: String,
    val thumbPath: String,
    val mediumPath: String,
    val largePath: String
)

data class StorageStats(
    val bodyPhotoSize: Long,
    val originalsSize: Long,
    val processedSize: Long
) {
    val totalSize: Long = bodyPhotoSize + originalsSize + processedSize

    fun totalSizeMB(): Float = totalSize / (1024f * 1024f)
}
