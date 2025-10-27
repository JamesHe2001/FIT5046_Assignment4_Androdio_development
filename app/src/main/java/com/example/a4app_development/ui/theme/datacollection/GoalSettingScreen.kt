package com.example.a4app_development.ui.theme.datacollection

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a4app_development.ui.viewmodel.UserProfileViewModel
import com.example.a4app_development.ui.theme.component.HorizontalRulerPicker

@Composable
fun GoalSettingScreen(
    onNextClick: () -> Unit,
    onBackClick: () -> Unit
) {
    // Get ViewModel and profile from Room
    val app = LocalContext.current.applicationContext as Application
    val vm: UserProfileViewModel = viewModel(factory = UserProfileViewModel.factory(app))
    val profile by vm.profile.collectAsState(initial = null)

    // Initialize state from profile or defaults
    var steps   by remember { mutableStateOf(profile?.targetSteps ?: 8000) }
    var calorie by remember { mutableStateOf(profile?.targetCalorie ?: 300) }
    var weight  by remember { mutableStateOf(profile?.targetWeightKg ?: 70) }

    // Refresh state when profile changes
    LaunchedEffect(profile) {
        steps = profile?.targetSteps ?: 8000
        calorie = profile?.targetCalorie ?: 300
        weight = profile?.targetWeightKg ?: 70
    }

    // Page layout with step progress
    MyScreen(
        currentStep = 3,
        totalSteps = 3,
        onBackClick = onBackClick,
        onNextClick = {
            // Save goal values to Room
            vm.updateGoal(steps, calorie, weight)
            onNextClick()
        },
        onSkipClick = { onNextClick() },
        nextButtonText = "Finish",

        // Top section title and subtitle
        topContent = {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Please set your goal",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Set your daily steps and calorie target",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.DarkGray,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(16.dp))
        },

        // Main content with 3 sections
        mainContent = {
            StepsSettingSection(value = steps, onChange = { steps = it })
            Spacer(modifier = Modifier.height(32.dp))
            ActivityCalorieSection(value = calorie, onChange = { calorie = it })
            Spacer(modifier = Modifier.height(32.dp))
            WeightTargetSection(value = weight, onChange = { weight = it })
        }
    )
}

// =============================

@Composable
fun StepsSettingSection(value: Int, onChange: (Int) -> Unit) {
    var sliderPosition by remember(value) { mutableStateOf(value.toFloat()) }

    // Sync slider with external value
    LaunchedEffect(value) {
        sliderPosition = value.toFloat()
    }

    // Steps label
    Text(
        text = String.format("%,d steps", sliderPosition.toInt()),
        fontSize = 36.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Slider control
    Slider(
        value = sliderPosition,
        onValueChange = { newValue ->
            sliderPosition = newValue
            onChange(newValue.toInt())
        },
        valueRange = 0f..20000f,
        steps = 19,
        modifier = Modifier.fillMaxWidth(),
        colors = SliderDefaults.colors(
            thumbColor = Color(0xFFFF6D00),
            activeTrackColor = Color(0xFFFF6D00),
            inactiveTrackColor = Color.DarkGray
        )
    )
}

// =============================

@Composable
fun ActivityCalorieSection(value: Int, onChange: (Int) -> Unit) {
    // Calorie goal picker
    HorizontalRulerPicker(
        value = value,
        valueRange = 100..1000,
        unitLabel = "kilocalories",
        onValueChange = onChange
    )
}

@Composable
fun WeightTargetSection(value: Int, onChange: (Int) -> Unit) {
    // Weight goal picker
    HorizontalRulerPicker(
        value = value,
        valueRange = 30..150,
        unitLabel = "kg",
        onValueChange = { onChange(it) }
    )
}
