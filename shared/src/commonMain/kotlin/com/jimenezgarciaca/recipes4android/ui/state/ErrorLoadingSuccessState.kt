package com.jimenezgarciaca.recipes4android.ui.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun rememberErrorLoadingSuccessState(
    initialValue: ErrorLoadingSuccessState = ErrorLoadingSuccessState.LOADING
): MutableState<ErrorLoadingSuccessState> {
    return rememberSaveable {
        mutableStateOf(initialValue)
    }
}

enum class ErrorLoadingSuccessState {
    LOADING,
    ERROR,
    SUCCESS
}
