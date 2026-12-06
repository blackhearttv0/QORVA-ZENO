package com.qorva.zeno.ui.navigation

sealed class Route(val path: String) {
    data object Splash : Route("splash")
    data object Home : Route("home")
    data object Chat : Route("chat")
    data object Voice : Route("voice")
    data object Tasks : Route("tasks")
    data object Settings : Route("settings")
    data object Permissions : Route("permissions")
}
