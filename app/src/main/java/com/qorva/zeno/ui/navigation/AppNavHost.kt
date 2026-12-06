package com.qorva.zeno.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.qorva.zeno.ui.screens.ChatScreen
import com.qorva.zeno.ui.screens.VoiceScreen
import com.qorva.zeno.ui.screens.TasksScreen
import com.qorva.zeno.ui.screens.SettingsScreen
import com.qorva.zeno.ui.screens.PermissionsScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Route.Chat.path
    ) {
        composable(Route.Chat.path) {
            ChatScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Voice.path) {
            VoiceScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Tasks.path) {
            TasksScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Settings.path) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenPermissions = {
                    navController.navigate(Route.Permissions.path)
                }
            )
        }

        composable(Route.Permissions.path) {
            PermissionsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
