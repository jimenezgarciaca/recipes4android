package com.jimenezgarciaca.recipes4android.ui

import androidx.compose.runtime.Composable
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestState
import com.jimenezgarciaca.recipes4android.ui.dialog.TandoorRequestErrorDialog

@Composable
fun TandoorRequestErrorHandler(
    state: TandoorRequestState,
    onDismissDialog: () -> Unit = { }
) {
    TandoorRequestErrorDialog(
        state = state,
        onDismiss = onDismissDialog
    )
}