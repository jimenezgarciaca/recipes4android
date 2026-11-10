package com.jimenezgarciaca.recipes4android.ui.route.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jimenezgarciaca.recipes4android.AppViewModel
import com.jimenezgarciaca.recipes4android.ui.route.RouteParameters
import com.jimenezgarciaca.recipes4android.ui.route.routes

@Composable
fun PrimaryNavigation(
    vm: AppViewModel
) {
    val controller = rememberNavController()
    vm.navHostController = controller

    NavHost(
        modifier = Modifier.fillMaxSize(),
        navController = controller,
        startDestination = "main"
    ) {
        routes.forEach { route ->
            composable(
                route = route.route,
                arguments = route.arguments,
                deepLinks = route.deepLinks,
                content = {
                    val animatedScope = this
                    val p = RouteParameters(vm, it, { controller.popBackStack() })
                    Box(Modifier.fillMaxSize()) { route.content(animatedScope, p) }
                },
                enterTransition = route.animation.enterTransition,
                exitTransition = route.animation.exitTransition,
                popEnterTransition = route.animation.popEnterTransition,
                popExitTransition = route.animation.popExitTransition
            )
        }
    }
}