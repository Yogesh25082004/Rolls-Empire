package com.rollsempire.app.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

data class LocationUiState(
    val hasPermission: Boolean = false,
    val userLocation: LatLng? = null,
    val userAddress: String = "Fetching user location...",
    val restaurantLocation: LatLng = LatLng(30.7333, 76.7794), // Rolls Empire Main Outlet (Chandigarh)
    val restaurantName: String = "Rolls Empire - Main Branch",
    val restaurantAddress: String = "Booth 42, Sector 35-C, Inner Market, City Center",
    val distanceKm: Double? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class LocationViewModel(application: Application) : AndroidViewModel(application) {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    init {
        checkPermissionAndFetchLocation()
    }

    fun checkPermissionAndFetchLocation() {
        val context = getApplication<Application>()
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasPerm = fineGranted || coarseGranted
        _uiState.value = _uiState.value.copy(hasPermission = hasPerm)

        if (hasPerm) {
            fetchCurrentLocation()
        } else {
            _uiState.value = _uiState.value.copy(
                userAddress = "Location permission not granted. Showing default restaurant outlet location.",
                userLocation = LatLng(30.7333, 76.7794)
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    val userLatLng = LatLng(loc.latitude, loc.longitude)
                    val dist = calculateDistanceKm(userLatLng, _uiState.value.restaurantLocation)
                    _uiState.value = _uiState.value.copy(
                        userLocation = userLatLng,
                        distanceKm = dist,
                        isLoading = false
                    )
                    resolveAddress(userLatLng)
                } else {
                    // Fallback to outlet nearby location
                    val defaultUserLoc = LatLng(30.7380, 76.7820)
                    val dist = calculateDistanceKm(defaultUserLoc, _uiState.value.restaurantLocation)
                    _uiState.value = _uiState.value.copy(
                        userLocation = defaultUserLoc,
                        userAddress = "Sector 35-B, City Center (Approx location)",
                        distanceKm = dist,
                        isLoading = false
                    )
                }
            }.addOnFailureListener {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Unable to fetch GPS location: ${it.message}"
                )
            }
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
        }
    }

    private fun resolveAddress(latLng: LatLng) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>()
                val geocoder = Geocoder(context, Locale.getDefault())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1) { addresses ->
                        if (addresses.isNotEmpty()) {
                            val addr = addresses[0]
                            val fullAddr = addr.getAddressLine(0) ?: "${latLng.latitude}, ${latLng.longitude}"
                            _uiState.value = _uiState.value.copy(userAddress = fullAddr)
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val fullAddr = addresses[0].getAddressLine(0) ?: "${latLng.latitude}, ${latLng.longitude}"
                        _uiState.value = _uiState.value.copy(userAddress = fullAddr)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    userAddress = "Location: ${String.format(Locale.US, "%.4f, %.4f", latLng.latitude, latLng.longitude)}"
                )
            }
        }
    }

    private fun calculateDistanceKm(start: LatLng, end: LatLng): Double {
        val results = FloatArray(1)
        android.location.Location.distanceBetween(
            start.latitude, start.longitude,
            end.latitude, end.longitude,
            results
        )
        return (results[0] / 1000.0)
    }
}
