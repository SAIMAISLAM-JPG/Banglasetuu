package com.example.banglasetu.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.banglasetu.model.User
import com.example.banglasetu.ui.*

@Composable
fun BanglaSetuNavGraph(
    navController: NavHostController,
    viewModel: DetectionViewModel,
    modifier: Modifier = Modifier
) {
    // This is the data we pass to the profile
    val mockUser = User(
        name = "Mark",
        email = "mark@student.edu.bd",
        preferredLanguage = "Bengali",
        detectionCount = 1250,
        rank = "Pro Learner",
        joinedDate = "April 2024"
    )

    // Inside NavGraph.kt
    NavHost(navController = navController, startDestination = "home", modifier = modifier) {
        composable("home") {
            HomeScreen(
                onStartCamera = { navController.navigate("camera") },
                onViewProfile = { navController.navigate("profile") }
            )
        }
        composable("camera") { 
            CameraScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            ) 
        }
        composable("history") { 
            HistoryScreen(viewModel = viewModel) 
        }
        composable("profile") { 
            ProfileScreen(user = mockUser, onBack = { navController.popBackStack() }) 
        }
    }
}

