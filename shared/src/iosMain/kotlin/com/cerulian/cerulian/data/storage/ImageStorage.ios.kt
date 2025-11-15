package com.cerulian.cerulian.data.storage

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.*
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePNGRepresentation
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
actual class ImageStorage {

    private val fileManager = NSFileManager.defaultManager

    actual suspend fun saveImage(imageData: ByteArray, path: String, quality: Int): Boolean {
        return try {
            val nsData = imageData.toNSData()
            val nsPath = path.toNSString()

            // Ensure parent directory exists
            val parentDir = (nsPath.stringByDeletingLastPathComponent as String)
            ensureDirectoryExists(parentDir)

            nsData.writeToFile(path, atomically = true)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    actual suspend fun loadImage(path: String): ByteArray? {
        return try {
            val nsData = NSData.dataWithContentsOfFile(path) ?: return null
            nsData.toByteArray()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    actual suspend fun scaleImage(imageData: ByteArray, maxWidth: Int, maxHeight: Int): ByteArray {
        return try {
            val nsData = imageData.toNSData()
            val image = UIImage.imageWithData(nsData) ?: return imageData

            val originalWidth = image.size.useContents { width }
            val originalHeight = image.size.useContents { height }

            val ratio = minOf(
                maxWidth.toDouble() / originalWidth,
                maxHeight.toDouble() / originalHeight,
                1.0
            )

            if (ratio >= 1.0) {
                return imageData
            }

            // TODO: Implement actual image scaling using UIKit or CoreGraphics
            // For now, return original
            imageData
        } catch (e: Exception) {
            e.printStackTrace()
            imageData
        }
    }

    actual suspend fun compressToWebP(imageData: ByteArray, quality: Int): ByteArray {
        return try {
            val nsData = imageData.toNSData()
            val image = UIImage.imageWithData(nsData) ?: return imageData

            // iOS doesn't have native WebP support, use JPEG as fallback
            val compressionQuality = quality / 100.0
            val compressed = UIImageJPEGRepresentation(image, compressionQuality) ?: nsData

            compressed.toByteArray()
        } catch (e: Exception) {
            e.printStackTrace()
            imageData
        }
    }

    actual suspend fun deleteImage(path: String): Boolean {
        return try {
            fileManager.removeItemAtPath(path, null)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    actual fun imageExists(path: String): Boolean {
        return fileManager.fileExistsAtPath(path)
    }

    actual fun getFileSize(path: String): Long {
        return try {
            val attributes = fileManager.attributesOfItemAtPath(path, null)
            (attributes?.get(NSFileSize) as? NSNumber)?.longValue ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    actual fun getDirectorySize(directoryPath: String): Long {
        return try {
            val enumerator = fileManager.enumeratorAtPath(directoryPath) ?: return 0L
            var totalSize = 0L

            while (true) {
                val file = enumerator.nextObject() as? String ?: break
                val filePath = "$directoryPath/$file"
                totalSize += getFileSize(filePath)
            }

            totalSize
        } catch (e: Exception) {
            0L
        }
    }

    actual suspend fun deleteDirectory(directoryPath: String): Boolean {
        return try {
            fileManager.removeItemAtPath(directoryPath, null)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    actual fun ensureDirectoryExists(directoryPath: String) {
        if (!fileManager.fileExistsAtPath(directoryPath)) {
            fileManager.createDirectoryAtPath(
                directoryPath,
                withIntermediateDirectories = true,
                attributes = null,
                error = null
            )
        }
    }

    // Helper functions to convert between ByteArray and NSData
    private fun ByteArray.toNSData(): NSData {
        return usePinned { pinned ->
            NSData.dataWithBytes(pinned.addressOf(0), size.toULong())
        }
    }

    private fun NSData.toByteArray(): ByteArray {
        return ByteArray(length.toInt()).apply {
            usePinned { pinned ->
                memcpy(pinned.addressOf(0), bytes, length)
            }
        }
    }
}
