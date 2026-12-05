package com.sahabatmuslim.app

import android.app.Application
import com.sahabatmuslim.app.di.AppContainer

class SahabatMuslimApp : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
