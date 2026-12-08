package com.example.alertavecinal.presentation.navigation

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object MapFeed : Screen("map_feed")
    object CreateReport : Screen("create_report")
    object Settings : Screen("settings")
    object IncidentDetail : Screen("incident_detail/{incidentId}") {
        fun createRoute(incidentId: String) = "incident_detail/$incidentId"
    }
}
