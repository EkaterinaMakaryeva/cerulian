package com.cerulian.cerulian.di

import com.cerulian.cerulian.data.database.DatabaseDriverFactory
import com.cerulian.cerulian.data.storage.ImageStorage
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * JS/Web-specific Koin module
 * Provides web platform dependencies
 */
fun jsPlatformModule() = module {
    // Database driver
    single { DatabaseDriverFactory() }

    // Image storage
    single { ImageStorage() }
}

actual fun Module.getBasePath(): String {
    // For web, we use a virtual path
    return "/cerulian"
}
