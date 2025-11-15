package com.cerulian.cerulian.data.storage

import kotlinx.browser.localStorage

actual class ImageStorage {

    // For web, we'll use localStorage for simplicity
    // In a real app, you'd use IndexedDB for larger data

    actual suspend fun saveImage(imageData: ByteArray, path: String, quality: Int): Boolean {
        return try {
            val base64 = imageData.encodeToBase64()
            localStorage.setItem(path, base64)
            true
        } catch (e: Exception) {
            console.error("Failed to save image", e)
            false
        }
    }

    actual suspend fun loadImage(path: String): ByteArray? {
        return try {
            val base64 = localStorage.getItem(path) ?: return null
            base64.decodeFromBase64()
        } catch (e: Exception) {
            console.error("Failed to load image", e)
            null
        }
    }

    actual suspend fun scaleImage(imageData: ByteArray, maxWidth: Int, maxHeight: Int): ByteArray {
        // TODO: Implement image scaling for web using Canvas API
        return imageData
    }

    actual suspend fun compressToWebP(imageData: ByteArray, quality: Int): ByteArray {
        // TODO: Implement WebP compression for web using Canvas API
        return imageData
    }

    actual suspend fun deleteImage(path: String): Boolean {
        return try {
            localStorage.removeItem(path)
            true
        } catch (e: Exception) {
            false
        }
    }

    actual fun imageExists(path: String): Boolean {
        return localStorage.getItem(path) != null
    }

    actual fun getFileSize(path: String): Long {
        val item = localStorage.getItem(path) ?: return 0L
        return item.length.toLong()
    }

    actual fun getDirectorySize(directoryPath: String): Long {
        var total = 0L
        for (i in 0 until localStorage.length) {
            val key = localStorage.key(i) ?: continue
            if (key.startsWith(directoryPath)) {
                total += getFileSize(key)
            }
        }
        return total
    }

    actual suspend fun deleteDirectory(directoryPath: String): Boolean {
        return try {
            val keysToDelete = mutableListOf<String>()
            for (i in 0 until localStorage.length) {
                val key = localStorage.key(i) ?: continue
                if (key.startsWith(directoryPath)) {
                    keysToDelete.add(key)
                }
            }
            keysToDelete.forEach { localStorage.removeItem(it) }
            true
        } catch (e: Exception) {
            false
        }
    }

    actual fun ensureDirectoryExists(directoryPath: String) {
        // No-op for web storage
    }

    private fun ByteArray.encodeToBase64(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        val output = StringBuilder()
        var padding = 0

        var i = 0
        while (i < size) {
            val b1 = this[i++].toInt() and 0xFF
            val b2 = if (i < size) this[i++].toInt() and 0xFF else run { padding++; 0 }
            val b3 = if (i < size) this[i++].toInt() and 0xFF else run { padding++; 0 }

            output.append(chars[b1 shr 2])
            output.append(chars[((b1 and 0x03) shl 4) or (b2 shr 4)])
            output.append(if (padding >= 2) '=' else chars[((b2 and 0x0F) shl 2) or (b3 shr 6)])
            output.append(if (padding >= 1) '=' else chars[b3 and 0x3F])
        }

        return output.toString()
    }

    private fun String.decodeFromBase64(): ByteArray {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        val cleaned = this.replace("=", "")
        val output = mutableListOf<Byte>()

        var i = 0
        while (i < cleaned.length) {
            val c1 = chars.indexOf(cleaned[i++])
            val c2 = if (i < cleaned.length) chars.indexOf(cleaned[i++]) else 0
            val c3 = if (i < cleaned.length) chars.indexOf(cleaned[i++]) else 0
            val c4 = if (i < cleaned.length) chars.indexOf(cleaned[i++]) else 0

            output.add(((c1 shl 2) or (c2 shr 4)).toByte())
            if (c3 != 0) output.add((((c2 and 0x0F) shl 4) or (c3 shr 2)).toByte())
            if (c4 != 0) output.add((((c3 and 0x03) shl 6) or c4).toByte())
        }

        return output.toByteArray()
    }
}
