package com.example.jather.navigation

import android.net.Uri
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.jather.ui.screens.specialist.ClientListScreen
import com.example.jather.ui.screens.specialist.ClientProfileScreen
import com.example.jather.ui.screens.specialist.NutritionAssessmentScreen
import com.example.jather.ui.screens.specialist.SpecialistMedicalFilesScreen
import com.example.jather.ui.screens.specialist.MedicalAnalysisReviewScreen
import com.example.jather.ui.screens.specialist.ClientMedicalFilesScreen

fun NavController.navigateToSpecialistClients() {
    navigate("specialist_clients")
}

fun NavController.navigateToSpecialistClient(clientId: String) {
    navigate("specialist_client/${Uri.encode(clientId)}")
}

fun NavController.navigateToSpecialistAssessment(clientId: String) {
    navigate("specialist_assessment/${Uri.encode(clientId)}")
}

fun NavController.navigateToSpecialistFiles(clientId: String) {
    navigate("specialist_files/${Uri.encode(clientId)}")
}

fun NavController.navigateToSpecialistAnalysisReview(fileId: String) {
    navigate("specialist_analysis_review/${Uri.encode(fileId)}")
}

fun NavGraphBuilder.specialistGraph(navController: NavController) {
    composable("client_medical_files") { if (!SessionRole.isSpecialist) ClientMedicalFilesScreen(navController) }
    composable("specialist_clients") {
        if (SessionRole.isSpecialist) ClientListScreen(navController)
    }

    composable(
        route = "specialist_client/{clientId}",
        arguments = listOf(navArgument("clientId") { type = NavType.StringType })
    ) { backStackEntry ->
        val clientId = backStackEntry.arguments?.getString("clientId") ?: return@composable
        if (SessionRole.isSpecialist) ClientProfileScreen(navController, clientId)
    }

    composable(
        route = "specialist_assessment/{clientId}",
        arguments = listOf(navArgument("clientId") { type = NavType.StringType })
    ) { backStackEntry ->
        val clientId = backStackEntry.arguments?.getString("clientId") ?: return@composable
        if (SessionRole.isSpecialist) NutritionAssessmentScreen(navController, clientId)
    }

    composable(
        route = "specialist_files/{clientId}",
        arguments = listOf(navArgument("clientId") { type = NavType.StringType })
    ) { backStackEntry ->
        val clientId = backStackEntry.arguments?.getString("clientId") ?: return@composable
        if (SessionRole.isSpecialist) SpecialistMedicalFilesScreen(navController, clientId)
    }

    composable(
        route = "specialist_analysis_review/{fileId}",
        arguments = listOf(navArgument("fileId") { type = NavType.StringType })
    ) { backStackEntry ->
        val fileId = backStackEntry.arguments?.getString("fileId") ?: return@composable
        if (SessionRole.isSpecialist) MedicalAnalysisReviewScreen(navController, fileId)
    }
}
