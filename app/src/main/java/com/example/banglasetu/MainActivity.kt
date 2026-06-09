package com.example.banglasetu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.banglasetu.navigation.BanglaSetuNavGraph
import com.example.banglasetu.ui.DetectionViewModel
import com.example.banglasetu.ui.DetectionViewModelFactory
import com.example.banglasetu.ui.ModernBottomBar

class MainActivity : ComponentActivity() {
    private val viewModel: DetectionViewModel by viewModels {
        DetectionViewModelFactory((application as BanglaSetuApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()

            // We check the current route to decide if we show the bottom bar
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            Scaffold(
                // THIS ADDS THE BOTTOM BAR
                bottomBar = {
                    // Only show bottom bar on main screens, hide it on the Camera screen
                    if (currentRoute != "camera") {
                        ModernBottomBar(navController)
                    }
                }
            ) { innerPadding ->
                BanglaSetuNavGraph(
                    navController = navController,
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
