package com.example.a4app_development.ui.theme.homepage.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun WorkoutStatsBar(formattedTime: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Distance: 0.0 km", style = MaterialTheme.typography.titleMedium)
        Text("Time: $formattedTime", style = MaterialTheme.typography.titleMedium)
        Text("Calories: 0 kcal", style = MaterialTheme.typography.titleMedium)
    }
}
