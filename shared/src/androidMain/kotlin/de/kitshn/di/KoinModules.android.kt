package de.kitshn.di

import de.kitshn.session.NetworkObserver
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { NetworkObserver(androidContext()) }
}
