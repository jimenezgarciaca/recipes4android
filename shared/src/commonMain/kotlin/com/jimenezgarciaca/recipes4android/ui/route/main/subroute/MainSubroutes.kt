package com.jimenezgarciaca.recipes4android.ui.route.main.subroute

import com.jimenezgarciaca.recipes4android.ui.route.Animation
import com.jimenezgarciaca.recipes4android.ui.route.Route
import com.jimenezgarciaca.recipes4android.ui.route.main.subroute.favorites.RouteMainSubrouteFavorites
import com.jimenezgarciaca.recipes4android.ui.route.main.subroute.home.RouteMainSubrouteHome
import com.jimenezgarciaca.recipes4android.ui.route.main.subroute.settings.RouteMainSubrouteSettings

val mainSubroutes = listOf(
    Route("home", Animation.NONE) { RouteMainSubrouteHome(p = it) },
    Route("favorites", Animation.NONE) { RouteMainSubrouteFavorites(p = it) },
    Route("settings", Animation.NONE) { RouteMainSubrouteSettings(p = it) }
)
