package com.jimenezgarciaca.recipes4android.ui.route.main.subroute

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.jimenezgarciaca.recipes4android.AppViewModel
import com.jimenezgarciaca.recipes4android.ui.route.RouteParameters

@Composable
fun MainSubrouteNavigation(
    vm: AppViewModel,
    controller: NavHostController
) {
    vm.mainSubNavHostController = controller

    NavHost(
        navController = controller,
        startDestination = "home",
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        mainSubroutes.forEach { route ->
            composable(
                route = route.route,
                arguments = route.arguments,
                deepLinks = route.deepLinks,
                content = {
                    val p = RouteParameters(vm, it)
                    route.content(this, p)
                },
                enterTransition = route.animation.enterTransition,
                exitTransition = route.animation.exitTransition,
                popEnterTransition = route.animation.popEnterTransition,
                popExitTransition = route.animation.popExitTransition
            )
        }
    }
}