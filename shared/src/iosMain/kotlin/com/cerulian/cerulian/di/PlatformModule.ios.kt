package com.cerulian.cerulian.di

import com.cerulian.cerulian.data.database.DatabaseDriverFactory
import com.cerulian.cerulian.data.storage.ImageStorage
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/**
 * iOS-specific Koin module
 * Provides iOS platform dependencies
 */
fun iosPlatformModule() = module {
    // Database driver
    single { DatabaseDriverFactory() }

    // Image storage
    single { ImageStorage() }
}

@OptIn(ExperimentalForeignApi::class)
actual fun Module.getBasePath(): String {
    val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(documentDirectory).path!!
}
