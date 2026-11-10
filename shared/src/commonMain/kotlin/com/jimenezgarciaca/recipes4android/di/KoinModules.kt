package com.jimenezgarciaca.recipes4android.di

import com.jimenezgarciaca.recipes4android.AppViewModel
import com.jimenezgarciaca.recipes4android.AppViewModelArgs
import com.jimenezgarciaca.recipes4android.SettingsViewModel
import com.jimenezgarciaca.recipes4android.session.TandoorSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import org.koin.core.KoinApplication
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.core.context.startKoin

val APPLICATION_SCOPE_QUALIFIER = named("applicationScope")

/** Platform-specific bindings (p. ej. el observador de red). */
expect val platformModule: Module

private val coroutineModule = module {
    single<CoroutineScope>(APPLICATION_SCOPE_QUALIFIER) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}

private val sessionModule = module {
    single { SettingsViewModel() }
    single {
        TandoorSession(
            settings = get(),
            networkObserver = get(),
            scope = get(APPLICATION_SCOPE_QUALIFIER),
        )
    }
}

private val viewModelModule = module {
    viewModel { (args: AppViewModelArgs) ->
        AppViewModel(
            settings = get(),
            session = get(),
            onBeforeCredentialsCheck = args.onBeforeCredentialsCheck,
            onLaunched = args.onLaunched,
        )
    }
}

fun sharedKoinModules(): List<Module> = listOf(
    platformModule,
    coroutineModule,
    sessionModule,
    viewModelModule,
)

/**
 * Starts Koin with all shared modules. Must be called exactly once per process,
 * before the first composable that resolves an injected dependency.
 *
 * @param config hook for platform-specific configuration (e.g. `androidContext`).
 */
fun initKoin(config: KoinAppDeclaration? = null): KoinApplication = startKoin {
    config?.invoke(this)
    modules(sharedKoinModules())
}
