package com.ktp.ternakku_204

import android.app.Application
import com.ktp.ternakku_204.repository.AppContainer
import com.ktp.ternakku_204.repository.DefaultAppContainer

class TernakApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
