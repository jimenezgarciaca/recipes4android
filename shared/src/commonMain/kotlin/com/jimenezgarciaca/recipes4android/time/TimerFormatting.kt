package com.jimenezgarciaca.recipes4android.time

import androidx.compose.runtime.Composable
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.common_hour_short
import com.jimenezgarciaca.recipes4android.resources.common_minute_min
import org.jetbrains.compose.resources.stringResource

@Composable
fun Int.formatTimerSeconds(): String {
    val h = this / 3600
    val m = (this % 3600) / 60
    val s = this % 60
    val hourStr = stringResource(Res.string.common_hour_short)
    val minStr = stringResource(Res.string.common_minute_min)
    return buildList {
        if (h > 0) add("$h $hourStr")
        if (m > 0) add("$m $minStr")
        if (s > 0 || (h == 0 && m == 0)) add("${s}s")
    }.joinToString(" ")
}
