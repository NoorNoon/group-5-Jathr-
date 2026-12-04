package com.example.jather.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.jather.ui.screens.plans.PlanEditorRoute
import com.example.jather.ui.screens.plans.PlanPreviewRoute
import com.example.jather.ui.screens.plans.PlansListRoute

fun NavController.navigateToPlanEditor(clientId: Int) {
    navigate(Screen.PlanEditor.createRoute(clientId))
}

fun NavController.navigateToPlanPreview(clientId: Int) {
    navigate(Screen.PlanPreview.createRoute(clientId))
}

fun NavController.navigateBackToPlans() {
    if (!popBackStack(Screen.NutritionPlans.route, false)) {
        navigate(Screen.NutritionPlans.route) {
            popUpTo(graph.findStartDestination().id)
            launchSingleTop = true
        }
    }
}

fun NavGraphBuilder.plansGraph(navController: NavController) {

    composable(Screen.NutritionPlans.route) {
        PlansListRoute(navController)
    }

    composable(
        route = Screen.PlanEditor.route,
        arguments = listOf(navArgument("clientId") { type = NavType.IntType })
    ) { backStackEntry ->
        val clientId = backStackEntry.arguments?.getInt("clientId") ?: 0
        PlanEditorRoute(navController, clientId)
    }

    composable(
        route = Screen.PlanPreview.route,
        arguments = listOf(navArgument("clientId") { type = NavType.IntType })
    ) {
        PlanPreviewRoute(navController)
    }
}
