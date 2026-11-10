package com.jimenezgarciaca.recipes4android

import android.app.Application
import android.content.pm.ApplicationInfo
import com.jimenezgarciaca.recipes4android.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class AndroidApp : Application() {

    override fun onCreate() {
        super.onCreate()

        configureLogging(debuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0)

        initKoin {
            androidLogger()
            androidContext(this@AndroidApp)
        }
    }

}
