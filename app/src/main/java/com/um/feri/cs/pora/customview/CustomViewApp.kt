package com.um.feri.cs.pora.customview

import android.app.Application
import timber.log.Timber

class CustomViewApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
