package com.safqah.app

import android.app.Application
import com.safqah.app.di.AppModule

class SafqahApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppModule.init(this)
        AppModule.applySavedPreferences()
        AppModule.startBackgroundEngine()
    }
}
