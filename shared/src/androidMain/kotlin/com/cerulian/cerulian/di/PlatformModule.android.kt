package com.cerulian.cerulian.di

import android.content.Context
import com.cerulian.cerulian.data.database.DatabaseDriverFactory
import com.cerulian.cerulian.data.preferences.initDataStore
import com.cerulian.cerulian.data.storage.ImageStorage
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android-specific Koin module
 * Provides Android platform dependencies
 */
fun androidPlatformModule(context: Context) = module {
    // Initialize DataStore with context
    single {
        initDataStore(context)
        context
    }

    // Database driver
    single { DatabaseDriverFactory(context) }

    // Image storage
    single { ImageStorage(context) }
}

actual fun Module.getBasePath(): String {
    val context = get<Context>()
    return context.filesDir.absolutePath
}
