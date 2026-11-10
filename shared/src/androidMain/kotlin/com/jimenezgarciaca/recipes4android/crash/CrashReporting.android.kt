package com.jimenezgarciaca.recipes4android.crash

import androidx.compose.runtime.Composable

/**
 * Sin envío de informes de fallo: la app no transmite datos a terceros.
 * Al devolver null, la interfaz oculta los botones de "enviar informe".
 */
@Composable
actual fun crashReportHandler(): ((error: Throwable?) -> Unit)? = null
