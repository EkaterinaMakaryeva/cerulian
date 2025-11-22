package com.cerulian.cerulian.di

import com.cerulian.cerulian.data.database.DatabaseDriverFactory
import com.cerulian.cerulian.data.preferences.createDataStore
import com.cerulian.cerulian.data.repository.ImageStorageRepositoryImpl
import com.cerulian.cerulian.data.repository.PreferencesRepositoryImpl
import com.cerulian.cerulian.data.repository.UserProfileRepositoryImpl
import com.cerulian.cerulian.data.storage.ImageStorage
import com.cerulian.cerulian.database.CerulianDatabase
import com.cerulian.cerulian.domain.repository.ImageStorageRepository
import com.cerulian.cerulian.domain.repository.PreferencesRepository
import com.cerulian.cerulian.domain.repository.UserProfileRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Data layer Koin module
 * Provides repositories, database, and data sources
 */
fun dataModule() = module {
    // Database
    single {
        val driver = get<DatabaseDriverFactory>().createDriver()
        CerulianDatabase(driver)
    }

    // DataStore
    single { createDataStore() }

    // Repositories
    single<UserProfileRepository> {
        UserProfileRepositoryImpl(get())
    }

    single<PreferencesRepository> {
        PreferencesRepositoryImpl(get())
    }

    single<ImageStorageRepository> {
        ImageStorageRepositoryImpl(
            imageStorage = get(),
            basePath = getBasePath()
        )
    }
}

/**
 * Platform-specific base path for file storage
 * Provided by platform modules
 */
expect fun Module.getBasePath(): String
