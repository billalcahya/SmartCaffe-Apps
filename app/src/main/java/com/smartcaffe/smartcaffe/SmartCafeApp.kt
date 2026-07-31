package com.smartcaffe.smartcaffe

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SmartCafeApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}