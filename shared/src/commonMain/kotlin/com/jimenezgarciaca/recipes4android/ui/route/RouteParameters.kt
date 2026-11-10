package com.jimenezgarciaca.recipes4android.ui.route

import androidx.compose.foundation.layout.PaddingValues
import androidx.navigation.NavBackStackEntry
import com.jimenezgarciaca.recipes4android.AppViewModel

data class RouteParameters(
    val vm: AppViewModel,
    val bse: NavBackStackEntry,
    val onBack: (() -> Unit)? = null,
    val pv: PaddingValues = PaddingValues(),
    val goToMealPlanView: () -> Unit = {}
)