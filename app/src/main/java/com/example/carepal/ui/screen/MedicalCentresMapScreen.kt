package com.example.carepal.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.carepal.data.model.AccessibilityFilters
import com.example.carepal.data.model.MedicalCentre
import com.example.carepal.ui.theme.minimumTouchTarget
import com.example.carepal.ui.viewmodel.MedicalCentresViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

private val DEFAULT_LOCATION = LatLng(27.7172, 85.3240)
private const val DEFAULT_ZOOM = 12f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalCentresMapScreen(
    viewModel: MedicalCentresViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            uiState.userLocation ?: DEFAULT_LOCATION,
            DEFAULT_ZOOM
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            getLastLocation(context) { lat, lng ->
                viewModel.setUserLocation(lat, lng)
                viewModel.loadNearby(lat, lng)
            }
        } else {
            viewModel.loadNearby(DEFAULT_LOCATION.latitude, DEFAULT_LOCATION.longitude)
        }
    }

    LaunchedEffect(Unit) {
        if (uiState.centres.isEmpty() && !uiState.isLoading) {
            when {
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ->
                    getLastLocation(context) { lat, lng ->
                        viewModel.setUserLocation(lat, lng)
                        viewModel.loadNearby(lat, lng)
                    }
                else -> {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            }
        }
    }

    LaunchedEffect(uiState.userLocation) {
        uiState.userLocation?.let { loc ->
            cameraPositionState.animate(CameraUpdateFactory.newCameraPosition(CameraPosition.fromLatLngZoom(loc, DEFAULT_ZOOM)))
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Nearby Medical Centres", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Accessibility filters
            FilterChipsRow(
                filters = uiState.filters,
                onFiltersChange = { viewModel.setFilters(it) },
                onLoadDetails = { viewModel.refreshWithAccessibilityDetails() }
            )
            if (uiState.error != null) {
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(uiState.error!!, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { viewModel.clearError() }) { Text("Dismiss") }
                    }
                }
            }
            // Map
            Box(modifier = Modifier.weight(1f)) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(
                        isMyLocationEnabled = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    ),
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = false,
                        myLocationButtonEnabled = false
                    )
                ) {
                    uiState.filteredCentres.forEach { centre ->
                        Marker(
                            state = MarkerState(position = centre.location),
                            title = centre.name,
                            snippet = centre.address,
                            onClick = { viewModel.selectCentre(centre); true }
                        )
                    }
                }
                FloatingActionButton(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .minimumTouchTarget(),
                    onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                            getLastLocation(context) { lat, lng ->
                                viewModel.setUserLocation(lat, lng)
                                viewModel.loadNearby(lat, lng)
                            }
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Centre map on my location")
                }
            }
            // Selected centre bottom card
            uiState.selectedCentre?.let { centre ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    tonalElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(centre.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        centre.address?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        if (centre.wheelchairAccessibleEntrance == true) Text("♿ Wheelchair accessible", style = MaterialTheme.typography.bodySmall)
                        if (centre.accessibleParking == true) Text("🅿️ Accessible parking", style = MaterialTheme.typography.bodySmall)
                        if (centre.hasAccessibleRestroom == true) Text("Accessible restroom", style = MaterialTheme.typography.bodySmall)
                        if (centre.hearingAccessible == true) Text("Hearing accessible", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun FilterChipsRow(
    filters: AccessibilityFilters,
    onFiltersChange: (AccessibilityFilters) -> Unit,
    onLoadDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scroll = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .horizontalScroll(scroll),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = filters.wheelchairAccessible,
            onClick = { onFiltersChange(filters.copy(wheelchairAccessible = !filters.wheelchairAccessible)) },
            label = { Text("♿ Wheelchair") }
        )
        FilterChip(
            selected = filters.accessibleParking,
            onClick = { onFiltersChange(filters.copy(accessibleParking = !filters.accessibleParking)) },
            label = { Text("🅿️ Parking") }
        )
        FilterChip(
            selected = filters.accessibleRestroom,
            onClick = { onFiltersChange(filters.copy(accessibleRestroom = !filters.accessibleRestroom)) },
            label = { Text("Restroom") }
        )
        FilterChip(
            selected = filters.hearingAccessible,
            onClick = { onFiltersChange(filters.copy(hearingAccessible = !filters.hearingAccessible)) },
            label = { Text("Hearing") }
        )
        if (filters.anyEnabled()) {
            TextButton(onClick = onLoadDetails) { Text("Load details") }
        }
    }
}

private fun getLastLocation(context: android.content.Context, onResult: (lat: Double, lng: Double) -> Unit) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    client.lastLocation.addOnSuccessListener { location ->
        if (location != null) {
            onResult(location.latitude, location.longitude)
        } else {
            // No cached location: request a fresh fix so map uses your actual position
            requestCurrentLocation(client, onResult)
        }
    }.addOnFailureListener {
        requestCurrentLocation(client, onResult)
    }
}

private fun requestCurrentLocation(
    client: FusedLocationProviderClient,
    onResult: (lat: Double, lng: Double) -> Unit
) {
    val tokenSource = CancellationTokenSource()
    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
        .addOnSuccessListener { location ->
            if (location != null) {
                onResult(location.latitude, location.longitude)
            } else {
                onResult(DEFAULT_LOCATION.latitude, DEFAULT_LOCATION.longitude)
            }
        }
        .addOnFailureListener {
            onResult(DEFAULT_LOCATION.latitude, DEFAULT_LOCATION.longitude)
        }
}
