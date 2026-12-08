package com.jimenezgarciaca.recipes4android

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.view.View
import android.view.Window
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
import java.util.WeakHashMap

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

@Composable
actual fun kotlinx.datetime.LocalDate.format(pattern: String): String =
    DateTimeFormatter.ofPattern(pattern).format(LocalDate.ofEpochDay(this.toEpochDays().toLong()))

@Composable
actual fun BackHandler(enabled: Boolean, handler: () -> Unit) {
    androidx.activity.compose.BackHandler(enabled, handler)
}

/**
 * Peticiones de mantener la pantalla encendida, por vista raíz. Cada ventana
 * (actividad, diálogo a pantalla completa) tiene la suya. Solo se modifica desde
 * efectos de composición (hilo principal).
 */
private val keepScreenOnRequests = WeakHashMap<View, Int>()

/**
 * Mantiene la pantalla encendida mientras el composable esté visible. No requiere
 * permisos.
 *
 * Se aplica a la ventana en la que se dibuja el composable (View.keepScreenOn) y no a
 * la de la actividad: Android ignora la marca de una ventana tapada por otra a pantalla
 * completa, como el diálogo con el que se abre una receta desde la búsqueda.
 *
 * Lleva un contador porque durante las transiciones conviven dos pantallas en la misma
 * ventana (p. ej. receta y modo cocina): si la que sale quitara la marca sin más, la
 * pantalla podría apagarse con la nueva todavía abierta.
 */
@Composable
actual fun KeepScreenOn() {
    val view = LocalView.current

    DisposableEffect(view) {
        keepScreenOnRequests[view] = (keepScreenOnRequests[view] ?: 0) + 1
        view.keepScreenOn = true

        onDispose {
            val remaining = (keepScreenOnRequests[view] ?: 1) - 1
            if(remaining <= 0) {
                keepScreenOnRequests.remove(view)
                view.keepScreenOn = false
            } else {
                keepScreenOnRequests[view] = remaining
            }
        }
    }
}

@Composable
actual fun shareTextHandler(): (text: String) -> Unit {
    val context = LocalContext.current

    return { text ->
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }

        try {
            context.startActivity(Intent.createChooser(send, null))
        } catch(e: ActivityNotFoundException) {
            Logger.e("Utils.android.kt", e)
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
