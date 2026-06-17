package dev.alsatianconsulting.gitvanity.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.alsatianconsulting.gitvanity.ui.screens.*
import dev.alsatianconsulting.gitvanity.ui.viewmodel.AuthViewModel
import dev.alsatianconsulting.gitvanity.ui.viewmodel.UserListType

sealed class Screen(val route: String) {
    object TokenSetup : Screen("token_setup")
    object RepoList : Screen("repo_list")
    object AddRepo : Screen("add_repo")
    object Dashboard : Screen("dashboard")
    object Settings : Screen("settings")
    object Users : Screen("users/{repoId}/{type}") {
        fun createRoute(repoId: String, type: UserListType) = "users/$repoId/${type.name}"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val hasToken by authViewModel.hasToken.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (hasToken) Screen.RepoList.route else Screen.TokenSetup.route
    ) {
        composable(Screen.TokenSetup.route) {
            TokenSetupScreen(
                onTokenSaved = {
                    navController.navigate(Screen.RepoList.route) { popUpTo(0) }
                }
            )
        }
        composable(Screen.RepoList.route) {
            RepoListScreen(
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) { launchSingleTop = true }
                },
                onAddRepo = { navController.navigate(Screen.AddRepo.route) },
                onSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.AddRepo.route) {
            AddRepoScreen(
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.RepoList.route)
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNoRepo = {
                    navController.navigate(Screen.RepoList.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                onNavigateToRepoList = { navController.popBackStack(Screen.RepoList.route, false) },
                onAddRepo = { navController.navigate(Screen.AddRepo.route) },
                onSettings = { navController.navigate(Screen.Settings.route) },
                onViewUsers = { repoId, type ->
                    navController.navigate(Screen.Users.createRoute(repoId, type))
                }
            )
        }
        composable(
            Screen.Users.route,
            arguments = listOf(
                navArgument("repoId") { type = NavType.StringType },
                navArgument("type") { type = NavType.StringType }
            )
        ) {
            UsersScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.clearToken()
                    navController.navigate(Screen.TokenSetup.route) { popUpTo(0) }
                }
            )
        }
    }
}
