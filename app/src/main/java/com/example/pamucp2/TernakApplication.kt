package com.example.pamucp2

import android.app.Application
import com.example.pamucp2.data.AppContainer
import com.example.pamucp2.data.DefaultAppContainer

class TernakApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}