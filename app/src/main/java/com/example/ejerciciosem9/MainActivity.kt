package com.example.ejerciciosem9

import android.Manifest
import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ejerciciosem9.ui.theme.Ejerciciosem9Theme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ejerciciosem9Theme {
                MapApp()
            }
        }
    }
}

enum class Screen {
    MAIN, MAP_CAJAMARCA, MAP_LOCATION
}

@Composable
fun MapApp() {
    var currentScreen by remember { mutableStateOf(Screen.MAIN) }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                Screen.MAIN -> MainScreen(
                    onCajamarcaClick = { currentScreen = Screen.MAP_CAJAMARCA },
                    onLocationClick = { currentScreen = Screen.MAP_LOCATION }
                )
                Screen.MAP_CAJAMARCA -> CajamarcaMapScreen { currentScreen = Screen.MAIN }
                Screen.MAP_LOCATION -> CurrentLocationMapScreen { currentScreen = Screen.MAIN }
            }
        }
    }
}

@Composable
fun MainScreen(onCajamarcaClick: () -> Unit, onLocationClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = onCajamarcaClick, modifier = Modifier.padding(8.dp)) {
            Text("Ir a Map")
        }
        Button(onClick = onLocationClick, modifier = Modifier.padding(8.dp)) {
            Text("Mi Ubicacion")
        }
    }
}

@Composable
fun CajamarcaMapScreen(onBack: () -> Unit) {
    val cajamarca = LatLng(-7.1583, -78.5153) // Plaza de Armas Cajamarca
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(cajamarca, 13f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            Marker(
                state = rememberMarkerState(position = cajamarca),
                title = "Plaza de Armas"
            )
        }
        Button(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
        ) {
            Text("Volver")
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CurrentLocationMapScreen(onBack: () -> Unit) {
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    if (locationPermissionState.status.isGranted) {
        LocationMap(onBack)
    } else {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Se necesita permiso de ubicación")
            Button(onClick = { locationPermissionState.launchPermissionRequest() }) {
                Text("Solicitar permiso")
            }
            Button(onClick = onBack) {
                Text("Volver")
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun LocationMap(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val cameraPositionState = rememberCameraPositionState()

    LaunchedEffect(Unit) {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                val currentLatLng = LatLng(it.latitude, it.longitude)
                cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(currentLatLng, 13f))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = true)
        )
        Button(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
        ) {
            Text("Volver")
        }
    }
}
