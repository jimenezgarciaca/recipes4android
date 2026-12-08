@file:OptIn(ExperimentalTime::class)

package com.jimenezgarciaca.recipes4android

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestState
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestStateState
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorFood
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorKeyword
import com.jimenezgarciaca.recipes4android.ui.dialog.LaunchTimerInfoBottomSheetState
import com.jimenezgarciaca.recipes4android.ui.dialog.LaunchTimerRangeBottomSheetState
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.common_day_after_tomorrow
import com.jimenezgarciaca.recipes4android.resources.common_day_before_yesterday
import com.jimenezgarciaca.recipes4android.resources.common_hour_short
import com.jimenezgarciaca.recipes4android.resources.common_minute_min
import com.jimenezgarciaca.recipes4android.resources.common_today
import com.jimenezgarciaca.recipes4android.resources.common_tomorrow
import com.jimenezgarciaca.recipes4android.resources.common_yesterday
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.internal.FormatLanguage
import nl.jacobras.humanreadable.HumanReadable
import org.jetbrains.compose.resources.stringResource
import kotlin.math.floor
import kotlin.math.round
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

fun HapticFeedback.handleTandoorRequestState(state: TandoorRequestState) {
    performHapticFeedback(
        when(state.state) {
            TandoorRequestStateState.SUCCESS -> HapticFeedbackType.Confirm
            TandoorRequestStateState.ERROR -> HapticFeedbackType.Reject
            else -> HapticFeedbackType.SegmentFrequentTick
        }
    )
}

@Composable
fun HapticFeedback.handlePagerState(state: PagerState) {
    var lastPage by remember { mutableStateOf(state.currentPage) }

    LaunchedEffect(state.currentPageOffsetFraction, state.currentPage) {
        if(lastPage != state.currentPage) {
            lastPage = state.currentPage
            performHapticFeedback(HapticFeedbackType.Confirm)
            delay(100)
        }
    }
}

val json = Json { ignoreUnknownKeys = true }

@OptIn(InternalSerializationApi::class)
inline fun <reified T> Json.maybeDecodeFromString(
    @FormatLanguage(
        "json",
        "",
        ""
    ) string: String
): T? {
    return try {
        decodeFromString<T>(string)
    } catch(e: Exception) {
        null
    }
}

fun formatDecimalToFraction(decimal: Double): String {
    return if(decimal == 0.0) ""
    else if(decimal <= 0.16) "⅛"
    else if(decimal <= 0.23) "⅕"
    else if(decimal <= 0.29) "¼"
    else if(decimal <= 0.35) "⅓"
    else if(decimal <= 0.39) "⅜"
    else if(decimal <= 0.45) "⅖"
    else if(decimal <= 0.55) "½"
    else if(decimal <= 0.61) "⅗"
    else if(decimal <= 0.65) "⅝"
    else if(decimal <= 0.71) "⅔"
    else if(decimal <= 0.78) "¾"
    else if(decimal <= 0.84) "⅘"
    else "⅞"
}

fun Double.roundToPrecision(precision: Double): Double {
    if(precision <= 0.0) return this
    return round(this / precision) * precision
}

fun Double.formatAmount(fractional: Boolean = true): String {
    if(fractional) {
        val int = floor(this).toInt()
        val decimal = this - int

        val value = if(int == 0) "" else "$int "
        return "$value${formatDecimalToFraction(decimal)}"
    } else {
        try {
            return HumanReadable.number(this, 2).run {
                if(endsWith("00")) {
                    substring(0, length - 3)
                } else if(endsWith("0")) {
                    substring(0, length - 1)
                } else {
                    this
                }
            }
        } catch(e: Exception) {
            Logger.e("Utils.kt", e)
            return this.toString()
        }
    }
}

fun Boolean.toTFString(): String {
    return if(this) "true" else "false"
}

@OptIn(FormatStringsInDatetimeFormats::class)
fun String.parseTandoorDate(): LocalDate {
    if(this.length > 14) {
        return Instant.parse(this).toLocalDateTime(TimeZone.currentSystemDefault()).date
    }

    // legacy for version < 1.15.18
    return LocalDate.parse(this, LocalDate.Format { byUnicodePattern("yyyy-MM-dd") })
}

@Composable
expect fun LocalDate.format(pattern: String): String

@Composable
fun LocalDate.toHumanReadableDateLabel(): String {
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    val diff = this.toEpochDays() - today.toEpochDays()

    var label = when(diff) {
        2L -> stringResource(Res.string.common_day_after_tomorrow)
        1L -> stringResource(Res.string.common_tomorrow)
        0L -> stringResource(Res.string.common_today)
        -1L -> stringResource(Res.string.common_yesterday)
        -2L -> stringResource(Res.string.common_day_before_yesterday)
        else -> { null }
    }

    if(label == "null") label = null

    return label ?: if(diff in 0L..6L) {
        this.format("EEEE")
    }else if(this.year == today.year) {
        this.format("EE, dd. MMM")
    } else {
        this.format("dd. MMMM yyyy")
    }
}

@Composable
fun Int.formatDuration(): String {
    val components = mutableListOf<String>()
    if(this > 59) components.add("${this / 60} ${stringResource(Res.string.common_hour_short)}")
    (this % 60).takeIf { it > 0 }?.let {
        components.add("$it ${stringResource(Res.string.common_minute_min)}")
    }
    return components.joinToString(separator = " ")
}

fun List<TandoorKeyword>.keywordToIdList(): List<Int> {
    val idList = mutableListOf<Int>()
    this.forEach { idList.add(it.id) }
    return idList
}

fun List<TandoorFood>.foodToIdList(): List<Int> {
    val idList = mutableListOf<Int>()
    this.forEach { idList.add(it.id) }
    return idList
}

internal fun LazyListState.reachedBottom(buffer: Int = 1): Boolean {
    val lastVisibleItem = this.layoutInfo.visibleItemsInfo.lastOrNull()
    return lastVisibleItem?.index != 0 && lastVisibleItem?.index == this.layoutInfo.totalItemsCount - buffer
}


// adds missing functionality
fun <T : Any> MutableList<T>.removeIf(check: (T) -> Boolean) {
    this.toImmutableList().forEach {
        if(check(it)) this.remove(it)
    }
}

/**
 * En compilaciones no depurables solo se registran avisos y errores: los mensajes de
 * depuración incluyen la URL del servidor.
 */
fun configureLogging(debuggable: Boolean) {
    if(!debuggable) Logger.setMinSeverity(Severity.Warn)
}

@Composable
expect fun BackHandler(enabled: Boolean = true, handler: () -> Unit)

@Composable
expect fun KeepScreenOn()

@Composable
expect fun launchWebsiteHandler(): (url: String) -> Unit

/** Abre el menú Compartir del sistema con un texto. */
@Composable
expect fun shareTextHandler(): (text: String) -> Unit

@Composable
expect fun launchTimerHandler(
    vm: AppViewModel,
    infoBottomSheetState: LaunchTimerInfoBottomSheetState,
    rangeBottomSheetState: LaunchTimerRangeBottomSheetState
): (fromSeconds: Int, toSeconds: Int, name: String) -> Unit

@Composable
expect fun closeAppHandler(): () -> Unit

expect val Throwable.isTlsException: Boolean