package com.example.a4app_development.ui.theme.homepage.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun WorkoutMapView(
    cameraPositionState: CameraPositionState,
    pathPoints: List<LatLng>,
    hasPermission: Boolean
) {
    GoogleMap(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        cameraPositionState = cameraPositionState,
        properties = MapProperties(isMyLocationEnabled = hasPermission)
    ) {
        if (pathPoints.size > 1) {
            Polyline(
                points = pathPoints,
                color = Color.Blue,
                width = 8f
            )
        }
    }
}