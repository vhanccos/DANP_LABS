package com.example.myapplication001

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication001.ui.theme.MyApplicationTheme

data class Task(val id: Int, val title: String, val isCompleted: Boolean = false)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                HealthPlannerApp()
            }
        }
    }
}

@Composable
fun HealthPlannerApp() {
    val navController = rememberNavController()
    
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "screen1",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("screen1") {
                Screen1(navController)
            }
            composable("screen2/{imc}") { backStackEntry ->
                val imc = backStackEntry.arguments?.getString("imc")?.toDoubleOrNull() ?: 0.0
                Screen2(navController, imc)
            }
            composable("screen3/{imc}") { backStackEntry ->
                val imc = backStackEntry.arguments?.getString("imc")?.toDoubleOrNull() ?: 0.0
                Screen3(navController, imc)
            }
            composable("screen4") {
                Screen4()
            }
        }
    }
}

@Composable
fun Screen1(navController: NavController) {
    var peso by remember { mutableStateOf("") }
    var altura by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Calcular IMC", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = peso,
            onValueChange = { peso = it },
            label = { Text("Peso (kg)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = altura,
            onValueChange = { altura = it },
            label = { Text("Altura (cm)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                val p = peso.toDoubleOrNull() ?: 0.0
                val a = altura.toDoubleOrNull() ?: 0.0
                if (p > 0 && a > 0) {
                    val alturaMetros = a / 100
                    val imc = p / (alturaMetros * alturaMetros)
                    navController.navigate("screen2/$imc")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular")
        }
    }
}

@Composable
fun Screen2(navController: NavController, imc: Double) {
    val category = when {
        imc < 18.5 -> "Bajo peso"
        imc < 25.0 -> "Normal"
        else -> "Sobrepeso"
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Resultado IMC", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "IMC = ${"%.1f".format(imc)}", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Text(text = category, fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { navController.navigate("screen3/$imc") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver Sugerencias")
        }
    }
}

@Composable
fun Screen3(navController: NavController, imc: Double) {
    val suggestions = when {
        imc < 18.5 -> listOf("Aumentar ingesta calórica", "Consultar a un nutricionista", "Hacer ejercicios de fuerza")
        imc < 25.0 -> listOf("Mantener dieta balanceada", "Hacer ejercicio regular", "Dormir 8 horas")
        else -> listOf("Reducir azúcares", "Hacer cardio 30 min diarios", "Tomar 2L de agua")
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Sugerencias de Cuidado", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        suggestions.forEach {
            Text("- $it", fontSize = 18.sp, modifier = Modifier.padding(vertical = 4.dp))
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { navController.navigate("screen4") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ir a To-Do List")
        }
    }
}

@Composable
fun Screen4() {
    var taskText by remember { mutableStateOf("") }
    val tasks = remember { mutableStateListOf<Task>() }
    var nextId by remember { mutableIntStateOf(1) }

    val completedCount by remember {
        derivedStateOf { tasks.count { it.isCompleted } }
    }
    val totalCount by remember {
        derivedStateOf { tasks.size }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text("To-Do List de Cuidados", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Estadísticas: Completadas $completedCount / Total $totalCount", 
                modifier = Modifier.padding(16.dp),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = taskText,
                onValueChange = { taskText = it },
                label = { Text("Nueva tarea") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (taskText.isNotBlank()) {
                    tasks.add(Task(id = nextId++, title = taskText))
                    taskText = ""
                }
            }) {
                Text("Añadir")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = tasks, key = { it.id }) { task ->
                TaskItem(
                    task = task,
                    onCheckedChange = { isChecked ->
                        val index = tasks.indexOfFirst { it.id == task.id }
                        if (index != -1) {
                            tasks[index] = tasks[index].copy(isCompleted = isChecked)
                        }
                    },
                    onDelete = {
                        tasks.removeAll { it.id == task.id }
                    }
                )
            }
        }
    }
}

@Composable
fun TaskItem(task: Task, onCheckedChange: (Boolean) -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = onCheckedChange
            )
            Text(
                text = task.title,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
                fontSize = 18.sp,
                textDecoration = if (task.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar tarea", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
