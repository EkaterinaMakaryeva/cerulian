package com.cerulian.wardrobe

import android.app.Application
import com.cerulian.wardrobe.data.AppContainer
import com.cerulian.wardrobe.data.DefaultAppContainer

class WardrobeApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
