package com.example.hw1

import android.app.Application
import com.example.hw1.utilities.SharedPreferencesManagerV3
import com.example.hw1.utilities.SignalManager

class App: Application() {
    override fun onCreate() {
        super.onCreate()
        SharedPreferencesManagerV3.init(this)
        SignalManager.init(this)
    }
}
