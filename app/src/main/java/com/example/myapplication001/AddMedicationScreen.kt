package com.example.myapplication001

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicationScreen() {
    var medicationName by remember { mutableStateOf("Hexamine") }
    var dosage by remember { mutableStateOf("2") }
    var recurrence by remember { mutableStateOf("Daily") }
    var endDate by remember { mutableStateOf("August 25, 2023") }
    
    val timesOfDay = listOf("Morning", "Afternoon", "Evening", "Night")
    val selectedTimes = remember { mutableStateListOf("Morning", "Afternoon", "Evening", "Night") }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Add Medication", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Medication Name
            Column {
                Text("Medication Name", style = MaterialTheme.typography.labelLarge)
                TextField(
                    value = medicationName,
                    onValueChange = { medicationName = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Dosage and Recurrence
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dosage", style = MaterialTheme.typography.labelLarge)
                    TextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Recurrence", style = MaterialTheme.typography.labelLarge)
                    Box {
                        var expanded by remember { mutableStateOf(false) }
                        OutlinedCard(
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(recurrence)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            listOf("Daily", "Weekly", "Monthly").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        recurrence = option
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // End Date
            Column {
                Text("End Date", style = MaterialTheme.typography.labelLarge)
                TextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) }
                )
            }

            // Times Of Day
            Column {
                Text("Times Of Day", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val chunks = timesOfDay.chunked(2)
                    chunks.forEach { chunk ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            chunk.forEach { time ->
                                FilterChip(
                                    selected = selectedTimes.contains(time),
                                    onClick = {
                                        if (selectedTimes.contains(time)) selectedTimes.remove(time)
                                        else selectedTimes.add(time)
                                    },
                                    label = { Text(time) },
                                    modifier = Modifier.weight(1f),
                                    leadingIcon = if (selectedTimes.contains(time)) {
                                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Save Button
            Button(
                onClick = { 
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "Saved: $medicationName, $dosage pills, $recurrence"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Save", fontSize = 18.sp)
            }
        }
    }
}
