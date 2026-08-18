package com.example.chocoline

import android.app.Application
import com.example.chocoline.di.AppContainer

class ChocoLineApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
