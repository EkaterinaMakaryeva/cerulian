package com.cerulian.cerulian.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

actual class ImageStorage(private val context: Context) {

    actual suspend fun saveImage(imageData: ByteArray, path: String, quality: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = File(path)
            file.parentFile?.mkdirs()
            FileOutputStream(file).use { it.write(imageData) }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    actual suspend fun loadImage(path: String): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val file = File(path)
            if (file.exists()) file.readBytes() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    actual suspend fun scaleImage(imageData: ByteArray, maxWidth: Int, maxHeight: Int): ByteArray = withContext(Dispatchers.IO) {
        try {
            val bitmap = BitmapFactory.decodeByteArray(imageData, 0, imageData.size)
            val ratio = minOf(
                maxWidth.toFloat() / bitmap.width,
                maxHeight.toFloat() / bitmap.height,
                1.0f
            )

            if (ratio >= 1.0f) {
                return@withContext imageData
            }

            val newWidth = (bitmap.width * ratio).toInt()
            val newHeight = (bitmap.height * ratio).toInt()
            val scaled = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)

            val output = java.io.ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 90, output)
            bitmap.recycle()
            scaled.recycle()

            output.toByteArray()
        } catch (e: Exception) {
            e.printStackTrace()
            imageData
        }
    }

    actual suspend fun compressToWebP(imageData: ByteArray, quality: Int): ByteArray = withContext(Dispatchers.IO) {
        try {
            val bitmap = BitmapFactory.decodeByteArray(imageData, 0, imageData.size)
            val output = java.io.ByteArrayOutputStream()

            // Use WebP for Android API 30+ (Android 11+)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, quality, output)
            } else {
                // Fallback to JPEG for older versions
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
            }

            bitmap.recycle()
            output.toByteArray()
        } catch (e: Exception) {
            e.printStackTrace()
            imageData
        }
    }

    actual suspend fun deleteImage(path: String): Boolean = withContext(Dispatchers.IO) {
        try {
            File(path).delete()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    actual fun imageExists(path: String): Boolean {
        return File(path).exists()
    }

    actual fun getFileSize(path: String): Long {
        return try {
            File(path).length()
        } catch (e: Exception) {
            0L
        }
    }

    actual fun getDirectorySize(directoryPath: String): Long {
        return try {
            File(directoryPath).walkTopDown()
                .filter { it.isFile }
                .map { it.length() }
                .sum()
        } catch (e: Exception) {
            0L
        }
    }

    actual suspend fun deleteDirectory(directoryPath: String): Boolean = withContext(Dispatchers.IO) {
        try {
            File(directoryPath).deleteRecursively()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    actual fun ensureDirectoryExists(directoryPath: String) {
        File(directoryPath).mkdirs()
    }
}
