package com.qorva.zeno.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.qorva.zeno.ui.screens.ChatScreen
import com.qorva.zeno.ui.screens.HomeScreen
import com.qorva.zeno.ui.screens.PermissionsScreen
import com.qorva.zeno.ui.screens.SettingsScreen
import com.qorva.zeno.ui.screens.SplashScreen
import com.qorva.zeno.ui.screens.TasksScreen
import com.qorva.zeno.ui.screens.VoiceScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Route.Splash.path) {
        composable(Route.Splash.path) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Route.Home.path) {
                        popUpTo(Route.Splash.path) { inclusive = true }
                    }
                }
            )
        }
        composable(Route.Home.path) {
            HomeScreen(
                onOpenChat = { navController.navigate(Route.Chat.path) },
                onOpenVoice = { navController.navigate(Route.Voice.path) },
                onOpenTasks = { navController.navigate(Route.Tasks.path) },
                onOpenSettings = { navController.navigate(Route.Settings.path) },
                onOpenPermissions = { navController.navigate(Route.Permissions.path) }
            )
        }
        composable(Route.Chat.path) {
            ChatScreen(onBack = { navController.popBackStack() })
        }
        composable(Route.Voice.path) {
            VoiceScreen(onBack = { navController.popBackStack() })
        }
        composable(Route.Tasks.path) {
            TasksScreen(onBack = { navController.popBackStack() })
        }
        composable(Route.Settings.path) {
            SettingsScreen(onBack = { navController.popBackStack(), onOpenPermissions = { navController.navigate(Route.Permissions.path) })
        }
        composable(Route.Permissions.path) {
            PermissionsScreen(onBack = { navController.popBackStack() })
        }
    }
}
