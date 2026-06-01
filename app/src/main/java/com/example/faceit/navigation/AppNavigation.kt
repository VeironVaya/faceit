package com.example.faceit.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.faceit.feature.capture.CaptureScreen
import com.example.faceit.feature.home.HomeScreen
import com.example.faceit.feature.processing.ProcessingScreen
import com.example.faceit.feature.result.ResultScreen
import com.example.faceit.feature.details.DetailsScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.faceit.viewmodel.FaceAnalysisViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val faceAnalysisViewModel: FaceAnalysisViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {

        composable(Screen.Home.route) {

            HomeScreen(
                onTakePhotoClick = {
                    navController.navigate(Screen.Capture.route)
                }
            )
        }

        composable(Screen.Capture.route) {

            CaptureScreen(
                viewModel = faceAnalysisViewModel,

                onBackClick = {
                    navController.popBackStack()
                },

                onAnalyzeClick = {
                    navController.navigate(Screen.Processing.route)
                }
            )

        }
        composable(Screen.Processing.route) {

            ProcessingScreen(
                viewModel = faceAnalysisViewModel,

                onProcessingFinished = {
                    navController.navigate(Screen.Result.route)
                }
            )
        }
        composable(Screen.Result.route) {


            ResultScreen(
                viewModel = faceAnalysisViewModel,
                onViewProcessingClick = {
                    navController.navigate(Screen.Details.route)
                },

                onDownloadClick = {
                    faceAnalysisViewModel.saveAllResults()
                }
            )
        }

        composable(Screen.Details.route) {

            DetailsScreen(
                viewModel = faceAnalysisViewModel,

                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

    }
}