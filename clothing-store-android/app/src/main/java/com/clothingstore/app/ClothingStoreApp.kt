package com.clothingstore.app

import android.app.Application
import com.clothingstore.app.data.AppContainer

class ClothingStoreApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
