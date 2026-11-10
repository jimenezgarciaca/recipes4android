@file:OptIn(ExperimentalTime::class)

package com.jimenezgarciaca.recipes4android

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import co.touchlab.kermit.Logger
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorCredentials
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestsError
import com.jimenezgarciaca.recipes4android.session.TandoorSession
import com.jimenezgarciaca.recipes4android.ui.route.main.clearRememberAlternateNavController
import com.jimenezgarciaca.recipes4android.ui.state.clearForeverRememberMutableStateList
import com.jimenezgarciaca.recipes4android.ui.state.clearForeverRememberNotSavable
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Runtime-only parameters for [AppViewModel] (callbacks supplied by the UI
 * layer). Passed via `parametersOf(...)` when resolving the VM.
 */
data class AppViewModelArgs(
    /** Called before potential onboarding. Aborts onboarding if `true` is returned. */
    val onBeforeCredentialsCheck: (credentials: TandoorCredentials?) -> Boolean = { false },

    /** Called after onboarding checks and completed onboarding. */
    val onLaunched: () -> Unit = { }
)

class AppViewModel(
    val settings: SettingsViewModel,
    private val session: TandoorSession,

    val onBeforeCredentialsCheck: (credentials: TandoorCredentials?) -> Boolean = { false },
    val onLaunched: () -> Unit = { }
) : ViewModel() {

    var isTest: Boolean = false

    var navHostController: NavHostController? = null
    var mainSubNavHostController: NavHostController? = null

    var tandoorClient: TandoorClient?
        get() = session.client
        set(value) { session.client = value }

    val isOnline: StateFlow<Boolean> = session.isOnline

    val favorites = FavoritesViewModel()

    val uiState = UiStateModel()

    fun searchKeyword(id: Int) {
        viewModelScope.launch {
            navigateTo("main", "home")
            uiState.searchKeyword.set(id)
        }
    }

    fun searchCreatedBy(id: Int) {
        viewModelScope.launch {
            navigateTo("main", "home")
            uiState.searchCreatedBy.set(id)
        }
    }

    fun viewRecipe(id: Int) {
        viewModelScope.launch {
            navigateTo("main", "home")
            uiState.viewRecipe.set(id)
        }
    }

    private var initTime = 0L
    private var initComplete = false

    fun init() {
        if(initComplete) return
        initComplete = true

        initTime = Clock.System.now()
            .toEpochMilliseconds()

        viewModelScope.launch {
            if(settings.getFirstRunTime.first() == -1L)
                settings.setFirstRunTime()

            val credentials = session.loadPersistedCredentials()
            if(onBeforeCredentialsCheck(credentials)) return@launch

            if(credentials == null) {
                navHostController!!.navigate("onboarding/signIn") {
                    popUpTo("main") {
                        inclusive = true
                    }
                }
                return@launch
            }

            session.hydrate(credentials)
            favorites.init(session.client!!)

            viewModelScope.launch {
                snapshotFlow { session.client }
                    .combine(settings.getTandoorTimeoutSettings) { client, timeout -> client to timeout }
                    .collect { (client, timeout) ->
                        client?.configureTimeouts(timeout)
                    }
            }

            try {
                session.client!!.serverSettings.current()
            } catch(e: TandoorRequestsError) {
                if(e.response?.status == HttpStatusCode.NotFound) {
                    navHostController?.navigate("alert/outdatedV1Instance") {
                        popUpTo("main") {
                            inclusive = true
                        }
                    }

                    return@launch
                }

                Logger.e("AppViewModel.kt", e)
            } catch(e: Exception) {
                Logger.e("AppViewModel.kt", e)
            }

            onLaunched()
        }
    }

    fun navigateTo(mainRoute: String, subRoute: String? = null) {
        if(!navHostController?.currentDestination?.route.equals(mainRoute))
            navHostController?.navigate(mainRoute)

        if(subRoute == null) return

        if(!mainSubNavHostController?.currentDestination?.route.equals(subRoute))
            mainSubNavHostController?.navigate(subRoute)
    }

    // reset app and cached/saved objects — used for example for changing spaces
    fun refreshApp() {
        viewModelScope.launch {
            uiState.blockUI = true
            delay(250)

            clearForeverRememberNotSavable()
            clearForeverRememberMutableStateList()
            clearRememberAlternateNavController()

            delay(250)
            uiState.blockUI = false
        }
    }

    fun signIn(client: TandoorClient, credentials: TandoorCredentials) {
        session.signIn(client, credentials)
        settings.setOnboardingCompleted(true)
        favorites.init(client)

        navHostController?.navigate("main") {
            popUpTo("onboarding/signIn") {
                inclusive = true
            }
        }
    }

    /** Replace the active session credentials without re-running onboarding. */
    fun updateCredentials(credentials: TandoorCredentials) {
        session.updateCredentials(credentials)
    }

    fun signOut() {
        settings.setOnboardingCompleted(false)
        session.signOut()
    }

}
