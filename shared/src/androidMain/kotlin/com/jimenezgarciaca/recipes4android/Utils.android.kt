package com.jimenezgarciaca.recipes4android

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.view.Window
import android.view.WindowManager
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import co.touchlab.kermit.Logger
import com.jimenezgarciaca.recipes4android.ui.dialog.LaunchTimerInfoBottomSheetState
import com.jimenezgarciaca.recipes4android.ui.dialog.LaunchTimerRangeBottomSheetState
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.recipe_step_timer_created
import com.jimenezgarciaca.recipes4android.resources.recipe_step_timer_error_no_app
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import java.time.LocalDate
import java.time.format.DateTimeFormatter

tailrec fun Context.getActivityWindow(): Window? =
    when (this) {
        is Activity -> window
        is ContextWrapper -> baseContext.getActivityWindow()
        else -> null
    }

@Composable
fun getDialogWindow(): Window? = (LocalView.current.parent as? DialogWindowProvider)?.window

@Composable
fun getActivityWindow(): Window? = LocalView.current.context.getActivityWindow()

// Sin informes de fallo: no se registra nada.
actual fun saveBreadcrumb(key: String, value: String) {
}

@Composable
actual fun kotlinx.datetime.LocalDate.format(pattern: String): String =
    DateTimeFormatter.ofPattern(pattern).format(LocalDate.ofEpochDay(this.toEpochDays().toLong()))

@Composable
actual fun BackHandler(enabled: Boolean, handler: () -> Unit) {
    androidx.activity.compose.BackHandler(enabled, handler)
}

/**
 * Número de pantallas activas que piden mantener la pantalla encendida.
 * Solo se modifica desde efectos de composición (hilo principal).
 */
private var keepScreenOnRequests = 0

/**
 * Mantiene la pantalla encendida mientras el composable esté visible. No requiere
 * permisos: usa FLAG_KEEP_SCREEN_ON de la ventana.
 *
 * Lleva un contador porque durante las transiciones conviven dos pantallas (p. ej.
 * receta y modo cocina): si la que sale quitara el flag sin más, la pantalla podría
 * apagarse con la nueva todavía abierta.
 */
@Composable
actual fun KeepScreenOn() {
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val window = context.getActivityWindow()
        keepScreenOnRequests++
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        onDispose {
            keepScreenOnRequests = (keepScreenOnRequests - 1).coerceAtLeast(0)
            if(keepScreenOnRequests == 0)
                window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

@Composable
actual fun launchMarketPageHandler(): () -> Unit {
    val context = LocalContext.current

    return {
        with(context) {
            try {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=$packageName")
                    )
                )
            } catch (e: ActivityNotFoundException) {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                    )
                )
            }
        }
    }
}

@Composable
actual fun launchWebsiteHandler(): (url: String) -> Unit {
    val context = LocalContext.current

    return {
        CustomTabsIntent.Builder().build()
            .launchUrl(context, Uri.parse(it))
    }
}

@Composable
actual fun launchTimerHandler(
    vm: AppViewModel,
    infoBottomSheetState: LaunchTimerInfoBottomSheetState,
    rangeBottomSheetState: LaunchTimerRangeBottomSheetState
): (fromSeconds: Int, toSeconds: Int, name: String) -> Unit {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    fun startTimer(seconds: Int, name: String) {
        try {
            context.startActivity(
                Intent().apply {
                    action = AlarmClock.ACTION_SET_TIMER
                    putExtra(AlarmClock.EXTRA_LENGTH, seconds)
                    putExtra(AlarmClock.EXTRA_MESSAGE, name)
                    putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                }
            )

            coroutineScope.launch {
                Toast.makeText(
                    context,
                    getString(Res.string.recipe_step_timer_created), Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: ActivityNotFoundException) {
            Logger.e("Utils.android.kt", e)

            coroutineScope.launch {
                Toast.makeText(
                    context,
                    getString(Res.string.recipe_step_timer_error_no_app), Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    return handler@{ fromSeconds, toSeconds, name ->
        if (fromSeconds == toSeconds) {
            startTimer(fromSeconds, name)
            return@handler
        }

        rangeBottomSheetState.open(
            from = fromSeconds,
            to = toSeconds
        ) {
            startTimer(it, name)
        }
    }
}

actual val isLaunchTimerHandlerImplemented = true

@Composable
actual fun shareContentHandler(): (title: String, text: String) -> Unit {
    val context = LocalContext.current

    return { title, text ->
        context.startActivity(
            Intent.createChooser(Intent().apply {
                action = Intent.ACTION_SEND

                putExtra(Intent.EXTRA_TITLE, title)
                putExtra(
                    Intent.EXTRA_TEXT,
                    text
                )

                type = "text/plain"
            }, null)
        )
    }
}

@Composable
actual fun closeAppHandler(): () -> Unit {
    val context = LocalContext.current

    return {
        (context as? Activity)?.finish()
    }
}

actual val Throwable.isTlsException: Boolean
    get() =
        generateSequence(this) { it.cause }.any {
            it is javax.net.ssl.SSLException || it is java.security.cert.CertificateException
        }
