package com.um.feri.cs.pora.costumview

import android.app.Application
import timber.log.Timber

class CostumViewApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
