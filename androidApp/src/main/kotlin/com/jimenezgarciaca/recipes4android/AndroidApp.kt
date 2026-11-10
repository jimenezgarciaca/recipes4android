package com.jimenezgarciaca.recipes4android

import android.app.Application
import com.jimenezgarciaca.recipes4android.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class AndroidApp : Application() {

    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidLogger()
            androidContext(this@AndroidApp)
        }
    }

}
