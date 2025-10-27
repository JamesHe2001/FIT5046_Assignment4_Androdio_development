package com.example.a4app_development.ui.theme.homepage.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.a4app_development.ui.theme.homepage.utils.getCurrentDate

@Composable
fun UserGreeting(username: String) {
    val date = getCurrentDate()
    Text("Hi, $username 👋", style = MaterialTheme.typography.headlineMedium, color = Color.Black)
    Text("Today: $date", color = Color.Black)
}