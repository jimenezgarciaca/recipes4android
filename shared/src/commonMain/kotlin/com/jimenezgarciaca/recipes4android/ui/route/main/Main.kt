package com.jimenezgarciaca.recipes4android.ui.route.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.jimenezgarciaca.recipes4android.saveBreadcrumb
import com.jimenezgarciaca.recipes4android.ui.route.RouteParameters
import com.jimenezgarciaca.recipes4android.ui.route.main.subroute.MainSubrouteNavigation
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.common_favorites
import com.jimenezgarciaca.recipes4android.resources.navigation_recipes
import com.jimenezgarciaca.recipes4android.resources.navigation_settings
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

enum class AppDestinations(
    val label: StringResource,
    val activeIcon: ImageVector,
    val icon: ImageVector,
    val route: String,
    val offlineReady: Boolean
) {
    HOME(
        Res.string.navigation_recipes,
        Icons.Rounded.Search,
        Icons.Outlined.Search,
        "home",
        false
    ),
    FAVORITES(
        Res.string.common_favorites,
        Icons.Rounded.Favorite,
        Icons.Outlined.FavoriteBorder,
        "favorites",
        false
    ),
    SETTINGS(
        Res.string.navigation_settings,
        Icons.Rounded.Settings,
        Icons.Outlined.Settings,
        "settings",
        true
    ),
}

@Composable
fun RouteMain(p: RouteParameters) {
    if(p.vm.tandoorClient == null) return

    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }
    val mainSubNavHostController = rememberAlternateNavController()

    val destination by mainSubNavHostController.currentBackStackEntryAsState()
    LaunchedEffect(destination) {
        val route = destination?.destination?.route ?: ""
        saveBreadcrumb("subNavRoute", route)

        AppDestinations.entries.forEach {
            if(!route.startsWith(it.route)) return@forEach
            currentDestination = it
        }
    }

    val isOnline by p.vm.isOnline.collectAsState()
    val isOffline = !isOnline

    NavigationSuiteScaffold(
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationRailContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        ),
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                // don't display when in offline mode and destination isn't offline ready
                if(isOffline && !it.offlineReady) return@forEach

                item(
                    icon = {
                        Icon(
                            imageVector = if(it == currentDestination) it.activeIcon else it.icon,
                            contentDescription = stringResource(it.label)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(it.label),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selected = it == currentDestination,
                    onClick = {
                        currentDestination = it
                        mainSubNavHostController.navigate(it.route)
                    }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        MainSubrouteNavigation(p.vm, mainSubNavHostController)
    }
}

// alternate saving method because multiple rememberNavController() cause problem at jvmMain and iosMain
@Composable
expect fun rememberAlternateNavController(): NavHostController

expect fun clearRememberAlternateNavController()