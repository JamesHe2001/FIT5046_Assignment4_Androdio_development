package com.example.a4app_development.ui.theme.homepage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.delay
import com.example.a4app_development.ui.theme.homepage.components.*

@Composable
fun StartWorkoutScreen(onExit: () -> Unit) {
    val context = LocalContext.current

    // Check location permission
    val hasPermission = remember {
        ActivityCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    // Map camera state and tracking state
    val cameraPositionState = rememberCameraPositionState()
    var pathPoints by remember { mutableStateOf(listOf<LatLng>()) }
    var isTracking by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableStateOf(0) }

    // Workout selection state
    var selectedWorkoutIndex by remember { mutableIntStateOf(0) }
    var confirmedWorkout by remember { mutableStateOf<String?>(null) }

    // Workout options
    val workoutOptions = listOf(
        "Outdoor Running", "Treadmill Running", "Cycling", "Swimming",
        "Gym Strength Training", "Yoga", "HIIT", "Pilates", "Rowing",
        "Elliptical", "Dance", "Stair Climber"
    )

    // Track workout time
    LaunchedEffect(isTracking) {
        while (isTracking) {
            delay(1000)
            elapsedSeconds++
        }
    }

    val formattedTime = String.format("%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60)

    // UI layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header text
        Text("You are doing great!", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))

        // Map view
        WorkoutMapView(cameraPositionState, pathPoints, hasPermission)
        Spacer(modifier = Modifier.height(12.dp))

        // Time bar
        WorkoutStatsBar(formattedTime)
        Spacer(modifier = Modifier.height(16.dp))

        // Workout selector or confirmed workout text
        if (confirmedWorkout == null) {
            WorkoutTypeSelector(
                options = workoutOptions,
                selectedIndex = selectedWorkoutIndex,
                onSelect = { selectedWorkoutIndex = it },
                onConfirm = { confirmedWorkout = it }
            )
        } else {
            Text("Workout Mode: $confirmedWorkout", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Start/Pause button
        Button(onClick = { isTracking = !isTracking }, modifier = Modifier.fillMaxWidth()) {
            Text(if (isTracking) "Pause" else "Start Workout")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Back button
        Button(onClick = onExit, modifier = Modifier.fillMaxWidth()) {
            Text("<- Back to Home")
        }
    }
}
