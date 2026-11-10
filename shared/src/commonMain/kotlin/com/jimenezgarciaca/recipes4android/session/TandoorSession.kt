package com.jimenezgarciaca.recipes4android.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.jimenezgarciaca.recipes4android.SettingsViewModel
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorCredentials
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Owns the currently-active Tandoor session: the [TandoorClient] and its
 * persisted credentials.
 * [client] is a state to provide recomposition on change
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TandoorSession(
    private val settings: SettingsViewModel,
    networkObserver: NetworkObserver,
    scope: CoroutineScope,
) {
    var client: TandoorClient? by mutableStateOf(null)

    /**
     * `true` iff the device has connectivity AND the last Tandoor call wasn't a
     * transport failure. HTTP 4xx/5xx don't flip this — the server is reachable,
     * it just refused. Used to gate destructive operations like delete().
     */
    val isOnline: StateFlow<Boolean> =
        combine(
            networkObserver.isConnected,
            snapshotFlow { client }.flatMapLatest { it?.lastCallSucceeded ?: flowOf(true) },
        ) { connected, callOk -> connected && callOk }
            .stateIn(scope, SharingStarted.Eagerly, true)

    suspend fun loadPersistedCredentials(): TandoorCredentials? =
        settings.getTandoorCredentials.first()

    /** Get client from prior saved credentials */
    fun hydrate(credentials: TandoorCredentials) {
        if (client == null) {
            val newClient = TandoorClient(credentials)
            client = newClient
        }
    }

    /** Completed sign-in new client and persist credentials */
    fun signIn(client: TandoorClient, credentials: TandoorCredentials) {
        this.client = client
        settings.saveTandoorCredentials(credentials)
    }

    fun updateCredentials(credentials: TandoorCredentials) {
        val previous = client
        client = TandoorClient(credentials)
        previous?.httpClient?.close()
        settings.saveTandoorCredentials(credentials)
    }

    /** Drop client and wipe persisted credentials */
    fun signOut() {
        val previous = client
        client = null
        previous?.httpClient?.close()
        settings.saveTandoorCredentials(null)
    }
}
