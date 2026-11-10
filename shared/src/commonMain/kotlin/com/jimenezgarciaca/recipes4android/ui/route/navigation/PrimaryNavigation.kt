package com.jimenezgarciaca.recipes4android.ui.route.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jimenezgarciaca.recipes4android.AppViewModel
import com.jimenezgarciaca.recipes4android.saveBreadcrumb
import com.jimenezgarciaca.recipes4android.ui.IOSBackGestureHandler
import com.jimenezgarciaca.recipes4android.ui.route.RouteParameters
import com.jimenezgarciaca.recipes4android.ui.route.routes

@Composable
fun PrimaryNavigation(
    vm: AppViewModel
) {
    val controller = rememberNavController()
    vm.navHostController = controller

    val destination by controller.currentBackStackEntryAsState()
    LaunchedEffect(destination) {
        val route = destination?.destination?.route ?: ""
        saveBreadcrumb("navRoute", route)
    }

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
                    IOSBackGestureHandler(
                        isEnabled = controller.previousBackStackEntry != null,
                        onBack = {
                            controller.popBackStack()
                        }
                    ) {
                        val p = RouteParameters(vm, it, { controller.popBackStack() })
                        route.content(this, p)
                    }
                },
                enterTransition = route.animation.enterTransition,
                exitTransition = route.animation.exitTransition,
                popEnterTransition = route.animation.popEnterTransition,
                popExitTransition = route.animation.popExitTransition
            )
        }
    }
}