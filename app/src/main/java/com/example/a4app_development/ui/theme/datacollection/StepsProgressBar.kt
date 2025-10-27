package com.example.a4app_development.ui.theme.datacollection

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun StepsProgressBar(
    currentStep: Int,
    totalSteps: Int
) {
    val clampedTotal = totalSteps.coerceAtLeast(1)
    val progress = currentStep.coerceIn(0, clampedTotal).toFloat() / clampedTotal

    Text(
        text = "Step $currentStep / $totalSteps",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.DarkGray
    )

    Spacer(modifier = Modifier.height(8.dp))

    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp),
        color = Color(0xFFFF6D00),
        trackColor = Color.LightGray,
    )
}