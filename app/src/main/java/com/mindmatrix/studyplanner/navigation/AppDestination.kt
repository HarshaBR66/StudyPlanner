package com.mindmatrix.studyplanner.navigation

sealed class AppDestination(val route: String, val title: String) {
    data object Onboarding : AppDestination("onboarding", "Welcome")
    data object Dashboard : AppDestination("dashboard", "Dashboard")
    data object Planner : AppDestination("planner", "Planner")
    data object Focus : AppDestination("focus", "Focus")
    data object Insights : AppDestination("insights", "Insights")
    data object Profile : AppDestination("profile", "Profile")
}
