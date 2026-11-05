package com.gowth.myhub

import android.app.Application
import com.gowth.myhub.di.AppContainer
import com.gowth.myhub.di.DefaultAppContainer

class MyHubApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
