package com.jimenezgarciaca.recipes4android.crash

import androidx.compose.runtime.Composable

@Composable
expect fun crashReportHandler(): ((error: Throwable?) -> Unit)?