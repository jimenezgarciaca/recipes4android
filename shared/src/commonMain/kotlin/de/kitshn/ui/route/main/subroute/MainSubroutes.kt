package de.kitshn.ui.route.main.subroute

import de.kitshn.ui.route.Animation
import de.kitshn.ui.route.Route
import de.kitshn.ui.route.main.subroute.favorites.RouteMainSubrouteFavorites
import de.kitshn.ui.route.main.subroute.home.RouteMainSubrouteHome
import de.kitshn.ui.route.main.subroute.settings.RouteMainSubrouteSettings

val mainSubroutes = listOf(
    Route("home", Animation.NONE) { RouteMainSubrouteHome(p = it) },
    Route("favorites", Animation.NONE) { RouteMainSubrouteFavorites(p = it) },
    Route("settings", Animation.NONE) { RouteMainSubrouteSettings(p = it) }
)
