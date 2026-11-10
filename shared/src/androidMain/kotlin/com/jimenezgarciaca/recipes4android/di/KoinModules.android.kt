package com.jimenezgarciaca.recipes4android.di

import com.jimenezgarciaca.recipes4android.session.NetworkObserver
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { NetworkObserver(androidContext()) }
}
