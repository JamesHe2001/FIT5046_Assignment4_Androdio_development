package com.example.a4app_development.ui.theme.homepage.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.a4app_development.R


@Composable
fun ActivitySummary() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DataCard(title = "Steps", value = "5230 steps", iconResId = R.drawable.walking)
        DataCard(title = "Calories", value = "320 kcal", iconResId = R.drawable.calories)
        DataCard(title = "Workout Time", value = "45 min", iconResId = R.drawable.timer)
    }
}