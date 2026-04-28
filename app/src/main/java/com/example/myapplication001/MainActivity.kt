package com.example.myapplication001

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication001.ui.theme.MyApplicationTheme
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

// Colores personalizados para el diseño
val PrimaryBlue = Color(0xFF1A73E8)
val SecondaryCian = Color(0xFF00ACC1)
val DeleteRed = Color(0xFFE53935)

data class TodoTask(
    val id: Int,
    val description: String
)

class TodoViewModel : ViewModel() {
    var tasks = mutableStateListOf<TodoTask>()
        private set

    private var nextId = 1

    fun addTask(description: String) {
        if (description.isNotBlank()) {
            tasks.add(TodoTask(id = nextId++, description = description))
        }
    }

    fun removeTask(task: TodoTask) {
        tasks.remove(task)
    }

    fun updateTask(id: Int, newDescription: String) {
        val index = tasks.indexOfFirst { it.id == id }
        if (index != -1 && newDescription.isNotBlank()) {
            tasks[index] = tasks[index].copy(description = newDescription)
        }
    }
}

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { 
                                Text(
                                    "Mis Tareas", 
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                ) 
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = PrimaryBlue
                            )
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    TodoScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun TodoScreen(
    modifier: Modifier = Modifier,
    viewModel: TodoViewModel = viewModel()
) {
    var newTaskText by remember { mutableStateOf("") }
    var taskToEdit by remember { mutableStateOf<TodoTask?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)) // Fondo gris muy claro
            .padding(16.dp)
    ) {
        // CAMBIO 1: Barra de entrada tipo Cápsula
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = newTaskText,
                    onValueChange = { newTaskText = it },
                    placeholder = { Text("¿Qué tienes pendiente?") },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                Button(
                    onClick = {
                        viewModel.addTask(newTaskText)
                        newTaskText = ""
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryCian),
                    contentPadding = PaddingValues(horizontal = 20.dp)
                ) {
                    Text("Ok", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Pendientes (${viewModel.tasks.size})",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Gray,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.tasks, key = { it.id }) { task ->
                TaskItem(
                    task = task,
                    onDelete = { viewModel.removeTask(task) },
                    onEdit = { taskToEdit = task }
                )
            }
        }
    }

    if (taskToEdit != null) {
        val task = taskToEdit!!
        var editText by remember { mutableStateOf(task.description) }
        AlertDialog(
            onDismissRequest = { taskToEdit = null },
            title = { Text("Editar Tarea", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editText,
                    onValueChange = { editText = it },
                    label = { Text("Descripción") },
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateTask(task.id, editText)
                        taskToEdit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToEdit = null }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun TaskItem(
    task: TodoTask,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    // CAMBIO 2: Tarjetas con bordes redondeados y franja lateral
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Franja lateral decorativa
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(SecondaryCian)
            )
            
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.description,
                    modifier = Modifier.weight(1f),
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )
                
                // CAMBIO 3: Iconos con colores semánticos
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit, 
                        contentDescription = "Editar",
                        tint = PrimaryBlue
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete, 
                        contentDescription = "Eliminar",
                        tint = DeleteRed
                    )
                }
            }
        }
    }
}
