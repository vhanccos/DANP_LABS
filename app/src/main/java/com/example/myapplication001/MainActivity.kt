package com.example.myapplication001

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication001.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    var currentScreen by remember { mutableStateOf("list") }
                    val tasks = remember { mutableStateListOf<Task>() }
                    var taskToEdit by remember { mutableStateOf<Task?>(null) }
                    var nextId by remember { mutableStateOf(1) }

                    Box(modifier = Modifier.padding(innerPadding)) {
                        if (currentScreen == "create") {
                            CreateTaskScreen(
                                taskToEdit = taskToEdit,
                                onAddTask = { title, desc ->
                                    if (taskToEdit == null) {
                                        tasks.add(Task(nextId++, title, desc))
                                    } else {
                                        val index = tasks.indexOfFirst { it.id == taskToEdit!!.id }
                                        if (index != -1) {
                                            tasks[index] = tasks[index].copy(title = title, description = desc)
                                        }
                                    }
                                    taskToEdit = null
                                    currentScreen = "list"
                                },
                                onCancel = {
                                    taskToEdit = null
                                    currentScreen = "list"
                                }
                            )
                        } else {
                            TaskListScreen(
                                tasks = tasks,
                                onNavigateToCreate = { currentScreen = "create" },
                                onEditTask = { task ->
                                    taskToEdit = task
                                    currentScreen = "create"
                                },
                                onDeleteTask = { id ->
                                    tasks.removeAll { it.id == id }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

data class Task(val id: Int, val title: String, val description: String)

@Composable
fun ReusableButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.buttonColors()
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = colors
    ) {
        Text(text = label)
    }
}

@Composable
fun ReusableTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun ReusableCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
fun CreateTaskScreen(
    taskToEdit: Task?,
    onAddTask: (String, String) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf(taskToEdit?.title ?: "") }
    var desc by remember { mutableStateOf(taskToEdit?.description ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (taskToEdit == null) "Crear Nueva Tarea" else "Editar Tarea",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        ReusableTextField(
            value = title,
            onValueChange = { title = it },
            label = "Título de la Tarea"
        )

        ReusableTextField(
            value = desc,
            onValueChange = { desc = it },
            label = "Descripción de la Tarea"
        )

        ReusableButton(
            label = if (taskToEdit == null) "Agregar e Ir a la Lista" else "Guardar Cambios",
            onClick = {
                if (title.isNotBlank()) {
                    onAddTask(title, desc)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        ReusableButton(
            label = "Cancelar",
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

@Composable
fun TaskListScreen(
    tasks: List<Task>,
    onNavigateToCreate: () -> Unit,
    onEditTask: (Task) -> Unit,
    onDeleteTask: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Lista de Tareas",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text(text = "No hay tareas registradas.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    ReusableCard(title = task.title) {
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReusableButton(
                                label = "Editar",
                                onClick = { onEditTask(task) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                )
                            )
                            ReusableButton(
                                label = "Eliminar",
                                onClick = { onDeleteTask(task.id) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                )
                            )
                        }
                    }
                }
            }
        }

        ReusableButton(
            label = "Añadir Nueva Tarea",
            onClick = onNavigateToCreate,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
