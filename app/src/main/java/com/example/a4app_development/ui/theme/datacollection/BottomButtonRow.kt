package com.example.a4app_development.ui.theme.datacollection

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun BottomButtonRow(
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    nextButtonText: String = "Next"
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onBackClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
            modifier = Modifier.weight(1f)
        ) {
            Text("Back")
        }
        Button(
            onClick = onNextClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00)),
            modifier = Modifier.weight(1f)
        ) {
            Text(text = nextButtonText)
        }
    }
}
