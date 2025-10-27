package com.example.a4app_development.ui.theme.homepage.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.a4app_development.R
import com.example.a4app_development.ui.theme.homepage.components.ActivityItem
import com.example.a4app_development.ui.theme.homepage.components.ActivityRecord

@Composable
fun RecentActivityList() {
    val recentActivities = listOf(
        ActivityRecord(R.drawable.run, "Run - 3.2 km", "9:00 AM"),
        ActivityRecord(R.drawable.workout, "Workout - Chest", "Yesterday"),
        ActivityRecord(R.drawable.cycling, "Cycle - 5.5 km", "2 days ago")
    )

    Column {
        Text("Recent Activity", style = MaterialTheme.typography.titleMedium, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))
        recentActivities.forEach {
            ActivityItem(it)
        }
    }
}