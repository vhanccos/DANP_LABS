package com.example.myapplication001

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.inputScreen) {
        composable(Routes.inputScreen) {
            InputScreen(navController = navController)
        }
        composable(Routes.resultScreen + "/{bmi}") { backStackEntry ->
            val bmiStr = backStackEntry.arguments?.getString("bmi") ?: "0.0"
            val bmi = bmiStr.toDoubleOrNull() ?: 0.0
            ResultScreen(bmi = bmi, navController = navController)
        }
    }
}
