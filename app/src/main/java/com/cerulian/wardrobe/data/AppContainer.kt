package com.cerulian.wardrobe.data

import android.content.Context
import com.cerulian.wardrobe.data.local.AppDatabase
import com.cerulian.wardrobe.data.local.UserPreferencesRepository
import com.cerulian.wardrobe.data.repository.ImageStorageRepository

interface AppContainer {
    val database: AppDatabase
    val userPreferencesRepository: UserPreferencesRepository
    val imageStorageRepository: ImageStorageRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }

    override val imageStorageRepository: ImageStorageRepository by lazy {
        ImageStorageRepository(context)
    }
}
