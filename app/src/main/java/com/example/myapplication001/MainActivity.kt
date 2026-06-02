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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                
                // Instanciación y desacoplamiento de dependencias concretas en el punto de entrada (DIP/SOLID)
                val userRepository = remember { MockUserRepository() }
                val productRepository = remember { MockProductRepository() }
                val cartRepository = remember { InMemoryCartRepository() }
                
                NavigationGraph(
                    navController = navController,
                    userRepository = userRepository,
                    productRepository = productRepository,
                    cartRepository = cartRepository
                )
            }
        }
    }
}
