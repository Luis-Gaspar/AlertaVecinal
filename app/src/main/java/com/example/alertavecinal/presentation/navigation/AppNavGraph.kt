package com.example.alertavecinal.presentation.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.alertavecinal.domain.usecase.ObserveAuthSessionUseCase
import com.example.alertavecinal.presentation.auth.AuthScreen
import com.example.alertavecinal.presentation.create.CreateReportScreen
import com.example.alertavecinal.presentation.detail.IncidentDetailScreen
import com.example.alertavecinal.presentation.map.MapFeedScreen
import com.example.alertavecinal.presentation.settings.SettingsScreen

@Composable
fun AppNavGraph(
    observeAuthSessionUseCase: ObserveAuthSessionUseCase
) {
    val navController = rememberNavController()
    val authSession by observeAuthSessionUseCase().collectAsState(initial = null)

    val startDestination = if (authSession != null) Screen.MapFeed.route else Screen.Auth.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Auth.route) {
            AuthScreen(
                onNavigateToMain = {
                    navController.navigate(Screen.MapFeed.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.MapFeed.route) {
            MapFeedScreen(
                onNavigateToCreate = { navController.navigate(Screen.CreateReport.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToDetail = { incidentId -> navController.navigate(Screen.IncidentDetail.createRoute(incidentId)) },
                onLogout = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.MapFeed.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.CreateReport.route) {
            CreateReportScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.IncidentDetail.route,
            arguments = listOf(navArgument("incidentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val incidentId = backStackEntry.arguments?.getString("incidentId").orEmpty()
            IncidentDetailScreen(
                incidentId = incidentId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
