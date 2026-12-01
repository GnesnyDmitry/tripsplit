package com.gnesny.tripsplit.android

import android.app.Application
import com.gnesny.tripsplit.shared.di.initKoin
import org.koin.android.ext.koin.androidContext

class TripSplitApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@TripSplitApplication) }
    }
}
