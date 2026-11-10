package com.jimenezgarciaca.recipes4android.ui.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.jimenezgarciaca.recipes4android.AppViewModel

@Composable
fun rememberLaunchTimerInfoBottomSheetState(): LaunchTimerInfoBottomSheetState {
    return remember {
        LaunchTimerInfoBottomSheetState()
    }
}

class LaunchTimerInfoBottomSheetState(
    val shown: MutableState<Boolean> = mutableStateOf(false)
) {
    fun open() {
        this.shown.value = true
    }

    fun dismiss() {
        this.shown.value = false
    }
}

/**
 * En kitshn esta hoja explicaba cómo instalar un atajo de temporizador en iOS.
 * En Android los temporizadores se lanzan directamente con la app de reloj,
 * así que no muestra nada.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun LaunchTimerInfoBottomSheet(
    vm: AppViewModel,
    state: LaunchTimerInfoBottomSheetState
) {
}
