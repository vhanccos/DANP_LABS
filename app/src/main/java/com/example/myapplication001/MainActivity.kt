package com.example.myapplication001

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication001.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                IntegrationPractice()
            }
        }
    }
}

@Composable
fun IntegrationPractice() {
    val navController = rememberNavController()
    
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "pantalla1",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("pantalla1") {
                Screen1(onNavigate = { nombre, edad -> 
                    navController.navigate("pantalla2/$nombre/$edad") 
                })
            }
            composable("pantalla2/{nombre}/{edad}") { backStackEntry ->
                val nombre = backStackEntry.arguments?.getString("nombre") ?: ""
                val edadStr = backStackEntry.arguments?.getString("edad") ?: "0"
                val edad = edadStr.toIntOrNull() ?: 0
                Screen2(nombre, edad)
            }
        }
    }
}

@Composable
fun Screen1(onNavigate: (String, String) -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Input nombre") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )
        TextField(
            value = edad,
            onValueChange = { edad = it },
            label = { Text("Input edad") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        if (showError) {
            Text(
                "Complete todos los campos", 
                color = MaterialTheme.colorScheme.error, 
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(onClick = { 
            if (nombre.isNotBlank() && edad.isNotBlank()) {
                showError = false
                onNavigate(nombre, edad)
            } else {
                showError = true
            }
        }) {
            Text("Continuar")
        }
    }
}

@Composable
fun Screen2(nombre: String, edad: Int) {
    val clasificacion = if (edad >= 18) "Mayor de edad" else "Menor de edad"
    val color = if (edad >= 18) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Nombre: $nombre", fontSize = 24.sp, modifier = Modifier.padding(bottom = 8.dp))
        Text("Edad: $edad", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))
        Text(
            text = "Clasificación: $clasificacion", 
            fontSize = 28.sp, 
            color = color, 
            fontWeight = FontWeight.Bold
        )
    }
}
