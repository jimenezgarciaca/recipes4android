package com.jimenezgarciaca.recipes4android

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import co.touchlab.kermit.Logger
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorCredentials
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestsError
import com.jimenezgarciaca.recipes4android.session.TandoorSession
import com.jimenezgarciaca.recipes4android.ui.state.clearForeverRememberMutableStateList
import com.jimenezgarciaca.recipes4android.ui.state.clearForeverRememberNotSavable
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AppViewModel(
    val settings: SettingsViewModel,
    private val session: TandoorSession
) : ViewModel() {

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

    private var initComplete = false

    fun init() {
        if(initComplete) return
        initComplete = true

        viewModelScope.launch {
            val credentials = session.loadPersistedCredentials()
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
        }
    }

    fun navigateTo(mainRoute: String, subRoute: String? = null) {
        // volver a la ruta si ya está en la pila, en vez de apilar otra copia
        if(navHostController?.currentDestination?.route != mainRoute) {
            if(navHostController?.popBackStack(mainRoute, inclusive = false) != true)
                navHostController?.navigate(mainRoute)
        }

        if(subRoute == null) return

        if(mainSubNavHostController?.currentDestination?.route != subRoute)
            mainSubNavHostController?.navigate(subRoute) {
                popUpTo("home")
                launchSingleTop = true
            }
    }

    fun signIn(client: TandoorClient, credentials: TandoorCredentials) {
        session.signIn(client, credentials)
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
        session.client?.let { favorites.init(it) }

        // las cachés de pantalla apuntan a objetos del cliente anterior
        clearForeverRememberNotSavable()
        clearForeverRememberMutableStateList()
    }

    fun signOut() {
        session.signOut()

        // el proceso puede seguir vivo tras cerrar la actividad: sin esto, el inicio
        // mostraría los resultados en caché de la sesión anterior
        clearForeverRememberNotSavable()
        clearForeverRememberMutableStateList()
    }

}
