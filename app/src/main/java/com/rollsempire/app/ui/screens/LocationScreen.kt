package com.rollsempire.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.rollsempire.app.ui.components.RollsTopBar
import com.rollsempire.app.ui.theme.*
import com.rollsempire.app.viewmodel.LocationViewModel

@Composable
fun LocationScreen(
    navController: NavController,
    locationViewModel: LocationViewModel
) {
    val uiState by locationViewModel.uiState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        locationViewModel.checkPermissionAndFetchLocation()
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(uiState.restaurantLocation, 14f)
    }

    LaunchedEffect(uiState.userLocation) {
        uiState.userLocation?.let { loc ->
            cameraPositionState.position = CameraPosition.fromLatLngZoom(loc, 14f)
        }
    }

    Scaffold(
        topBar = {
            RollsTopBar(
                title = "Restaurant Location & Delivery Zone",
                showBackButton = true,
                navController = navController
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Google Maps Compose Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = uiState.hasPermission),
                    uiSettings = MapUiSettings(zoomControlsEnabled = true)
                ) {
                    // Restaurant Marker
                    Marker(
                        state = MarkerState(position = uiState.restaurantLocation),
                        title = uiState.restaurantName,
                        snippet = uiState.restaurantAddress
                    )

                    // User Marker if available
                    uiState.userLocation?.let { userLoc ->
                        Marker(
                            state = MarkerState(position = userLoc),
                            title = "Your Location",
                            snippet = uiState.userAddress
                        )
                    }
                }

                // Floating Recenter FAB
                FloatingActionButton(
                    onClick = { locationViewModel.fetchCurrentLocation() },
                    containerColor = DarkMaroon,
                    contentColor = GoldAccent,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "My Location")
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Permission Request Banner if missing
                if (!uiState.hasPermission) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCream),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(GoldAccent))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Location Permission Required",
                                fontWeight = FontWeight.Bold,
                                color = DarkMaroon
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Grant location access to pinpoint your address for accurate delivery calculation.",
                                fontSize = 13.sp,
                                color = DeepBrown
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkMaroon, contentColor = GoldAccent),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("GRANT LOCATION PERMISSION", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // User Location Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftCream),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorderCream))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, tint = DarkMaroon, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Your Current Address", fontWeight = FontWeight.Bold, color = DeepBrown)
                            Text(uiState.userAddress, fontSize = 13.sp, color = TextSecondary)
                            if (uiState.distanceKm != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Distance to Outlet: ${String.format("%.1f", uiState.distanceKm)} km",
                                    color = DarkMaroon,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Restaurant Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftCream),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(GoldAccent))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = DarkMaroon, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(uiState.restaurantName, fontWeight = FontWeight.Bold, color = DarkMaroon, fontSize = 16.sp)
                                Text(uiState.restaurantAddress, fontSize = 13.sp, color = DeepBrown)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkMaroon)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call Outlet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DarkMaroon, contentColor = GoldAccent)
                            ) {
                                Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Get Directions", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
