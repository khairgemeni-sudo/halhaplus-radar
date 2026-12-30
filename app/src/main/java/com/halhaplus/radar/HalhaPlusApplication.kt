package com.halhaplus.radar

import android.app.Application
import com.halhaplus.radar.di.AppContainer

class HalhaPlusApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.notificationHelper.createChannels()
    }
}
