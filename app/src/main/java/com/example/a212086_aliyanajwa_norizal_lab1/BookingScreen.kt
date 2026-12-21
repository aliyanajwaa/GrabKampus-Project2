package com.example.a212086_aliyanajwa_norizal_project1

import android.Manifest
import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.location.LocationServices
import java.util.Locale

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "←",
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 24.sp,
            modifier = Modifier
                .clickable { onBack() }
                .padding(end = 16.dp)
        )
        Text(
            title,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.headlineSmall
        )
    }
}

@Composable
fun BookingScreen(
    serviceType: String,
    request: RideRequest,
    onNameChange: (String) -> Unit,
    onPickupChange: (String) -> Unit,
    onDestinationChange: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    var showError by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.tertiary)
    ) {
        ScreenHeader(title = "Book $serviceType", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Your details",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = request.passengerName,
                        onValueChange = onNameChange,
                        label = { Text("Your name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = request.pickup,
                        onValueChange = onPickupChange,
                        label = { Text("Pickup / campus location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // HARDWARE SENSOR: Butang pengesan koordinat GPS semasa
                    GpsLocationButton(onLocationDetected = onPickupChange)

                    OutlinedTextField(
                        value = request.destination,
                        onValueChange = onDestinationChange,
                        label = { Text("Destination / task details") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (showError) {
                        Text(
                            "Please fill in all fields",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val complete = request.passengerName.isNotBlank() &&
                            request.pickup.isNotBlank() &&
                            request.destination.isNotBlank()
                    if (complete) {
                        showError = false
                        onNext()
                    } else {
                        showError = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Review booking", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun GpsLocationButton(onLocationDetected: (String) -> Unit) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var statusText by rememberSaveable { mutableStateOf("📍 Use Current GPS Location") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            statusText = "Detecting GPS..."
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val coords = String.format(
                        Locale.US,
                        "UKM Campus (%.4f, %.4f)",
                        location.latitude,
                        location.longitude
                    )
                    onLocationDetected(coords)
                    statusText = "📍 GPS Location Updated!"
                } else {
                    onLocationDetected("UKM Bangi (2.9295, 101.7783)")
                    statusText = "📍 Default UKM GPS Used"
                }
            }
        } else {
            statusText = "Location permission denied"
        }
    }

    OutlinedButton(
        onClick = {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(statusText, style = MaterialTheme.typography.labelMedium)
    }
}