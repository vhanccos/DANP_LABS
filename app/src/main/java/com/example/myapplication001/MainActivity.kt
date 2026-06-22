package com.example.myapplication001

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import com.example.myapplication001.data.repository.InMemoryCartRepository
import com.example.myapplication001.data.repository.MockProductRepository
import com.example.myapplication001.data.repository.MockUserRepository
import com.example.myapplication001.ui.navigation.NavigationGraph
import com.example.myapplication001.ui.theme.MyApplicationTheme

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                
                NavigationGraph(
                    navController = navController
                )
            }
        }
    }
}
