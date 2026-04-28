package com.example.myapplication001

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun ResultScreen(bmi: Double, navController: NavController) {
    val resultCategory: String
    val resultColor: Color
    val resultDescription: String

    when {
        bmi < 18.5 -> {
            resultCategory = "BAJO"
            resultColor = Color(0xFFD32F2F) // Rojo Material
            resultDescription = "Se encuentra en valores bajos"
        }
        bmi < 25.0 -> {
            resultCategory = "NORMAL"
            resultColor = Color(0xFF388E3C) // Verde Material
            resultDescription = "Se encuentra en valores normales"
        }
        else -> {
            resultCategory = "ALTO"
            resultColor = Color(0xFFD32F2F) // Rojo Material
            resultDescription = "Se encuentra en valores altos"
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "RESULTADOS",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 24.dp)
            )

            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 32.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = resultCategory,
                        color = resultColor,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "IMC = ${"%.1f".format(bmi)}",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = resultDescription,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("RECALCULAR", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
