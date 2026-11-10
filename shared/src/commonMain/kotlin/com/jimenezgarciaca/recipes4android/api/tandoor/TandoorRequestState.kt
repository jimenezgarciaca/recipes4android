package com.jimenezgarciaca.recipes4android.api.tandoor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import co.touchlab.kermit.Logger
import kotlin.coroutines.cancellation.CancellationException

enum class TandoorRequestStateState {
    IDLE,
    LOADING,
    ERROR,
    SUCCESS
}

class TandoorRequestState {
    var state by mutableStateOf(TandoorRequestStateState.IDLE)
    var error by mutableStateOf<TandoorRequestsError?>(null)

    suspend fun <T> wrapRequest(request: suspend () -> T): T? {
        error = null
        state = TandoorRequestStateState.LOADING

        try {
            val value = request()
            state = TandoorRequestStateState.SUCCESS

            return value
        } catch(e: CancellationException) {
            throw e
        } catch(e: TandoorRequestsError) {
            Logger.e("TandoorRequestState.kt", e)
            Logger.e("TandoorRequestState.kt", e.throwable)
            error = e
            state = TandoorRequestStateState.ERROR
        }

        return null
    }

    fun reset() {
        state = TandoorRequestStateState.IDLE
        error = null
    }

}

@Composable
fun rememberTandoorRequestState(): TandoorRequestState {
    return remember { TandoorRequestState() }
}