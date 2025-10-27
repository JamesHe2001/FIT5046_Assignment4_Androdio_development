// MapScreen: show user location, search gyms/pools/sports, and navigate

package com.example.a4app_development.ui.theme.map

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.model.RectangularBounds
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToInt

@Composable
fun MapScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var currentLocation by remember { mutableStateOf<Location?>(null) }
    var search by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    // Data model for search results
    data class SearchResultItem(
        val placeId: String,
        val name: String,
        val address: String,
        val latLng: LatLng?,
        val rating: Float? = null,
        val distanceInMeters: Float? = null
    )

    var searchResults by remember { mutableStateOf<List<SearchResultItem>>(emptyList()) }
    var searchError by remember { mutableStateOf<String?>(null) }
    var placesInitialized by remember { mutableStateOf(false) }
    var placesClient: PlacesClient? by remember { mutableStateOf(null) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-37.9106, 145.1366), 17f)
    }

    var locationPermissionGranted by remember { mutableStateOf(false) }

    fun checkLocationPermission() {
        locationPermissionGranted = ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Perform place search based on keyword
    fun doSearch() {
        if (placesInitialized && search.isNotBlank()) {
            val request = FindAutocompletePredictionsRequest.builder()
                .setQuery(search)
                .setLocationBias(
                    RectangularBounds.newInstance(
                        LatLng(-38.0, 144.8),
                        LatLng(-37.7, 145.4)
                    )
                )
                .build()

            coroutineScope.launch {
                try {
                    val predictions = placesClient?.findAutocompletePredictions(request)?.await()
                    val fetchedResults = predictions?.autocompletePredictions?.map { prediction ->
                        val placeRequest = FetchPlaceRequest.builder(
                            prediction.placeId,
                            listOf(Place.Field.LAT_LNG, Place.Field.ADDRESS)
                        ).build()
                        val placeResponse = placesClient?.fetchPlace(placeRequest)?.await()
                        val latLng = placeResponse?.place?.latLng

                        val distance = if (currentLocation != null && latLng != null) {
                            val target = Location("target").apply {
                                latitude = latLng.latitude
                                longitude = latLng.longitude
                            }
                            currentLocation!!.distanceTo(target)
                        } else null

                        SearchResultItem(
                            placeId = prediction.placeId,
                            name = prediction.getPrimaryText(null).toString(),
                            address = prediction.getSecondaryText(null).toString(),
                            latLng = latLng,
                            rating = (3..5).random().toFloat(),
                            distanceInMeters = distance
                        )
                    } ?: emptyList()

                    searchResults = fetchedResults.sortedBy { it.distanceInMeters ?: Float.MAX_VALUE }

                    searchError = null
                } catch (e: Exception) {
                    Log.e("PlaceSearch", "Search failed: ${e.message}")
                    searchResults = emptyList()
                    searchError = "Search failed: ${e.message}"
                }
            }
        }
    }

    // Check permission on screen start
    DisposableEffect(Unit) {
        checkLocationPermission()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                checkLocationPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Initialize Google Places and get last location
    LaunchedEffect(Unit) {
        if (!Places.isInitialized()) {
            Places.initialize(context, "AIzaSyBV3dUhfZUan2nbATzMdAT3alauyJ-bKNs")
        }
        placesClient = Places.createClient(context)
        placesInitialized = true

        if (locationPermissionGranted) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                currentLocation = location
            }
        }
    }

    val start = padding.calculateStartPadding(LayoutDirection.Ltr)
    val top   = padding.calculateTopPadding()
    val end   = padding.calculateEndPadding(LayoutDirection.Ltr)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = start, top = top, end = end, bottom = 0.dp)
    ) {
        // Map section with markers
        GoogleMap(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(horizontal = 16.dp),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = locationPermissionGranted)
        ) {
            searchResults.forEach { result ->
                result.latLng?.let {
                    Marker(
                        state = MarkerState(position = it),
                        title = result.name,
                        snippet = result.address
                    )
                }
            }
        }

        // Search bar
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search for gyms, pools, sports...") },
            trailingIcon = {
                IconButton(onClick = { doSearch() }) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        // Result list
        if (searchResults.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                items(searchResults) { result ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(result.name, style = MaterialTheme.typography.titleMedium)
                            Text(result.address, style = MaterialTheme.typography.bodySmall)
                            result.distanceInMeters?.let { meters ->
                                val distanceText = if (meters < 1000) "${meters.roundToInt()} m"
                                else "${"%.1f".format(meters / 1000)} km"
                                Text("Distance: $distanceText", style = MaterialTheme.typography.bodySmall)
                            }
                            result.rating?.let {
                                Text("Rating: ${"%.1f".format(it)}", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            // Navigate button
                            Button(
                                onClick = {
                                    result.latLng?.let {
                                        val uri = Uri.parse("google.navigation:q=${it.latitude},${it.longitude}")
                                        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                            setPackage("com.google.android.apps.maps")
                                        }
                                        if (intent.resolveActivity(context.packageManager) != null) {
                                            context.startActivity(intent)
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6A00))
                            ) {
                                Icon(Icons.Default.Navigation, contentDescription = "Navigate", tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Navigate", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
