package com.example.a4app_development.ui.theme.profile

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a4app_development.ui.viewmodel.UserProfileViewModel

@Composable
fun EditFitnessScreen(
    onBack: () -> Unit,
    viewModel: UserProfileViewModel = viewModel(
        factory = UserProfileViewModel.factory(LocalContext.current.applicationContext as Application)
    )
) {
    // get user profile
    val profile by viewModel.profile.collectAsState(initial = null)

    // user input state
    var steps by remember { mutableStateOf(8000) }
    var calories by remember { mutableStateOf(300) }
    var targetWeight by remember { mutableStateOf(70) }
    var fitnessTime by remember { mutableStateOf(60) }

    // load initial values
    LaunchedEffect(profile) {
        steps = profile?.targetSteps ?: 8000
        calories = profile?.targetCalorie ?: 300
        targetWeight = profile?.targetWeightKg ?: 70
        fitnessTime = profile?.fitnessTime ?: 60
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // title
        Text("Edit Fitness Goals", fontSize = 30.sp, style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(24.dp))

        // steps input
        OutlinedTextField(
            value = steps.toString(),
            onValueChange = { steps = it.toIntOrNull() ?: steps },
            label = { Text("Steps Per Day") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // fitness time input
        OutlinedTextField(
            value = fitnessTime.toString(),
            onValueChange = { fitnessTime = it.toIntOrNull() ?: fitnessTime },
            label = { Text("Fitness Time (min)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // calories goal input
        OutlinedTextField(
            value = calories.toString(),
            onValueChange = { calories = it.toIntOrNull() ?: calories },
            label = { Text("Calories Goal") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // weight goal input
        OutlinedTextField(
            value = targetWeight.toString(),
            onValueChange = { targetWeight = it.toIntOrNull() ?: targetWeight },
            label = { Text("Weight Goal (kg)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // save button
        Button(
            onClick = {
                viewModel.updateGoal(steps, calories, targetWeight)
                viewModel.updateFitnessTime(fitnessTime)
                onBack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }
    }
}
